package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LauncherSettings
import com.example.model.LocalizedStrings
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.NewsTickerFontType
import com.example.ui.icons.Newspaper
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import kotlin.math.roundToInt

fun resolveNewsTickerFontFamily(type: NewsTickerFontType): FontFamily = when (type) {
    NewsTickerFontType.DEFAULT -> PlusJakartaFontFamily
    NewsTickerFontType.MODERN -> OutfitFontFamily
    NewsTickerFontType.ARABIC -> ArabicFontFamily
    NewsTickerFontType.SERIF -> FontFamily.Serif
    NewsTickerFontType.MONO -> FontFamily.Monospace
}

fun newsCategoryColor(category: NewsCategory, isLightBackground: Boolean = false): Color = when (category) {
    NewsCategory.POLITICS -> if (isLightBackground) Color(0xFFB91C1C) else Color(0xFFF87171)
    NewsCategory.SPORTS -> if (isLightBackground) Color(0xFF047857) else Color(0xFF34D399)
    NewsCategory.WORLD -> if (isLightBackground) Color(0xFF0369A1) else Color(0xFF38BDF8)
}

fun newsCategoryBadgeBg(category: NewsCategory): Color = when (category) {
    NewsCategory.POLITICS -> Color(0xFFDC2626)
    NewsCategory.SPORTS -> Color(0xFF059669)
    NewsCategory.WORLD -> Color(0xFF0284C7)
}

fun newsCategoryLabel(category: NewsCategory, strings: LocalizedStrings): String = when (category) {
    NewsCategory.POLITICS -> strings.newsCategoryPolitics
    NewsCategory.SPORTS -> strings.newsCategorySports
    NewsCategory.WORLD -> strings.newsCategoryWorld
}

