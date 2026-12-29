package com.fluentwol.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class DeviceIconType {
    PC, NAS, MAC, TV, SERVER
}

@Serializable
enum class ProbeType {
    AUTO, ICMP, TCP_PORT, NONE
}

@Serializable
enum class NicPreferenceMode {
    AUTO_WIFI, SPECIFIC_INTERFACE, SYSTEM_DEFAULT
}

@Serializable
enum class AppThemeMode {
    DARK_MICA, LIGHT_MICA, SYSTEM
}

@Serializable
enum class AppColorScheme(val displayName: String) {
    FLUENT_AZURE("晴空蓝"),
    EMERALD_MIST("翡翠青"),
    IRIS_VIOLET("鸢尾紫"),
    AMBER_GOLD("暖曦橙"),
    ROSE_QUARTZ("绯樱粉"),
    SLATE_MONO("石墨灰")
}

@Serializable
enum class AppLanguage(val nativeLabel: String) {
    SYSTEM("System"),
    ZH("中文"),
    EN("English"),
    ES("Español"),
    RU("Русский"),
    FR("Français"),
    JA("日本語")
}

@Serializable
enum class OnlineStatus {
    UNKNOWN, STANDBY, WAKING, ONLINE
}

@Serializable
data class WolDevice(
    val id: String,
    val name: String,
    val macAddress: String,
    val ipAddress: String = "",
    val broadcastIp: String = "255.255.255.255",
    val port: Int = 9,
    val iconType: DeviceIconType = DeviceIconType.PC,
    val probeType: ProbeType = ProbeType.AUTO,
    val probePort: Int = 3389,
    val secureOnPassword: String = ""
)

data class DeviceProbeState(
    val status: OnlineStatus = OnlineStatus.UNKNOWN,
    val latencyMs: Float? = null,
    val lastCheckedMs: Long = 0L,
    val detail: String = ""
)

data class NetworkInterfaceInfo(
    val name: String,
    val displayName: String,
    val ipv4: String,
    val broadcast: String?,
    val isWifi: Boolean,
    val isCellular: Boolean,
    val isVpn: Boolean
)

data class DiscoveredHost(
    val ip: String,
    val hostname: String?,
    val mac: String?,
    val openPort: Int?,
    val latencyMs: Float
)

data class WakeResult(
    val success: Boolean,
    val interfaceUsed: String,
    val sourceIp: String,
    val targets: List<String>,
    val port: Int,
    val errorMessage: String? = null
)
