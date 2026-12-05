package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LauncherLanguage
import com.example.ui.theme.PureWhite
import kotlin.math.min

/**
 * Frosted glowing capsule pill for the top-left greeting badge (`BONJOUR`, `GOOD MORNING`, etc.).
 */
@Composable
fun OrbitGreetingPill(
    text: String,
    surfaceHex: Long,
    glassAlpha: Float,
    accent: Color,
    enhancedContrast: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    rimColor: Color = accent,
) {
    val barHeight = if (isCompact) 36.dp else 42.dp
    Surface(
        shape = RoundedCornerShape(50),
        color = if (glassAlpha <= 0.01f) Color.Transparent else Color(surfaceHex).copy(alpha = glassAlpha.coerceIn(0.02f, 0.95f)),
        border = BorderStroke(1.2.dp, rimColor.copy(alpha = if (glassAlpha <= 0.01f) 0.52f else 0.72f)),
        shadowElevation = if (glassAlpha < 0.08f) 0.dp else 4.dp,
        modifier = modifier.height(barHeight),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = if (isCompact) 14.dp else 18.dp),
        ) {
            ContrastText(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    letterSpacing = 1.4.sp,
                    fontSize = if (isCompact) 11.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                enhancedContrast = enhancedContrast,
                color = PureWhite,
            )
        }
    }
}

/**
 * Matching circular frosted glass language switcher button (`FR` / `EN` / `ع`) right beside the greeting pill.
 */
@Composable
fun OrbitLanguageCycleButton(
    language: LauncherLanguage,
    surfaceHex: Long,
    glassAlpha: Float,
    accent: Color,
    contentDescription: String,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rimColor: Color = accent,
    circleSize: Dp = 48.dp,
) {
    TvFocusableSurface(
        onClick = onClick,
        accentColor = rimColor,
        shape = CircleShape,
        baseColor = if (glassAlpha <= 0.01f) {
            Color.Transparent
        } else {
            Color(surfaceHex).copy(alpha = (glassAlpha + 0.08f).coerceIn(0.04f, 0.92f))
        },
        focusedColor = rimColor.copy(alpha = 0.48f),
        baseBorderColor = rimColor.copy(alpha = 0.72f),
        modifier = modifier
            .size(circleSize)
            .semantics { this.contentDescription = contentDescription }
            .testTag("home_language_cycle_button"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Text(
                text = language.circleCode,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 11.sp else 12.5.sp,
                ),
                color = PureWhite,
                maxLines = 1,
            )
        }
    }
}

/**
 * Concentric glowing orbital rings arching behind the center Clock, curving gracefully
 * between the Prayer (`ADANE`) and Weather (`Meteo`) cards and cradling the All Apps circle above the dock.
 */
@Composable
fun ConcentricOrbitBackdrop(
    accent: Color,
    surfaceColor: Color,
    glassAlpha: Float,
    modifier: Modifier = Modifier,
    rimColor: Color = accent,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val cx = w * 0.5f
        val cy = h * 0.62f
        val baseR = min(w * 0.30f, h * 0.66f).coerceAtLeast(80f)

        val outerR = baseR * 1.12f
        val middleR = baseR * 0.80f
        val innerR = baseR * 0.56f

        val fillScale = glassAlpha.coerceIn(0f, 0.95f)

        // Outer ambient atmospheric glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    rimColor.copy(alpha = 0.22f * fillScale),
                    surfaceColor.copy(alpha = 0.14f * fillScale),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = outerR * 1.15f,
            ),
            radius = outerR * 1.15f,
            center = Offset(cx, cy),
        )

        // Outer orbit ring stroke
        drawCircle(
            color = rimColor.copy(alpha = 0.24f),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 4.dp.toPx()),
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.55f),
                    rimColor.copy(alpha = 0.45f),
                    accent.copy(alpha = 0.10f),
                ),
                startY = cy - outerR,
                endY = cy + outerR * 0.4f,
            ),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Middle translucent orb disc + bright rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    surfaceColor.copy(alpha = 0.36f * fillScale),
                    surfaceColor.copy(alpha = 0.18f * fillScale),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = middleR,
            ),
            radius = middleR,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = rimColor.copy(alpha = 0.30f),
            radius = middleR,
            center = Offset(cx, cy),
            style = Stroke(width = 5.dp.toPx()),
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.85f),
                    rimColor.copy(alpha = 0.76f),
                    accent.copy(alpha = 0.18f),
                ),
                startY = cy - middleR,
                endY = cy + middleR * 0.5f,
            ),
            radius = middleR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx()),
        )

        // Inner core tinted circle cradling the All Apps circular icon
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    surfaceColor.copy(alpha = 0.64f * fillScale),
                    surfaceColor.copy(alpha = 0.40f * fillScale),
                ),
                center = Offset(cx, cy),
                radius = innerR,
            ),
            radius = innerR,
            center = Offset(cx, cy),
        )
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.65f),
                    rimColor.copy(alpha = 0.52f),
                    accent.copy(alpha = 0.14f),
                ),
                startY = cy - innerR,
                endY = cy + innerR * 0.4f,
            ),
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.3.dp.toPx()),
        )
    }
}