@Composable
fun TvNewsTickerBar(
    articles: List<NewsArticle>,
    isLoading: Boolean,
    errorMessage: String?,
    settings: LauncherSettings,
    strings: LocalizedStrings,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCompactHeight: Boolean = false,
    interactive: Boolean = true,
) {
    val bgBaseColor = Color(settings.newsTickerBgColorHex)
    val bgAlpha = settings.newsTickerBgAlpha.coerceIn(0.20f, 1.0f)
    val effectiveBg = bgBaseColor.copy(alpha = bgAlpha)
    val isLightBg = bgBaseColor.luminance() > 0.5f && bgAlpha >= 0.45f
    val borderCol = if (isLightBg) {
        Color(0xFF0F172A).copy(alpha = 0.28f)
    } else {
        Color.White.copy(alpha = 0.22f)
    }
    val textColor = Color(settings.newsTickerTextColorHex)
    val fontSizeSp = settings.newsTickerFontSizeSp.coerceIn(11, 20)
    val tickerFontFamily = resolveNewsTickerFontFamily(settings.newsTickerFontType)
    val barHeight = if (isCompactHeight) {
        (fontSizeSp + 17).coerceIn(29, 40).dp
    } else {
        (fontSizeSp + 21).coerceIn(32, 46).dp
    }
    val tickerTextStyle = remember(tickerFontFamily, fontSizeSp) {
        TextStyle(
            fontFamily = tickerFontFamily,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Medium,
        )
    }

    val innerContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFDC2626))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Newspaper,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = strings.newsTickerBadgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                        ),
                        color = PureWhite,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .clipToBounds(),
            ) {
                if (articles.isNotEmpty()) {
                    SmoothNewsMarquee(
                        articles = articles,
                        politicsLabel = strings.newsCategoryPolitics,
                        sportsLabel = strings.newsCategorySports,
                        worldLabel = strings.newsCategoryWorld,
                        textStyle = tickerTextStyle,
                        textColor = textColor,
                        isLightBg = isLightBg,
                    )
                } else {
                    val statusText = when {
                        settings.enabledNewsCategories.isEmpty() -> strings.newsEmptyCategories
                        isLoading -> strings.newsLoadingLabel
                        !errorMessage.isNullOrBlank() -> strings.newsOfflineError
                        else -> strings.newsLoadingLabel
                    }
                    Text(
                        text = statusText,
                        style = TextStyle(
                            fontFamily = tickerFontFamily,
                            fontSize = fontSizeSp.sp,
                            color = textColor.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    if (interactive) {
        val clickInteractionSource = remember { MutableInteractionSource() }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = effectiveBg,
            border = BorderStroke(1.dp, borderCol),
            modifier = modifier
                .height(barHeight)
                .focusProperties { canFocus = false }
                .clickable(
                    interactionSource = clickInteractionSource,
                    indication = null,
                    onClick = onClick,
                ),
        ) {
            innerContent()
        }
    } else {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = effectiveBg,
            border = BorderStroke(1.dp, borderCol),
            modifier = modifier.height(barHeight),
        ) {
            innerContent()
        }
    }
}

/**
 * Hardware-accelerated continuous ticker that splits headlines into compact glyph-cached segments
 * and animates pure RenderNode `translationX` via `graphicsLayer` with zero per-frame relayout,
 * zero recomposition, and zero pause between loops.
 */
@Composable
private fun SmoothNewsMarquee(
    articles: List<NewsArticle>,
    politicsLabel: String,
    sportsLabel: String,
    worldLabel: String,
    textStyle: TextStyle,
    textColor: Color,
    isLightBg: Boolean,
    velocityDpPerSec: Float = 44f,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val velocityPxPerSec = with(LocalDensity.current) { velocityDpPerSec.dp.toPx() }.coerceAtLeast(10f)

    val segments = remember(articles, politicsLabel, sportsLabel, worldLabel, textColor, isLightBg) {
        val separatorColor = textColor.copy(alpha = 0.48f)
        val sourceColor = textColor.copy(alpha = 0.68f)
        articles.map { article ->
            val categoryLabel = when (article.category) {
                NewsCategory.POLITICS -> politicsLabel
                NewsCategory.SPORTS -> sportsLabel
                NewsCategory.WORLD -> worldLabel
            }
            buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = newsCategoryColor(article.category, isLightBackground = isLightBg),
                        fontWeight = FontWeight.ExtraBold,
                    )
                ) {
                    append("[$categoryLabel] ")
                }
                withStyle(SpanStyle(color = textColor, fontWeight = FontWeight.SemiBold)) {
                    append(article.title)
                }
                if (article.sourceName.isNotBlank()) {
                    withStyle(SpanStyle(color = sourceColor, fontWeight = FontWeight.Normal)) {
                        append(" (${article.sourceName})")
                    }
                }
                withStyle(SpanStyle(color = separatorColor, fontWeight = FontWeight.Bold)) {
                    append("   ●   ")
                }
            }
        }
    }

    var cycleWidthPx by remember(segments, textStyle) { mutableIntStateOf(0) }

    val progressState: State<Float> = if (cycleWidthPx > 0) {
        val durationMs = ((cycleWidthPx / velocityPxPerSec) * 1000f)
            .roundToInt()
            .coerceAtLeast(1000)
        key(cycleWidthPx, durationMs) {
            val transition = rememberInfiniteTransition(label = "news_ticker_marquee")
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = durationMs,
                        delayMillis = 0,
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "news_ticker_progress",
            )
        }
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    key(segments, textStyle) {
        SubcomposeLayout(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val period = cycleWidthPx.toFloat()
                    translationX = if (period > 0f) {
                        val shift = progressState.value * period
                        if (isRtl) shift else -shift
                    } else {
                        0f
                    }
                },
        ) { constraints ->
            val viewportWidth = constraints.maxWidth
            if (viewportWidth <= 0 || segments.isEmpty()) {
                return@SubcomposeLayout layout(0, 0) {}
            }
            val unconstrained = Constraints(
                minWidth = 0,
                maxWidth = Constraints.Infinity,
                minHeight = 0,
                maxHeight = constraints.maxHeight,
            )
            val copy0Placeable = subcompose("copy_0") {
                TickerSegmentStrip(segments = segments, textStyle = textStyle)
            }.firstOrNull()?.measure(unconstrained)

            val cycleWidth = copy0Placeable?.width ?: 0
            if (copy0Placeable == null || cycleWidth <= 0) {
                if (cycleWidthPx != 0) cycleWidthPx = 0
                return@SubcomposeLayout layout(viewportWidth, 0) {}
            }

            if (cycleWidthPx != cycleWidth) {
                cycleWidthPx = cycleWidth
            }

            val totalCopies = ((viewportWidth / cycleWidth) + 2).coerceIn(2, 16)
            val allPlaceables = buildList(totalCopies) {
                add(copy0Placeable)
                for (copyIdx in 1 until totalCopies) {
                    subcompose("copy_$copyIdx") {
                        TickerSegmentStrip(segments = segments, textStyle = textStyle)
                    }.firstOrNull()?.measure(unconstrained)?.let { add(it) }
                }
            }

            val height = allPlaceables.maxOfOrNull { it.height } ?: copy0Placeable.height
            layout(viewportWidth, height) {
                allPlaceables.forEachIndexed { copyIdx, placeable ->
                    val x = if (isRtl) {
                        viewportWidth - (copyIdx + 1) * cycleWidth
                    } else {
                        copyIdx * cycleWidth
                    }
                    val y = (height - placeable.height) / 2
                    placeable.place(x = x, y = y)
                }
            }
        }
    }
}

@Composable
private fun TickerSegmentStrip(
    segments: List<AnnotatedString>,
    textStyle: TextStyle,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        segments.forEach { segment ->
            Text(
                text = segment,
                style = textStyle,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
