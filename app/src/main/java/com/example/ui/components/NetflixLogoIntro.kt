package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.EmeraldShield
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.PrismIndigo
import com.example.ui.theme.SaffronGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Netflix-inspired cinematic opening animation featuring the custom Android Vault logo:
 * 1. The Android Vault emblem emerges with smooth scale-in and radial cyan bloom
 * 2. Metallic sheen sweeps diagonally across the shield and padlock
 * 3. Signature vertical spectrum light-ribbon curtain zooms outward toward the viewer
 * 4. Crisp 'ANDROID VAULT' wordmark locks in and dissolves smoothly into the app
 */
@Composable
fun NetflixLogoIntro(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoEnterScale = remember { Animatable(0.62f) }
    val logoEnterAlpha = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.6f) }
    val bloomProgress = remember { Animatable(0f) }
    val ribbonBurst = remember { Animatable(0f) }
    val logoZoomOut = remember { Animatable(1f) }
    val logoExitAlpha = remember { Animatable(1f) }
    val wordmarkProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    var canSkip by remember { mutableStateOf(false) }

    val spectrumColors = remember {
        listOf(
            Color(0xFF0A3D8F),
            PrismIndigo,
            PrismCyan,
            Color(0xFF9DF0FF),
            EmeraldShield,
            Color(0xFF39E600),
            SaffronGold,
            PrismIndigo,
            PrismCyan
        )
    }

    LaunchedEffect(Unit) {
        launch {
            delay(450L)
            canSkip = true
        }
        // Step 1: Smooth cinematic entrance of the custom Android Vault logo
        val enterJob = launch {
            launch {
                logoEnterAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
            }
            logoEnterScale.animateTo(
                1f,
                animationSpec = tween(620, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            )
        }
        delay(220L)
        launch {
            bloomProgress.animateTo(1f, animationSpec = tween(680, easing = FastOutSlowInEasing))
        }
        enterJob.join()

        // Step 2: Metallic diagonal specular sweep across the logo
        sheenProgress.animateTo(1.7f, animationSpec = tween(620, easing = LinearOutSlowInEasing))
        delay(180L)

        // Step 3: Signature Netflix-style vertical spectrum zoom burst
        val burstJob = launch {
            ribbonBurst.animateTo(
                1f,
                animationSpec = tween(880, easing = CubicBezierEasing(0.55f, 0f, 0.85f, 0.25f))
            )
        }
        launch {
            logoZoomOut.animateTo(
                2.5f,
                animationSpec = tween(820, easing = CubicBezierEasing(0.55f, 0f, 0.9f, 0.3f))
            )
        }
        delay(220L)
        launch {
            logoExitAlpha.animateTo(0f, animationSpec = tween(460, easing = FastOutSlowInEasing))
        }

        // Step 4: Crisp ANDROID VAULT wordmark reveal
        delay(160L)
        wordmarkProgress.animateTo(
            1f,
            animationSpec = tween(640, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
        )
        burstJob.join()

        delay(460L)
        overlayAlpha.animateTo(0f, animationSpec = tween(440, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = canSkip
            ) { onFinished() }
            .testTag("netflix_intro_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Ambient radial prism bloom & vertical spectrum ribbon burst
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)

            val bloomR = w * (0.30f + 0.56f * bloomProgress.value)
            val bloomAlpha = (0.50f * bloomProgress.value) * (1f - 0.5f * ribbonBurst.value)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PrismCyan.copy(alpha = bloomAlpha),
                        Color(0xFF0055FF).copy(alpha = bloomAlpha * 0.5f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = bloomR
                ),
                center = center,
                radius = bloomR
            )

            if (bloomProgress.value > 0.05f && ribbonBurst.value < 0.7f) {
                val ringRadius = w * (0.20f + 0.44f * bloomProgress.value)
                drawCircle(
                    color = PrismCyan.copy(alpha = (1f - bloomProgress.value) * 0.42f),
                    center = center,
                    radius = ringRadius,
                    style = Stroke(width = 2.8.dp.toPx())
                )
            }

            if (ribbonBurst.value > 0.01f) {
                val t = ribbonBurst.value
                val barCount = 24
                val baseWidth = w * 0.24f
                val spreadFactor = 1f + t * 5.8f
                val burstAlpha = ((t * 3.5f).coerceAtMost(1f)) * (1f - (t * t).coerceAtMost(1f) * 0.85f)

                for (i in 0 until barCount) {
                    val norm = (i.toFloat() / (barCount - 1)) * 2f - 1f
                    val xCenter = center.x + norm * (baseWidth * 0.5f) * spreadFactor
                    val thickness = (w / barCount) * (0.35f + abs(norm) * 1.4f) * (1f + t * 2.1f)
                    val color = spectrumColors[i % spectrumColors.size]
                    val topY = h * (0.28f - t * 0.45f)
                    val barH = h * (0.44f + t * 0.9f)

                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                color.copy(alpha = burstAlpha * 0.88f),
                                Color.White.copy(alpha = burstAlpha * 0.40f * (1f - abs(norm) * 0.5f)),
                                color.copy(alpha = burstAlpha * 0.88f),
                                Color.Transparent
                            ),
                            startY = topY,
                            endY = topY + barH
                        ),
                        topLeft = Offset(xCenter - thickness / 2f, topY),
                        size = Size(thickness, barH)
                    )
                }
            }
        }

        // Layer 2: User's Custom Android Vault Logo with Metallic Sheen Sweep
        Box(
            modifier = Modifier
                .size(216.dp)
                .graphicsLayer {
                    val combinedScale = logoEnterScale.value * logoZoomOut.value
                    scaleX = combinedScale
                    scaleY = combinedScale
                    alpha = logoEnterAlpha.value * logoExitAlpha.value
                }
                .clip(RoundedCornerShape(48.dp))
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(
                        listOf(PrismCyan.copy(alpha = 0.8f), Color.White.copy(alpha = 0.35f), Color(0xFF0088FF))
                    ),
                    shape = RoundedCornerShape(48.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_android_vault_logo),
                contentDescription = "Android Vault Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Specular diagonal sheen sweep over logo
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = sheenProgress.value
                if (p in -0.55f..1.65f) {
                    val sx = size.width * p
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.36f),
                                Color.Transparent
                            ),
                            start = Offset(sx - size.width * 0.28f, 0f),
                            end = Offset(sx + size.width * 0.28f, size.height)
                        )
                    )
                }
            }
        }

        // Layer 3: Crisp ANDROID VAULT Wordmark Reveal
        val wm = wordmarkProgress.value
        if (wm > 0.01f) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .graphicsLayer {
                        alpha = wm
                        scaleX = 0.86f + 0.14f * wm
                        scaleY = 0.86f + 0.14f * wm
                    }
            ) {
                Text(
                    text = "ANDROID VAULT",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 31.sp,
                        letterSpacing = (1f + 3.2f * wm).sp,
                        fontWeight = FontWeight.ExtraBold,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                PrismCyan,
                                Color.White,
                                Color(0xFF4CFF50)
                            )
                        )
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SECURE  •  ENCRYPTED  •  YOURS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = (1.8f + 1.4f * wm).sp
                    ),
                    color = Color.White.copy(alpha = 0.72f * wm)
                )
            }
        }

        AnimatedVisibility(
            visible = canSkip && wm < 0.8f,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Tap anywhere to skip",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.55f),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}
