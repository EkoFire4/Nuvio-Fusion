package com.nuvio.tv.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.nuvio.tv.domain.model.AppTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.tv.ui.theme.brandWordmarkResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.R
import com.nuvio.tv.ui.theme.NuvioTheme

@Composable
fun StartupSplashScreen(
    profileColorHex: String?,
    profileBackgroundUrl: String?,
    backgroundCacheKey: String? = null,
    skipGradient: Boolean = false,
    brandWordmarkRes: Int? = null,
    onLockupFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val avatarColor = remember(profileColorHex) {
        profileColorHex?.let {
            runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
        } ?: Color(0xFF1E88E5)
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (!profileBackgroundUrl.isNullOrBlank()) {
            val imageData: Any = if (profileBackgroundUrl.startsWith("file:")) {
                java.io.File(java.net.URI(profileBackgroundUrl))
            } else {
                profileBackgroundUrl
            }
            val request = ImageRequest.Builder(LocalContext.current)
                .data(imageData)
                .crossfade(false)
            if (backgroundCacheKey != null) {
                request.memoryCacheKey(backgroundCacheKey)
                    .diskCacheKey(backgroundCacheKey)
                    .placeholderMemoryCacheKey(backgroundCacheKey)
            }
            AsyncImage(
                model = request.build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (!skipGradient) {
            val baseBg = Color(0xFF121212)
            val baseBgElevated = Color(0xFF1E1E1E)
            val gradientTop = lerp(baseBgElevated, avatarColor, 0.3f)
            val gradientMid = lerp(baseBg, avatarColor, 0.14f)
            val halfFadeStrong = avatarColor.copy(alpha = 0.26f)
            val halfFadeSoft = avatarColor.copy(alpha = 0.08f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                    .background(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to gradientTop,
                                0.42f to gradientMid,
                                1f to baseBg
                            )
                        )
                    )
                    .background(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to halfFadeStrong,
                                0.45f to halfFadeSoft,
                                0.72f to Color.Transparent,
                                1f to Color.Transparent
                            )
                        )
                    )
            )
        }

        // The animated lockup is switched off for now (plain wordmark splash). Flip to true to bring it back.
        val animationRes = fusionSplashAnimation(NuvioTheme.currentTheme)
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animationRes))
        if (USE_ANIMATED_LOCKUP && composition != null) {
            FusionLaunchLockup(composition = composition!!, onFinished = onLockupFinished)
        } else {
            // Animation not ready (or failed to load): the plain wordmark, as before. Nothing to wait for.
            LaunchedEffect(Unit) { onLockupFinished() }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Live TV fork: big "Nuvio Fusion" logo (in the theme's colors), the tagline in spaced
                // capitals, and a thin sweeping bar while the app loads.
                BrandWordmark(
                    modifier = Modifier.height(110.dp),
                    contentDescription = com.nuvio.tv.livetv.branding.LiveTvBranding.APP_NAME,
                    drawableOverride = com.nuvio.tv.livetv.branding.LiveTvBranding.iptvWordmark(
                        brandWordmarkRes ?: NuvioTheme.currentTheme.brandWordmarkResource
                    )
                )
                Spacer(modifier = Modifier.height(30.dp))
                androidx.tv.material3.Text(
                    text = com.nuvio.tv.livetv.branding.LiveTvBranding.TAGLINE
                        .replace("  ", " ").uppercase(),
                    color = Color(0xFFB4B2CC),
                    fontSize = 15.sp,
                    letterSpacing = 4.sp
                )
                Spacer(modifier = Modifier.height(64.dp))
                SplashSweepBar()
            }
        }
    }
}


private val FusionFont = FontFamily(Font(R.font.poppins_bold, FontWeight.Bold))

/** The original Nuvio launch animation for the theme's colour, with "FUSION" added under it. */
@androidx.annotation.RawRes
private fun fusionSplashAnimation(theme: AppTheme): Int = when (theme) {
    AppTheme.JADE -> R.raw.fusion_splash_emerald
    AppTheme.ARCTIC_BLUE -> R.raw.fusion_splash_arctic_blue
    AppTheme.GOLD -> R.raw.fusion_splash_copper
    AppTheme.ROSE_GOLD -> R.raw.fusion_splash_rose_gold
    AppTheme.GRAPHITE -> R.raw.fusion_splash_graphite
    else -> R.raw.fusion_splash
}

/**
 * Plays the Lottie once (the mark breaks apart, spirals into a ring, re-forms, NUVIO draws itself),
 * then fades FUSION in letter by letter under NUVIO, flush with its first and last letter.
 * Measurements are in the Lottie's own 720-unit space (final NUVIO lettering: x 284-614, y 324-384).
 */
@Composable
private fun FusionLaunchLockup(composition: LottieComposition, onFinished: () -> Unit) {
    val boxSize = 480.dp
    val unit = boxSize / 720f
    val progress by animateLottieCompositionAsState(composition, iterations = 1)
    val finished = progress >= 0.999f
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(finished) {
        if (finished) {
            reveal.animateTo(1f, tween(durationMillis = 800, easing = LinearEasing))
            // Let the finished lockup be seen for a moment before the app is allowed to take over.
            kotlinx.coroutines.delay(400)
            onFinished()
        }
    }
    val letters = "FUSION"
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.align(Alignment.Center).size(boxSize)) {
            LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.fillMaxSize())
            Row(
                modifier = Modifier
                    .offset(x = unit * 284f, y = unit * 397f)
                    .width(unit * 330f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                letters.forEachIndexed { index, letter ->
                    val t = ((reveal.value - index * 0.12f) / 0.4f).coerceIn(0f, 1f)
                    Text(
                        text = letter.toString(),
                        color = Color.White,
                        fontFamily = FusionFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = with(LocalDensity.current) { (unit * 36f).toSp() },
                        modifier = Modifier.graphicsLayer {
                            alpha = t
                            translationY = (1f - t) * 6.dp.toPx()
                        }
                    )
                }
            }
        }
        Column(
            modifier = Modifier.align(Alignment.Center).offset(y = unit * 170f + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hidden while the logo animates; fades in once the FUSION letters are on their way in.
            androidx.tv.material3.Text(
                text = com.nuvio.tv.livetv.branding.LiveTvBranding.TAGLINE,
                color = Color(0xFFC8CDD7).copy(alpha = 0.85f),
                fontSize = 16.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = ((reveal.value - 0.5f) / 0.5f).coerceIn(0f, 1f)
                }
            )
            Spacer(modifier = Modifier.height(40.dp))
            LoadingIndicator(modifier = Modifier.size(NuvioTheme.spacing.xxxl))
        }
    }
}

private const val USE_ANIMATED_LOCKUP = false

/** Thin loading bar: a short highlight sweeps across a faint track. */
@Composable
private fun SplashSweepBar() {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "splashSweep")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ),
        label = "splashSweepProgress"
    )
    val trackWidth = 200.dp
    val barWidth = 80.dp
    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(4.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        Box(
            modifier = Modifier
                .offset(x = (trackWidth - barWidth) * progress)
                .width(barWidth)
                .height(4.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                .background(Color(0xFF8F86F2))
        )
    }
}
