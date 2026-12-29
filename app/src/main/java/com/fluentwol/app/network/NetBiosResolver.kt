package com.fluentwol.app.network

import android.net.Network
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.util.Locale

/**
 * Pure Kotlin RFC 1001/1002 NetBIOS Name Service (UDP:137) resolver:
 * - Broadcasts NBNS Name Query to resolve a hostname (e.g. "Home-PC") to its IPv4 address.
 * - Sends NBSTAT wildcard query directly to an IPv4 address to read its real workstation name
 *   and 6-byte hardware MAC address (even on Android 11+ where /proc/net/arp is restricted).
 */
object NetBiosResolver {

    const val NETBIOS_NS_PORT = 137

    /**
     * Standard RFC 1001 first-level encoding of a NetBIOS name (padded to 15 chars + 1-byte suffix).
     * Each byte's high/low nibbles are shifted by 'A' (0x41), producing 32 ASCII bytes.
     */
    fun encodeNetBiosName(name: String, suffix: Int = 0x00): ByteArray {
        val clean = name.trim().uppercase(Locale.ROOT)
        val padded = ByteArray(16) { 0x20 } // space padded
        val src = clean.toByteArray(Charsets.US_ASCII)
        val copyLen = minOf(src.size, 15)
        System.arraycopy(src, 0, padded, 0, copyLen)
        padded[15] = (suffix and 0xFF).toByte()

        val encoded = ByteArray(32)
        for (i in 0 until 16) {
            val b = padded[i].toInt() and 0xFF
            encoded[i * 2] = ('A'.code + ((b ushr 4) and 0x0F)).toByte()
            encoded[i * 2 + 1] = ('A'.code + (b and 0x0F)).toByte()
        }
        return encoded
    }

    /**
     * Builds an NBNS Name Query (type NB = 0x0020, class IN = 0x0001) broadcast packet.
     */
    fun buildNameQueryPacket(hostname: String, txId: Int = 0x1234): ByteArray {
        val encoded = encodeNetBiosName(hostname, 0x00)
        val packet = ByteArray(12 + 1 + 32 + 1 + 4)
        // Header
        packet[0] = ((txId ushr 8) and 0xFF).toByte()
        packet[1] = (txId and 0xFF).toByte()
        packet[2] = 0x01 // Recursion Desired
        packet[3] = 0x10 // Broadcast flag
        packet[4] = 0x00
        packet[5] = 0x01 // QDCOUNT = 1
        // Question Name
        packet[12] = 0x20 // Length = 32
        System.arraycopy(encoded, 0, packet, 13, 32)
        packet[45] = 0x00 // Root terminator
        // QTYPE = NB (0x0020), QCLASS = IN (0x0001)
        packet[46] = 0x00
        packet[47] = 0x20
        packet[48] = 0x00
        packet[49] = 0x01
        return packet
    }

    /**
     * Builds an NBSTAT Node Status Query packet (wildcard "*" + 15 null bytes).
     */
    fun buildNodeStatusPacket(txId: Int = 0x4321): ByteArray {
        val raw = ByteArray(16)
        raw[0] = '*'.code.toByte()
        val encoded = ByteArray(32)
        for (i in 0 until 16) {
            val b = raw[i].toInt() and 0xFF
            encoded[i * 2] = ('A'.code + ((b ushr 4) and 0x0F)).toByte()
            encoded[i * 2 + 1] = ('A'.code + (b and 0x0F)).toByte()
        }

        val packet = ByteArray(50)
        packet[0] = ((txId ushr 8) and 0xFF).toByte()
        packet[1] = (txId and 0xFF).toByte()
        // Flags = 0x0000 (standard query)
        packet[4] = 0x00
        packet[5] = 0x01 // QDCOUNT = 1
        packet[12] = 0x20 // Length = 32
        System.arraycopy(encoded, 0, packet, 13, 32)
        packet[45] = 0x00 // Terminator
        // QTYPE = NBSTAT (0x0021), QCLASS = IN (0x0001)
        packet[46] = 0x00
        packet[47] = 0x21
        packet[48] = 0x00
        packet[49] = 0x01
        return packet
    }

    /**
     * Parses an NBNS Name Query response and returns the first IPv4 answer.
     */
    fun parseNameQueryResponse(data: ByteArray, length: Int): String? {
        if (length < 12) return null
        val answerCount = ((data[6].toInt() and 0xFF) shl 8) or (data[7].toInt() and 0xFF)
        if (answerCount == 0) return null

        var offset = 12
        // Skip question name if present
        val questionCount = ((data[4].toInt() and 0xFF) shl 8) or (data[5].toInt() and 0xFF)
        repeat(questionCount) {
            offset = skipDnsName(data, length, offset) ?: return null
            offset += 4 // QTYPE + QCLASS
        }

        repeat(answerCount) {
            offset = skipDnsName(data, length, offset) ?: return null
            if (offset + 10 > length) return null
            val type = ((data[offset].toInt() and 0xFF) shl 8) or (data[offset + 1].toInt() and 0xFF)
            val dataLen = ((data[offset + 8].toInt() and 0xFF) shl 8) or (data[offset + 9].toInt() and 0xFF)
            offset += 10
            if (offset + dataLen > length) return null
            if (type == 0x0020 && dataLen >= 6) {
                // NB answer record: 2-byte NB_FLAGS + 4-byte IPv4
                val b0 = data[offset + 2].toInt() and 0xFF
                val b1 = data[offset + 3].toInt() and 0xFF
                val b2 = data[offset + 4].toInt() and 0xFF
                val b3 = data[offset + 5].toInt() and 0xFF
                return "$b0.$b1.$b2.$b3"
            }
            offset += dataLen
        }
        return null
    }

