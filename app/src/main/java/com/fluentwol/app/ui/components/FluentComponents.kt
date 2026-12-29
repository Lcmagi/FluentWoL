package com.fluentwol.app.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopMac
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.AppThemeMode
import com.fluentwol.app.model.DeviceIconType
import com.fluentwol.app.model.DeviceProbeState
import com.fluentwol.app.model.DiscoveredHost
import com.fluentwol.app.model.NetworkInterfaceInfo
import com.fluentwol.app.model.NicPreferenceMode
import com.fluentwol.app.model.OnlineStatus
import com.fluentwol.app.model.ProbeType
import com.fluentwol.app.model.WolDevice
import com.fluentwol.app.network.WolEngine
import com.fluentwol.app.ui.i18n.LocalAppStrings
import com.fluentwol.app.ui.theme.LocalFluentColors
import com.fluentwol.app.ui.theme.colorSchemeSwatch
import java.util.Locale
import java.util.UUID

fun iconForDeviceType(type: DeviceIconType): ImageVector = when (type) {
    DeviceIconType.PC -> Icons.Rounded.Computer
    DeviceIconType.NAS -> Icons.Rounded.Storage
    DeviceIconType.MAC -> Icons.Rounded.DesktopMac
    DeviceIconType.TV -> Icons.Rounded.Tv
    DeviceIconType.SERVER -> Icons.Rounded.Dns
}

fun labelForDeviceType(type: DeviceIconType): String = when (type) {
    DeviceIconType.PC -> "台式机"
    DeviceIconType.NAS -> "NAS"
    DeviceIconType.MAC -> "Mac"
    DeviceIconType.TV -> "HTPC"
    DeviceIconType.SERVER -> "服务器"
}

@Composable
fun statusVisuals(probe: DeviceProbeState): Triple<String, Color, Color> {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    return when (probe.status) {
        OnlineStatus.ONLINE -> {
            val rtt = probe.latencyMs?.let { String.format(Locale.US, " · %.1f ms", it) } ?: ""
            Triple("${s.statusOnline}$rtt", c.successFg, c.successBg)
        }
        OnlineStatus.WAKING -> Triple(s.statusWaking, c.warningFg, c.warningBg)
        OnlineStatus.STANDBY -> Triple(
            s.statusStandby,
            c.foreground2,
            c.brandTint.copy(alpha = 0.55f)
        )
        OnlineStatus.UNKNOWN -> Triple(
            s.statusAutoProbe,
            c.foreground2,
            c.brandTint.copy(alpha = 0.55f)
        )
    }
}

enum class FluentButtonStyle {
    FILLED, OUTLINED, SUBTLE
}

enum class FluentPastelTone {
    PERIWINKLE, MINT, PEACH
}

enum class FluentShadowLevel {
    SHADOW_4,   // Cards & secondary controls: 0 0 2px (0.12) + 0 2 4px (0.14)
    SHADOW_8,   // Hero cards & floating pills: 0 0 2px (0.12) + 0 4 8px (0.14)
    SHADOW_16   // Floating app shells & popovers: 0 0 2px (0.12) + 0 8 16px (0.15)
}

/**
 * Zero-flicker fluid Fluent 2 / HyperOS-grade press feedback:
 * - Critically-damped smooth spring compression (no jarring overshoot wobble)
 * - Continuously animated press tint (smooth fade-in/fade-out, never binary frame-1 flash)
 * - Defers scale & alpha reads to graphicsLayer / draw phases (zero recomposition per animation frame!)
 */
@Composable
fun Modifier.fluentClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    rippleColor: Color = LocalFluentColors.current.brandEnd,
    lightPressScrim: Boolean = false,
    onClick: () -> Unit
): Modifier {
    val isDark = LocalFluentColors.current.isDark
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 560f
        ),
        label = "fluentPressScale"
    )
    val pressAlphaState = animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (pressed) 65 else 190,
            easing = FastOutSlowInEasing
        ),
        label = "fluentPressAlpha"
    )
    val tintBase = when {
        lightPressScrim -> Color.White.copy(alpha = 0.14f)
        isDark -> Color.White.copy(alpha = 0.08f)
        else -> Color.Black.copy(alpha = 0.045f)
    }
    return this
        .graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
        }
        .drawWithContent {
            drawContent()
            val alpha = pressAlphaState.value
            if (alpha > 0.005f) {
                drawRect(color = tintBase.copy(alpha = tintBase.alpha * alpha))
            }
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Refined Fluent 2 dual-layer elevation shadow:
 * - Light mode uses airy, ultra-soft cool-tinted shadows (no muddy jet-black halos on pastel silk!)
 * - Dark mode uses crisp deep obsidian shadows paired with top-lit specular borders
 * - Caches native Paint & BlurMaskFilter per (level, isDark, tintBase, density) for zero 120Hz allocations
 */
@Composable
fun Modifier.fluentElevation(
    level: FluentShadowLevel,
    cornerRadius: Dp
): Modifier {
    val c = LocalFluentColors.current
    val isDark = c.isDark
    val density = LocalDensity.current
    val shadowBase = if (isDark) Color.Black else c.foreground1

    val (ambBlur, ambAlpha, keyBlur, keyOffY, keyAlpha) = when (level) {
        FluentShadowLevel.SHADOW_4 -> ShadowSpec(
            ambBlur = 2.dp,
            ambAlpha = if (isDark) 0.36f else 0.032f,
            keyBlur = 8.dp,
            keyOffY = 2.5.dp,
            keyAlpha = if (isDark) 0.38f else 0.052f
        )
        FluentShadowLevel.SHADOW_8 -> ShadowSpec(
            ambBlur = 2.dp,
            ambAlpha = if (isDark) 0.40f else 0.038f,
            keyBlur = 13.dp,
            keyOffY = 4.5.dp,
            keyAlpha = if (isDark) 0.42f else 0.068f
        )
        FluentShadowLevel.SHADOW_16 -> ShadowSpec(
            ambBlur = 2.5.dp,
            ambAlpha = if (isDark) 0.46f else 0.045f,
            keyBlur = 20.dp,
            keyOffY = 7.dp,
            keyAlpha = if (isDark) 0.48f else 0.085f
        )
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        val fallbackDp = when (level) {
            FluentShadowLevel.SHADOW_4 -> 3.dp
            FluentShadowLevel.SHADOW_8 -> 6.dp
            FluentShadowLevel.SHADOW_16 -> 12.dp
        }
        return this.shadow(
            elevation = fallbackDp,
            shape = RoundedCornerShape(cornerRadius),
            ambientColor = shadowBase.copy(alpha = ambAlpha),
            spotColor = shadowBase.copy(alpha = keyAlpha)
        )
    }

    val cached = remember(level, isDark, shadowBase, density) {
        val ambPx = with(density) { ambBlur.toPx() }.coerceAtLeast(1f)
        val keyPx = with(density) { keyBlur.toPx() }.coerceAtLeast(1f)
        val offY = with(density) { keyOffY.toPx() }
        val ambientPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = shadowBase.copy(alpha = ambAlpha).toArgb()
            maskFilter = BlurMaskFilter(ambPx, BlurMaskFilter.Blur.NORMAL)
        }
        val keyPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = shadowBase.copy(alpha = keyAlpha).toArgb()
            maskFilter = BlurMaskFilter(keyPx, BlurMaskFilter.Blur.NORMAL)
        }
        CachedShadowPaints(ambientPaint, keyPaint, offY)
    }

    return this.drawBehind {
        val cr = cornerRadius.toPx()
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            native.drawRoundRect(0f, 0f, size.width, size.height, cr, cr, cached.ambientPaint)
            native.drawRoundRect(0f, cached.keyOffY, size.width, size.height + cached.keyOffY, cr, cr, cached.keyPaint)
        }
    }
}