/**
 * Prayer ("ADANE") frosted card silhouette: upper edge reaches toward the central clock,
 * while its lower-right shoulder curves smoothly inward around the concentric orbit ring.
 */
fun buildOrbitPrayerCardPath(
    size: Size,
    cornerRadiusPx: Float,
    cutoutDepthPx: Float,
): Path {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return Path()

    val r = cornerRadiusPx.coerceIn(6f, min(w, h) * 0.22f)
    val notch = cutoutDepthPx.coerceIn(0f, w * 0.22f)
    val stepYTop = h * 0.30f
    val stepYBot = h * 0.64f
    val rightBottomX = w - notch

    return Path().apply {
        moveTo(r, 0f)
        lineTo(w - r, 0f)
        quadraticTo(w, 0f, w, r)
        lineTo(w, stepYTop)
        cubicTo(
            w,
            stepYTop + (stepYBot - stepYTop) * 0.45f,
            rightBottomX,
            stepYTop + (stepYBot - stepYTop) * 0.55f,
            rightBottomX,
            stepYBot,
        )
        lineTo(rightBottomX, h - r)
        quadraticTo(rightBottomX, h, rightBottomX - r, h)
        lineTo(r, h)
        quadraticTo(0f, h, 0f, h - r)
        lineTo(0f, r)
        quadraticTo(0f, 0f, r, 0f)
        close()
    }
}

/**
 * Weather ("Meteo") frosted card silhouette: exact mirror image of the Prayer ("ADANE") card,
 * keeping top edges strictly symmetrical on both sides of the central Clock while its lower-left
 * shoulder curves gracefully inward around the concentric orbit ring.
 */
fun buildOrbitWeatherCardPath(
    size: Size,
    cornerRadiusPx: Float,
    cutoutDepthPx: Float,
): Path {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return Path()

    val r = cornerRadiusPx.coerceIn(6f, min(w, h) * 0.22f)
    val notch = cutoutDepthPx.coerceIn(0f, w * 0.22f)
    val stepYTop = h * 0.30f
    val stepYBot = h * 0.64f
    val leftBottomX = notch

    return Path().apply {
        moveTo(r, 0f)
        lineTo(w - r, 0f)
        quadraticTo(w, 0f, w, r)
        lineTo(w, h - r)
        quadraticTo(w, h, w - r, h)
        lineTo(leftBottomX + r, h)
        quadraticTo(leftBottomX, h, leftBottomX, h - r)
        lineTo(leftBottomX, stepYBot)
        cubicTo(
            leftBottomX,
            stepYTop + (stepYBot - stepYTop) * 0.55f,
            0f,
            stepYTop + (stepYBot - stepYTop) * 0.45f,
            0f,
            stepYTop,
        )
        lineTo(0f, r)
        quadraticTo(0f, 0f, r, 0f)
        close()
    }
}

