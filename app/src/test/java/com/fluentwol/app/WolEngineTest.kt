package com.fluentwol.app

import com.fluentwol.app.data.DeviceRepository
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.DeviceIconType
import com.fluentwol.app.network.NetBiosResolver
import com.fluentwol.app.network.WolEngine
import com.fluentwol.app.ui.i18n.appStringsFor
import com.fluentwol.app.ui.i18n.resolveEffectiveLanguage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WolEngineTest {

    @Test
    fun parseMacBytes_supportsColonHyphenAndRaw() {
        val expected = byteArrayOf(
            0xAA.toByte(),
            0xBB.toByte(),
            0xCC.toByte(),
            0xDD.toByte(),
            0xEE.toByte(),
            0xFF.toByte()
        )
        assertArrayEquals(expected, WolEngine.parseMacBytes("AA:BB:CC:DD:EE:FF"))
        assertArrayEquals(expected, WolEngine.parseMacBytes("aa-bb-cc-dd-ee-ff"))
        assertArrayEquals(expected, WolEngine.parseMacBytes("AABBCCDDEEFF"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseMacBytes_rejectsInvalidMac() {
        WolEngine.parseMacBytes("ZZ:11:22:33:44:55")
    }

    @Test
    fun buildMagicPacket_is102BytesWithCorrectPattern() {
        val packet = WolEngine.buildMagicPacket("AA:BB:CC:DD:EE:FF")
        assertEquals(102, packet.size)
        for (i in 0 until 6) {
            assertEquals(0xFF.toByte(), packet[i])
        }
        val expectedMac = WolEngine.parseMacBytes("AA:BB:CC:DD:EE:FF")
        for (rep in 0 until 16) {
            val slice = packet.copyOfRange(6 + rep * 6, 6 + (rep + 1) * 6)
            assertArrayEquals(expectedMac, slice)
        }
    }

    @Test
    fun buildMagicPacket_withSecureOnAppends6Bytes() {
        val packet = WolEngine.buildMagicPacket("AA:BB:CC:DD:EE:FF", "00:11:22:33:44:55")
        assertEquals(108, packet.size)
        val tail = packet.copyOfRange(102, 108)
        assertArrayEquals(
            byteArrayOf(0x00, 0x11, 0x22, 0x33, 0x44, 0x55),
            tail
        )
    }

    @Test
    fun formatMac_normalizesInput() {
        assertEquals("AA:BB:CC:DD:EE:FF", WolEngine.formatMac("aabbccddeeff11"))
    }

    @Test
    fun netBios_encodeAndBuildPacketsHaveValidLength() {
        val encoded = NetBiosResolver.encodeNetBiosName("HOME-PC")
        assertEquals(32, encoded.size)
        // 'H' = 0x48 -> ('A'+4, 'A'+8) = ('E', 'I')
        assertEquals('E'.code.toByte(), encoded[0])
        assertEquals('I'.code.toByte(), encoded[1])
        assertEquals(50, NetBiosResolver.buildNameQueryPacket("HOME-PC").size)
        assertEquals(50, NetBiosResolver.buildNodeStatusPacket().size)
    }

    @Test
    fun netBios_parseNodeStatusResponseExtractsNameAndMac() {
        val buf = ByteArray(128)
        // Header: QDCOUNT = 0, ANCOUNT = 1
        buf[7] = 0x01
        // Answer name: root terminator at offset 12
        var idx = 12
        buf[idx++] = 0x00
        // TYPE = NBSTAT (0x0021)
        buf[idx++] = 0x00; buf[idx++] = 0x21
        // CLASS = IN (0x0001)
        buf[idx++] = 0x00; buf[idx++] = 0x01
        // TTL (4 bytes)
        idx += 4
        // RDLENGTH (1 + 18 + 6 = 25)
        buf[idx++] = 0x00; buf[idx++] = 25
        // NUM_NAMES = 1
        buf[idx++] = 0x01
        // Name entry: "HOME-PC        " + suffix 0x00 + flags 0x0400 (unique)
        val nameBytes = "HOME-PC        ".toByteArray(Charsets.US_ASCII)
        System.arraycopy(nameBytes, 0, buf, idx, 15)
        idx += 15
        buf[idx++] = 0x00
        buf[idx++] = 0x04; buf[idx++] = 0x00
        // MAC address: AA:BB:CC:DD:EE:FF
        val mac = byteArrayOf(0xAA.toByte(), 0xBB.toByte(), 0xCC.toByte(), 0xDD.toByte(), 0xEE.toByte(), 0xFF.toByte())
        System.arraycopy(mac, 0, buf, idx, 6)
        idx += 6

        val (hostname, parsedMac) = NetBiosResolver.parseNodeStatusResponse(buf, idx)
        assertEquals("HOME-PC", hostname)
        assertEquals("AA:BB:CC:DD:EE:FF", parsedMac)
    }

    @Test
    fun i18n_allSixLanguagesResolveAndFitConciseTabs() {
        assertEquals(AppLanguage.ZH, resolveEffectiveLanguage(AppLanguage.SYSTEM, "zh"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(AppLanguage.SYSTEM, "en"))
        assertEquals(AppLanguage.ES, resolveEffectiveLanguage(AppLanguage.SYSTEM, "es"))
        assertEquals(AppLanguage.RU, resolveEffectiveLanguage(AppLanguage.SYSTEM, "ru"))
        assertEquals(AppLanguage.FR, resolveEffectiveLanguage(AppLanguage.SYSTEM, "fr"))
        assertEquals(AppLanguage.JA, resolveEffectiveLanguage(AppLanguage.SYSTEM, "ja"))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(AppLanguage.SYSTEM, "de"))

        val explicitLangs = listOf(
            AppLanguage.ZH, AppLanguage.EN, AppLanguage.ES,
            AppLanguage.RU, AppLanguage.FR, AppLanguage.JA
        )
        explicitLangs.forEach { lang ->
            val s = appStringsFor(lang)
            // Ensure concise tab labels never overflow 4-slot floating pills
            assertTrue("tabWake too long for $lang", s.tabWake.length in 1..10)
            assertTrue("tabDevices too long for $lang", s.tabDevices.length in 1..10)
            assertTrue("tabScan too long for $lang", s.tabScan.length in 1..10)
            assertTrue("tabSettings too long for $lang", s.tabSettings.length in 1..10)
            AppColorScheme.entries.forEach { scheme ->
                assertTrue("scheme name blank for $lang/$scheme", s.colorSchemeName(scheme).isNotBlank())
            }
            DeviceIconType.entries.forEach { icon ->
                assertTrue("icon label blank for $lang/$icon", s.deviceIconLabel(icon).isNotBlank())
            }
        }
    }

    @Test
    fun repository_startsWithEmptyDefaultDevices() {
        assertTrue(DeviceRepository.defaultDevices.isEmpty())
    }
}