private data class CachedShadowPaints(
    val ambientPaint: AndroidPaint,
    val keyPaint: AndroidPaint,
    val keyOffY: Float
)

private data class ShadowSpec(
    val ambBlur: Dp,
    val ambAlpha: Float,
    val keyBlur: Dp,
    val keyOffY: Dp,
    val keyAlpha: Float
)

/**
 * Frameless, non-button Fluent 2 geometric brand mark (layered diagonal wave "W")
 * that harmonizes dynamically with the active color scheme.
 */
@Composable
fun FluentBrandGlyph(
    size: Dp,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val brandStart = c.brandStart
    val brandEnd = c.brandEnd
    val brandStroke = c.brandStroke

    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height

                val backPath = Path().apply {
                    moveTo(w * 0.14f, h * 0.30f)
                    lineTo(w * 0.34f, h * 0.74f)
                    lineTo(w * 0.54f, h * 0.40f)
                    lineTo(w * 0.74f, h * 0.74f)
                    lineTo(w * 0.90f, h * 0.34f)
                }
                val backBrush = Brush.linearGradient(
                    colors = listOf(brandStroke, brandStart)
                )
                val backStroke = Stroke(width = w * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)

                val frontPath = Path().apply {
                    moveTo(w * 0.12f, h * 0.28f)
                    lineTo(w * 0.31f, h * 0.72f)
                    lineTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.69f, h * 0.72f)
                    lineTo(w * 0.88f, h * 0.28f)
                }
                val frontBrush = Brush.linearGradient(
                    colors = listOf(brandEnd, brandStart, brandStroke),
                    start = Offset(0f, h),
                    end = Offset(w, 0f)
                )
                val frontStroke = Stroke(width = w * 0.135f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val dotCenter = Offset(w * 0.50f, h * 0.18f)
                val dotRadius = w * 0.068f

                onDrawBehind {
                    drawPath(path = backPath, brush = backBrush, style = backStroke, alpha = 0.40f)
                    drawPath(path = frontPath, brush = frontBrush, style = frontStroke)
                    drawCircle(color = brandStart, radius = dotRadius, center = dotCenter)
                }
            }
    )
}

/**
 * Clean, airy flat-layered Fluent 2 circular icon badge.
 */
@Composable
fun FluentIconBadge(
    icon: ImageVector,
    size: Dp,
    bg: Color,
    fg: Color,
    rim: Color = fg.copy(alpha = 0.18f),
    loading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, rim, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(size * 0.44f),
                color = fg,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(size * 0.46f)
            )
        }
    }
}

@Composable
fun FluentPowerBadge(
    size: Dp,
    online: Boolean = false,
    waking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val bg by animateColorAsState(
        targetValue = when {
            online -> if (c.isDark) c.successBg else Color(0xFFE7F6EC)
            waking -> if (c.isDark) c.warningBg else Color(0xFFFFF4E5)
            else -> if (c.isDark) c.brandTint else Color(0xFFEBF4FF)
        },
        animationSpec = tween(240),
        label = "pwrBadgeBg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            online -> c.successFg
            waking -> c.warningFg
            else -> c.brandText
        },
        animationSpec = tween(240),
        label = "pwrBadgeFg"
    )
    FluentIconBadge(
        icon = Icons.Rounded.PowerSettingsNew,
        size = size,
        bg = bg,
        fg = fg,
        loading = waking,
        modifier = modifier
    )
}

/**
 * Crisp Microsoft 365 / Windows 11 secondary white button with official Shadow4 elevation.
 */
