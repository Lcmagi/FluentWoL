package com.fluentwol.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.fluentwol.app.MainActivity
import com.fluentwol.app.R
import com.fluentwol.app.data.DeviceRepository
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.WolDevice
import com.fluentwol.app.ui.i18n.AppStrings
import com.fluentwol.app.ui.i18n.appStringsFor

class FluentPanelWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val devices = DeviceRepository.getDevices(context)
        val statusMap = DeviceRepository.getStatusSnapshot(context)
        val strings = appStringsFor(DeviceRepository.getAppLanguage(context))
        provideContent {
            PanelWidgetContent(devices = devices, statusMap = statusMap, s = strings)
        }
    }
}

class FluentPanelWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FluentPanelWidget()
}

@Composable
private fun PanelWidgetContent(
    devices: List<WolDevice>,
    statusMap: Map<String, OnlineStatus>,
    s: AppStrings
) {
    val size = LocalSize.current
    val textPrimary = ColorProvider(Color(0xFF1A2742))
    val textSecondary = ColorProvider(Color(0xFF566887))
    val accentColor = ColorProvider(Color(0xFF0078D4))

    // Responsive grid dimensions tailored for wide-foldable & compact launchers
    val columns = when {
        size.width >= 360.dp -> 3
        size.width >= 180.dp -> 2
        else -> 1
    }
    val rows = when {
        size.height >= 210.dp -> 3
        size.height >= 120.dp -> 2
        else -> 1
    }
    val maxSlots = columns * rows
    val visibleDevices = devices.take(maxSlots)
    val onlineCount = devices.count { statusMap[it.id] == OnlineStatus.ONLINE }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.widget_bg_fluent))
            .padding(12.dp)
    ) {
        // Header Row
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FluentWoL",
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = s.widgetOnlineCount(onlineCount, devices.size),
                style = TextStyle(
                    color = textSecondary,
                    fontSize = 11.sp
                )
            )
            Spacer(GlanceModifier.defaultWeight())
            Box(
                modifier = GlanceModifier
                    .size(26.dp)
                    .background(ImageProvider(R.drawable.widget_tile_fluent))
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_refresh),
                    contentDescription = "刷新",
                    colorFilter = ColorFilter.tint(accentColor),
                    modifier = GlanceModifier.size(14.dp)
                )
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        if (visibleDevices.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = s.widgetEmptyTapAdd,
                    style = TextStyle(color = textSecondary, fontSize = 12.sp)
                )
            }
        } else {
            val chunked = visibleDevices.chunked(columns)
            Column(modifier = GlanceModifier.fillMaxSize()) {
                chunked.forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight()
                    ) {
                        rowItems.forEachIndexed { colIndex, device ->
                            val status = statusMap[device.id] ?: OnlineStatus.UNKNOWN
                            PanelDeviceTile(
                                device = device,
                                status = status,
                                s = s,
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .fillMaxSize()
                            )
                            if (colIndex < columns - 1) {
                                Spacer(GlanceModifier.width(8.dp))
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(GlanceModifier.defaultWeight())
                        }
                    }
                    if (rowIndex < chunked.size - 1) {
                        Spacer(GlanceModifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelDeviceTile(
    device: WolDevice,
    status: OnlineStatus,
    s: AppStrings,
    modifier: GlanceModifier = GlanceModifier
) {
    val tileBg = when (status) {
        OnlineStatus.ONLINE -> R.drawable.widget_tile_online
        OnlineStatus.WAKING -> R.drawable.widget_tile_waking
        else -> R.drawable.widget_tile_fluent
    }
    val statusColor = ColorProvider(
        when (status) {
            OnlineStatus.ONLINE -> Color(0xFF0F7B45)
            OnlineStatus.WAKING -> Color(0xFFC8640A)
            else -> Color(0xFF566887)
        }
    )
    val powerTint = ColorProvider(
        when (status) {
            OnlineStatus.ONLINE -> Color(0xFF0F7B45)
            OnlineStatus.WAKING -> Color(0xFFC8640A)
            else -> Color(0xFF0078D4)
        }
    )
    val textPrimary = ColorProvider(Color(0xFF1A2742))

    Row(
        modifier = modifier
            .background(ImageProvider(tileBg))
            .clickable(
                actionRunCallback<WakeDeviceAction>(
                    actionParametersOf(PARAM_DEVICE_ID to device.id)
                )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(widgetIconRes(device.iconType)),
            contentDescription = null,
            colorFilter = ColorFilter.tint(statusColor),
            modifier = GlanceModifier.size(18.dp)
        )
        Spacer(GlanceModifier.width(8.dp))
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = device.name,
                maxLines = 1,
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = when (status) {
                    OnlineStatus.ONLINE -> s.statusOnline
                    OnlineStatus.WAKING -> s.statusWaking
                    OnlineStatus.STANDBY -> s.statusStandbyShort
                    OnlineStatus.UNKNOWN -> s.statusReadyShort
                },
                maxLines = 1,
                style = TextStyle(
                    color = statusColor,
                    fontSize = 10.sp
                )
            )
        }
        Image(
            provider = ImageProvider(R.drawable.ic_widget_power),
            contentDescription = "唤醒",
            colorFilter = ColorFilter.tint(powerTint),
            modifier = GlanceModifier.size(16.dp)
        )
    }
}
