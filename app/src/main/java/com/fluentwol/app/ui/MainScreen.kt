package com.fluentwol.app.ui

import android.os.Build
import android.view.RoundedCorner
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.window.layout.FoldingFeature
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.AppThemeMode
import com.fluentwol.app.model.DeviceProbeState
import com.fluentwol.app.model.DiscoveredHost
import com.fluentwol.app.model.NetworkInterfaceInfo
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.ProbeType
import com.fluentwol.app.model.WakeResult
import com.fluentwol.app.model.WolDevice
import com.fluentwol.app.ui.components.DeviceEditorDialog
import com.fluentwol.app.ui.components.FluentBrandGlyph
import com.fluentwol.app.ui.components.FluentButton
import com.fluentwol.app.ui.components.FluentButtonStyle
import com.fluentwol.app.ui.components.FluentCanvasBackdrop
import com.fluentwol.app.ui.components.FluentCard
import com.fluentwol.app.ui.components.FluentFolderCard
import com.fluentwol.app.ui.components.FluentIconBadge
import com.fluentwol.app.ui.components.FluentIconButton
import com.fluentwol.app.ui.components.FluentNavListItem
import com.fluentwol.app.ui.components.FluentPastelCard
import com.fluentwol.app.ui.components.FluentPastelTone
import com.fluentwol.app.ui.components.FluentPillChip
import com.fluentwol.app.ui.components.FluentShadowLevel
import com.fluentwol.app.ui.components.FluentWin11SecondaryButton
import com.fluentwol.app.ui.components.LanScannerPane
import com.fluentwol.app.ui.components.SettingsPane
import com.fluentwol.app.ui.components.Soft3dDeviceIcon
import com.fluentwol.app.ui.components.fluentClickable
import com.fluentwol.app.ui.components.fluentElevation
import com.fluentwol.app.ui.components.iconForDeviceType
import com.fluentwol.app.ui.components.statusVisuals
import com.fluentwol.app.ui.i18n.AppStrings
import com.fluentwol.app.ui.i18n.LocalAppStrings
import com.fluentwol.app.ui.theme.LocalFluentColors
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class AppTab(val icon: ImageVector) {
    WAKE(Icons.Rounded.Home),
    DEVICES(Icons.Rounded.Devices),
    SCAN(Icons.Rounded.Radar),
    SETTINGS(Icons.Rounded.Settings);

    fun label(s: AppStrings): String = when (this) {
        WAKE -> s.tabWake
        DEVICES -> s.tabDevices
        SCAN -> s.tabScan
        SETTINGS -> s.tabSettings
    }

    fun pageTitle(s: AppStrings): String = when (this) {
        WAKE -> s.pageTitleWake
        DEVICES -> s.pageTitleDevices
        SCAN -> s.pageTitleScan
        SETTINGS -> s.pageTitleSettings
    }
}

private data class AdaptiveWindowGeometry(
    val shellRadius: Dp,
    val horizontalMargin: Dp,
    val topMargin: Dp,
    val bottomClearance: Dp,
    val hasSystemNavBarInset: Boolean
)

/**
 * Computes universal concentric shell radius AND smart bottom clearance:
 * - On phones with a visible gesture/nav bar (safeDrawing already adds bottom inset), uses a compact 8dp gap.
 * - On HyperOS / foldables with hidden gesture bars, clears physical curved corners via getRoundedCorner().
 */