@Composable
fun FluentWin11SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = LocalFluentColors.current.brandText,
    loading: Boolean = false
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(8.dp)
    val bg by animateColorAsState(
        targetValue = if (loading) c.brandTint.copy(alpha = 0.6f) else c.cardFloating,
        animationSpec = tween(180),
        label = "secBtnBg"
    )
    val borderColor = if (loading) c.brandStroke.copy(alpha = 0.45f) else c.cardRim
    Row(
        modifier = modifier
            .heightIn(min = 36.dp)
            .fluentElevation(FluentShadowLevel.SHADOW_4, 8.dp)
            .clip(shape)
            .background(bg)
            .border(0.5.dp, borderColor, shape)
            .fluentClickable(enabled = !loading, pressedScale = 0.95f, rippleColor = c.brandEnd, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = c.brandText,
                strokeWidth = 1.8.dp
            )
            Spacer(Modifier.width(6.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = if (loading) c.brandText else c.foreground1,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean modern Windows 11 Fluent 2 two-tone device icon tile.
 */
@Composable
fun Soft3dDeviceIcon(
    type: DeviceIconType,
    size: Dp = 50.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(size * 0.26f)
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> c.brandTint
            c.isDark -> Color(0xFF222733)
            else -> Color(0xFFFFFFFF)
        },
        animationSpec = tween(200),
        label = "devIconBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> c.brandStroke.copy(alpha = 0.65f)
            else -> c.cardRim
        },
        animationSpec = tween(200),
        label = "devIconBorder"
    )
    val accentStart = c.brandStart
    val accentEnd = c.brandEnd
    val accentStroke = c.brandStroke
    val neutralSlate = if (c.isDark) Color(0xFF7E8BA3) else Color(0xFF475569)
    val neutralMid = if (c.isDark) Color(0xFF94A3B8) else Color(0xFF94A3B8)
    val neutralLight = if (c.isDark) Color(0xFF64748B) else Color(0xFFB4C2D4)

    Box(
        modifier = modifier
            .size(size)
            .fluentElevation(FluentShadowLevel.SHADOW_4, size * 0.26f)
            .clip(shape)
            .background(bgColor)
            .border(if (selected) 1.dp else 0.5.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.60f)) {
            val w = this.size.width
            val h = this.size.height
            when (type) {
                DeviceIconType.PC -> {
                    drawRoundRect(
                        color = if (selected) accentStart else neutralMid,
                        topLeft = Offset(w * 0.30f, h * 0.80f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(h * 0.04f)
                    )
                    drawRect(
                        color = if (selected) accentStroke else neutralLight,
                        topLeft = Offset(w * 0.44f, h * 0.68f),
                        size = Size(w * 0.12f, h * 0.14f)
                    )
                    drawRoundRect(
                        color = if (selected) accentEnd else neutralSlate,
                        topLeft = Offset(w * 0.04f, h * 0.12f),
                        size = Size(w * 0.92f, h * 0.59f),
                        cornerRadius = CornerRadius(w * 0.10f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(accentStroke, accentStart, accentEnd),
                            start = Offset(w * 0.10f, h * 0.18f),
                            end = Offset(w * 0.90f, h * 0.65f)
                        ),
                        topLeft = Offset(w * 0.11f, h * 0.19f),
                        size = Size(w * 0.78f, h * 0.45f),
                        cornerRadius = CornerRadius(w * 0.04f)
                    )
                }

                DeviceIconType.NAS, DeviceIconType.SERVER -> {
                    val bayColor = if (selected) accentEnd else neutralSlate
                    drawRoundRect(
                        color = bayColor,
                        topLeft = Offset(w * 0.08f, h * 0.14f),
                        size = Size(w * 0.84f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawRoundRect(
                        color = bayColor.copy(alpha = 0.82f),
                        topLeft = Offset(w * 0.08f, h * 0.54f),
                        size = Size(w * 0.84f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.08f)
                    )
                    drawCircle(Color(0xFF34D399), radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.29f))
                    drawCircle(accentStroke, radius = w * 0.055f, center = Offset(w * 0.24f, h * 0.69f))
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(w * 0.44f, h * 0.29f),
                        end = Offset(w * 0.80f, h * 0.29f),
                        strokeWidth = h * 0.05f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(w * 0.44f, h * 0.69f),
                        end = Offset(w * 0.80f, h * 0.69f),
                        strokeWidth = h * 0.05f,
                        cap = StrokeCap.Round
                    )
                }

                DeviceIconType.MAC -> {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            if (selected) listOf(accentStroke, accentEnd)
                            else listOf(Color(0xFFD5DFEC), neutralMid)
                        ),
                        topLeft = Offset(w * 0.08f, h * 0.28f),
                        size = Size(w * 0.84f, h * 0.44f),
                        cornerRadius = CornerRadius(w * 0.14f)
                    )
                    drawRoundRect(
                        color = if (selected) Color(0xFF182234) else Color(0xFF334155),
                        topLeft = Offset(w * 0.18f, h * 0.54f),
                        size = Size(w * 0.34f, h * 0.06f),
                        cornerRadius = CornerRadius(h * 0.03f)
                    )
                    drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.78f, h * 0.57f))
                }

                DeviceIconType.TV -> {
                    drawLine(
                        color = neutralMid,
                        start = Offset(w * 0.28f, h * 0.72f),
                        end = Offset(w * 0.20f, h * 0.84f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = neutralMid,
                        start = Offset(w * 0.72f, h * 0.72f),
                        end = Offset(w * 0.80f, h * 0.84f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(accentStroke, accentEnd)),
                        topLeft = Offset(w * 0.04f, h * 0.18f),
                        size = Size(w * 0.92f, h * 0.54f),
                        cornerRadius = CornerRadius(w * 0.09f)
                    )
                }
            }
        }
    }
}

/**
 * Pure crisp Fluent 2 elevated card with official neutral Shadow8 elevation.
 * In Dark Mode uses a subtle top-lit specular border gradient for sculpted Windows 11 Mica craft.
 */
