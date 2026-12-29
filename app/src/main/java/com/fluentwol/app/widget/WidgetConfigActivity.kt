package com.fluentwol.app.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.fluentwol.app.MainActivity
import com.fluentwol.app.data.DeviceRepository
import com.fluentwol.app.ui.components.FluentAcrylicCard
import com.fluentwol.app.ui.components.FluentButton
import com.fluentwol.app.ui.components.FluentButtonStyle
import com.fluentwol.app.ui.components.FluentMicaBackdrop
import com.fluentwol.app.ui.components.iconForDeviceType
import com.fluentwol.app.ui.i18n.LocalAppStrings
import com.fluentwol.app.ui.theme.FluentWoLTheme
import com.fluentwol.app.ui.theme.LocalFluentColors
import kotlinx.coroutines.launch

class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(Activity.RESULT_CANCELED)

        setContent {
            val themeMode by DeviceRepository.themeModeFlow(this)
                .collectAsState(initial = com.fluentwol.app.model.AppThemeMode.LIGHT_MICA)
            val colorScheme by DeviceRepository.colorSchemeFlow(this)
                .collectAsState(initial = com.fluentwol.app.model.AppColorScheme.FLUENT_AZURE)
            val appLanguage by DeviceRepository.appLanguageFlow(this)
                .collectAsState(initial = com.fluentwol.app.model.AppLanguage.SYSTEM)
            val devices by DeviceRepository.devicesFlow(this)
                .collectAsState(initial = DeviceRepository.defaultDevices)
            val scope = rememberCoroutineScope()

            FluentWoLTheme(themeMode = themeMode, colorScheme = colorScheme, language = appLanguage) {
                val c = LocalFluentColors.current
                val s = LocalAppStrings.current
                FluentMicaBackdrop {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    s.widgetConfigTitle,
                                    color = c.foreground1,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    s.widgetConfigSubtitle,
                                    color = c.foreground2,
                                    fontSize = 12.5.sp
                                )
                            }
                            IconButton(onClick = { finish() }) {
                                Icon(Icons.Rounded.Close, contentDescription = s.actionClose, tint = c.foreground2)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        if (devices.isEmpty()) {
                            FluentAcrylicCard(
                                cornerRadius = 16.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        s.emptyDevicesTitle,
                                        color = c.foreground1,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        s.emptyDevicesSubtitle,
                                        color = c.foreground3,
                                        fontSize = 12.5.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    FluentButton(
                                        text = s.actionAddDevice,
                                        style = FluentButtonStyle.FILLED,
                                        onClick = {
                                            startActivity(Intent(this@WidgetConfigActivity, MainActivity::class.java))
                                            finish()
                                        }
                                    )
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(devices, key = { it.id }) { device ->
                                FluentAcrylicCard(
                                    cornerRadius = 16.dp,
                                    onClick = {
                                        scope.launch {
                                            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                                DeviceRepository.bindWidgetToDevice(
                                                    this@WidgetConfigActivity,
                                                    appWidgetId,
                                                    device.id
                                                )
                                                runCatching {
                                                    val glanceId = GlanceAppWidgetManager(this@WidgetConfigActivity)
                                                        .getGlanceIdBy(appWidgetId)
                                                    FluentSingleWidget().update(this@WidgetConfigActivity, glanceId)
                                                }
                                                val result = Intent().putExtra(
                                                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                                                    appWidgetId
                                                )
                                                setResult(Activity.RESULT_OK, result)
                                            }
                                            finish()
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(c.brandTint),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                iconForDeviceType(device.iconType),
                                                contentDescription = null,
                                                tint = c.brandText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                device.name,
                                                color = c.foreground1,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                device.macAddress,
                                                color = c.foreground3,
                                                fontSize = 12.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }
        }
    }
}
