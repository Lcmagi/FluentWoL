package com.fluentwol.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.AppThemeMode
import com.fluentwol.app.model.DeviceIconType
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.ProbeType
import com.fluentwol.app.model.WolDevice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private val Context.fluentWolDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fluentwol_prefs"
)

object DeviceRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val KEY_DEVICES = stringPreferencesKey("devices_json")
    private val KEY_SELECTED_ID = stringPreferencesKey("selected_device_id")
    private val KEY_NIC_MODE = stringPreferencesKey("nic_mode")
    private val KEY_SPECIFIC_IFACE = stringPreferencesKey("specific_interface")
    private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    private val KEY_COLOR_SCHEME = stringPreferencesKey("color_scheme")
    private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
    private val KEY_WIDGET_BINDINGS = stringPreferencesKey("widget_bindings_json")
    private val KEY_STATUS_MAP = stringPreferencesKey("status_snapshot_json")

    private val listSerializer = ListSerializer(WolDevice.serializer())
    private val stringMapSerializer = MapSerializer(String.serializer(), String.serializer())

    val defaultDevices: List<WolDevice> = emptyList()

    fun devicesFlow(context: Context): Flow<List<WolDevice>> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            decodeDevices(prefs[KEY_DEVICES])
        }

    fun selectedDeviceIdFlow(context: Context): Flow<String?> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            prefs[KEY_SELECTED_ID]
        }

    fun nicModeFlow(context: Context): Flow<NicPreferenceMode> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            runCatching { NicPreferenceMode.valueOf(prefs[KEY_NIC_MODE] ?: "") }
                .getOrDefault(NicPreferenceMode.AUTO_WIFI)
        }

    fun specificInterfaceFlow(context: Context): Flow<String?> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            prefs[KEY_SPECIFIC_IFACE]
        }

    fun themeModeFlow(context: Context): Flow<AppThemeMode> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            runCatching { AppThemeMode.valueOf(prefs[KEY_THEME_MODE] ?: "") }
                .getOrDefault(AppThemeMode.LIGHT_MICA)
        }

    fun colorSchemeFlow(context: Context): Flow<AppColorScheme> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            runCatching { AppColorScheme.valueOf(prefs[KEY_COLOR_SCHEME] ?: "") }
                .getOrDefault(AppColorScheme.FLUENT_AZURE)
        }

    fun appLanguageFlow(context: Context): Flow<AppLanguage> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            runCatching { AppLanguage.valueOf(prefs[KEY_APP_LANGUAGE] ?: "") }
                .getOrDefault(AppLanguage.SYSTEM)
        }

    suspend fun getAppLanguage(context: Context): AppLanguage {
        val prefs = context.applicationContext.fluentWolDataStore.data.first()
        return runCatching { AppLanguage.valueOf(prefs[KEY_APP_LANGUAGE] ?: "") }
            .getOrDefault(AppLanguage.SYSTEM)
    }

    fun statusSnapshotFlow(context: Context): Flow<Map<String, OnlineStatus>> =
        context.applicationContext.fluentWolDataStore.data.map { prefs ->
            decodeStatusMap(prefs[KEY_STATUS_MAP])
        }

    suspend fun getDevices(context: Context): List<WolDevice> {
        val prefs = context.applicationContext.fluentWolDataStore.data.first()
        return decodeDevices(prefs[KEY_DEVICES])
    }

    suspend fun getDeviceById(context: Context, id: String?): WolDevice? {
        val list = getDevices(context)
        if (id != null) {
            list.firstOrNull { it.id == id }?.let { return it }
        }
        return list.firstOrNull()
    }

    suspend fun getNicSettings(context: Context): Pair<NicPreferenceMode, String?> {
        val prefs = context.applicationContext.fluentWolDataStore.data.first()
        val mode = runCatching { NicPreferenceMode.valueOf(prefs[KEY_NIC_MODE] ?: "") }
            .getOrDefault(NicPreferenceMode.AUTO_WIFI)
        return mode to prefs[KEY_SPECIFIC_IFACE]
    }

    suspend fun getStatusSnapshot(context: Context): Map<String, OnlineStatus> {
        val prefs = context.applicationContext.fluentWolDataStore.data.first()
        return decodeStatusMap(prefs[KEY_STATUS_MAP])
    }

    suspend fun getWidgetDeviceId(context: Context, appWidgetId: Int): String? {
        val prefs = context.applicationContext.fluentWolDataStore.data.first()
        val map = decodeStringMap(prefs[KEY_WIDGET_BINDINGS])
        return map[appWidgetId.toString()]
    }

    suspend fun saveDevices(context: Context, devices: List<WolDevice>) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_DEVICES] = json.encodeToString(listSerializer, devices)
        }
    }

    suspend fun upsertDevice(context: Context, device: WolDevice): List<WolDevice> {
        var updated = emptyList<WolDevice>()
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val current = decodeDevices(prefs[KEY_DEVICES]).toMutableList()
            val index = current.indexOfFirst { it.id == device.id }
            if (index >= 0) {
                current[index] = device
            } else {
                current.add(device)
            }
            updated = current
            prefs[KEY_DEVICES] = json.encodeToString(listSerializer, current)
            prefs[KEY_SELECTED_ID] = device.id
        }
        return updated
    }

    suspend fun deleteDevice(context: Context, deviceId: String): List<WolDevice> {
        var updated = emptyList<WolDevice>()
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val current = decodeDevices(prefs[KEY_DEVICES]).filterNot { it.id == deviceId }
            updated = current
            prefs[KEY_DEVICES] = json.encodeToString(listSerializer, current)
            if (prefs[KEY_SELECTED_ID] == deviceId) {
                if (current.isNotEmpty()) {
                    prefs[KEY_SELECTED_ID] = current.first().id
                } else {
                    prefs.remove(KEY_SELECTED_ID)
                }
            }
        }
        return updated
    }

    suspend fun setSelectedDeviceId(context: Context, id: String) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_SELECTED_ID] = id
        }
    }

    suspend fun setNicSettings(
        context: Context,
        mode: NicPreferenceMode,
        specificInterface: String?
    ) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_NIC_MODE] = mode.name
            if (specificInterface.isNullOrBlank()) {
                prefs.remove(KEY_SPECIFIC_IFACE)
            } else {
                prefs[KEY_SPECIFIC_IFACE] = specificInterface
            }
        }
    }

    suspend fun setThemeMode(context: Context, mode: AppThemeMode) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun setColorScheme(context: Context, scheme: AppColorScheme) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_COLOR_SCHEME] = scheme.name
        }
    }

    suspend fun setAppLanguage(context: Context, language: AppLanguage) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = language.name
        }
    }

    suspend fun bindWidgetToDevice(context: Context, appWidgetId: Int, deviceId: String) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[KEY_WIDGET_BINDINGS]).toMutableMap()
            map[appWidgetId.toString()] = deviceId
            prefs[KEY_WIDGET_BINDINGS] = json.encodeToString(stringMapSerializer, map)
        }
    }

    suspend fun removeWidgetBinding(context: Context, appWidgetId: Int) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[KEY_WIDGET_BINDINGS]).toMutableMap()
            map.remove(appWidgetId.toString())
            prefs[KEY_WIDGET_BINDINGS] = json.encodeToString(stringMapSerializer, map)
        }
    }

    suspend fun updateDeviceStatusSnapshot(
        context: Context,
        deviceId: String,
        status: OnlineStatus
    ) {
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val map = decodeStringMap(prefs[KEY_STATUS_MAP]).toMutableMap()
            map[deviceId] = status.name
            prefs[KEY_STATUS_MAP] = json.encodeToString(stringMapSerializer, map)
        }
    }

    /**
     * Silently updates a device's cached IPv4 address when auto-discovered by MAC/NetBIOS,
     * without changing selectedDeviceId.
     */
    suspend fun updateDeviceIpIfChanged(
        context: Context,
        deviceId: String,
        newIp: String
    ): Boolean {
        val clean = newIp.trim()
        if (clean.isBlank()) return false
        var changed = false
        context.applicationContext.fluentWolDataStore.edit { prefs ->
            val current = decodeDevices(prefs[KEY_DEVICES]).toMutableList()
            val idx = current.indexOfFirst { it.id == deviceId }
            if (idx >= 0 && current[idx].ipAddress != clean) {
                current[idx] = current[idx].copy(ipAddress = clean)
                prefs[KEY_DEVICES] = json.encodeToString(listSerializer, current)
                changed = true
            }
        }
        return changed
    }

    private fun decodeDevices(raw: String?): List<WolDevice> {
        if (raw.isNullOrBlank()) return defaultDevices
        return runCatching { json.decodeFromString(listSerializer, raw) }
            .getOrDefault(defaultDevices)
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching { json.decodeFromString(stringMapSerializer, raw) }
            .getOrDefault(emptyMap())
    }

    private fun decodeStatusMap(raw: String?): Map<String, OnlineStatus> {
        return decodeStringMap(raw).mapValues { (_, v) ->
            runCatching { OnlineStatus.valueOf(v) }.getOrDefault(OnlineStatus.UNKNOWN)
        }
    }
}