@Composable
private fun rememberAdaptiveWindowGeometry(): AdaptiveWindowGeometry {
    val view = LocalView.current
    val density = LocalDensity.current
    val cfg = LocalConfiguration.current
    return remember(cfg.screenWidthDp, cfg.screenHeightDp, cfg.orientation) {
        val hMargin = 10.dp
        val tMargin = 8.dp
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val insets = view.rootWindowInsets
            val tl = insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius ?: 0
            val tr = insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius ?: 0
            val bl = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius ?: 0
            val br = insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius ?: 0

            val nonZero = listOf(tl, tr, bl, br).filter { it > 0 }
            val avgCornerDp = if (nonZero.isNotEmpty()) {
                with(density) { nonZero.average().toFloat().toDp() }
            } else 32.dp

            val navBarBottomPx = insets?.getInsets(android.view.WindowInsets.Type.navigationBars())?.bottom ?: 0
            val navBarBottomDp = with(density) { navBarBottomPx.toDp() }
            val hasNavInset = navBarBottomDp >= 12.dp

            val maxBottomCornerDp = with(density) { maxOf(bl, br).toDp() }
            val shellRadius = (avgCornerDp - 12.dp).coerceIn(24.dp, 34.dp)
            val bottomClearance = if (hasNavInset) {
                8.dp
            } else {
                maxOf(14.dp, (maxBottomCornerDp * 0.44f).coerceAtMost(24.dp))
            }

            AdaptiveWindowGeometry(
                shellRadius = shellRadius,
                horizontalMargin = hMargin,
                topMargin = tMargin,
                bottomClearance = bottomClearance,
                hasSystemNavBarInset = hasNavInset
            )
        } else {
            AdaptiveWindowGeometry(
                shellRadius = 26.dp,
                horizontalMargin = hMargin,
                topMargin = tMargin,
                bottomClearance = 10.dp,
                hasSystemNavBarInset = false
            )
        }
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    foldingFeature: FoldingFeature?
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val config = LocalConfiguration.current
    val scope = rememberCoroutineScope()

    val devices by viewModel.devices.collectAsState()
    val selectedId by viewModel.selectedDeviceId.collectAsState()
    val probeStates by viewModel.probeStates.collectAsState()
    val nicMode by viewModel.nicMode.collectAsState()
    val specificInterface by viewModel.specificInterface.collectAsState()
    val interfaces by viewModel.interfaces.collectAsState()
    val suggestedBroadcast by viewModel.suggestedBroadcast.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val colorScheme by viewModel.colorScheme.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState()
    val pulseKey by viewModel.wakePulseCounter.collectAsState()
    val probingIds by viewModel.probingDeviceIds.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val discoveredHosts by viewModel.discoveredHosts.collectAsState()
    val scanError by viewModel.scanError.collectAsState()
    val lastWakeResult by viewModel.lastWakeResult.collectAsState()

    val selectedDevice = devices.firstOrNull { it.id == selectedId } ?: devices.firstOrNull()
    val selectedProbe = selectedDevice?.let { probeStates[it.id] } ?: DeviceProbeState()

    var showEditor by remember { mutableStateOf(false) }
    var editingDevice by remember { mutableStateOf<WolDevice?>(null) }
    var prefillHost by remember { mutableStateOf<DiscoveredHost?>(null) }
    var pendingDelete by remember { mutableStateOf<WolDevice?>(null) }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { AppTab.entries.size })
    var sidebarExpanded by rememberSaveable { mutableStateOf(false) }

    val navigateToTab: (AppTab) -> Unit = { tab ->
        scope.launch {
            pagerState.animateScrollToPage(
                page = tab.ordinal,
                animationSpec = spring(dampingRatio = 0.90f, stiffness = 430f)
            )
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        when (AppTab.entries.getOrNull(pagerState.settledPage)) {
            AppTab.SCAN -> {
                if (!isScanning && discoveredHosts.isEmpty()) {
                    viewModel.startLanScan()
                }
            }
            AppTab.SETTINGS -> {
                viewModel.refreshInterfaces()
            }
            else -> Unit
        }
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2800)
            viewModel.clearToast()
        }
    }

    val nicLabel = remember(nicMode, specificInterface, interfaces, appLanguage) {
        viewModel.activeNicBadgeText()
    }

    val geometry = rememberAdaptiveWindowGeometry()

    // Hardware-accurate screen classification:
    // - Half-opened tabletop
    // - Unfolded inner screen / tablet (smallestScreenWidthDp >= 560 or FoldingFeature present)
    // - Compact phone / folded cover screen (adapts smoothly to both short 424x622 cover & tall 20:9 phones!)
    val isTabletop = foldingFeature?.state == FoldingFeature.State.HALF_OPENED &&
        foldingFeature.orientation == FoldingFeature.Orientation.HORIZONTAL
    val isInnerScreen = config.smallestScreenWidthDp >= 560 || foldingFeature != null

    BackHandler(enabled = (isInnerScreen && sidebarExpanded) || pagerState.currentPage != AppTab.WAKE.ordinal) {
        when {
            isInnerScreen && sidebarExpanded -> sidebarExpanded = false
            pagerState.currentPage != AppTab.WAKE.ordinal -> navigateToTab(AppTab.WAKE)
        }
    }

    val hazeState = remember { HazeState() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        // Backdrop sits inside hazeSource so floating glass bars sample both silk aurora and scrolling cards
        FluentCanvasBackdrop(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState, zIndex = 0f)
        ) {}

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isTabletop -> TabletopLayout(
                    devices = devices,
                    selectedDevice = selectedDevice,
                    selectedProbe = selectedProbe,
                    probeStates = probeStates,
                    pulseKey = pulseKey,
                    isSelectedProbing = selectedDevice?.id in probingIds,
                    nicLabel = nicLabel,
                    isScanning = isScanning,
                    scanProgress = scanProgress,
                    discoveredHosts = discoveredHosts,
                    scanError = scanError,
                    onSelectDevice = { viewModel.selectDevice(it) },
                    onWake = { viewModel.wakeDevice(it) },
                    onProbe = { viewModel.probeSingleDevice(it, deepResolve = true, userInitiated = true) },
                    onStartScan = { viewModel.startLanScan() },
                    onStopScan = { viewModel.cancelLanScan() },
                    onPickScannedHost = { host ->
                        viewModel.cancelLanScan()
                        editingDevice = null
                        prefillHost = host
                        showEditor = true
                    },
                    onAdd = {
                        editingDevice = null
                        prefillHost = null
                        showEditor = true
                    }
                )

                isInnerScreen -> InnerUnfoldedLayout(
                    pagerState = pagerState,
                    hazeState = hazeState,
                    statusBarTop = statusBarTop,
                    navBarBottom = navBarBottom,
                    sidebarExpanded = sidebarExpanded,
                    onToggleSidebar = { sidebarExpanded = !sidebarExpanded },
                    onSelectTab = navigateToTab,
                    devices = devices,
                    selectedDevice = selectedDevice,
                    selectedProbe = selectedProbe,
                    probeStates = probeStates,
                    pulseKey = pulseKey,
                    isSelectedProbing = selectedDevice?.id in probingIds,
                    isAnyProbing = probingIds.isNotEmpty(),
                    nicLabel = nicLabel,
                    nicMode = nicMode,
                    specificInterface = specificInterface,
                    interfaces = interfaces,
                    themeMode = themeMode,
                    colorScheme = colorScheme,
                    appLanguage = appLanguage,
                    lastWakeResult = lastWakeResult,
                    isScanning = isScanning,
                    scanProgress = scanProgress,
                    discoveredHosts = discoveredHosts,
                    scanError = scanError,
                    geometry = geometry,
                    onSelectDevice = { viewModel.selectDevice(it) },
                    onWake = { viewModel.wakeDevice(it) },
                    onProbe = { viewModel.probeSingleDevice(it, deepResolve = true, userInitiated = true) },
                    onProbeAll = { viewModel.probeAllDevices(userInitiated = true) },
                    onSelectNic = { mode, iface -> viewModel.setNicSettings(mode, iface) },
                    onSelectTheme = { mode -> viewModel.setThemeMode(mode) },
                    onSelectColorScheme = { scheme -> viewModel.setColorScheme(scheme) },
                    onSelectLanguage = { lang -> viewModel.setAppLanguage(lang) },
                    onRefreshInterfaces = { viewModel.refreshInterfaces() },
                    onStartScan = { viewModel.startLanScan() },
                    onStopScan = { viewModel.cancelLanScan() },
                    onPickScannedHost = { host ->
                        viewModel.cancelLanScan()
                        editingDevice = null
                        prefillHost = host
                        showEditor = true
                    },
                    onAdd = {
                        editingDevice = null
                        prefillHost = null
                        showEditor = true
                    },
                    onEdit = {
                        editingDevice = it
                        prefillHost = null
                        showEditor = true
                    },
                    onDelete = { pendingDelete = it }
                )

                else -> OuterCoverLayout(
                    pagerState = pagerState,
                    hazeState = hazeState,
                    statusBarTop = statusBarTop,
                    navBarBottom = navBarBottom,
                    onSelectTab = navigateToTab,
                    devices = devices,
                    selectedDevice = selectedDevice,
                    selectedProbe = selectedProbe,
                    probeStates = probeStates,
                    pulseKey = pulseKey,
                    isSelectedProbing = selectedDevice?.id in probingIds,
                    isAnyProbing = probingIds.isNotEmpty(),
                    nicLabel = nicLabel,
                    nicMode = nicMode,
                    specificInterface = specificInterface,
                    interfaces = interfaces,
                    themeMode = themeMode,
                    colorScheme = colorScheme,
                    appLanguage = appLanguage,
                    lastWakeResult = lastWakeResult,
                    isScanning = isScanning,
                    scanProgress = scanProgress,
                    discoveredHosts = discoveredHosts,
                    scanError = scanError,
                    geometry = geometry,
                    onSelectDevice = { viewModel.selectDevice(it) },
                    onWake = { viewModel.wakeDevice(it) },
                    onProbe = { viewModel.probeSingleDevice(it, deepResolve = true, userInitiated = true) },
                    onProbeAll = { viewModel.probeAllDevices(userInitiated = true) },
                    onSelectNic = { mode, iface -> viewModel.setNicSettings(mode, iface) },
                    onSelectTheme = { mode -> viewModel.setThemeMode(mode) },
                    onSelectColorScheme = { scheme -> viewModel.setColorScheme(scheme) },
                    onSelectLanguage = { lang -> viewModel.setAppLanguage(lang) },
                    onRefreshInterfaces = { viewModel.refreshInterfaces() },
                    onStartScan = { viewModel.startLanScan() },
                    onStopScan = { viewModel.cancelLanScan() },
                    onPickScannedHost = { host ->
                        viewModel.cancelLanScan()
                        editingDevice = null
                        prefillHost = host
                        showEditor = true
                    },
                    onAdd = {
                        editingDevice = null
                        prefillHost = null
                        showEditor = true
                    },
                    onEdit = {
                        editingDevice = it
                        prefillHost = null
                        showEditor = true
                    },
                    onDelete = { pendingDelete = it }
                )
            }

            // Floating Toast Pill cleanly cleared above bottom nav bar
            val outerBottomMargin = navBarBottom + if (geometry.hasSystemNavBarInset) 8.dp else maxOf(10.dp, geometry.bottomClearance - 6.dp)
            val toastBottomOffset = if (isInnerScreen) navBarBottom + geometry.bottomClearance + 10.dp else outerBottomMargin + 60.dp
            AnimatedVisibility(
                visible = toastMsg != null,
                enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = 420f)) { it / 2 } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = toastBottomOffset)
            ) {
                Box(
                    modifier = Modifier
                        .fluentElevation(FluentShadowLevel.SHADOW_8, 999.dp)
                        .clip(CircleShape)
                        .background(c.cardFloating)
                        .border(0.5.dp, c.cardRim, CircleShape)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = toastMsg.orEmpty(),
                        color = c.foreground1,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            // In-window Device Editor Overlay (inherits exact root statusBar/navBar/IME bounds!)
            AnimatedVisibility(
                visible = showEditor,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
                modifier = Modifier.fillMaxSize()
            ) {
                DeviceEditorDialog(
                    initial = editingDevice,
                    prefillHost = prefillHost,
                    suggestedBroadcast = suggestedBroadcast,
                    onDismiss = { showEditor = false },
                    onSave = { device ->
                        viewModel.saveDevice(device)
                        showEditor = false
                        if (pagerState.currentPage == AppTab.SCAN.ordinal) {
                            navigateToTab(AppTab.WAKE)
                        }
                    }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = c.cardFloating,
            title = { Text(s.deleteTitle, color = c.foreground1) },
            text = {
                Text(
                    s.deleteMessage(target.name),
                    color = c.foreground2,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDevice(target)
                        pendingDelete = null
                    }
                ) {
                    Text(s.actionDelete, color = c.dangerFg, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(s.actionCancel, color = c.foreground2)
                }
            }
        )
    }
}

/**
 * Wide Foldable Inner Screen / Tablet:
 * - Single-driver spring sidebarProgress keeps top pill, inner capsule, shadow, sidebar & workspace in lockstep
 * - 14dp inner page padding gives SHADOW_8 full unclipped bleed
 */
@Composable
private fun InnerUnfoldedLayout(
    pagerState: PagerState,
    hazeState: HazeState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    sidebarExpanded: Boolean,
    onToggleSidebar: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    devices: List<WolDevice>,
    selectedDevice: WolDevice?,
    selectedProbe: DeviceProbeState,
    probeStates: Map<String, DeviceProbeState>,
    pulseKey: Int,
    isSelectedProbing: Boolean,
    isAnyProbing: Boolean,
    nicLabel: String,
    nicMode: NicPreferenceMode,
    specificInterface: String?,
    interfaces: List<NetworkInterfaceInfo>,
    themeMode: AppThemeMode,
    colorScheme: AppColorScheme,
    appLanguage: AppLanguage,
    lastWakeResult: WakeResult?,
    isScanning: Boolean,
    scanProgress: Float,
    discoveredHosts: List<DiscoveredHost>,
    scanError: String?,
    geometry: AdaptiveWindowGeometry,
    onSelectDevice: (String) -> Unit,
    onWake: (WolDevice) -> Unit,
    onProbe: (WolDevice) -> Unit,
    onProbeAll: () -> Unit,
    onSelectNic: (NicPreferenceMode, String?) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectColorScheme: (AppColorScheme) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRefreshInterfaces: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPickScannedHost: (DiscoveredHost) -> Unit,
    onAdd: () -> Unit,
    onEdit: (WolDevice) -> Unit,
    onDelete: (WolDevice) -> Unit
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val density = LocalDensity.current
    val currentTab = AppTab.entries.getOrElse(pagerState.currentPage) { AppTab.WAKE }

    val sidebarProgress by animateFloatAsState(
        targetValue = if (sidebarExpanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.92f, stiffness = 420f),
        label = "sidebarProgress"
    )
    val sidebarWidth = 196.dp
    val sidebarGap = 6.dp
    val rightStartPadding = (sidebarWidth + sidebarGap) * sidebarProgress
    val topPillAlpha = (1f - sidebarProgress * 1.65f).coerceIn(0f, 1f)
    val titleAlpha = ((sidebarProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val topContentPadding = statusBarTop + geometry.topMargin + 60.dp
    val bottomContentPadding = navBarBottom + geometry.bottomClearance + 12.dp

    Box(modifier = Modifier.fillMaxSize()) {
        // Edge-to-edge scrolling pager feeds real-time backdrop to Miuix progressive status/top bar blur
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            pageSpacing = 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = rightStartPadding)
                .hazeSource(state = hazeState, zIndex = 1f)
        ) { page ->
            when (AppTab.entries[page]) {
                AppTab.WAKE -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (devices.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = s.sectionMyDevices,
                                color = c.foreground1,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            DeviceIconStrip(
                                devices = devices,
                                selectedId = selectedDevice?.id,
                                probeStates = probeStates,
                                onSelect = onSelectDevice,
                                onAdd = onAdd
                            )
                        }
                    }

                    if (selectedDevice == null) {
                        EmptyDevicesCard(onAdd = onAdd, onScan = { onSelectTab(AppTab.SCAN) })
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column {
                                Text(
                                    text = s.sectionQuickControl,
                                    color = c.foreground1,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${s.currentSelectedPrefix}${selectedDevice.name} · ${selectedDevice.macAddress}",
                                    color = c.foreground3,
                                    fontSize = 11.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WakePastelActionCard(
                                    device = selectedDevice,
                                    probe = selectedProbe,
                                    pulseKey = pulseKey,
                                    onWake = { onWake(selectedDevice) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                ProbePastelActionCard(
                                    device = selectedDevice,
                                    nicLabel = nicLabel,
                                    isProbing = isSelectedProbing,
                                    onProbe = { onProbe(selectedDevice) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = s.sectionDeviceDetails,
                                color = c.foreground1,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NetworkFolderCard(
                                    device = selectedDevice,
                                    onEdit = { onEdit(selectedDevice) },
                                    onDelete = { onDelete(selectedDevice) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                RouteFolderCard(
                                    nicLabel = nicLabel,
                                    device = selectedDevice,
                                    lastWakeResult = lastWakeResult,
                                    onOpenNic = { onSelectTab(AppTab.SETTINGS) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                }

                AppTab.DEVICES -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (!sidebarExpanded) {
                                Text(
                                    text = s.devicesCountTitle(devices.size),
                                    color = c.foreground1,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = if (sidebarExpanded) {
                                    s.devicesSubtitleCompact(devices.size)
                                } else {
                                    s.devicesSubtitleFull
                                },
                                color = if (sidebarExpanded) c.foreground2 else c.foreground3,
                                fontSize = if (sidebarExpanded) 12.5.sp else 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FluentButton(
                                text = s.actionScan,
                                icon = Icons.Rounded.Radar,
                                style = FluentButtonStyle.OUTLINED,
                                onClick = { onSelectTab(AppTab.SCAN) }
                            )
                            FluentButton(
                                text = s.actionAdd,
                                icon = Icons.Rounded.Add,
                                style = FluentButtonStyle.FILLED,
                                onClick = onAdd
                            )
                        }
                    }

                    if (devices.isEmpty()) {
                        EmptyDevicesCard(onAdd = onAdd, onScan = { onSelectTab(AppTab.SCAN) })
                    } else {
                        val rows = devices.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { device ->
                                        DeviceGridCard(
                                            device = device,
                                            probe = probeStates[device.id] ?: DeviceProbeState(),
                                            selected = device.id == selectedDevice?.id,
                                            onSelect = {
                                                onSelectDevice(device.id)
                                                onSelectTab(AppTab.WAKE)
                                            },
                                            onWake = { onWake(device) },
                                            onEdit = { onEdit(device) },
                                            onDelete = { onDelete(device) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                AppTab.SCAN -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentPadding)
                ) {
                    LanScannerPane(
                        isScanning = isScanning,
                        progress = scanProgress,
                        hosts = discoveredHosts,
                        error = scanError,
                        twoColumns = !sidebarExpanded,
                        showTitle = !sidebarExpanded,
                        onStartScan = onStartScan,
                        onStopScan = onStopScan,
                        onPickHost = onPickScannedHost
                    )
                }

                AppTab.SETTINGS -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentPadding)
                ) {
                    SettingsPane(
                        nicMode = nicMode,
                        specificInterface = specificInterface,
                        interfaces = interfaces,
                        themeMode = themeMode,
                        colorScheme = colorScheme,
                        appLanguage = appLanguage,
                        showTitle = !sidebarExpanded,
                        onSelectNic = onSelectNic,
                        onSelectTheme = onSelectTheme,
                        onSelectColorScheme = onSelectColorScheme,
                        onSelectLanguage = onSelectLanguage,
                        onRefreshInterfaces = onRefreshInterfaces
                    )
                }
            }
        }

        // Miuix-style Progressive Immersive Status-Bar & Top-Bar Blur Band
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusBarTop + geometry.topMargin + 68.dp)
                .hazeEffect(state = hazeState) {
                    backgroundColor = c.silkBase
                    blurRadius = 22.dp
                    progressive = HazeProgressive.verticalGradient(
                        startIntensity = 1f,
                        endIntensity = 0f
                    )
                    tints = listOf(HazeTint(c.silkBase.copy(alpha = if (c.isDark) 0.56f else 0.48f)))
                    fallbackTint = HazeTint(c.silkBase.copy(alpha = if (c.isDark) 0.88f else 0.84f))
                }
        )

        if (topPillAlpha > 0.01f) {
            InnerTopFloatingNavPill(
                pagerState = pagerState,
                hazeState = hazeState,
                onToggleSidebar = onToggleSidebar,
                onSelectTab = onSelectTab,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = statusBarTop + geometry.topMargin + 2.dp)
                    .graphicsLayer {
                        alpha = topPillAlpha
                        translationX = with(density) { (-14.dp * sidebarProgress).toPx() }
                    }
            )
        }

        if (titleAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = rightStartPadding + 16.dp, top = statusBarTop + geometry.topMargin + 2.dp)
                    .height(44.dp)
                    .graphicsLayer { alpha = titleAlpha },
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = currentTab.pageTitle(s),
                    color = c.foreground1,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 14.dp, top = statusBarTop + geometry.topMargin + 2.dp)
                .height(44.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularFloatingActionButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = s.actionRefreshAll,
                spinning = isAnyProbing,
                onClick = onProbeAll
            )
            CircularFloatingActionButton(
                icon = Icons.Rounded.Add,
                contentDescription = s.actionAddDevice,
                tint = c.brandText,
                onClick = onAdd
            )
        }

        if (sidebarProgress > 0.005f) {
            InnerFloatingSidebar(
                pagerState = pagerState,
                hazeState = hazeState,
                nicLabel = nicLabel,
                onToggleSidebar = onToggleSidebar,
                onSelectTab = onSelectTab,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(
                        start = 12.dp,
                        top = statusBarTop + geometry.topMargin + 2.dp,
                        bottom = navBarBottom + geometry.bottomClearance
                    )
                    .width(sidebarWidth - 12.dp)
                    .fillMaxHeight()
                    .offset {
                        IntOffset(
                            x = with(density) { (-(sidebarWidth + 24.dp) * (1f - sidebarProgress)).toPx().roundToInt() },
                            y = 0
                        )
                    }
                    .graphicsLayer { alpha = (sidebarProgress * 1.3f).coerceIn(0f, 1f) }
            )
        }
    }
}

@Composable
private fun InnerTopFloatingNavPill(
    pagerState: PagerState,
    hazeState: HazeState,
    onToggleSidebar: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val tabs = AppTab.entries
    val pillBg = if (c.isDark) c.glassPrimary.copy(alpha = 0.78f) else Color(0xCCFFFFFF)
    val trackBg = if (c.isDark) c.cardSubtle else Color(0xFFF0F3F8)

    Row(
        modifier = modifier
            .fluentElevation(FluentShadowLevel.SHADOW_8, 999.dp)
            .clip(CircleShape)
            .hazeEffect(state = hazeState) {
                backgroundColor = c.silkBase
                blurRadius = 20.dp
                tints = listOf(HazeTint(pillBg))
                fallbackTint = HazeTint(if (c.isDark) c.glassPrimary else Color(0xEBFFFFFF))
            }
            .border(0.6.dp, c.glassRim, CircleShape)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .fluentClickable(pressedScale = 0.92f, onClick = onToggleSidebar),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ViewSidebar,
                contentDescription = s.actionExpandSidebar,
                tint = c.foreground2,
                modifier = Modifier.size(19.dp)
            )
        }

        FluentBrandGlyph(size = 22.dp)
        Spacer(Modifier.width(2.dp))

        // Generous 304dp track comfortably fits all 6 languages (ZH/EN/ES/RU/FR/JA)
        BoxWithConstraints(
            modifier = Modifier
                .width(304.dp)
                .height(34.dp)
                .clip(CircleShape)
                .background(trackBg)
                .padding(3.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val density = LocalDensity.current

            Box(
                modifier = Modifier
                    .offset {
                        val fractional = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, (tabs.size - 1).toFloat())
                        IntOffset(
                            x = with(density) { (slotWidth * fractional).toPx().roundToInt() },
                            y = 0
                        )
                    }
                    .width(slotWidth)
                    .fillMaxHeight()
                    .fluentElevation(FluentShadowLevel.SHADOW_4, 999.dp)
                    .clip(CircleShape)
                    .background(c.cardFloating)
                    .border(0.5.dp, c.cardRim, CircleShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, tab ->
                    val selected = pagerState.currentPage == index
                    val textColor by animateColorAsState(
                        targetValue = if (selected) c.brandText else c.foreground2,
                        animationSpec = tween(180),
                        label = "topPillText"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .fluentClickable(pressedScale = 0.96f) { onSelectTab(tab) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label(s),
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InnerFloatingSidebar(
    pagerState: PagerState,
    hazeState: HazeState,
    nicLabel: String,
    onToggleSidebar: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val shape = RoundedCornerShape(22.dp)
    val tabs = AppTab.entries
    val rowHeight = 46.dp
    val rowGap = 4.dp
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fluentElevation(FluentShadowLevel.SHADOW_16, 22.dp)
            .clip(shape)
            .hazeEffect(state = hazeState) {
                backgroundColor = c.silkBase
                blurRadius = 24.dp
                tints = listOf(HazeTint(if (c.isDark) c.glassPrimary.copy(alpha = 0.82f) else Color(0xDBFFFFFF)))
                fallbackTint = HazeTint(if (c.isDark) c.glassPrimary else Color(0xF5FFFFFF))
            }
            .border(0.75.dp, c.glassRim, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluentBrandGlyph(size = 24.dp)
                    Text(
                        text = "FluentWoL",
                        color = c.foreground1,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .fluentClickable(pressedScale = 0.92f, onClick = onToggleSidebar),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ViewSidebar,
                        contentDescription = s.actionCollapseSidebar,
                        tint = c.foreground2,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .offset {
                            val fractional = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, (tabs.size - 1).toFloat())
                            IntOffset(
                                x = 0,
                                y = with(density) { ((rowHeight + rowGap) * fractional).toPx().roundToInt() }
                            )
                        }
                        .fillMaxWidth()
                        .height(rowHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.brandTint)
                        .border(0.5.dp, c.brandStroke.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                )

                Column(verticalArrangement = Arrangement.spacedBy(rowGap)) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = pagerState.currentPage == index
                        val fg by animateColorAsState(
                            targetValue = if (selected) c.brandText else c.foreground2,
                            animationSpec = tween(180),
                            label = "sidebarRowFg"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeight)
                                .clip(RoundedCornerShape(12.dp))
                                .fluentClickable(pressedScale = 0.97f) { onSelectTab(tab) }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label(s),
                                tint = fg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tab.label(s),
                                color = fg,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.cardSubtle)
                .border(0.5.dp, c.cardRim, RoundedCornerShape(12.dp))
                .fluentClickable(pressedScale = 0.97f) { onSelectTab(AppTab.SETTINGS) }
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = c.successFg, modifier = Modifier.size(15.dp))
            Text(
                text = nicLabel,
                color = c.foreground2,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact Phone & Folded Cover Screen Layout:
 * - Harmoniously adapts to BOTH short foldable cover screens (424x622 dp) AND tall 20:9 slab phones (390-412 x 850-915 dp)!
 * - Includes RouteFolderCard below NetworkFolderCard so tall 20:9 phones have zero awkward empty bottom void
 *   and short cover screens smoothly scroll to reveal routing telemetry while morphing the Miuix bottom capsule.
 * - Smart gesture bar margin avoids double-spacing on phones with visible navigation bars.
 */
@Composable
private fun OuterCoverLayout(
    pagerState: PagerState,
    hazeState: HazeState,
    statusBarTop: Dp,
    navBarBottom: Dp,
    onSelectTab: (AppTab) -> Unit,
    devices: List<WolDevice>,
    selectedDevice: WolDevice?,
    selectedProbe: DeviceProbeState,
    probeStates: Map<String, DeviceProbeState>,
    pulseKey: Int,
    isSelectedProbing: Boolean,
    isAnyProbing: Boolean,
    nicLabel: String,
    nicMode: NicPreferenceMode,
    specificInterface: String?,
    interfaces: List<NetworkInterfaceInfo>,
    themeMode: AppThemeMode,
    colorScheme: AppColorScheme,
    appLanguage: AppLanguage,
    lastWakeResult: WakeResult?,
    isScanning: Boolean,
    scanProgress: Float,
    discoveredHosts: List<DiscoveredHost>,
    scanError: String?,
    geometry: AdaptiveWindowGeometry,
    onSelectDevice: (String) -> Unit,
    onWake: (WolDevice) -> Unit,
    onProbe: (WolDevice) -> Unit,
    onProbeAll: () -> Unit,
    onSelectNic: (NicPreferenceMode, String?) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectColorScheme: (AppColorScheme) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRefreshInterfaces: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPickScannedHost: (DiscoveredHost) -> Unit,
    onAdd: () -> Unit,
    onEdit: (WolDevice) -> Unit,
    onDelete: (WolDevice) -> Unit
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val currentTab = AppTab.entries.getOrElse(pagerState.currentPage) { AppTab.WAKE }
    val isTallPhone = cfg.screenHeightDp >= 720
    val cardGap = if (isTallPhone) 12.dp else 10.dp

    val bottomBarMargin = navBarBottom + if (geometry.hasSystemNavBarInset) {
        8.dp
    } else {
        maxOf(10.dp, geometry.bottomClearance - 6.dp)
    }
    val topContentPadding = statusBarTop + 58.dp
    val bottomContentClearance = bottomBarMargin + 68.dp

    var navCompact by remember { mutableStateOf(false) }
    LaunchedEffect(pagerState.currentPage) {
        navCompact = false
    }

    val scrollCollapseConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = consumed.y
                if (dy < -4f) {
                    navCompact = true
                } else if (dy > 4f) {
                    navCompact = false
                }
                return Offset.Zero
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollCollapseConnection)
    ) {
        // Edge-to-edge HorizontalPager scrolls cleanly behind the Miuix progressive status/top bar blur!
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            pageSpacing = 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState, zIndex = 1f)
        ) { page ->
            when (AppTab.entries[page]) {
                AppTab.WAKE -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentClearance),
                    verticalArrangement = Arrangement.spacedBy(cardGap)
                ) {
                    if (devices.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            devices.forEach { d ->
                                FluentPillChip(
                                    text = d.name,
                                    selected = d.id == selectedDevice?.id,
                                    icon = iconForDeviceType(d.iconType),
                                    onClick = { onSelectDevice(d.id) }
                                )
                            }
                        }
                    }

                    if (selectedDevice != null) {
                        OuterHeroPastelWakeCard(
                            device = selectedDevice,
                            probe = selectedProbe,
                            nicLabel = nicLabel,
                            pulseKey = pulseKey,
                            isProbing = isSelectedProbing,
                            onWake = { onWake(selectedDevice) },
                            onProbe = { onProbe(selectedDevice) }
                        )

                        NetworkFolderCard(
                            device = selectedDevice,
                            onEdit = { onEdit(selectedDevice) },
                            onDelete = { onDelete(selectedDevice) }
                        )

                        RouteFolderCard(
                            nicLabel = nicLabel,
                            device = selectedDevice,
                            lastWakeResult = lastWakeResult,
                            onOpenNic = { onSelectTab(AppTab.SETTINGS) }
                        )
                    } else {
                        EmptyDevicesCard(
                            onAdd = onAdd,
                            onScan = { onSelectTab(AppTab.SCAN) }
                        )
                    }
                }

                AppTab.DEVICES -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentClearance),
                    verticalArrangement = Arrangement.spacedBy(cardGap)
                ) {
                    if (devices.isEmpty()) {
                        EmptyDevicesCard(
                            onAdd = onAdd,
                            onScan = { onSelectTab(AppTab.SCAN) }
                        )
                    } else {
                        devices.forEach { device ->
                            DeviceGridCard(
                                device = device,
                                probe = probeStates[device.id] ?: DeviceProbeState(),
                                selected = device.id == selectedDevice?.id,
                                onSelect = {
                                    onSelectDevice(device.id)
                                    onSelectTab(AppTab.WAKE)
                                },
                                onWake = { onWake(device) },
                                onEdit = { onEdit(device) },
                                onDelete = { onDelete(device) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                AppTab.SCAN -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentClearance)
                ) {
                    LanScannerPane(
                        isScanning = isScanning,
                        progress = scanProgress,
                        hosts = discoveredHosts,
                        error = scanError,
                        twoColumns = false,
                        showTitle = false,
                        onStartScan = onStartScan,
                        onStopScan = onStopScan,
                        onPickHost = onPickScannedHost
                    )
                }

                AppTab.SETTINGS -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = topContentPadding, bottom = bottomContentClearance)
                ) {
                    SettingsPane(
                        nicMode = nicMode,
                        specificInterface = specificInterface,
                        interfaces = interfaces,
                        themeMode = themeMode,
                        colorScheme = colorScheme,
                        appLanguage = appLanguage,
                        showTitle = false,
                        onSelectNic = onSelectNic,
                        onSelectTheme = onSelectTheme,
                        onSelectColorScheme = onSelectColorScheme,
                        onSelectLanguage = onSelectLanguage,
                        onRefreshInterfaces = onRefreshInterfaces
                    )
                }
            }
        }

        // Official Miuix-style Progressive Immersive Status-Bar + Top-Bar Frosted Blur Overlay
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .hazeEffect(state = hazeState) {
                    backgroundColor = c.silkBase
                    blurRadius = 22.dp
                    progressive = HazeProgressive.verticalGradient(
                        startIntensity = 1f,
                        endIntensity = 0f
                    )
                    tints = listOf(HazeTint(c.silkBase.copy(alpha = if (c.isDark) 0.56f else 0.48f)))
                    fallbackTint = HazeTint(c.silkBase.copy(alpha = if (c.isDark) 0.88f else 0.84f))
                }
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    FluentBrandGlyph(size = 24.dp)
                    Text(
                        text = currentTab.pageTitle(s),
                        color = c.foreground1,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularFloatingActionButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = s.actionRefreshAll,
                        size = 34.dp,
                        spinning = isAnyProbing,
                        onClick = onProbeAll
                    )
                    CircularFloatingActionButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = s.actionAddDevice,
                        size = 34.dp,
                        tint = c.brandText,
                        onClick = onAdd
                    )
                }
            }
        }

        OuterFloatingBottomNav(
            pagerState = pagerState,
            hazeState = hazeState,
            compact = navCompact,
            onSelectTab = { tab ->
                navCompact = false
                onSelectTab(tab)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomBarMargin)
        )
    }
}

