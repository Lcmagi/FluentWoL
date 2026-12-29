package com.fluentwol.app.widget

import android.appwidget.AppWidgetManager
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
import androidx.glance.appwidget.GlanceAppWidgetManager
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FluentSingleWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = runCatching {
            GlanceAppWidgetManager(context).getAppWidgetId(id)
        }.getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)

        val boundDeviceId = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            DeviceRepository.getWidgetDeviceId(context, appWidgetId)
        } else null

        val device = DeviceRepository.getDeviceById(context, boundDeviceId)
        val status = if (device != null) {
            DeviceRepository.getStatusSnapshot(context)[device.id] ?: OnlineStatus.UNKNOWN
        } else {
            OnlineStatus.UNKNOWN
        }

        val strings = appStringsFor(DeviceRepository.getAppLanguage(context))

        provideContent {
            SingleWidgetContent(device = device, status = status, s = strings)
        }
    }
}

class FluentSingleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FluentSingleWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val pending = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                appWidgetIds.forEach { DeviceRepository.removeWidgetBinding(appCtx, it) }
            } finally {
                pending.finish()
            }
        }
    }
}

@Composable
private fun SingleWidgetContent(device: WolDevice?, status: OnlineStatus, s: AppStrings) {
    val size = LocalSize.current
    val textPrimary = ColorProvider(Color(0xFF1A2742))
    val textSecondary = ColorProvider(Color(0xFF566887))
    val onAccent = ColorProvider(
        if (status == OnlineStatus.ONLINE) Color(0xFF0067C0) else Color(0xFFFFFFFF)
    )
    val accentTint = ColorProvider(Color(0xFF0078D4))
    val statusTextColor = ColorProvider(
        when (status) {
            OnlineStatus.ONLINE -> Color(0xFF0F7B45)
            OnlineStatus.WAKING -> Color(0xFFC8640A)
            else -> Color(0xFF566887)
        }
    )
    val statusLabel = when (status) {
        OnlineStatus.ONLINE -> s.statusOnline
        OnlineStatus.WAKING -> s.statusWaking
        OnlineStatus.STANDBY -> s.statusStandbyShort
        OnlineStatus.UNKNOWN -> s.statusReadyShort
    }

    if (device == null) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_bg_fluent))
                .clickable(actionStartActivity<MainActivity>())
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = s.widgetEmptyTapAdd,
                style = TextStyle(color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            )
        }
        return
    }

    val wakeAction = actionRunCallback<WakeDeviceAction>(
        actionParametersOf(PARAM_DEVICE_ID to device.id)
    )

    when {
        // 1x1 Mini Square Layout
        size.width < 115.dp && size.height < 115.dp -> {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_bg_fluent))
                    .clickable(wakeAction)
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Image(
                        provider = ImageProvider(widgetDotRes(status)),
                        contentDescription = null,
                        modifier = GlanceModifier.size(7.dp)
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .size(38.dp)
                        .background(ImageProvider(widgetBtnRes(status))),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_power),
                        contentDescription = "唤醒",
                        colorFilter = ColorFilter.tint(onAccent),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }
                Spacer(GlanceModifier.height(5.dp))
                Text(
                    text = device.name,
                    maxLines = 1,
                    style = TextStyle(
                        color = textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Wide Bar Layout (4x1 / 3x1)
        size.width >= 180.dp && size.height < 105.dp -> {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_bg_fluent))
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(38.dp)
                        .background(ImageProvider(R.drawable.widget_tile_fluent)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(widgetIconRes(device.iconType)),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(accentTint),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }
                Spacer(GlanceModifier.width(12.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = device.name,
                            maxLines = 1,
                            style = TextStyle(
                                color = textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.width(6.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(ImageProvider(widgetPillRes(status)))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                style = TextStyle(color = statusTextColor, fontSize = 10.sp)
                            )
                        }
                    }
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = device.ipAddress.ifBlank { device.macAddress },
                        maxLines = 1,
                        style = TextStyle(color = textSecondary, fontSize = 11.sp)
                    )
                }
                Spacer(GlanceModifier.width(10.dp))
                Box(
                    modifier = GlanceModifier
                        .size(40.dp)
                        .background(ImageProvider(widgetBtnRes(status)))
                        .clickable(wakeAction),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_power),
                        contentDescription = "唤醒 ${device.name}",
                        colorFilter = ColorFilter.tint(onAccent),
                        modifier = GlanceModifier.size(20.dp)
                    )
                }
            }
        }

        // Compact 2x1 Horizontal Layout
        size.height < 105.dp -> {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_bg_fluent))
                    .clickable(wakeAction)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = device.name,
                        maxLines = 1,
                        style = TextStyle(
                            color = textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = statusLabel,
                        maxLines = 1,
                        style = TextStyle(color = statusTextColor, fontSize = 11.sp)
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .size(34.dp)
                        .background(ImageProvider(widgetBtnRes(status))),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_power),
                        contentDescription = "唤醒",
                        colorFilter = ColorFilter.tint(onAccent),
                        modifier = GlanceModifier.size(18.dp)
                    )
                }
            }
        }

        // 2x2+ Square / Large Fluent Card
        else -> {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_bg_fluent))
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(34.dp)
                            .background(ImageProvider(R.drawable.widget_tile_fluent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(widgetIconRes(device.iconType)),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(accentTint),
                            modifier = GlanceModifier.size(18.dp)
                        )
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    Row(
                        modifier = GlanceModifier
                            .background(ImageProvider(widgetPillRes(status)))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(widgetDotRes(status)),
                            contentDescription = null,
                            modifier = GlanceModifier.size(6.dp)
                        )
                        Spacer(GlanceModifier.width(4.dp))
                        Text(
                            text = statusLabel,
                            style = TextStyle(color = statusTextColor, fontSize = 10.sp)
                        )
                    }
                }

                Spacer(GlanceModifier.defaultWeight())

                Text(
                    text = device.name,
                    maxLines = 1,
                    style = TextStyle(
                        color = textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = device.ipAddress.ifBlank { "UDP:${device.port}" },
                    maxLines = 1,
                    style = TextStyle(color = textSecondary, fontSize = 11.sp)
                )

                Spacer(GlanceModifier.height(10.dp))

                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(ImageProvider(widgetBtnRes(status)))
                        .clickable(wakeAction),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_power),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(onAccent),
                        modifier = GlanceModifier.size(15.dp)
                    )
                    Spacer(GlanceModifier.width(6.dp))
                    Text(
                        text = when (status) {
                            OnlineStatus.ONLINE -> s.actionResendPacket
                            OnlineStatus.WAKING -> s.actionWaking
                            else -> s.actionWakeNow
                        },
                        maxLines = 1,
                        style = TextStyle(
                            color = onAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
