package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.VaultTab
import com.example.ui.theme.LocalLiquidGlass
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlass.current
    val bgRes = if (glass.isDark) R.drawable.img_liquid_aura_1798256522208 else R.drawable.img_liquid_aura_light_1798256551236
    val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

    val infinite = rememberInfiniteTransition(label = "liquid_orbs")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glass.background)
    ) {
        AsyncImage(
            model = bgRes,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (glass.isDark) 0.52f else 0.72f)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orb1 = Offset(
                x = w * (0.2f + 0.14f * cos(phase)),
                y = h * (0.18f + 0.08f * sin(phase))
            )
            val orb2 = Offset(
                x = w * (0.82f + 0.12f * sin(phase * 0.8f)),
                y = h * (0.46f + 0.1f * cos(phase * 0.8f))
            )
            val orb3 = Offset(
                x = w * (0.38f + 0.16f * cos(phase + 2.2f)),
                y = h * (0.86f + 0.06f * sin(phase + 2.2f))
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbPrimary, Color.Transparent),
                    center = orb1,
                    radius = w * 0.68f * pulse
                ),
                center = orb1,
                radius = w * 0.68f * pulse
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbSecondary, Color.Transparent),
                    center = orb2,
                    radius = w * 0.62f
                ),
                center = orb2,
                radius = w * 0.62f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbTertiary, Color.Transparent),
                    center = orb3,
                    radius = w * 0.58f * pulse
                ),
                center = orb3,
                radius = w * 0.58f * pulse
            )
        }

        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp,
    strong: Boolean = false,
    accentTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlass.current
    val baseFill = if (strong) glass.glassFillStrong else glass.glassFill
    val secondaryFill = if (strong) glass.glassFill else glass.glassFillSubtle

    val fillBrush = if (accentTint != null) {
        Brush.linearGradient(
            colors = listOf(
                accentTint.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
                baseFill.copy(alpha = if (glass.isDark) 0.14f else 0.72f),
                secondaryFill.copy(alpha = if (glass.isDark) 0.08f else 0.60f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                baseFill.copy(alpha = if (glass.isDark) 0.16f else 0.84f),
                secondaryFill.copy(alpha = if (glass.isDark) 0.08f else 0.66f)
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            glass.borderTop.copy(alpha = if (glass.isDark) 0.36f else 0.92f),
            accentTint?.copy(alpha = 0.28f) ?: glass.borderBottom.copy(alpha = if (glass.isDark) 0.18f else 0.55f),
            glass.borderBottom.copy(alpha = if (glass.isDark) 0.10f else 0.35f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    leadingIcon: ImageVector? = null
) {
    val glass = LocalLiquidGlass.current
    val tint = accent ?: glass.accentCyan
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = if (glass.isDark) 0.18f else 0.14f))
            .border(0.8.dp, tint.copy(alpha = 0.42f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (glass.isDark) tint.copy(alpha = 0.95f) else tint,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * iOS-style floating slidable Liquid Glass Dock:
 * Drag horizontally anywhere along the dock OR tap any item to smoothly slide
 * the glowing translucent glass lens pill with spring physics & haptic ticks.
 */
@Composable
fun LiquidGlassBottomNav(
    selectedTab: VaultTab,
    onSelectTab: (VaultTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalLiquidGlass.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val tabs = VaultTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val pillPosition = remember { Animatable(selectedIndex.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }

    val lensScale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "lens_scale"
    )

    // Sync pill smoothly whenever tab changes via tap or external navigation
    LaunchedEffect(selectedIndex, isDragging) {
        if (!isDragging) {
            pillPosition.animateTo(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            glass.navBarFill.copy(alpha = if (glass.isDark) 0.88f else 0.90f),
                            glass.navBarFill.copy(alpha = if (glass.isDark) 0.95f else 0.96f)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            glass.borderTop.copy(alpha = if (glass.isDark) 0.45f else 0.96f),
                            glass.borderBottom.copy(alpha = if (glass.isDark) 0.14f else 0.35f)
                        )
                    ),
                    shape = RoundedCornerShape(34.dp)
                )
                .padding(6.dp)
                .testTag("ios_sliding_dock")
        ) {
            val innerWidthPx = with(density) { maxWidth.toPx() }
            val slotWidthPx = innerWidthPx / tabs.size
            val slotWidthDp = maxWidth / tabs.size

            // Interactive horizontal drag layer spanning the whole dock
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(tabs.size, slotWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                val idx = (startOffset.x / slotWidthPx)
                                    .coerceIn(0f, (tabs.size - 1).toFloat())
                                lastHapticIndex = idx.roundToInt()
                                scope.launch { pillPosition.snapTo(idx) }
                            },
                            onDragEnd = {
                                val targetIdx = pillPosition.value.roundToInt()
                                    .coerceIn(0, tabs.size - 1)
                                isDragging = false
                                onSelectTab(tabs[targetIdx])
                                scope.launch {
                                    pillPosition.animateTo(
                                        targetValue = targetIdx.toFloat(),
                                        animationSpec = spring(
                                            dampingRatio = 0.68f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                scope.launch {
                                    pillPosition.animateTo(
                                        selectedIndex.toFloat(),
                                        spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaIndex = dragAmount / slotWidthPx
                                val next = (pillPosition.value + deltaIndex)
                                    .coerceIn(-0.08f, (tabs.size - 1) + 0.08f)
                                val nearest = next.roundToInt().coerceIn(0, tabs.size - 1)
                                if (nearest != lastHapticIndex) {
                                    lastHapticIndex = nearest
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tabs[nearest])
                                }
                                scope.launch { pillPosition.snapTo(next) }
                            }
                        )
                    }
            ) {
                // Sliding Liquid-Glass Lens Pill Indicator
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (pillPosition.value * slotWidthPx).roundToInt(),
                                y = 0
                            )
                        }
                        .width(slotWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = lensScale
                            scaleY = lensScale
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (glass.isDark) 0.20f else 0.92f),
                                    glass.accentCyan.copy(alpha = if (glass.isDark) 0.22f else 0.16f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (glass.isDark) 0.52f else 1f),
                                    glass.accentCyan.copy(alpha = if (glass.isDark) 0.36f else 0.40f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                )

                // Dock Tab Icons & Labels
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val distance = abs(pillPosition.value - index).coerceIn(0f, 1f)
                        val focus = 1f - distance // 1 when lens centered on this tab
                        val iconScale = 1f + 0.16f * focus
                        val isSelected = focus > 0.5f

                        val icon = when (tab) {
                            VaultTab.HOME -> if (isSelected) Icons.Rounded.Folder else Icons.Outlined.Folder
                            VaultTab.CATEGORIES -> if (isSelected) Icons.Rounded.Category else Icons.Outlined.Category
                            VaultTab.WALLET -> if (isSelected) Icons.Rounded.CreditCard else Icons.Outlined.CreditCard
                            VaultTab.SETTINGS -> if (isSelected) Icons.Rounded.Shield else Icons.Outlined.Shield
                        }
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                if (glass.isDark) Color.White else glass.accentCyan
                            } else {
                                glass.textSecondary
                            },
                            animationSpec = tween(160),
                            label = "dock_tint_$index"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tab)
                                }
                                .testTag("nav_${tab.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = contentColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