@Composable
fun FluentPastelCard(
    tone: FluentPastelTone,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val rimMod = if (c.isDark) {
        Modifier.border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.05f))
            ),
            shape = shape
        )
    } else {
        Modifier.border(0.5.dp, c.cardRim, shape)
    }
    val base = modifier
        .fluentElevation(FluentShadowLevel.SHADOW_8, cornerRadius)
        .clip(shape)
        .background(c.cardFloating)
        .then(rimMod)

    Box(
        modifier = if (onClick != null) base.fluentClickable(pressedScale = 0.97f, onClick = onClick) else base,
        content = content
    )
}

/**
 * Folder-style elevated card with official Shadow4 elevation and recessed inner table panel.
 */
@Composable
fun FluentFolderCard(
    title: String,
    modifier: Modifier = Modifier,
    actionIcon: ImageVector? = null,
    actionContentDescription: String? = null,
    onActionClick: (() -> Unit)? = null,
    secondaryActionIcon: ImageVector? = null,
    secondaryActionContentDescription: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(14.dp)
    val rimMod = if (c.isDark) {
        Modifier.border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.045f))
            ),
            shape = shape
        )
    } else {
        Modifier.border(0.5.dp, c.cardRim, shape)
    }

    Column(
        modifier = modifier
            .fluentElevation(FluentShadowLevel.SHADOW_4, 14.dp)
            .clip(shape)
            .background(c.cardFloating)
            .then(rimMod)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = c.foreground1,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (secondaryActionIcon != null && onSecondaryActionClick != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .fluentClickable(pressedScale = 0.85f, onClick = onSecondaryActionClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = secondaryActionIcon,
                            contentDescription = secondaryActionContentDescription,
                            tint = c.foreground3,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (actionIcon != null && onActionClick != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .fluentClickable(pressedScale = 0.85f, onClick = onActionClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = actionContentDescription,
                            tint = c.foreground2,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (c.isDark) c.cardSubtle else c.cardSubtle.copy(alpha = 0.78f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            content = content
        )
    }
}

/**
 * Soft pastel silk backdrop framing the crisp Fluent 2 cards.
 * Uses drawWithCache to pre-build smooth wide radial gradients without a costly full-screen 4K Gaussian blur pass.
 */
@Composable
fun FluentCanvasBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFluentColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.silkBase)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val maxDim = maxOf(w, h)
                val mintBrush = Brush.radialGradient(
                    colors = listOf(c.silkMint, c.silkMint.copy(alpha = 0f)),
                    center = Offset(w * 0.14f, h * 0.16f),
                    radius = maxDim * 0.62f
                )
                val skyBrush = Brush.radialGradient(
                    colors = listOf(c.silkSky, c.silkSky.copy(alpha = 0f)),
                    center = Offset(w * 0.55f, h * 0.24f),
                    radius = maxDim * 0.62f
                )
                val lilacBrush = Brush.radialGradient(
                    colors = listOf(c.silkLilac, c.silkLilac.copy(alpha = 0f)),
                    center = Offset(w * 0.88f, h * 0.34f),
                    radius = maxDim * 0.60f
                )
                val periBrush = Brush.radialGradient(
                    colors = listOf(c.silkPeriwinkle, c.silkPeriwinkle.copy(alpha = 0f)),
                    center = Offset(w * 0.38f, h * 0.86f),
                    radius = maxDim * 0.65f
                )
                onDrawBehind {
                    drawRect(brush = mintBrush)
                    drawRect(brush = skyBrush)
                    drawRect(brush = lilacBrush)
                    drawRect(brush = periBrush)
                    drawRect(color = c.silkVeil)
                }
            },
        content = content
    )
}

/** Compatibility alias for WidgetConfigActivity. */
@Composable
fun FluentMicaBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) = FluentCanvasBackdrop(modifier = modifier, content = content)

/**
 * Floating frosted window shell with official Fluent 2 Shadow16 neutral elevation.
 */
@Composable
fun FluentGlassWindow(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    shape: RoundedCornerShape = RoundedCornerShape(cornerRadius),
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFluentColors.current
    Box(
        modifier = modifier
            .fluentElevation(FluentShadowLevel.SHADOW_16, cornerRadius)
            .clip(shape)
            .background(c.glassPrimary)
            .border(0.75.dp, c.glassRim, shape),
        content = content
    )
}

/**
 * Pure floating Fluent 2 card with official Shadow4 elevation & Dark Mode top-lit glass rim.
 */
@Composable
fun FluentCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val rimMod = if (c.isDark) {
        Modifier.border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.045f))
            ),
            shape = shape
        )
    } else {
        Modifier.border(0.5.dp, c.cardRim, shape)
    }
    val base = modifier
        .fluentElevation(FluentShadowLevel.SHADOW_4, cornerRadius)
        .clip(shape)
        .background(c.cardFloating)
        .then(rimMod)
    Box(
        modifier = if (onClick != null) base.fluentClickable(pressedScale = 0.97f, onClick = onClick) else base,
        content = content
    )
}

/** Compatibility alias for WidgetConfigActivity. */
@Composable
fun FluentAcrylicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) = FluentCard(modifier = modifier, cornerRadius = cornerRadius, onClick = onClick, content = content)

/**
 * Airy Fluent 2 button with official Shadow4 elevation & snappy elastic tap animation.
 */
