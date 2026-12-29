package com.fluentwol.app.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.fluentwol.app.model.NetworkInterfaceInfo
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.WakeResult
import com.fluentwol.app.model.WolDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface

object WolEngine {

    /**
     * Parses a MAC address in colon (AA:BB:CC:DD:EE:FF), hyphen, or raw 12-hex-char format.
     */
    fun parseMacBytes(macAddress: String): ByteArray {
        val cleaned = macAddress
            .trim()
            .replace(":", "")
            .replace("-", "")
            .replace(".", "")
            .replace(" ", "")
        require(cleaned.length == 12 && cleaned.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
            "Invalid MAC address format (expected 12 hex chars, e.g. AA:BB:CC:DD:EE:FF)"
        }
        return ByteArray(6) { idx ->
            cleaned.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
    }

    /**
     * Formats user-typed MAC input cleanly as uppercase colon-separated pairs.
     */
    fun formatMac(raw: String): String {
        val hex = raw.filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }.uppercase().take(12)
        return hex.chunked(2).joinToString(":")
    }

    /**
     * Builds a Wake-on-LAN Magic Packet: 6 × 0xFF + 16 × MAC + optional 4/6-byte SecureOn password.
     */
    fun buildMagicPacket(macAddress: String, secureOnPassword: String = ""): ByteArray {
        val macBytes = parseMacBytes(macAddress)
        val secureBytes = if (secureOnPassword.isBlank()) {
            ByteArray(0)
        } else {
            val cleaned = secureOnPassword
                .trim()
                .replace(":", "")
                .replace("-", "")
                .replace(" ", "")
            if (cleaned.length == 8 || cleaned.length == 12) {
                require(cleaned.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) {
                    "SecureOn 密码须为 4 或 6 字节十六进制"
                }
                ByteArray(cleaned.length / 2) { idx ->
                    cleaned.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
                }
            } else {
                throw IllegalArgumentException("SecureOn 密码须为 4 或 6 字节（如 00:11:22:33:44:55）")
            }
        }

        val packet = ByteArray(6 + 16 * 6 + secureBytes.size)
        for (i in 0 until 6) {
            packet[i] = 0xFF.toByte()
        }
        for (i in 0 until 16) {
            System.arraycopy(macBytes, 0, packet, 6 + i * 6, 6)
        }
        if (secureBytes.isNotEmpty()) {
            System.arraycopy(secureBytes, 0, packet, 6 + 16 * 6, secureBytes.size)
        }
        return packet
    }