/**
 * Sleek Miuix-style Flat Floating Capsule Bottom Bar with real-time backdrop Haze frosting.
 */
@Composable
private fun OuterFloatingBottomNav(
    pagerState: PagerState,
    hazeState: HazeState,
    compact: Boolean,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val tabs = AppTab.entries
    val capsuleGlassTint = if (c.isDark) c.glassPrimary.copy(alpha = 0.78f) else Color(0xCCFFFFFF)
    val activePillBg = c.brandTint
    val density = LocalDensity.current

    val compactProgress by animateFloatAsState(
        targetValue = if (compact) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f),
        label = "miuixNavCompact"
    )

    val expandedWidth = minOf(304.dp, (cfg.screenWidthDp.dp - 44.dp).coerceAtLeast(264.dp))
    val pillWidth = lerp(expandedWidth, 216.dp, compactProgress)
    val pillHeight = lerp(52.dp, 40.dp, compactProgress)
    val innerPad = lerp(3.5.dp, 3.dp, compactProgress)
    val iconSize = lerp(19.dp, 19.5.dp, compactProgress)
    val labelHeight = lerp(13.dp, 0.dp, compactProgress)
    val labelSpacer = lerp(2.dp, 0.dp, compactProgress)
    val labelAlpha = (1f - compactProgress * 1.85f).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .width(pillWidth)
            .height(pillHeight)
            .fluentElevation(FluentShadowLevel.SHADOW_8, 999.dp)
            .clip(CircleShape)
            .hazeEffect(state = hazeState) {
                backgroundColor = c.silkBase
                blurRadius = 20.dp
                tints = listOf(HazeTint(capsuleGlassTint))
                fallbackTint = HazeTint(if (c.isDark) c.glassPrimary else Color(0xF2FFFFFF))
            }
            .border(if (c.isDark) 0.75.dp else 0.6.dp, if (c.isDark) c.glassRim else c.cardRim, CircleShape)
            .padding(innerPad)
    ) {
        val slotWidth = maxWidth / tabs.size

        Box(
            modifier = Modifier
                .offset {
                    val fractional = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, (tabs.size - 1).toFloat())
                    IntOffset(
                        x = with(density) { (slotWidth * fractional).toPx().roundToInt() },
                        y = 0
                    )
                }
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(activePillBg)
        )

        val labelStyle = remember {
            TextStyle(
                fontSize = 10.sp,
                lineHeight = 11.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        }

        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEachIndexed { index, tab ->
                val selected = pagerState.currentPage == index
                val fg by animateColorAsState(
                    targetValue = if (selected) c.brandText else c.foreground2,
                    animationSpec = tween(180),
                    label = "outerNavFg"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .fluentClickable(pressedScale = 0.94f) { onSelectTab(tab) }
                        .padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label(s),
                        tint = fg,
                        modifier = Modifier.size(iconSize)
                    )
                    if (labelHeight > 0.5.dp) {
                        Spacer(Modifier.height(labelSpacer))
                        Box(
                            modifier = Modifier
                                .height(labelHeight)
                                .graphicsLayer {
                                    alpha = labelAlpha
                                    val sc = 1f - 0.18f * compactProgress
                                    scaleX = sc
                                    scaleY = sc
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label(s),
                                color = fg,
                                style = labelStyle.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    tint: Color = LocalFluentColors.current.foreground2,
    spinning: Boolean = false
) {
    val c = LocalFluentColors.current
    val rotation = if (spinning) {
        val infinite = rememberInfiniteTransition(label = "circleSpin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "circleSpinAngle"
        ).value
    } else 0f

    Box(
        modifier = Modifier
            .size(size)
            .fluentElevation(FluentShadowLevel.SHADOW_4, 999.dp)
            .clip(CircleShape)
            .background(c.cardFloating)
            .border(0.5.dp, c.cardRim, CircleShape)
            .fluentClickable(pressedScale = 0.93f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (spinning) c.brandText else tint,
            modifier = Modifier
                .size(size * 0.48f)
                .rotate(rotation)
        )
    }
}

@Composable
private fun TabletopLayout(
    devices: List<WolDevice>,
    selectedDevice: WolDevice?,
    selectedProbe: DeviceProbeState,
    probeStates: Map<String, DeviceProbeState>,
    pulseKey: Int,
    isSelectedProbing: Boolean,
    nicLabel: String,
    isScanning: Boolean,
    scanProgress: Float,
    discoveredHosts: List<DiscoveredHost>,
    scanError: String?,
    onSelectDevice: (String) -> Unit,
    onWake: (WolDevice) -> Unit,
    onProbe: (WolDevice) -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPickScannedHost: (DiscoveredHost) -> Unit,
    onAdd: () -> Unit
) {
    val s = LocalAppStrings.current
    var showScanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (selectedDevice != null) {
                OuterHeroPastelWakeCard(
                    device = selectedDevice,
                    probe = selectedProbe,
                    nicLabel = nicLabel,
                    pulseKey = pulseKey,
                    isProbing = isSelectedProbing,
                    onWake = { onWake(selectedDevice) },
                    onProbe = { onProbe(selectedDevice) }
                )
            } else {
                EmptyDevicesCard(
                    onAdd = onAdd,
                    onScan = {
                        showScanner = true
                        if (!isScanning && discoveredHosts.isEmpty()) onStartScan()
                    }
                )
            }
        }

        if (showScanner) {
            FluentCard(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    LanScannerPane(
                        isScanning = isScanning,
                        progress = scanProgress,
                        hosts = discoveredHosts,
                        error = scanError,
                        twoColumns = true,
                        onStartScan = onStartScan,
                        onStopScan = onStopScan,
                        onPickHost = { host ->
                            showScanner = false
                            onPickScannedHost(host)
                        },
                        onBack = {
                            onStopScan()
                            showScanner = false
                        }
                    )
                }
            }
        } else {
            FluentFolderCard(
                title = s.tabletopListTitle(devices.size),
                actionIcon = Icons.Rounded.Add,
                actionContentDescription = s.actionAddDevice,
                onActionClick = onAdd,
                secondaryActionIcon = Icons.Rounded.Radar,
                secondaryActionContentDescription = s.actionScan,
                onSecondaryActionClick = {
                    showScanner = true
                    if (!isScanning && discoveredHosts.isEmpty()) onStartScan()
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    devices.forEach { d ->
                        FluentNavListItem(
                            device = d,
                            probe = probeStates[d.id] ?: DeviceProbeState(),
                            selected = d.id == selectedDevice?.id,
                            onClick = { onSelectDevice(d.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceIconStrip(
    devices: List<WolDevice>,
    selectedId: String?,
    probeStates: Map<String, DeviceProbeState>,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        devices.forEach { d ->
            val selected = d.id == selectedId
            val probe = probeStates[d.id] ?: DeviceProbeState()
            val dotColor = when (probe.status) {
                OnlineStatus.ONLINE -> c.successFg
                OnlineStatus.WAKING -> c.warningFg
                else -> Color.Transparent
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .fluentClickable(pressedScale = 0.95f) { onSelect(d.id) }
                    .padding(vertical = 4.dp)
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Soft3dDeviceIcon(type = d.iconType, size = 52.dp, selected = selected)
                    if (dotColor != Color.Transparent) {
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = d.name,
                    color = if (selected) c.foreground1 else c.foreground2,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .fluentClickable(pressedScale = 0.95f, onClick = onAdd)
                .padding(vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .fluentElevation(FluentShadowLevel.SHADOW_4, 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.cardFloating)
                    .border(0.5.dp, c.cardRim, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = s.actionAdd, tint = c.brandText, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(s.actionAdd, color = c.foreground3, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WakePastelActionCard(
    device: WolDevice,
    probe: DeviceProbeState,
    pulseKey: Int,
    onWake: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val (statusLabel, _, _) = statusVisuals(probe)
    val isOnline = probe.status == OnlineStatus.ONLINE
    val isWaking = probe.status == OnlineStatus.WAKING
    val primaryBlue = c.brandEnd

    val ripple = remember { Animatable(0f) }
    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            ripple.snapTo(0f)
            ripple.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
    }

    FluentPastelCard(tone = FluentPastelTone.PERIWINKLE, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${device.name} · $statusLabel",
                        color = c.foreground3,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = when {
                            isOnline -> s.stateOnlineTitle
                            isWaking -> s.stateWakingTitle
                            else -> s.stateWakeOneTap
                        },
                        color = c.foreground1,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Magic Packet · ×3",
                        color = c.foreground2,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(48.dp)) {
                        val p = ripple.value
                        if (p > 0.01f && p < 0.99f) {
                            drawCircle(
                                color = (if (isOnline) c.successFg else primaryBlue).copy(alpha = (1f - p) * 0.48f),
                                radius = 20.dp.toPx() + p * 10.dp.toPx(),
                                style = Stroke(width = 1.8.dp.toPx())
                            )
                        }
                    }
                    Soft3dDeviceIcon(
                        type = device.iconType,
                        size = 42.dp,
                        selected = isOnline || isWaking
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            AnimatedContent(
                targetState = Triple(isOnline, isWaking, device.id),
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "wakeCtaTransition"
            ) { (online, waking, _) ->
                if (online) {
                    FluentWin11SecondaryButton(
                        text = s.actionResendPacket,
                        icon = Icons.Rounded.PowerSettingsNew,
                        iconTint = c.brandText,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onWake()
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fluentElevation(FluentShadowLevel.SHADOW_4, 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (waking) c.brandTint else primaryBlue)
                            .fluentClickable(
                                pressedScale = 0.96f,
                                lightPressScrim = !waking
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onWake()
                            }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            tint = if (waking) c.brandText else c.foregroundOnColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (waking) s.actionWaking else s.actionWakeNow,
                            color = if (waking) c.brandText else c.foregroundOnColor,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProbePastelActionCard(
    device: WolDevice,
    nicLabel: String,
    isProbing: Boolean,
    onProbe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val probeSubtitle = when (device.probeType) {
        ProbeType.AUTO -> "${s.probeSmartPrefix} · TCP:${device.probePort}"
        ProbeType.ICMP -> s.probeIcmp
        ProbeType.TCP_PORT -> "TCP:${device.probePort}"
        ProbeType.NONE -> s.probeOff
    }

    FluentPastelCard(tone = FluentPastelTone.PEACH, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${s.probeLockedPrefix} $nicLabel · UDP:${device.port}",
                        color = c.foreground3,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (device.ipAddress.isNotBlank()) s.probeCardTitle else s.probeAutoIpTitle,
                        color = c.foreground1,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = device.ipAddress.ifBlank { probeSubtitle },
                        color = c.foreground2,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FluentIconBadge(
                    icon = Icons.Rounded.NetworkCheck,
                    size = 42.dp,
                    bg = c.brandTint,
                    fg = c.brandText,
                    loading = isProbing
                )
            }

            Spacer(Modifier.height(14.dp))

            FluentWin11SecondaryButton(
                text = if (isProbing) s.actionProbing else s.actionProbeStatus,
                icon = Icons.Rounded.Refresh,
                iconTint = c.brandText,
                loading = isProbing,
                onClick = onProbe
            )
        }
    }
}

@Composable
private fun OuterHeroPastelWakeCard(
    device: WolDevice,
    probe: DeviceProbeState,
    nicLabel: String,
    pulseKey: Int,
    isProbing: Boolean,
    onWake: () -> Unit,
    onProbe: () -> Unit
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val (statusLabel, statusColor, statusBg) = statusVisuals(probe)
    val isOnline = probe.status == OnlineStatus.ONLINE
    val isWaking = probe.status == OnlineStatus.WAKING
    val primaryBlue = c.brandEnd

    val ripple = remember { Animatable(0f) }
    LaunchedEffect(pulseKey) {
        if (pulseKey > 0) {
            ripple.snapTo(0f)
            ripple.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
    }

    FluentPastelCard(tone = FluentPastelTone.PERIWINKLE, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium))
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        color = c.foreground1,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusBg)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                        Text(statusLabel, color = statusColor, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(64.dp)) {
                        val p = ripple.value
                        if (p > 0.01f && p < 0.99f) {
                            drawCircle(
                                color = (if (isOnline) c.successFg else primaryBlue).copy(alpha = (1f - p) * 0.48f),
                                radius = 25.dp.toPx() + p * 12.dp.toPx(),
                                style = Stroke(width = 1.8.dp.toPx())
                            )
                        }
                    }
                    Soft3dDeviceIcon(
                        type = device.iconType,
                        size = 50.dp,
                        selected = isOnline || isWaking
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isOnline) {
                    FluentWin11SecondaryButton(
                        text = s.actionResendPacket,
                        icon = Icons.Rounded.PowerSettingsNew,
                        iconTint = c.brandText,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onWake()
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fluentElevation(FluentShadowLevel.SHADOW_4, 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isWaking) c.brandTint else primaryBlue)
                            .fluentClickable(
                                pressedScale = 0.96f,
                                lightPressScrim = !isWaking
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onWake()
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.PowerSettingsNew,
                            contentDescription = null,
                            tint = if (isWaking) c.brandText else c.foregroundOnColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isWaking) s.actionWaking else "${s.actionWakeNow} · $nicLabel",
                            color = if (isWaking) c.brandText else c.foregroundOnColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FluentIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = s.actionProbeStatus,
                    tint = c.foreground2,
                    size = 36.dp,
                    spinning = isProbing,
                    onClick = onProbe
                )
            }
        }
    }
}

@Composable
private fun NetworkFolderCard(
    device: WolDevice,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val probeDesc = when (device.probeType) {
        ProbeType.AUTO -> "${s.probeSmartPrefix} · TCP:${device.probePort}"
        ProbeType.ICMP -> s.probeIcmp
        ProbeType.TCP_PORT -> "TCP:${device.probePort}"
        ProbeType.NONE -> s.probeOff
    }

    FluentFolderCard(
        title = s.cardNetworkParams,
        actionIcon = Icons.Rounded.Edit,
        actionContentDescription = s.actionEdit,
        onActionClick = onEdit,
        secondaryActionIcon = Icons.Rounded.DeleteOutline,
        secondaryActionContentDescription = s.actionDelete,
        onSecondaryActionClick = onDelete,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            FolderKvRow(s.kvMac, device.macAddress)
            FolderKvRow(s.kvBroadcast, device.broadcastIp)
            FolderKvRow(
                s.kvDeviceIp,
                device.ipAddress.ifBlank { s.valueAutoDetect },
                mono = device.ipAddress.isNotBlank()
            )
            FolderKvRow(s.kvProbe, probeDesc)
        }
    }
}

@Composable
private fun RouteFolderCard(
    nicLabel: String,
    device: WolDevice,
    lastWakeResult: WakeResult?,
    onOpenNic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    FluentFolderCard(
        title = s.cardPacketRoute,
        actionIcon = Icons.Rounded.Settings,
        actionContentDescription = s.tabSettings,
        onActionClick = onOpenNic,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            FolderKvRow(s.kvNic, lastWakeResult?.interfaceUsed ?: nicLabel)
            FolderKvRow(
                s.kvStatus,
                when {
                    lastWakeResult == null -> s.valueWaitingWake
                    lastWakeResult.success -> s.valueSent3x
                    else -> s.valueSendFailed
                },
                mono = false,
                valueColor = when {
                    lastWakeResult == null -> c.foreground2
                    lastWakeResult.success -> c.successFg
                    else -> c.dangerFg
                }
            )
            FolderKvRow(s.kvPort, "UDP ${lastWakeResult?.port ?: device.port}")
            FolderKvRow(
                s.kvTarget,
                if (lastWakeResult != null && lastWakeResult.targets.isNotEmpty()) {
                    lastWakeResult.targets.first()
                } else {
                    device.broadcastIp
                }
            )
        }
    }
}

@Composable
private fun FolderKvRow(
    label: String,
    value: String,
    mono: Boolean = true,
    valueColor: Color? = null
) {
    val c = LocalFluentColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = c.foreground3, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            color = valueColor ?: c.foreground1,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.SansSerif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeviceGridCard(
    device: WolDevice,
    probe: DeviceProbeState,
    selected: Boolean,
    onSelect: () -> Unit,
    onWake: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val (statusLabel, statusColor, statusBg) = statusVisuals(probe)

    FluentCard(
        modifier = modifier,
        cornerRadius = 14.dp,
        onClick = onSelect
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Soft3dDeviceIcon(type = device.iconType, size = 40.dp, selected = selected)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(Modifier.size(5.5.dp).clip(CircleShape).background(statusColor))
                        Text(statusLabel, color = statusColor, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Column {
                    Text(device.name, color = c.foreground1, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(device.macAddress, color = c.foreground3, fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FluentButton(
                    text = s.actionWakeShort,
                    icon = Icons.Rounded.PowerSettingsNew,
                    style = FluentButtonStyle.FILLED,
                    onClick = onWake,
                    modifier = Modifier.weight(1f)
                )
                FluentIconButton(Icons.Rounded.Edit, s.actionEdit, onClick = onEdit, size = 34.dp)
                FluentIconButton(Icons.Rounded.DeleteOutline, s.actionDelete, onClick = onDelete, size = 34.dp, tint = c.foreground3)
            }
        }
    }
}

@Composable
private fun EmptyDevicesCard(
    onAdd: () -> Unit,
    onScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    FluentCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FluentBrandGlyph(size = 42.dp)
            Spacer(Modifier.height(10.dp))
            Text(s.emptyDevicesTitle, color = c.foreground1, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(s.emptyDevicesSubtitle, color = c.foreground3, fontSize = 12.5.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FluentButton(text = s.actionAddDevice, style = FluentButtonStyle.FILLED, onClick = onAdd)
                FluentButton(text = s.actionScanLan, style = FluentButtonStyle.OUTLINED, onClick = onScan)
            }
        }
    }
}