@Composable
fun FluentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: FluentButtonStyle = FluentButtonStyle.FILLED,
    enabled: Boolean = true
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(8.dp)
    val isFilled = style == FluentButtonStyle.FILLED
    val fg = when (style) {
        FluentButtonStyle.FILLED -> c.foregroundOnColor
        FluentButtonStyle.OUTLINED -> c.brandText
        FluentButtonStyle.SUBTLE -> c.foreground1
    }

    val bgMod = when (style) {
        FluentButtonStyle.FILLED -> Modifier.background(if (enabled) c.brandEnd else c.foreground3)
        FluentButtonStyle.OUTLINED, FluentButtonStyle.SUBTLE -> Modifier
            .background(c.cardFloating)
            .border(0.5.dp, c.cardRim, shape)
    }

    Row(
        modifier = modifier
            .heightIn(min = 38.dp)
            .fluentElevation(FluentShadowLevel.SHADOW_4, 8.dp)
            .clip(shape)
            .then(bgMod)
            .fluentClickable(
                enabled = enabled,
                pressedScale = 0.95f,
                rippleColor = if (isFilled) Color.White else c.brandEnd,
                lightPressScrim = isFilled,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) fg else c.foreground3,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = if (enabled) fg else c.foreground3,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean minimalist icon button with crisp elastic press & optional rotation while probing.
 */
@Composable
fun FluentIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tint: Color = LocalFluentColors.current.foreground2,
    spinning: Boolean = false
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(9.dp)
    val rotation = if (spinning) {
        val infinite = rememberInfiniteTransition(label = "iconSpin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "iconSpinAngle"
        ).value
    } else 0f

    Box(
        modifier = modifier
            .size(size)
            .fluentElevation(FluentShadowLevel.SHADOW_4, 9.dp)
            .clip(shape)
            .background(c.cardFloating)
            .border(0.5.dp, c.cardRim, shape)
            .fluentClickable(pressedScale = 0.87f, rippleColor = c.brandEnd, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (spinning) c.brandText else tint,
            modifier = Modifier
                .size(size * 0.52f)
                .rotate(rotation)
        )
    }
}

/**
 * Crisp capsule pill chip matching Microsoft 365 template pills ("建议 / 简历 / 发票").
 */
