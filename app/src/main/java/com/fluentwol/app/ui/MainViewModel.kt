package com.fluentwol.app.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fluentwol.app.data.DeviceRepository
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.AppThemeMode
import com.fluentwol.app.model.DeviceProbeState
import com.fluentwol.app.model.DiscoveredHost
import com.fluentwol.app.model.NetworkInterfaceInfo
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.WakeResult
import com.fluentwol.app.model.WolDevice
import com.fluentwol.app.network.LanScanner
import com.fluentwol.app.network.NetworkProbe
import com.fluentwol.app.network.WolEngine
import com.fluentwol.app.ui.i18n.appStringsFor
import com.fluentwol.app.widget.FluentPanelWidget
import com.fluentwol.app.widget.FluentSingleWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val ctx get() = getApplication<Application>()

    val devices: StateFlow<List<WolDevice>> = DeviceRepository.devicesFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, DeviceRepository.defaultDevices)

    val selectedDeviceId: StateFlow<String?> = DeviceRepository.selectedDeviceIdFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val nicMode: StateFlow<NicPreferenceMode> = DeviceRepository.nicModeFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, NicPreferenceMode.AUTO_WIFI)

    val specificInterface: StateFlow<String?> = DeviceRepository.specificInterfaceFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Fix cold-start dark flash: match DeviceRepository default (LIGHT_MICA)
    val themeMode: StateFlow<AppThemeMode> = DeviceRepository.themeModeFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppThemeMode.LIGHT_MICA)

    val colorScheme: StateFlow<AppColorScheme> = DeviceRepository.colorSchemeFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppColorScheme.FLUENT_AZURE)

    val appLanguage: StateFlow<AppLanguage> = DeviceRepository.appLanguageFlow(ctx)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.SYSTEM)

    private fun strings() = appStringsFor(appLanguage.value)

    private val _probeStates = MutableStateFlow<Map<String, DeviceProbeState>>(emptyMap())
    val probeStates: StateFlow<Map<String, DeviceProbeState>> = _probeStates.asStateFlow()

    private val _interfaces = MutableStateFlow<List<NetworkInterfaceInfo>>(emptyList())
    val interfaces: StateFlow<List<NetworkInterfaceInfo>> = _interfaces.asStateFlow()

    private val _suggestedBroadcast = MutableStateFlow<String?>(null)
    val suggestedBroadcast: StateFlow<String?> = _suggestedBroadcast.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _wakePulseCounter = MutableStateFlow(0)
    val wakePulseCounter: StateFlow<Int> = _wakePulseCounter.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _discoveredHosts = MutableStateFlow<List<DiscoveredHost>>(emptyList())
    val discoveredHosts: StateFlow<List<DiscoveredHost>> = _discoveredHosts.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    val scanError: StateFlow<String?> = _scanError.asStateFlow()

    private val _lastWakeResult = MutableStateFlow<WakeResult?>(null)
    val lastWakeResult: StateFlow<WakeResult?> = _lastWakeResult.asStateFlow()

    private val _probingDeviceIds = MutableStateFlow<Set<String>>(emptySet())
    val probingDeviceIds: StateFlow<Set<String>> = _probingDeviceIds.asStateFlow()

    private val wakePollJobs = mutableMapOf<String, Job>()
    private var scanJob: Job? = null
    private var lastProbedSignature: String = ""

    init {
        refreshInterfaces()
        viewModelScope.launch {
            devices.collect { list ->
                if (list.isNotEmpty() && selectedDeviceId.value == null) {
                    DeviceRepository.setSelectedDeviceId(ctx, list.first().id)
                }
                // Avoid infinite re-probe loops when auto-resolved IP is silently persisted
                val signature = list.joinToString("|") { "${it.id}:${it.macAddress}:${it.probeType}:${it.probePort}" }
                if (signature != lastProbedSignature) {
                    lastProbedSignature = signature
                    probeAllDevices()
                }
            }
        }
    }

    fun selectDevice(id: String) {
        viewModelScope.launch {
            DeviceRepository.setSelectedDeviceId(ctx, id)
        }
    }

    fun refreshInterfaces() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = WolEngine.listAvailableInterfaces(ctx)
            _interfaces.value = list
            _suggestedBroadcast.value = list.firstOrNull { it.isWifi }?.broadcast
                ?: list.firstOrNull { !it.isCellular && !it.isVpn }?.broadcast
        }
    }

    fun activeNicBadgeText(): String {
        val list = _interfaces.value
        val s = strings()
        return when (nicMode.value) {
            NicPreferenceMode.AUTO_WIFI -> {
                val wifi = list.firstOrNull { it.isWifi }
                if (wifi != null) wifi.name else s.nicWaitingWifi
            }
            NicPreferenceMode.SPECIFIC_INTERFACE -> specificInterface.value ?: s.nicUnspecified
            NicPreferenceMode.SYSTEM_DEFAULT -> s.nicSystemDefaultBadge
        }
    }

    fun setNicSettings(mode: NicPreferenceMode, specific: String?) {
        viewModelScope.launch {
            DeviceRepository.setNicSettings(ctx, mode, specific)
            refreshInterfaces()
            val s = strings()
            emitToast(
                when (mode) {
                    NicPreferenceMode.AUTO_WIFI -> s.toastNicAutoWifi
                    NicPreferenceMode.SPECIFIC_INTERFACE -> s.toastNicLocked(specific ?: s.valueAutoDetect)
                    NicPreferenceMode.SYSTEM_DEFAULT -> s.toastNicSystemDefault
                }
            )
            probeAllDevices()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            DeviceRepository.setThemeMode(ctx, mode)
        }
    }

    fun setColorScheme(scheme: AppColorScheme) {
        viewModelScope.launch {
            DeviceRepository.setColorScheme(ctx, scheme)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            DeviceRepository.setAppLanguage(ctx, language)
            refreshAllWidgets()
        }
    }

    fun saveDevice(device: WolDevice) {
        viewModelScope.launch {
            DeviceRepository.upsertDevice(ctx, device)
            emitToast(strings().toastDeviceSaved(device.name))
            refreshAllWidgets()
            probeSingleDevice(device, deepResolve = true)
        }
    }

    fun deleteDevice(device: WolDevice) {
        viewModelScope.launch {
            wakePollJobs.remove(device.id)?.cancel()
            DeviceRepository.deleteDevice(ctx, device.id)
            _probeStates.update { it - device.id }
            emitToast(strings().toastDeviceDeleted(device.name))
            refreshAllWidgets()
        }
    }

    fun wakeDevice(device: WolDevice) {
        _wakePulseCounter.value += 1
        refreshInterfaces()
        viewModelScope.launch {
            _probeStates.update { current ->
                current + (
                    device.id to DeviceProbeState(
                        status = OnlineStatus.WAKING,
                        latencyMs = null,
                        lastCheckedMs = System.currentTimeMillis(),
                        detail = ""
                    )
                    )
            }
            DeviceRepository.updateDeviceStatusSnapshot(ctx, device.id, OnlineStatus.WAKING)
            refreshAllWidgets()

            val result = WolEngine.sendMagicPacket(
                context = ctx,
                device = device,
                nicMode = nicMode.value,
                specificInterfaceName = specificInterface.value
            )
            _lastWakeResult.value = result
            val s = strings()

            if (result.success) {
                emitToast(s.toastPacketSent(result.interfaceUsed, device.name, result.port))
                // Always poll post-wake — even if IP is blank, auto-resolve will catch it via NetBIOS/MAC!
                startPostWakePolling(device)
            } else {
                emitToast(s.toastWakeFailed(result.errorMessage ?: s.valueSendFailed))
                val failed = DeviceProbeState(
                    status = OnlineStatus.STANDBY,
                    detail = result.errorMessage ?: s.valueSendFailed
                )
                _probeStates.update { it + (device.id to failed) }
                DeviceRepository.updateDeviceStatusSnapshot(ctx, device.id, OnlineStatus.STANDBY)
                refreshAllWidgets()
            }
        }
    }

    private fun startPostWakePolling(device: WolDevice) {
        wakePollJobs.remove(device.id)?.cancel()
        wakePollJobs[device.id] = viewModelScope.launch {
            repeat(18) { attempt ->
                delay(2500)
                val latest = devices.value.firstOrNull { it.id == device.id } ?: device
                val outcome = NetworkProbe.probeDeviceWithAutoResolve(
                    context = ctx,
                    device = latest,
                    nicMode = nicMode.value,
                    allowSubnetScan = (attempt % 4 == 2)
                )
                if (!outcome.resolvedIp.isNullOrBlank()) {
                    DeviceRepository.updateDeviceIpIfChanged(ctx, latest.id, outcome.resolvedIp)
                }
                if (outcome.state.status == OnlineStatus.ONLINE) {
                    _probeStates.update { it + (latest.id to outcome.state) }
                    DeviceRepository.updateDeviceStatusSnapshot(ctx, latest.id, OnlineStatus.ONLINE)
                    refreshAllWidgets()
                    val ipSuffix = outcome.resolvedIp?.let { " ($it)" } ?: ""
                    emitToast(strings().toastDeviceNowOnline(latest.name, ipSuffix))
                    return@launch
                }
            }
            val latest = devices.value.firstOrNull { it.id == device.id } ?: device
            val finalOutcome = NetworkProbe.probeDeviceWithAutoResolve(
                context = ctx,
                device = latest,
                nicMode = nicMode.value,
                allowSubnetScan = false
            )
            if (!finalOutcome.resolvedIp.isNullOrBlank()) {
                DeviceRepository.updateDeviceIpIfChanged(ctx, latest.id, finalOutcome.resolvedIp)
            }
            _probeStates.update { it + (latest.id to finalOutcome.state) }
            DeviceRepository.updateDeviceStatusSnapshot(ctx, latest.id, finalOutcome.state.status)
            refreshAllWidgets()
        }
    }

    fun probeSingleDevice(device: WolDevice, deepResolve: Boolean = true, userInitiated: Boolean = false) {
        if (_probingDeviceIds.value.contains(device.id)) return
        viewModelScope.launch {
            _probingDeviceIds.update { it + device.id }
            try {
                val outcome = NetworkProbe.probeDeviceWithAutoResolve(
                    context = ctx,
                    device = device,
                    nicMode = nicMode.value,
                    allowSubnetScan = deepResolve
                )
                val s = strings()
                var showedIpToast = false
                if (!outcome.resolvedIp.isNullOrBlank()) {
                    val changed = DeviceRepository.updateDeviceIpIfChanged(ctx, device.id, outcome.resolvedIp)
                    if (changed && outcome.state.status == OnlineStatus.ONLINE) {
                        emitToast(s.toastAutoIpResolved(device.name, outcome.resolvedIp))
                        showedIpToast = true
                    }
                }
                _probeStates.update { it + (device.id to outcome.state) }
                DeviceRepository.updateDeviceStatusSnapshot(ctx, device.id, outcome.state.status)
                refreshAllWidgets()

                if (userInitiated && !showedIpToast) {
                    val msg = when (outcome.state.status) {
                        OnlineStatus.ONLINE -> {
                            val rtt = outcome.state.latencyMs?.let { String.format(java.util.Locale.US, " · %.1f ms", it) } ?: ""
                            s.toastProbeOnline(device.name, rtt)
                        }
                        OnlineStatus.UNKNOWN -> s.toastProbeDisabled(device.name)
                        else -> s.toastProbeStandby(device.name)
                    }
                    emitToast(msg)
                }
            } finally {
                _probingDeviceIds.update { it - device.id }
            }
        }
    }

    fun probeAllDevices(userInitiated: Boolean = false) {
        viewModelScope.launch {
            val currentDevices = devices.value
            val jobs = currentDevices.map { device ->
                launch {
                    if (_probeStates.value[device.id]?.status == OnlineStatus.WAKING) return@launch
                    _probingDeviceIds.update { it + device.id }
                    try {
                        val outcome = NetworkProbe.probeDeviceWithAutoResolve(
                            context = ctx,
                            device = device,
                            nicMode = nicMode.value,
                            allowSubnetScan = false
                        )
                        if (!outcome.resolvedIp.isNullOrBlank()) {
                            DeviceRepository.updateDeviceIpIfChanged(ctx, device.id, outcome.resolvedIp)
                        }
                        _probeStates.update { current ->
                            if (current[device.id]?.status == OnlineStatus.WAKING) current
                            else current + (device.id to outcome.state)
                        }
                        DeviceRepository.updateDeviceStatusSnapshot(ctx, device.id, outcome.state.status)
                    } finally {
                        _probingDeviceIds.update { it - device.id }
                    }
                }
            }
            jobs.joinAll()
            refreshAllWidgets()
            if (userInitiated && currentDevices.isNotEmpty()) {
                val onlineCount = currentDevices.count { _probeStates.value[it.id]?.status == OnlineStatus.ONLINE }
                emitToast(strings().toastRefreshedAll(onlineCount, currentDevices.size))
            }
        }
    }

    fun startLanScan() {
        scanJob?.cancel()
        _discoveredHosts.value = emptyList()
        _scanError.value = null
        _scanProgress.value = 0f
        _isScanning.value = true

        scanJob = viewModelScope.launch {
            runCatching {
                val results = LanScanner.scanSubnet(
                    context = ctx,
                    onProgress = { done, total ->
                        _scanProgress.value = done.toFloat() / total.coerceAtLeast(1)
                    },
                    onFound = { host ->
                        _discoveredHosts.value = (_discoveredHosts.value + host)
                            .distinctBy { it.ip }
                            .sortedBy { it.ip.substringAfterLast('.').toIntOrNull() ?: 999 }
                    }
                )
                _discoveredHosts.value = results
            }.onFailure { err ->
                val s = strings()
                val raw = err.message.orEmpty()
                _scanError.value = if (raw.contains("Wi-Fi") || raw.contains("局域网")) {
                    s.errorNoWifiScan
                } else {
                    raw.ifBlank { s.errorScanFailed }
                }
            }
            _isScanning.value = false
        }
    }

    fun cancelLanScan() {
        scanJob?.cancel()
        _isScanning.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun emitToast(msg: String) {
        _toastMessage.value = msg
    }

    private suspend fun refreshAllWidgets() {
        runCatching { FluentSingleWidget().updateAll(ctx) }
        runCatching { FluentPanelWidget().updateAll(ctx) }
    }
}
