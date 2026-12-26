package com.example.ui.components

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.LocalLiquidGlass
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Adaptive Banner Ad wrapped in a Liquid Glass card with clear "Ad • Sponsored" disclosure.
 * Collapses cleanly when the user has an active ad-free pass or when offline / failed to load.
 */
@Composable
fun LiquidGlassBannerAd(
    adUnitId: String,
    sdkInitialized: Boolean,
    isAdFree: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    testTag: String = "liquid_glass_banner_ad"
) {
    if (isAdFree || !sdkInitialized) return

    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var adLoaded by remember(adUnitId) { mutableStateOf(false) }
    var adFailed by remember(adUnitId) { mutableStateOf(false) }

    if (adFailed) return

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val horizontalCardPadding = 24.dp
        val adWidthDp = (maxWidth - horizontalCardPadding).value.toInt().coerceAtLeast(320)
        val adSize = remember(context, adWidthDp, compact) {
            if (compact) {
                AdSize.BANNER
            } else {
                AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, adWidthDp)
            }
        }

        val adView = remember(context, adUnitId, adSize) {
            AdView(context).apply {
                this.adUnitId = adUnitId
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        adLoaded = true
                        adFailed = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adLoaded = false
                        adFailed = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }

        DisposableEffect(lifecycleOwner, adView) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> adView.resume()
                    Lifecycle.Event.ON_PAUSE -> adView.pause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                adView.destroy()
            }
        }

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (!adLoaded) Modifier.height(1.dp).alpha(0f) else Modifier)
                .testTag(testTag),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (adLoaded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(glass.accentGold.copy(alpha = 0.2f))
                                    .border(
                                        0.7.dp,
                                        glass.accentGold.copy(alpha = 0.5f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.ad_badge_label),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = glass.accentGold
                                )
                            }
                            Text(
                                text = stringResource(R.string.ad_sponsored_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textTertiary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = {
                            (adView.parent as? ViewGroup)?.removeView(adView)
                            adView
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Native Advanced Ad rendered inside a Liquid Glass card matching Obsidian / Pearl theming.
 * Properly registers asset views on [NativeAdView] and destroys [NativeAd] on dispose.
 */
@Composable
fun LiquidGlassNativeAdCard(
    adUnitId: String,
    sdkInitialized: Boolean,
    isAdFree: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "liquid_glass_native_ad"
) {
    if (isAdFree || !sdkInitialized) return

    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    var nativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, adUnitId) {
        var disposed = false
        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { loadedAd ->
                if (disposed) {
                    loadedAd.destroy()
                } else {
                    nativeAd?.destroy()
                    nativeAd = loadedAd
                }
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Collapse silently when offline or unavailable.
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
            )
            .build()

        adLoader.loadAd(AdRequest.Builder().build())

        onDispose {
            disposed = true
            nativeAd?.destroy()
            nativeAd = null
        }
    }

    val currentAd = nativeAd
    val primaryArgb = glass.textPrimary.toArgb()
    val secondaryArgb = glass.textSecondary.toArgb()
    val accentArgb = glass.accentCyan.toArgb()
    val goldArgb = glass.accentGold.toArgb()
    val badgeBgArgb = glass.accentGold.copy(alpha = 0.22f).toArgb()
    val adLabel = stringResource(R.string.ad_badge_label)
    val sponsoredLabel = stringResource(R.string.ad_sponsored_label)

    AnimatedVisibility(
        visible = currentAd != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        if (currentAd != null) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
                shape = RoundedCornerShape(22.dp),
                accentTint = glass.accentGold
            ) {
                AndroidView(
                    factory = { ctx ->
                        val density = ctx.resources.displayMetrics.density
                        fun dp(v: Int): Int = (v * density).toInt()

                        val adView = NativeAdView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }

                        val root = LinearLayout(ctx).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(14), dp(12), dp(14), dp(14))
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }

                        // Badge Row
                        val badgeRow = LinearLayout(ctx).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            setPadding(0, 0, dp(24), dp(8))
                        }

                        val adBadge = TextView(ctx).apply {
                            text = adLabel
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(goldArgb)
                            setPadding(dp(6), dp(2), dp(6), dp(2))
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.RECTANGLE
                                cornerRadius = dp(6).toFloat()
                                setColor(badgeBgArgb)
                            }
                        }

                        val advertiserView = TextView(ctx).apply {
                            tag = "advertiser"
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                            setTextColor(secondaryArgb)
                            setPadding(dp(8), 0, 0, 0)
                            maxLines = 1
                            ellipsize = TextUtils.TruncateAt.END
                        }

                        badgeRow.addView(adBadge)
                        badgeRow.addView(advertiserView)

                        // Content Row
                        val contentRow = LinearLayout(ctx).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                        }

                        val iconView = ImageView(ctx).apply {
                            tag = "icon"
                            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                                marginEnd = dp(12)
                            }
                            scaleType = ImageView.ScaleType.CENTER_CROP
                        }

                        val textCol = LinearLayout(ctx).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1f
                            )
                        }

                        val headlineView = TextView(ctx).apply {
                            tag = "headline"
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(primaryArgb)
                            maxLines = 1
                            ellipsize = TextUtils.TruncateAt.END
                        }

                        val bodyView = TextView(ctx).apply {
                            tag = "body"
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                            setTextColor(secondaryArgb)
                            maxLines = 2
                            ellipsize = TextUtils.TruncateAt.END
                            setPadding(0, dp(2), 0, 0)
                        }

                        textCol.addView(headlineView)
                        textCol.addView(bodyView)

                        val ctaButton = Button(ctx).apply {
                            tag = "cta"
                            isAllCaps = false
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                            typeface = Typeface.DEFAULT_BOLD
                            setTextColor(0xFF06101E.toInt())
                            minimumHeight = dp(40)
                            minHeight = dp(40)
                            setPadding(dp(14), dp(6), dp(14), dp(6))
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.RECTANGLE
                                cornerRadius = dp(12).toFloat()
                                setColor(accentArgb)
                            }
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                marginStart = dp(10)
                            }
                        }

                        contentRow.addView(iconView)
                        contentRow.addView(textCol)
                        contentRow.addView(ctaButton)

                        root.addView(badgeRow)
                        root.addView(contentRow)
                        adView.addView(root)

                        adView.advertiserView = advertiserView
                        adView.iconView = iconView
                        adView.headlineView = headlineView
                        adView.bodyView = bodyView
                        adView.callToActionView = ctaButton
                        adView
                    },
                    update = { adView ->
                        val headline = adView.headlineView as? TextView
                        headline?.text = currentAd.headline
                        headline?.setTextColor(primaryArgb)

                        val body = adView.bodyView as? TextView
                        if (currentAd.body.isNullOrBlank()) {
                            body?.visibility = View.GONE
                        } else {
                            body?.visibility = View.VISIBLE
                            body?.text = currentAd.body
                            body?.setTextColor(secondaryArgb)
                        }

                        val advertiser = adView.advertiserView as? TextView
                        advertiser?.text = currentAd.advertiser?.takeIf { it.isNotBlank() } ?: sponsoredLabel
                        advertiser?.setTextColor(secondaryArgb)

                        val icon = adView.iconView as? ImageView
                        val drawable = currentAd.icon?.drawable
                        if (drawable != null) {
                            icon?.visibility = View.VISIBLE
                            icon?.setImageDrawable(drawable)
                        } else {
                            icon?.visibility = View.GONE
                        }

                        val cta = adView.callToActionView as? Button
                        if (currentAd.callToAction.isNullOrBlank()) {
                            cta?.visibility = View.GONE
                        } else {
                            cta?.visibility = View.VISIBLE
                            cta?.text = currentAd.callToAction
                            (cta?.background as? GradientDrawable)?.setColor(accentArgb)
                        }

                        adView.setNativeAd(currentAd)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