@Composable
fun FluentPillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val c = LocalFluentColors.current
    val fg by animateColorAsState(
        targetValue = if (selected) c.brandText else c.foreground2,
        animationSpec = tween(180),
        label = "chipFg"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) c.brandTint else c.cardFloating,
        animationSpec = tween(180),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) c.brandStroke.copy(alpha = 0.55f) else c.cardRim,
        animationSpec = tween(180),
        label = "chipBorder"
    )

    Row(
        modifier = modifier
            .fluentElevation(FluentShadowLevel.SHADOW_4, 999.dp)
            .clip(CircleShape)
            .background(bg)
            .border(if (selected) 1.dp else 0.5.dp, borderColor, CircleShape)
            .fluentClickable(pressedScale = 0.93f, rippleColor = c.brandEnd, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = fg,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Navigation device list item with official Shadow4 lift when selected.
 */
@Composable
fun FluentNavListItem(
    device: WolDevice,
    probe: DeviceProbeState,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(10.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) c.cardFloating else Color.Transparent,
        animationSpec = tween(180),
        label = "navRowBg"
    )
    val indicatorHeight by animateDpAsState(
        targetValue = if (selected) 16.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "navIndicator"
    )
    val (_, statusColor, statusBg) = statusVisuals(probe)
    val s = LocalAppStrings.current
    val shortLabel = when (probe.status) {
        OnlineStatus.ONLINE -> s.statusOnline
        OnlineStatus.WAKING -> s.statusWaking
        OnlineStatus.STANDBY -> s.statusStandbyShort
        OnlineStatus.UNKNOWN -> s.statusReadyShort
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (selected) Modifier.fluentElevation(FluentShadowLevel.SHADOW_4, 10.dp) else Modifier)
            .clip(shape)
            .background(bg)
            .then(if (selected) Modifier.border(0.5.dp, c.cardRim, shape) else Modifier)
            .fluentClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(indicatorHeight)
                .clip(CircleShape)
                .background(c.brandEnd)
        )
        Spacer(Modifier.width(if (selected) 8.dp else 4.dp))

        Soft3dDeviceIcon(type = device.iconType, size = 36.dp, selected = selected)

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                color = if (selected) c.foreground1 else c.foreground2,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = device.ipAddress.ifBlank { device.macAddress },
                color = c.foreground3,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(6.dp))

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(statusBg)
                .padding(horizontal = 7.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.5.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Text(
                text = shortLabel,
                color = statusColor,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Full inline LAN Scanner view embedded directly in the Right Workspace (inner screen)
 * or inline sheet (outer screen) — zero centered modal dialog!
 */
@Composable
fun LanScannerPane(
    isScanning: Boolean,
    progress: Float,
    hosts: List<DiscoveredHost>,
    error: String?,
    twoColumns: Boolean,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onPickHost: (DiscoveredHost) -> Unit,
    onBack: (() -> Unit)? = null,
    showTitle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Bar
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
                if (onBack != null) {
                    FluentIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = s.actionBack,
                        size = 34.dp,
                        onClick = onBack
                    )
                }
                Column {
                    if (showTitle) {
                        Text(
                            text = s.scannerTitle,
                            color = c.foreground1,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (isScanning) {
                            s.scannerScanning((progress * 100).toInt())
                        } else if (hosts.isNotEmpty()) {
                            s.scannerFoundCount(hosts.size)
                        } else {
                            s.scannerIdleHint
                        },
                        color = if (showTitle) c.foreground3 else c.foreground2,
                        fontSize = if (showTitle) 11.5.sp else 12.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (isScanning) {
                FluentWin11SecondaryButton(
                    text = s.actionStop,
                    icon = Icons.Rounded.Close,
                    iconTint = c.foreground2,
                    onClick = onStopScan
                )
            } else {
                FluentButton(
                    text = s.actionRescan,
                    icon = Icons.Rounded.Radar,
                    style = FluentButtonStyle.FILLED,
                    onClick = onStartScan
                )
            }
        }

        if (isScanning) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = c.brandEnd,
                trackColor = c.brandTint
            )
        }

        if (error != null) {
            FluentCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = error,
                    color = c.dangerFg,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (hosts.isEmpty() && !isScanning && error == null) {
            FluentCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluentIconBadge(
                        icon = Icons.Rounded.Radar,
                        size = 48.dp,
                        bg = c.brandTint,
                        fg = c.brandText
                    )
                    Text(s.scannerEmptyTitle, color = c.foreground1, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                    Text(s.scannerEmptySubtitle, color = c.foreground3, fontSize = 12.sp)
                }
            }
        } else if (hosts.isNotEmpty()) {
            if (twoColumns) {
                val rows = hosts.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { host ->
                                ScannerHostCard(
                                    host = host,
                                    onClick = { onPickHost(host) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    hosts.forEach { host ->
                        ScannerHostCard(
                            host = host,
                            onClick = { onPickHost(host) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerHostCard(
    host: DiscoveredHost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    FluentCard(
        modifier = modifier,
        cornerRadius = 12.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FluentIconBadge(
                icon = Icons.Rounded.Router,
                size = 38.dp,
                bg = c.brandTint,
                fg = c.brandText
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = host.hostname?.substringBefore('.') ?: host.ip,
                    color = c.foreground1,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(host.ip)
                        if (!host.mac.isNullOrBlank()) append(" · ${host.mac}")
                        else if (host.openPort != null) append(" · ${s.scannerPortPrefix} ${host.openPort}")
                    },
                    color = c.foreground3,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Rounded.Add,
                contentDescription = s.actionAdd,
                tint = c.brandText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun fluentFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalFluentColors.current.brandEnd,
    unfocusedBorderColor = LocalFluentColors.current.glassDivider,
    focusedLabelColor = LocalFluentColors.current.brandText,
    unfocusedLabelColor = LocalFluentColors.current.foreground2,
    focusedTextColor = LocalFluentColors.current.foreground1,
    unfocusedTextColor = LocalFluentColors.current.foreground1,
    cursorColor = LocalFluentColors.current.brandEnd
)

@Composable
fun DeviceEditorDialog(
    initial: WolDevice?,
    prefillHost: DiscoveredHost? = null,
    suggestedBroadcast: String? = null,
    onDismiss: () -> Unit,
    onSave: (WolDevice) -> Unit
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    var name by remember {
        mutableStateOf(
            initial?.name
                ?: prefillHost?.hostname?.substringBefore('.')
                ?: prefillHost?.ip?.let { "Host-$it" }
                ?: ""
        )
    }
    var mac by remember {
        mutableStateOf(initial?.macAddress ?: prefillHost?.mac.orEmpty())
    }
    var ip by remember {
        mutableStateOf(initial?.ipAddress ?: prefillHost?.ip.orEmpty())
    }
    var broadcast by remember {
        mutableStateOf(
            initial?.broadcastIp
                ?: suggestedBroadcast
                ?: "255.255.255.255"
        )
    }
    var portText by remember { mutableStateOf((initial?.port ?: 9).toString()) }
    var probePortText by remember {
        mutableStateOf((initial?.probePort ?: prefillHost?.openPort ?: 3389).toString())
    }
    var iconType by remember { mutableStateOf(initial?.iconType ?: DeviceIconType.PC) }
    var probeType by remember { mutableStateOf(initial?.probeType ?: ProbeType.AUTO) }
    var secureOn by remember { mutableStateOf(initial?.secureOnPassword.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onDismiss)

    // Render as an in-window full-bleed overlay inside MainScreen's root Box instead of a separate
    // Android Dialog window, guaranteeing exact statusBar/navBar/IME measurements on every OEM & cover screen.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (c.isDark) 0.62f else 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val maxDialogHeight = minOf(maxHeight, 620.dp)
            val maxDialogWidth = minOf(maxWidth, 520.dp)
            Surface(
                modifier = Modifier
                    .widthIn(max = maxDialogWidth)
                    .fillMaxWidth()
                    .heightIn(max = maxDialogHeight)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(20.dp),
                color = c.cardFloating,
                border = BorderStroke(0.5.dp, c.cardRim),
                shadowElevation = 20.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (initial == null) s.editorAddTitle else s.editorEditTitle,
                            color = c.foreground1,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = s.actionClose, tint = c.foreground2)
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = null },
                        label = { Text(s.editorNameLabel) },
                        placeholder = { Text(s.editorNamePlaceholder) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fluentFieldColors()
                    )

                    OutlinedTextField(
                        value = mac,
                        onValueChange = {
                            mac = WolEngine.formatMac(it)
                            errorMsg = null
                        },
                        label = { Text(s.editorMacLabel) },
                        placeholder = { Text("AA:BB:CC:DD:EE:FF") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fluentFieldColors()
                    )

                    OutlinedTextField(
                        value = ip,
                        onValueChange = { ip = it.trim() },
                        label = { Text(s.editorIpLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        placeholder = { Text(s.editorIpPlaceholder) },
                        supportingText = { Text(s.editorIpHint, color = c.foreground3, fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fluentFieldColors()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = broadcast,
                            onValueChange = { broadcast = it.trim() },
                            label = { Text(s.editorBroadcastLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1.5f),
                            colors = fluentFieldColors()
                        )
                        OutlinedTextField(
                            value = portText,
                            onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                            label = { Text(s.editorUdpPortLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.9f),
                            colors = fluentFieldColors()
                        )
                    }

                    Text(s.editorIconLabel, color = c.foreground2, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeviceIconType.entries.forEach { t ->
                            val active = iconType == t
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shape)
                                    .background(if (active) c.brandTint else c.cardSubtle)
                                    .border(1.dp, if (active) c.brandStroke else c.cardRim, shape)
                                    .fluentClickable(pressedScale = 0.92f) { iconType = t }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Soft3dDeviceIcon(type = t, size = 30.dp, selected = active)
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        s.deviceIconLabel(t),
                                        color = if (active) c.brandText else c.foreground2,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Text(s.editorProbeModeLabel, color = c.foreground2, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            ProbeType.AUTO to s.editorProbeSmart,
                            ProbeType.ICMP to "ICMP",
                            ProbeType.TCP_PORT to "TCP",
                            ProbeType.NONE to s.editorProbeOff
                        ).forEach { (pt, label) ->
                            FluentPillChip(
                                text = label,
                                selected = probeType == pt,
                                onClick = { probeType = pt },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (probeType == ProbeType.AUTO || probeType == ProbeType.TCP_PORT) {
                        OutlinedTextField(
                            value = probePortText,
                            onValueChange = { probePortText = it.filter(Char::isDigit).take(5) },
                            label = { Text(s.editorTcpPortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingText = { Text(s.editorTcpPortHint, color = c.foreground3, fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = fluentFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = secureOn,
                        onValueChange = { secureOn = it.trim() },
                        label = { Text(s.editorSecureOnLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingText = { Text(s.editorSecureOnHint, color = c.foreground3, fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fluentFieldColors()
                    )

                    if (errorMsg != null) {
                        Text(text = errorMsg!!, color = c.dangerFg, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(c.glassDivider)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(s.actionCancel, color = c.foreground2)
                    }
                    Spacer(Modifier.width(8.dp))
                    FluentButton(
                        text = s.actionSaveDevice,
                        style = FluentButtonStyle.FILLED,
                        onClick = {
                            if (name.isBlank()) {
                                errorMsg = s.editorErrNameBlank
                                return@FluentButton
                            }
                            runCatching { WolEngine.parseMacBytes(mac) }
                                .onFailure {
                                    errorMsg = s.editorErrMacInvalid
                                    return@FluentButton
                                }
                            val port = portText.toIntOrNull()?.coerceIn(1, 65535) ?: 9
                            val probePort = probePortText.toIntOrNull()?.coerceIn(1, 65535) ?: 3389
                            onSave(
                                WolDevice(
                                    id = initial?.id ?: UUID.randomUUID().toString(),
                                    name = name.trim(),
                                    macAddress = WolEngine.formatMac(mac),
                                    ipAddress = ip.trim(),
                                    broadcastIp = broadcast.trim().ifBlank { "255.255.255.255" },
                                    port = port,
                                    iconType = iconType,
                                    probeType = probeType,
                                    probePort = probePort,
                                    secureOnPassword = secureOn.trim()
                                )
                            )
                        }
                    )
                }
            }
        }
        }
    }
}

/**
 * Inline Fluent 2 Settings Pane embedded directly inside the Settings tab (zero modal popup).
 */
@Composable
fun SettingsPane(
    nicMode: NicPreferenceMode,
    specificInterface: String?,
    interfaces: List<NetworkInterfaceInfo>,
    themeMode: AppThemeMode,
    colorScheme: AppColorScheme,
    appLanguage: AppLanguage,
    onSelectNic: (NicPreferenceMode, String?) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectColorScheme: (AppColorScheme) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRefreshInterfaces: () -> Unit,
    showTitle: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showTitle) {
            Column {
                Text(
                    text = s.settingsTitle,
                    color = c.foreground1,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = s.settingsSubtitle,
                    color = c.foreground3,
                    fontSize = 12.sp
                )
            }
        } else {
            Text(
                text = s.settingsSubtitle,
                color = c.foreground2,
                fontSize = 12.5.sp
            )
        }

        // Card 1: Light/Dark/System Framework + Curated Color Schemes + 6-Language Switcher
        FluentCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = s.settingsThemeCardTitle,
                    color = c.foreground1,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AppThemeMode.LIGHT_MICA to s.themeLight,
                        AppThemeMode.DARK_MICA to s.themeDark,
                        AppThemeMode.SYSTEM to s.themeSystem
                    ).forEach { (mode, label) ->
                        FluentPillChip(
                            text = label,
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(c.glassDivider)
                )

                Text(
                    text = s.settingsColorSchemeTitle,
                    color = c.foreground1,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                val schemeRows = AppColorScheme.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    schemeRows.forEach { rowSchemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowSchemes.forEach { scheme ->
                                ColorSchemeOptionTile(
                                    scheme = scheme,
                                    selected = colorScheme == scheme,
                                    onClick = { onSelectColorScheme(scheme) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(c.glassDivider)
                )

                Text(
                    text = s.settingsLanguageTitle,
                    color = c.foreground1,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // System language pill on top row + 3x2 native language grid below
                    FluentPillChip(
                        text = s.languageSystem,
                        selected = appLanguage == AppLanguage.SYSTEM,
                        onClick = { onSelectLanguage(AppLanguage.SYSTEM) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    val langRows = listOf(
                        AppLanguage.ZH, AppLanguage.EN, AppLanguage.ES,
                        AppLanguage.RU, AppLanguage.FR, AppLanguage.JA
                    ).chunked(3)
                    langRows.forEach { rowLangs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowLangs.forEach { lang ->
                                FluentPillChip(
                                    text = lang.nativeLabel,
                                    selected = appLanguage == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Card 2: NIC routing strategy
        FluentCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.settingsNicStrategyTitle,
                    color = c.foreground1,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                SelectableOptionRow(
                    title = s.nicAutoWifiTitle,
                    subtitle = s.nicAutoWifiSub,
                    selected = nicMode == NicPreferenceMode.AUTO_WIFI,
                    onClick = { onSelectNic(NicPreferenceMode.AUTO_WIFI, null) }
                )
                SelectableOptionRow(
                    title = s.nicSystemDefaultTitle,
                    subtitle = s.nicSystemDefaultSub,
                    selected = nicMode == NicPreferenceMode.SYSTEM_DEFAULT,
                    onClick = { onSelectNic(NicPreferenceMode.SYSTEM_DEFAULT, null) }
                )
            }
        }

        // Card 3: Physical / Virtual NIC picker
        FluentCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.nicSpecificTitle,
                        color = c.foreground1,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    FluentWin11SecondaryButton(
                        text = s.actionRefreshNic,
                        icon = Icons.Rounded.Refresh,
                        iconTint = c.brandText,
                        onClick = onRefreshInterfaces
                    )
                }

                if (interfaces.isEmpty()) {
                    Text(
                        text = s.nicNoneDetected,
                        color = c.foreground3,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                } else {
                    interfaces.forEach { info ->
                        SelectableOptionRow(
                            title = info.displayName,
                            subtitle = buildString {
                                append("IP: ${info.ipv4}")
                                if (!info.broadcast.isNullOrBlank()) append(" · ${s.nicBroadcastLabel}: ${info.broadcast}")
                            },
                            selected = nicMode == NicPreferenceMode.SPECIFIC_INTERFACE &&
                                specificInterface == info.name,
                            leadingIcon = if (info.isWifi) Icons.Rounded.Wifi else null,
                            onClick = { onSelectNic(NicPreferenceMode.SPECIFIC_INTERFACE, info.name) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSchemeOptionTile(
    scheme: AppColorScheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalFluentColors.current
    val s = LocalAppStrings.current
    val (swatchStart, swatchEnd) = colorSchemeSwatch(scheme, c.isDark)
    val shape = RoundedCornerShape(12.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) c.brandTint else c.cardSubtle,
        animationSpec = tween(180),
        label = "schemeBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) c.brandStroke else c.cardRim,
        animationSpec = tween(180),
        label = "schemeBorder"
    )

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(if (selected) 1.dp else 0.5.dp, borderColor, shape)
            .fluentClickable(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(swatchStart, swatchEnd)))
                .border(0.75.dp, Color.White.copy(alpha = if (c.isDark) 0.30f else 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(5.5.dp)
                        .clip(CircleShape)
                        .background(
                            if (c.isDark && (scheme == AppColorScheme.SLATE_MONO || scheme == AppColorScheme.AMBER_GOLD)) {
                                Color(0xFF141820)
                            } else {
                                Color.White
                            }
                        )
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = s.colorSchemeName(scheme),
            color = if (selected) c.brandText else c.foreground2,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NicAndThemeDialog(
    nicMode: NicPreferenceMode,
    specificInterface: String?,
    interfaces: List<NetworkInterfaceInfo>,
    themeMode: AppThemeMode,
    onSelectNic: (NicPreferenceMode, String?) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onRefreshInterfaces: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalFluentColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(20.dp),
            color = c.cardFloating,
            border = BorderStroke(0.5.dp, c.cardRim),
            shadowElevation = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "网卡路由与外观",
                        color = c.foreground1,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = c.foreground2)
                    }
                }

                Text("发包网卡策略（避免误发到蜂窝网卡）", color = c.foreground2, fontSize = 12.sp, fontWeight = FontWeight.Medium)

                SelectableOptionRow(
                    title = "智能优先 Wi-Fi（推荐）",
                    subtitle = "自动绑定 wlan 网络并发向子网广播地址，防止 5G 并开时发错网卡",
                    selected = nicMode == NicPreferenceMode.AUTO_WIFI,
                    onClick = { onSelectNic(NicPreferenceMode.AUTO_WIFI, null) }
                )

                SelectableOptionRow(
                    title = "系统默认路由（远程/5G/VPN）",
                    subtitle = "适合通过公网域名 / DDNS / VPN 远程唤醒",
                    selected = nicMode == NicPreferenceMode.SYSTEM_DEFAULT,
                    onClick = { onSelectNic(NicPreferenceMode.SYSTEM_DEFAULT, null) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("指定物理/虚拟网卡", color = c.foreground2, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    TextButton(onClick = onRefreshInterfaces) {
                        Text("刷新网卡", color = c.brandText, fontSize = 12.sp)
                    }
                }

                if (interfaces.isEmpty()) {
                    Text("未检测到活跃 IPv4 网卡", color = c.foreground3, fontSize = 12.sp)
                } else {
                    interfaces.forEach { info ->
                        SelectableOptionRow(
                            title = info.displayName,
                            subtitle = buildString {
                                append("IP: ${info.ipv4}")
                                if (!info.broadcast.isNullOrBlank()) append(" · 广播: ${info.broadcast}")
                            },
                            selected = nicMode == NicPreferenceMode.SPECIFIC_INTERFACE &&
                                specificInterface == info.name,
                            leadingIcon = if (info.isWifi) Icons.Rounded.Wifi else null,
                            onClick = {
                                onSelectNic(NicPreferenceMode.SPECIFIC_INTERFACE, info.name)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("外观主题", color = c.foreground2, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        AppThemeMode.LIGHT_MICA to "浅色毛玻璃",
                        AppThemeMode.DARK_MICA to "深色极光",
                        AppThemeMode.SYSTEM to "跟随系统"
                    ).forEach { (mode, label) ->
                        FluentPillChip(
                            text = label,
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    FluentButton(
                        text = "完成",
                        style = FluentButtonStyle.FILLED,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    val c = LocalFluentColors.current
    val shape = RoundedCornerShape(10.dp)
    val bg by animateColorAsState(
        targetValue = if (selected) c.brandTint else c.cardSubtle,
        animationSpec = tween(180),
        label = "optRowBg"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(
                if (selected) 1.dp else 0.5.dp,
                if (selected) c.brandStroke else c.cardRim,
                shape
            )
            .fluentClickable(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                leadingIcon,
                contentDescription = null,
                tint = if (selected) c.brandText else c.foreground2,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = c.foreground1,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
            Text(
                subtitle,
                color = c.foreground3,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Rounded.Check,
                contentDescription = "已选中",
                tint = c.brandText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
