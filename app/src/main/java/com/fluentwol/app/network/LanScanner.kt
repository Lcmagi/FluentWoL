package com.fluentwol.app.network

import android.content.Context
import com.fluentwol.app.model.DiscoveredHost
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
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger

object LanScanner {

    private val commonPorts = intArrayOf(445, 3389, 22, 80, 5000)
    private val macRegex = Regex("([0-9a-fA-F]{2}[:-]){5}[0-9a-fA-F]{2}")

    /**
     * Scans the active Wi-Fi /24 subnet concurrently to discover live hosts.
     */
    suspend fun scanSubnet(
        context: Context,
        onProgress: (completed: Int, total: Int) -> Unit,
        onFound: (DiscoveredHost) -> Unit
    ): List<DiscoveredHost> = withContext(Dispatchers.IO) {
        val wifiInfo = WolEngine.getWifiInterfaceInfo(context)
            ?: throw IllegalStateException("未检测到可用的局域网 / Wi-Fi 连接")

        val parts = wifiInfo.ipv4.split(".")
        if (parts.size != 4) {
            throw IllegalStateException("无法解析本机局域网 IP：${wifiInfo.ipv4}")
        }
        val subnetPrefix = "${parts[0]}.${parts[1]}.${parts[2]}"
        val selfOctet = parts[3].toIntOrNull() ?: -1
        val wifiNet = WolEngine.findWifiNetwork(context)

        val total = 254
        val completed = AtomicInteger(0)
        val semaphore = Semaphore(32)
        val macTable = readArpAndNeighborTable().toMutableMap()
        val foundHosts = mutableListOf<DiscoveredHost>()

        coroutineScope {
            val jobs = (1..254).map { hostOctet ->
                async {
                    semaphore.withPermit {
                        val ip = "$subnetPrefix.$hostOctet"
                        if (hostOctet == selfOctet) {
                            onProgress(completed.incrementAndGet(), total)
                            return@withPermit null
                        }

                        var latency: Float? = null
                        var openPort: Int? = null

                        // Fast TCP check on common desktop/NAS ports
                        for (port in commonPorts) {
                            val start = System.nanoTime()
                            val ok = runCatching {
                                val sock = Socket()
                                try {
                                    wifiNet?.bindSocket(sock)
                                    sock.connect(InetSocketAddress(ip, port), 180)
                                    true
                                } finally {
                                    sock.close()
                                }
                            }.getOrDefault(false)
                            if (ok) {
                                latency = ((System.nanoTime() - start) / 1_000_000f).coerceAtLeast(0.3f)
                                openPort = port
                                break
                            }
                        }

                        // Fallback ICMP reachability check if no common port answered
                        if (latency == null) {
                            val start = System.nanoTime()
                            val reachable = runCatching {
                                InetAddress.getByName(ip).isReachable(280)
                            }.getOrDefault(false)
                            if (reachable) {
                                latency = ((System.nanoTime() - start) / 1_000_000f).coerceAtLeast(0.3f)
                            }
                        }

                        onProgress(completed.incrementAndGet(), total)

                        if (latency != null) {
                            val (nbName, nbMac) = NetBiosResolver.queryNodeStatus(ip, wifiNet, timeoutMs = 220)
                            val mac = nbMac ?: macTable[ip]
                            val hostName = nbName ?: runCatching {
                                val resolved = InetAddress.getByName(ip).canonicalHostName
                                if (resolved == ip) null else resolved
                            }.getOrNull()

                            val host = DiscoveredHost(
                                ip = ip,
                                hostname = hostName,
                                mac = mac,
                                openPort = openPort,
                                latencyMs = latency
                            )
                            synchronized(foundHosts) { foundHosts.add(host) }
                            onFound(host)
                            host
                        } else {
                            // Still check NetBIOS for hosts blocking ICMP/common TCP ports
                            val (nbName, nbMac) = NetBiosResolver.queryNodeStatus(ip, wifiNet, timeoutMs = 150)
                            if (!nbName.isNullOrBlank() || !nbMac.isNullOrBlank()) {
                                val host = DiscoveredHost(
                                    ip = ip,
                                    hostname = nbName,
                                    mac = nbMac ?: macTable[ip],
                                    openPort = null,
                                    latencyMs = 1.0f
                                )
                                synchronized(foundHosts) { foundHosts.add(host) }
                                onFound(host)
                                host
                            } else {
                                null
                            }
                        }
                    }
                }
            }
            jobs.awaitAll()
        }

        // Re-read ARP table after scanning to enrich any newly cached MACs
        val refreshedMacs = readArpAndNeighborTable()
        foundHosts
            .map { h ->
                if (h.mac.isNullOrBlank() && refreshedMacs.containsKey(h.ip)) {
                    h.copy(mac = refreshedMacs[h.ip])
                } else {
                    h
                }
            }
            .sortedBy { it.ip.substringAfterLast('.').toIntOrNull() ?: 999 }
    }

    /**
     * Best-effort read of ARP / neighbor cache (restricted on Android 11+ non-root devices).
     */
    private fun readArpAndNeighborTable(): Map<String, String> {
        val map = mutableMapOf<String, String>()

        // 1. /proc/net/arp
        runCatching {
            val file = File("/proc/net/arp")
            if (file.canRead()) {
                file.forEachLine { line ->
                    val tokens = line.trim().split(Regex("\\s+"))
                    if (tokens.size >= 4 && tokens[0].contains(".")) {
                        val ip = tokens[0]
                        val mac = tokens[3].uppercase()
                        if (macRegex.matches(mac) && mac != "00:00:00:00:00:00") {
                            map[ip] = mac.replace("-", ":")
                        }
                    }
                }
            }
        }

        // 2. ip neigh show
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
