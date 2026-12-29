package com.fluentwol.app.network

import android.content.Context
import android.net.Network
import com.fluentwol.app.model.DeviceProbeState
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.ProbeType
import com.fluentwol.app.model.WolDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

data class ProbeOutcome(
    val state: DeviceProbeState,
    val resolvedIp: String? = null
)

object NetworkProbe {

    private val pingTimeRegex = Regex("time=([0-9.]+)\\s*ms", RegexOption.IGNORE_CASE)
    private val macRegex = Regex("([0-9a-fA-F]{2}[:-]){5}[0-9a-fA-F]{2}")

    suspend fun probeDevice(
        context: Context,
        device: WolDevice,
        nicMode: NicPreferenceMode = NicPreferenceMode.AUTO_WIFI
    ): DeviceProbeState = probeDeviceWithAutoResolve(context, device, nicMode, allowSubnetScan = false).state

    /**
     * Probes a device and automatically attempts to discover its IPv4 address via
     * NetBIOS (UDP:137), mDNS/DNS, ARP/neighbor cache, and (when allowSubnetScan=true)
     * a fast concurrent Wi-Fi /24 NBSTAT MAC-match sweep.
     */
    suspend fun probeDeviceWithAutoResolve(
        context: Context,
        device: WolDevice,
        nicMode: NicPreferenceMode = NicPreferenceMode.AUTO_WIFI,
        allowSubnetScan: Boolean = false
    ): ProbeOutcome = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (device.probeType == ProbeType.NONE) {
            return@withContext ProbeOutcome(
                state = DeviceProbeState(
                    status = OnlineStatus.UNKNOWN,
                    latencyMs = null,
                    lastCheckedMs = now,
                    detail = "已关闭探测"
                )
            )
        }

        val wifiNetwork = if (nicMode == NicPreferenceMode.AUTO_WIFI) {
            WolEngine.findWifiNetwork(context)
        } else {
            null
        }
        val wifiInfo = WolEngine.getWifiInterfaceInfo(context)

        var targetIp = device.ipAddress.trim().ifBlank { null }
        var resolvedIp: String? = null

        // 1. If we already have a cached/configured IP, probe it directly first
        if (targetIp != null) {
            val directRes = runProbeForIp(targetIp, device, wifiNetwork, wifiInfo?.name)
            if (directRes != null) {
                return@withContext ProbeOutcome(
                    state = DeviceProbeState(
                        status = OnlineStatus.ONLINE,
                        latencyMs = directRes.first,
                        lastCheckedMs = now,
                        detail = directRes.second
                    ),
                    resolvedIp = targetIp
                )
            }
        }

        // 2. Fast auto-discovery (~150-450ms): ARP cache + NetBIOS Name Query + mDNS/DNS
        val fastFound = fastResolveIp(device, wifiInfo?.broadcast, wifiNetwork)
        if (!fastFound.isNullOrBlank()) {
            resolvedIp = fastFound
            targetIp = fastFound
            val foundRes = runProbeForIp(fastFound, device, wifiNetwork, wifiInfo?.name)
            if (foundRes != null) {
                return@withContext ProbeOutcome(
                    state = DeviceProbeState(
                        status = OnlineStatus.ONLINE,
                        latencyMs = foundRes.first,
                        lastCheckedMs = now,
                        detail = foundRes.second
                    ),
                    resolvedIp = fastFound
                )
            }
        }

        // 3. Optional deep subnet sweep matching exact hardware MAC or NetBIOS hostname
        if (allowSubnetScan && wifiInfo != null) {
            val scannedIp = scanSubnetForDevice(device, wifiInfo.ipv4, wifiNetwork)
            if (!scannedIp.isNullOrBlank()) {
                resolvedIp = scannedIp
                val foundRes = runProbeForIp(scannedIp, device, wifiNetwork, wifiInfo.name)
                if (foundRes != null) {
                    return@withContext ProbeOutcome(
                        state = DeviceProbeState(
                            status = OnlineStatus.ONLINE,
                            latencyMs = foundRes.first,
                            lastCheckedMs = now,
                            detail = foundRes.second
                        ),
                        resolvedIp = scannedIp
                    )
                }
            }
        }