/**
 * Focusable futuristic glass container rendered along a custom contour path (for `ADANE` and `Meteo` panels).
 */
@Composable
fun OrbitContouredCardSurface(
    onClick: () -> Unit,
    accentColor: Color,
    surfaceColor: Color,
    glassAlpha: Float,
    cutoutDepth: Dp,
    cornerRadius: Dp,
    isLeftPrayerShape: Boolean,
    modifier: Modifier = Modifier,
    rimAccentColor: Color = accentColor,
    content: @Composable (isFocused: Boolean) -> Unit,
) {
    val tvFocusEnabled = LocalTvFocusEnabled.current
    val navSoundEnabled = LocalNavigationSoundEnabled.current
    val context = LocalContext.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val clickInteractionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val highlighted = isFocused || isHovered
    var wasFocused by remember { mutableStateOf(false) }
    var confirmKeyDownReceived by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (!wasFocused && isFocused && tvFocusEnabled) {
            FocusSoundPlayer.playFocusMove(context, view, navSoundEnabled)
        }
        if (!isFocused) {
            confirmKeyDownReceived = false
        }
        wasFocused = isFocused
    }

    val scale by animateFloatAsState(
        targetValue = if (highlighted) 1.024f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh),
        label = "orbitCardScale",
    )
    val rimColor by animateColorAsState(
        targetValue = if (highlighted) PureWhite else rimAccentColor.copy(alpha = 0.88f),
        animationSpec = tween(durationMillis = 100),
        label = "orbitCardRim",
    )

    val density = LocalDensity.current
    val rPx = with(density) { cornerRadius.toPx() }
    val notchPx = with(density) { cutoutDepth.toPx() }
    val effectiveAlpha = glassAlpha.coerceIn(0f, 0.95f)

    val clipShape = remember(rPx, notchPx, isLeftPrayerShape) {
        GenericShape { size, _ ->
            val path = if (isLeftPrayerShape) {
                buildOrbitPrayerCardPath(size, rPx, notchPx)
            } else {
                buildOrbitWeatherCardPath(size, rPx, notchPx)
            }
            addPath(path)
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(clipShape)
            .drawWithContent {
                val path = if (isLeftPrayerShape) {
                    buildOrbitPrayerCardPath(size, rPx, notchPx)
                } else {
                    buildOrbitWeatherCardPath(size, rPx, notchPx)
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = if (highlighted) {
                            listOf(
                                rimAccentColor.copy(alpha = 0.36f),
                                surfaceColor.copy(alpha = (effectiveAlpha + 0.16f).coerceIn(0.24f, 0.94f)),
                            )
                        } else if (effectiveAlpha <= 0.01f) {
                            listOf(
                                Color.Transparent,
                                Color.Transparent,
                            )
                        } else {
                            listOf(
                                surfaceColor.copy(alpha = (effectiveAlpha + 0.06f).coerceIn(0.02f, 0.95f)),
                                surfaceColor.copy(alpha = effectiveAlpha.coerceIn(0.02f, 0.95f)),
                            )
                        }
                    ),
                )
                drawPath(
                    path = path,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rimAccentColor.copy(
                                alpha = when {
                                    highlighted -> 0.24f
                                    effectiveAlpha <= 0.01f -> 0.03f
                                    else -> (0.14f * (effectiveAlpha + 0.25f).coerceAtMost(1f))
                                }
                            ),
                            Color.Transparent,
                        ),
                        center = Offset(if (isLeftPrayerShape) size.width else 0f, size.height * 0.5f),
                        radius = size.maxDimension * 0.72f,
                    ),
                )
                drawContent()
                // Soft outer metallic/neon halo + crisp double-tone rim stroke
                drawPath(
                    path = path,
                    color = rimAccentColor.copy(alpha = if (highlighted) 0.48f else 0.28f),
                    style = Stroke(width = if (highlighted) 6.dp.toPx() else 3.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = if (highlighted) 0.96f else 0.76f),
                            rimColor,
                            accentColor.copy(alpha = 0.62f),
                        ),
                    ),
                    style = Stroke(width = if (highlighted) 2.4.dp.toPx() else 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
            .onKeyEvent { keyEvent ->
                val isConfirmKey = keyEvent.key == Key.DirectionCenter ||
                    keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter
                if (tvFocusEnabled && isConfirmKey) {
                    when (keyEvent.type) {
                        KeyEventType.KeyDown -> {
                            if (keyEvent.nativeKeyEvent.repeatCount == 0) {
                                confirmKeyDownReceived = true
                            }
                            true
                        }
                        KeyEventType.KeyUp -> {
                            val shouldClick = confirmKeyDownReceived
                            confirmKeyDownReceived = false
                            if (shouldClick) {
                                onClick()
                            }
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusProperties { canFocus = tvFocusEnabled }
            .focusable(enabled = tvFocusEnabled, interactionSource = interactionSource)
            .focusProperties { canFocus = false }
            .clickable(
                enabled = tvFocusEnabled,
                interactionSource = clickInteractionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        content(highlighted)
    }
}

/**
 * Futuristic rounded-rectangle App Library badge framed by a glowing electric-cyan border,
 * subtle dot-matrix texture, inner cyan ring cradling a 3x3 crimson grid, left/right white dots,
 * and upright curved top & bottom labels.
 */
@Composable
fun OrbitAllAppsButton(
    label: String,
    ringLabel: String = "TOUTES LES APPLICATIONS",
    surfaceHex: Long,
    glassAlpha: Float,
    accent: Color,
    buttonSize: Dp = 114.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val ringText = remember(ringLabel) { ringLabel.trim() }
    val hasArabicChars = remember(ringText) {
        ringText.any { it in '\u0600'..'\u06FF' }
    }
    val ringBoldTypeface = remember { Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
    val whitePaint = remember(ringBoldTypeface, hasArabicChars) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = PureWhite.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = ringBoldTypeface
            letterSpacing = if (hasArabicChars) 0f else 0.055f
        }
    }
    val shadowPaint = remember(ringBoldTypeface, hasArabicChars) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFF010618).copy(alpha = 0.85f).toArgb()
            textAlign = Paint.Align.CENTER
            typeface = ringBoldTypeface
            letterSpacing = if (hasArabicChars) 0f else 0.055f
        }
    }
    val topArcPath = remember { android.graphics.Path() }
    val bottomArcPath = remember { android.graphics.Path() }
    val arcRect = remember { android.graphics.RectF() }

    val badgeHeight = buttonSize
    val badgeWidth = buttonSize * 1.44f
    val cornerRadius = (badgeHeight * 0.20f).coerceIn(10.dp, 24.dp)
    val badgeShape = RoundedCornerShape(cornerRadius)
    val glowCyan = Color(0xFF00B4FF)
    val brightCyan = Color(0xFF7DD3FC)

    TvFocusableSurface(
        onClick = onClick,
        accentColor = glowCyan,
        shape = badgeShape,
        baseColor = Color(surfaceHex).copy(alpha = (glassAlpha * 0.28f).coerceIn(0.14f, 0.36f)),
        focusedColor = Color(surfaceHex).copy(alpha = (glassAlpha + 0.16f).coerceIn(0.28f, 0.56f)),
        baseBorderColor = glowCyan.copy(alpha = 0.72f),
        modifier = modifier
            .size(width = badgeWidth, height = badgeHeight)
            .semantics { this.contentDescription = label }
            .testTag("home_all_apps_button"),
    ) { isFocused ->
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val cx = w / 2f
            val cy = h / 2f
            val crPx = cornerRadius.toPx().coerceAtMost(h * 0.4f)
            val cardCorner = CornerRadius(crPx, crPx)

            // 1. Deep midnight-blue metallic glass fill
            val fillAlpha = (glassAlpha + 0.38f).coerceIn(0.86f, 0.98f)
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isFocused) Color(0xFF0A3278) else Color(0xFF072359),
                        if (isFocused) Color(0xFF051C4C) else Color(0xFF031238),
                        Color(0xFF010A22),
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.65f,
                ),
                cornerRadius = cardCorner,
                alpha = fillAlpha,
            )

            // 2. Subtle cyan dot-matrix tech texture inside the badge wings
            val dotCols = 22
            val dotRows = 14
            val stepX = w / (dotCols + 1)
            val stepY = h / (dotRows + 1)
            val dotMatrixRadius = (h * 0.011f).coerceIn(0.75f, 1.8f)
            for (r in 1..dotRows) {
                val py = r * stepY
                for (c in 1..dotCols) {
                    val px = c * stepX
                    val dx = (px - cx) / (w * 0.5f)
                    val dy = (py - cy) / (h * 0.5f)
                    val radialDist = kotlin.math.sqrt(dx * dx + dy * dy)
                    if (radialDist in 0.25f..0.95f) {
                        val edgeFade = (1f - kotlin.math.abs(radialDist - 0.60f) * 1.4f).coerceIn(0f, 1f)
                        if (edgeFade > 0.1f) {
                            drawCircle(
                                color = Color(0xFF1E90FF).copy(alpha = 0.24f * edgeFade),
                                radius = dotMatrixRadius,
                                center = Offset(px, py),
                            )
                        }
                    }
                }
            }

            // 3. Outer glowing electric-cyan rounded border + top/bottom specular flares
            drawRoundRect(
                color = glowCyan.copy(alpha = if (isFocused) 0.48f else 0.28f),
                cornerRadius = cardCorner,
                style = Stroke(width = (h * 0.045f).coerceIn(2.2.dp.toPx(), 5.5.dp.toPx())),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isFocused) PureWhite else brightCyan,
                        glowCyan,
                        if (isFocused) PureWhite else brightCyan,
                    )
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size((w - 2.dp.toPx()).coerceAtLeast(1f), (h - 2.dp.toPx()).coerceAtLeast(1f)),
                cornerRadius = CornerRadius((crPx - 1.dp.toPx()).coerceAtLeast(2f), (crPx - 1.dp.toPx()).coerceAtLeast(2f)),
                style = Stroke(width = (h * 0.018f).coerceIn(1.2.dp.toPx(), 2.4.dp.toPx())),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(brightCyan.copy(alpha = if (isFocused) 0.72f else 0.45f), Color.Transparent),
                    center = Offset(cx, 1.dp.toPx()),
                    radius = w * 0.22f,
                ),
                radius = w * 0.22f,
                center = Offset(cx, 1.dp.toPx()),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(brightCyan.copy(alpha = if (isFocused) 0.62f else 0.38f), Color.Transparent),
                    center = Offset(cx, h - 1.dp.toPx()),
                    radius = w * 0.20f,
                ),
                radius = w * 0.20f,
                center = Offset(cx, h - 1.dp.toPx()),
            )

            // 4. Inner concentric glowing cyan circular medallion
            val innerR = h * 0.285f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowCyan.copy(alpha = if (isFocused) 0.44f else 0.26f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = innerR * 1.28f,
                ),
                radius = innerR * 1.28f,
                center = Offset(cx, cy),
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF061B4A),
                        Color(0xFF031033),
                        Color(0xFF020B24),
                    ),
                    startY = cy - innerR,
                    endY = cy + innerR,
                ),
                radius = innerR,
                center = Offset(cx, cy),
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isFocused) PureWhite else brightCyan,
                        glowCyan,
                        Color(0xFF0284C7),
                    ),
                    startY = cy - innerR,
                    endY = cy + innerR,
                ),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = (h * 0.017f).coerceIn(1.2.dp.toPx(), 2.2.dp.toPx())),
            )

            // 5. Centered 3x3 vibrant crimson-red rounded squares
            val gridSpan = innerR * 1.06f
            val gap = gridSpan * 0.14f
            val cell = (gridSpan - gap * 2f) / 3f
            val startX = cx - gridSpan / 2f
            val startY = cy - gridSpan / 2f
            val cr = CornerRadius(cell * 0.24f, cell * 0.24f)
            val glowPad = cell * 0.16f

            for (row in 0..2) {
                for (col in 0..2) {
                    val left = startX + col * (cell + gap)
                    val top = startY + row * (cell + gap)
                    val tileCenter = Offset(left + cell / 2f, top + cell / 2f)

                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF1E38).copy(alpha = if (isFocused) 0.55f else 0.34f),
                                Color.Transparent,
                            ),
                            center = tileCenter,
                            radius = cell * 0.92f,
                        ),
                        topLeft = Offset(left - glowPad, top - glowPad),
                        size = Size(cell + glowPad * 2f, cell + glowPad * 2f),
                        cornerRadius = CornerRadius(cr.x + glowPad, cr.y + glowPad),
                    )

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF2438),
                                Color(0xFFD90822),
                            ),
                            startY = top,
                            endY = top + cell,
                        ),
                        topLeft = Offset(left, top),
                        size = Size(cell, cell),
                        cornerRadius = cr,
                    )

                    drawRoundRect(
                        color = Color(0xFFFF8A98).copy(alpha = 0.45f),
                        topLeft = Offset(left, top),
                        size = Size(cell, cell),
                        cornerRadius = cr,
                        style = Stroke(width = (cell * 0.055f).coerceAtLeast(0.6f)),
                    )
                }
            }

            // 6. Upright curved top & bottom labels + crisp white side dots
            val ringBandOuter = (h * 0.485f)
            val textArcR = innerR + (ringBandOuter - innerR) * 0.46f
            if (ringText.isNotEmpty() && textArcR > innerR) {
                val baseTextSize = ((ringBandOuter - innerR) * 0.56f).coerceAtLeast(4.5f)
                val maxArcLength = textArcR * (138f * Math.PI.toFloat() / 180f)
                whitePaint.textSize = baseTextSize
                val measured = whitePaint.measureText(ringText)
                if (measured > maxArcLength && measured > 0f) {
                    whitePaint.textSize = (baseTextSize * (maxArcLength / measured)).coerceAtLeast(3.8f)
                }
                shadowPaint.textSize = whitePaint.textSize

                val fm = whitePaint.fontMetrics
                val vOffset = -(fm.ascent + fm.descent) / 2f
                arcRect.set(
                    cx - textArcR,
                    cy - textArcR,
                    cx + textArcR,
                    cy + textArcR,
                )

                topArcPath.reset()
                topArcPath.addArc(arcRect, 198f, 144f)
                bottomArcPath.reset()
                bottomArcPath.addArc(arcRect, 162f, -144f)

                val native = drawContext.canvas.nativeCanvas
                native.drawTextOnPath(ringText, topArcPath, 0f, vOffset + 1.2f, shadowPaint)
                native.drawTextOnPath(ringText, topArcPath, 0f, vOffset, whitePaint)
                native.drawTextOnPath(ringText, bottomArcPath, 0f, vOffset + 1.2f, shadowPaint)
                native.drawTextOnPath(ringText, bottomArcPath, 0f, vOffset, whitePaint)
            }

            // Left and right luminous white accent dots
            val dotOffsetX = w * 0.405f
            val dotR = (h * 0.025f).coerceIn(1.6f, 4.2f)
            drawCircle(
                color = Color(0xFF010618).copy(alpha = 0.72f),
                radius = dotR + 1.0f,
                center = Offset(cx - dotOffsetX, cy + 0.8f),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.96f),
                radius = dotR,
                center = Offset(cx - dotOffsetX, cy),
            )
            drawCircle(
                color = Color(0xFF010618).copy(alpha = 0.72f),
                radius = dotR + 1.0f,
                center = Offset(cx + dotOffsetX, cy + 0.8f),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.96f),
                radius = dotR,
                center = Offset(cx + dotOffsetX, cy),
            )
        }
    }
}