    /**
     * Parses an NBSTAT response and extracts (workstationName, macAddress).
     */
    fun parseNodeStatusResponse(data: ByteArray, length: Int): Pair<String?, String?> {
        if (length < 48) return null to null
        val answerCount = ((data[6].toInt() and 0xFF) shl 8) or (data[7].toInt() and 0xFF)
        if (answerCount == 0) return null to null

        var offset = 12
        val questionCount = ((data[4].toInt() and 0xFF) shl 8) or (data[5].toInt() and 0xFF)
        repeat(questionCount) {
            offset = skipDnsName(data, length, offset) ?: return null to null
            offset += 4
        }

        offset = skipDnsName(data, length, offset) ?: return null to null
        if (offset + 11 > length) return null to null
        val type = ((data[offset].toInt() and 0xFF) shl 8) or (data[offset + 1].toInt() and 0xFF)
        if (type != 0x0021) return null to null
        offset += 10 // TYPE(2) + CLASS(2) + TTL(4) + RDLENGTH(2)

        val numNames = data[offset].toInt() and 0xFF
        offset += 1
        val namesEnd = offset + numNames * 18
        if (namesEnd + 6 > length) return null to null

        var hostname: String? = null
        for (i in 0 until numNames) {
            val entryOffset = offset + i * 18
            val rawName = String(data, entryOffset, 15, Charsets.US_ASCII).trim()
            val suffix = data[entryOffset + 15].toInt() and 0xFF
            val flags = ((data[entryOffset + 16].toInt() and 0xFF) shl 8) or
                (data[entryOffset + 17].toInt() and 0xFF)
            val isGroup = (flags and 0x8000) != 0
            if (!isGroup && suffix == 0x00 && rawName.isNotBlank() && hostname == null) {
                hostname = rawName
            }
        }

        val macBytes = data.copyOfRange(namesEnd, namesEnd + 6)
        val macFormatted = macBytes.joinToString(":") { b ->
            String.format(Locale.US, "%02X", b.toInt() and 0xFF)
        }
        val validMac = if (macFormatted == "00:00:00:00:00:00") null else macFormatted
        return hostname to validMac
    }

    private fun skipDnsName(data: ByteArray, length: Int, start: Int): Int? {
        var idx = start
        while (idx < length) {
            val len = data[idx].toInt() and 0xFF
            if (len == 0) return idx + 1
            // Compression pointer
            if ((len and 0xC0) == 0xC0) {
                return if (idx + 2 <= length) idx + 2 else null
            }
            idx += 1 + len
        }
        return null
    }

    suspend fun queryIpByNetBiosName(
        hostname: String,
        broadcastIp: String?,
        wifiNetwork: Network?,
        timeoutMs: Int = 450
    ): String? = withContext(Dispatchers.IO) {
        if (hostname.isBlank() || hostname.length > 15) return@withContext null
        val txId = ((System.nanoTime() and 0x7FFF).toInt()).coerceAtLeast(1)
        val payload = buildNameQueryPacket(hostname, txId)
        val targets = linkedSetOf<String>()
        if (!broadcastIp.isNullOrBlank()) targets.add(broadcastIp)
        targets.add("255.255.255.255")

        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket()
            wifiNetwork?.bindSocket(socket)
            socket.broadcast = true
            socket.soTimeout = timeoutMs

            for (target in targets) {
                runCatching {
                    val addr = InetAddress.getByName(target)
                    socket.send(DatagramPacket(payload, payload.size, addr, NETBIOS_NS_PORT))
                }
            }

            val buf = ByteArray(512)
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                val resp = DatagramPacket(buf, buf.size)
                try {
                    socket.receive(resp)
                    val ip = parseNameQueryResponse(resp.data, resp.length)
                    if (!ip.isNullOrBlank()) return@withContext ip
                } catch (_: SocketTimeoutException) {
                    break
                }
            }
            null
        } catch (_: Exception) {
            null
        } finally {
            socket?.close()
        }
    }

    suspend fun queryNodeStatus(
        ip: String,
        wifiNetwork: Network?,
        timeoutMs: Int = 260
    ): Pair<String?, String?> = withContext(Dispatchers.IO) {
        var socket: DatagramSocket? = null
        try {
            val payload = buildNodeStatusPacket(((System.nanoTime() and 0x7FFF).toInt()).coerceAtLeast(1))
            socket = DatagramSocket()
            wifiNetwork?.bindSocket(socket)
            socket.soTimeout = timeoutMs
            val addr = InetAddress.getByName(ip)
            socket.send(DatagramPacket(payload, payload.size, addr, NETBIOS_NS_PORT))

            val buf = ByteArray(1024)
            val resp = DatagramPacket(buf, buf.size)
            socket.receive(resp)
            parseNodeStatusResponse(resp.data, resp.length)
        } catch (_: Exception) {
            null to null
        } finally {
            socket?.close()
        }
    }
}