        ProbeOutcome(
            state = DeviceProbeState(
                status = OnlineStatus.STANDBY,
                latencyMs = null,
                lastCheckedMs = now,
                detail = if (targetIp == null) "休眠 · 自动探测" else "休眠 / 无响应"
            ),
            resolvedIp = resolvedIp
        )
    }

    private suspend fun fastResolveIp(
        device: WolDevice,
        broadcastIp: String?,
        wifiNetwork: Network?
    ): String? {
        val targetMac = runCatching { WolEngine.formatMac(device.macAddress) }.getOrNull()

        // A. ARP / neighbor table match by MAC
        if (!targetMac.isNullOrBlank()) {
            val arp = readArpMap()
            arp.entries.firstOrNull { it.value.equals(targetMac, ignoreCase = true) }?.key?.let {
                return it
            }
        }

        // B. NetBIOS UDP:137 Name Query by hostname (works cleanly for Windows LAN PCs)
        val nbIp = NetBiosResolver.queryIpByNetBiosName(
            hostname = device.name,
            broadcastIp = broadcastIp,
            wifiNetwork = wifiNetwork,
            timeoutMs = 420
        )
        if (!nbIp.isNullOrBlank()) return nbIp

        // C. Standard DNS / mDNS (.local) lookup
        for (candidate in listOf(device.name.trim(), "${device.name.trim()}.local")) {
            val resolved = runCatching {
                val addrs = if (wifiNetwork != null) {
                    wifiNetwork.getAllByName(candidate)
                } else {
                    InetAddress.getAllByName(candidate)
                }
                addrs.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress
            }.getOrNull()
            if (!resolved.isNullOrBlank()) return resolved
        }

        return null
    }

    private suspend fun scanSubnetForDevice(
        device: WolDevice,
        localIpv4: String,
        wifiNetwork: Network?
    ): String? = coroutineScope {
        val parts = localIpv4.split(".")
        if (parts.size != 4) return@coroutineScope null
        val prefix = "${parts[0]}.${parts[1]}.${parts[2]}"
        val selfOctet = parts[3].toIntOrNull() ?: -1
        val targetMac = WolEngine.formatMac(device.macAddress)
        val targetName = device.name.trim().lowercase()
        val semaphore = Semaphore(36)

        val jobs = (1..254).map { octet ->
            async {
                if (octet == selfOctet) return@async null
                semaphore.withPermit {
                    val ip = "$prefix.$octet"
                    val (nbName, nbMac) = NetBiosResolver.queryNodeStatus(ip, wifiNetwork, timeoutMs = 200)
                    if (!nbMac.isNullOrBlank() && nbMac.equals(targetMac, ignoreCase = true)) {
                        return@withPermit ip
                    }
                    if (!nbName.isNullOrBlank() && nbName.lowercase() == targetName) {
                        return@withPermit ip
                    }
                    null
                }
            }
        }
        val results = jobs.awaitAll()
        results.firstOrNull { !it.isNullOrBlank() }
    }

    private suspend fun runProbeForIp(
        ip: String,
        device: WolDevice,
        wifiNetwork: Network?,
        wifiIfaceName: String?
    ): Pair<Float, String>? = when (device.probeType) {
        ProbeType.ICMP -> probeIcmp(ip, wifiIfaceName)
        ProbeType.TCP_PORT -> probeTcp(ip, device.probePort.coerceIn(1, 65535), wifiNetwork)
        ProbeType.AUTO -> coroutineScope {
            val icmpDeferred = async { probeIcmp(ip, wifiIfaceName) }
            val tcpDeferred = async {
                probeTcp(ip, device.probePort.coerceIn(1, 65535), wifiNetwork)
            }
            val icmpRes = icmpDeferred.await()
            val tcpRes = tcpDeferred.await()
            when {
                icmpRes != null && tcpRes != null ->
                    if (icmpRes.first <= tcpRes.first) icmpRes else tcpRes
                icmpRes != null -> icmpRes
                else -> tcpRes
            }
        }
        ProbeType.NONE -> null
    }

    private fun probeIcmp(ip: String, wifiIfaceName: String?): Pair<Float, String>? {
        // 1. Prefer Wi-Fi interface-pinned ping so 5G cellular doesn't intercept it
        val commands = buildList {
            if (!wifiIfaceName.isNullOrBlank()) {
                add(listOf("/system/bin/ping", "-c", "1", "-W", "1", "-I", wifiIfaceName, ip))
            }
            add(listOf("/system/bin/ping", "-c", "1", "-W", "1", ip))
        }

        for (cmd in commands) {
            val res = runCatching {
                val process = ProcessBuilder(cmd)
                    .redirectErrorStream(true)
                    .start()
                val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
                val exitCode = process.waitFor()
                if (exitCode == 0) {
                    val match = pingTimeRegex.find(output)
                    val rtt = match?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 1.0f
                    rtt to "ICMP"
                } else {
                    null
                }
            }.getOrNull()
            if (res != null) return res
        }

        // 2. Fallback to InetAddress.isReachable
        return runCatching {
            val start = System.nanoTime()
            val reachable = InetAddress.getByName(ip).isReachable(900)
            if (reachable) {
                val rtt = ((System.nanoTime() - start) / 1_000_000f).coerceAtLeast(0.2f)
                rtt to "ICMP"
            } else {
                null
            }
        }.getOrNull()
    }

    private fun probeTcp(ip: String, port: Int, wifiNetwork: Network?): Pair<Float, String>? {
        return runCatching {
            val socket = Socket()
            try {
                wifiNetwork?.bindSocket(socket)
                val start = System.nanoTime()
                socket.connect(InetSocketAddress(ip, port), 1000)
                val rtt = ((System.nanoTime() - start) / 1_000_000f).coerceAtLeast(0.2f)
                rtt to "TCP:$port"
            } finally {
                socket.close()
            }
        }.getOrNull()
    }

    fun readArpMap(): Map<String, String> {
        val map = mutableMapOf<String, String>()
        runCatching {
            val file = File("/proc/net/arp")
            if (file.canRead()) {
                file.forEachLine { line ->
                    val tokens = line.trim().split(Regex("\\s+"))
                    if (tokens.size >= 4 && tokens[0].contains(".")) {
                        val ip = tokens[0]
                        val mac = tokens[3].uppercase().replace("-", ":")
                        if (macRegex.matches(mac) && mac != "00:00:00:00:00:00") {
                            map[ip] = mac
                        }
                    }
                }
            }
        }
        runCatching {
            val process = ProcessBuilder("ip", "neigh", "show")
                .redirectErrorStream(true)
                .start()
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.lineSequence().forEach { line ->
                    val tokens = line.trim().split(Regex("\\s+"))
                    val ip = tokens.firstOrNull() ?: return@forEach
                    val lladdrIdx = tokens.indexOf("lladdr")
                    if (lladdrIdx >= 0 && lladdrIdx + 1 < tokens.size) {
                        val mac = tokens[lladdrIdx + 1].uppercase().replace("-", ":")
                        if (macRegex.matches(mac) && mac != "00:00:00:00:00:00") {
                            map[ip] = mac
                        }
                    }
                }
            }
            process.waitFor()
        }
        return map
    }
}
