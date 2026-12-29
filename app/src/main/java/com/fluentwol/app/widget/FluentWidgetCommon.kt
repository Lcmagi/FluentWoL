package com.fluentwol.app.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.fluentwol.app.R
import com.fluentwol.app.data.DeviceRepository
import com.fluentwol.app.model.DeviceIconType
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.network.NetworkProbe
import com.fluentwol.app.network.WolEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

val PARAM_DEVICE_ID = ActionParameters.Key<String>("device_id")

fun widgetIconRes(type: DeviceIconType): Int = when (type) {
    DeviceIconType.PC -> R.drawable.ic_widget_pc
    DeviceIconType.NAS -> R.drawable.ic_widget_nas
    DeviceIconType.MAC -> R.drawable.ic_widget_mac
    DeviceIconType.TV -> R.drawable.ic_widget_tv
    DeviceIconType.SERVER -> R.drawable.ic_widget_nas
}

fun widgetDotRes(status: OnlineStatus): Int = when (status) {
    OnlineStatus.ONLINE -> R.drawable.widget_dot_online
    OnlineStatus.WAKING -> R.drawable.widget_dot_waking
    else -> R.drawable.widget_dot_standby
}

fun widgetPillRes(status: OnlineStatus): Int = when (status) {
    OnlineStatus.ONLINE -> R.drawable.widget_pill_online
    OnlineStatus.WAKING -> R.drawable.widget_pill_waking
    else -> R.drawable.widget_pill_standby
}

fun widgetBtnRes(status: OnlineStatus): Int = when (status) {
    OnlineStatus.ONLINE -> R.drawable.widget_btn_online
    OnlineStatus.WAKING -> R.drawable.widget_btn_waking
    else -> R.drawable.widget_btn_accent
}

fun widgetStatusText(status: OnlineStatus): String = when (status) {
    OnlineStatus.ONLINE -> "在线"
    OnlineStatus.WAKING -> "唤醒中"
    OnlineStatus.STANDBY -> "休眠"
    OnlineStatus.UNKNOWN -> "待命"
}

class WakeDeviceAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val deviceId = parameters[PARAM_DEVICE_ID]
        val device = DeviceRepository.getDeviceById(context, deviceId) ?: return
        val (nicMode, specificIface) = DeviceRepository.getNicSettings(context)

        DeviceRepository.updateDeviceStatusSnapshot(context, device.id, OnlineStatus.WAKING)
        runCatching { FluentSingleWidget().updateAll(context) }
        runCatching { FluentPanelWidget().updateAll(context) }

        val result = WolEngine.sendMagicPacket(context, device, nicMode, specificIface)

        withContext(Dispatchers.Main) {
            val msg = if (result.success) {
                "已通过 ${result.interfaceUsed} 唤醒 ${device.name}"
            } else {
                "唤醒失败：${result.errorMessage ?: "未知错误"}"
            }
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }

        if (result.success) {
            delay(2200)
            val outcome = NetworkProbe.probeDeviceWithAutoResolve(
                context = context,
                device = device,
                nicMode = nicMode,
                allowSubnetScan = device.ipAddress.isBlank()
            )
            if (!outcome.resolvedIp.isNullOrBlank()) {
                DeviceRepository.updateDeviceIpIfChanged(context, device.id, outcome.resolvedIp)
            }
            DeviceRepository.updateDeviceStatusSnapshot(context, device.id, outcome.state.status)
        } else {
            delay(1500)
            DeviceRepository.updateDeviceStatusSnapshot(context, device.id, OnlineStatus.STANDBY)
        }
        runCatching { FluentSingleWidget().updateAll(context) }
        runCatching { FluentPanelWidget().updateAll(context) }
    }
}

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val devices = DeviceRepository.getDevices(context)
        val (nicMode, _) = DeviceRepository.getNicSettings(context)
        for (device in devices) {
            val outcome = NetworkProbe.probeDeviceWithAutoResolve(
                context = context,
                device = device,
                nicMode = nicMode,
                allowSubnetScan = false
            )
            if (!outcome.resolvedIp.isNullOrBlank()) {
                DeviceRepository.updateDeviceIpIfChanged(context, device.id, outcome.resolvedIp)
            }
            DeviceRepository.updateDeviceStatusSnapshot(context, device.id, outcome.state.status)
        }
        runCatching { FluentSingleWidget().updateAll(context) }
        runCatching { FluentPanelWidget().updateAll(context) }
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "设备状态已刷新", Toast.LENGTH_SHORT).show()
        }
    }
}