    fun findWifiNetwork(context: Context): Network? {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return null
        @Suppress("DEPRECATION")
        return cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@firstOrNull false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }
    }

    fun getWifiInterfaceInfo(context: Context): NetworkInterfaceInfo? {
        val all = listAvailableInterfaces(context)
        return all.firstOrNull { it.isWifi } ?: all.firstOrNull { !it.isCellular && !it.isVpn }
    }

    fun listAvailableInterfaces(context: Context): List<NetworkInterfaceInfo> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val wifiIfaceNames = mutableSetOf<String>()
        val cellIfaceNames = mutableSetOf<String>()
        val vpnIfaceNames = mutableSetOf<String>()

        if (cm != null) {
            @Suppress("DEPRECATION")
            cm.allNetworks.forEach { net ->
                val caps = cm.getNetworkCapabilities(net) ?: return@forEach
                val linkProps = cm.getLinkProperties(net) ?: return@forEach
                val name = linkProps.interfaceName ?: return@forEach
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) wifiIfaceNames.add(name)
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) cellIfaceNames.add(name)
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) vpnIfaceNames.add(name)
            }
        }

        val result = mutableListOf<NetworkInterfaceInfo>()
        runCatching {
            val ifaces = NetworkInterface.getNetworkInterfaces() ?: return emptyList()
            for (ni in ifaces) {
                if (!ni.isUp || ni.isLoopback) continue
                val ipv4Addr = ni.interfaceAddresses.firstOrNull { it.address is Inet4Address } ?: continue
                val host = ipv4Addr.address.hostAddress ?: continue
                val bcast = ipv4Addr.broadcast?.hostAddress
                val name = ni.name
                val isWifi = name in wifiIfaceNames || name.startsWith("wlan") || name.startsWith("ap")
                val isCell = name in cellIfaceNames || name.startsWith("rmnet") || name.startsWith("ccmni") || name.startsWith("pdp")
                val isVpn = name in vpnIfaceNames || name.startsWith("tun") || name.startsWith("ppp") || name.startsWith("wg")

                val label = when {
                    isWifi -> "Wi-Fi ($name)"
                    isVpn -> "VPN ($name)"
                    isCell -> "蜂窝数据 ($name)"
                    name.startsWith("eth") -> "以太网 ($name)"
                    else -> name
                }

                result.add(
                    NetworkInterfaceInfo(
                        name = name,
                        displayName = label,
                        ipv4 = host,
                        broadcast = bcast,
                        isWifi = isWifi,
                        isCellular = isCell,
                        isVpn = isVpn
                    )
                )
            }
        }

        return result.sortedWith(
            compareByDescending<NetworkInterfaceInfo> { it.isWifi }
                .thenBy { it.isCellular }
                .thenBy { it.name }
        )
    }

    suspend fun sendMagicPacket(
        context: Context,
        device: WolDevice,
        nicMode: NicPreferenceMode,
        specificInterfaceName: String?
    ): WakeResult = withContext(Dispatchers.IO) {
        try {
            val payload = buildMagicPacket(device.macAddress, device.secureOnPassword)
            val port = device.port.coerceIn(1, 65535)
            val ifaces = listAvailableInterfaces(context)

            var usedIface = "系统默认"
            var usedSrcIp = "auto"
            var wifiBroadcast: String? = null
            var socket: DatagramSocket? = null

            try {
                when (nicMode) {
                    NicPreferenceMode.AUTO_WIFI -> {
                        val wifiNet = findWifiNetwork(context)
                        val wifiInfo = ifaces.firstOrNull { it.isWifi }
                        if (wifiNet != null) {
                            socket = DatagramSocket()
                            wifiNet.bindSocket(socket)
                            usedIface = wifiInfo?.name ?: "Wi-Fi"
                            usedSrcIp = wifiInfo?.ipv4 ?: "wifi"
                            wifiBroadcast = wifiInfo?.broadcast
                        } else if (wifiInfo != null) {
                            socket = DatagramSocket(InetSocketAddress(InetAddress.getByName(wifiInfo.ipv4), 0))
                            usedIface = wifiInfo.name
                            usedSrcIp = wifiInfo.ipv4
                            wifiBroadcast = wifiInfo.broadcast
                        } else {
                            socket = DatagramSocket()
                            val fallback = ifaces.firstOrNull()
                            usedIface = fallback?.name ?: "默认路由"
                            usedSrcIp = fallback?.ipv4 ?: "auto"
                        }
                    }

                    NicPreferenceMode.SPECIFIC_INTERFACE -> {
                        val targetIface = ifaces.firstOrNull { it.name == specificInterfaceName }
                            ?: ifaces.firstOrNull { it.isWifi }
                            ?: ifaces.firstOrNull()
                        if (targetIface != null) {
                            socket = DatagramSocket(
                                InetSocketAddress(InetAddress.getByName(targetIface.ipv4), 0)
                            )
                            usedIface = targetIface.name
                            usedSrcIp = targetIface.ipv4
                            wifiBroadcast = targetIface.broadcast
                        } else {
                            socket = DatagramSocket()
                            usedIface = "默认路由"
                        }
                    }

                    NicPreferenceMode.SYSTEM_DEFAULT -> {
                        socket = DatagramSocket()
                        val first = ifaces.firstOrNull()
                        usedIface = first?.name ?: "默认路由"
                        usedSrcIp = first?.ipv4 ?: "auto"
                    }
                }

                socket.broadcast = true

                // Send to configured target AND subnet broadcast (e.g. 192.168.1.255) when on Wi-Fi
                val targets = linkedSetOf<String>()
                val configuredTarget = device.broadcastIp.trim().ifBlank { "255.255.255.255" }
                targets.add(configuredTarget)
                if (!wifiBroadcast.isNullOrBlank() && nicMode != NicPreferenceMode.SYSTEM_DEFAULT) {
                    targets.add(wifiBroadcast)
                }

                val targetAddresses = targets.mapNotNull { host ->
                    runCatching { host to InetAddress.getByName(host) }.getOrNull()
                }
                if (targetAddresses.isEmpty()) {
                    return@withContext WakeResult(
                        success = false,
                        interfaceUsed = usedIface,
                        sourceIp = usedSrcIp,
                        targets = emptyList(),
                        port = port,
                        errorMessage = "无法解析广播/目标地址：$configuredTarget"
                    )
                }

                // 3-burst UDP delivery with per-target fault tolerance (e.g. if 255.255.255.255 throws EPERM)
                val succeededTargets = linkedSetOf<String>()
                var lastErr: Exception? = null
                repeat(3) { attempt ->
                    for ((label, addr) in targetAddresses) {
                        val packet = DatagramPacket(payload, payload.size, addr, port)
                        runCatching {
                            socket.send(packet)
                            succeededTargets.add(label)
                        }.onFailure { err ->
                            lastErr = err as? Exception ?: Exception(err.message)
                        }
                    }
                    if (attempt < 2) delay(75)
                }

                if (succeededTargets.isEmpty()) {
                    return@withContext WakeResult(
                        success = false,
                        interfaceUsed = usedIface,
                        sourceIp = usedSrcIp,
                        targets = emptyList(),
                        port = port,
                        errorMessage = lastErr?.message ?: "所有目标地址发包均失败"
                    )
                }

                WakeResult(
                    success = true,
                    interfaceUsed = usedIface,
                    sourceIp = usedSrcIp,
                    targets = succeededTargets.toList(),
                    port = port
                )
            } finally {
                socket?.close()
            }
        } catch (e: Exception) {
            WakeResult(
                success = false,
                interfaceUsed = "unknown",
                sourceIp = "unknown",
                targets = emptyList(),
                port = device.port,
                errorMessage = e.message ?: "发送魔术包失败"
            )
        }
    }
}
