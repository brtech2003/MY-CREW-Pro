package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanSky
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val s = LocalAppStrings.current
    val scale = remember { Animatable(0.88f) }
    val alpha = remember { Animatable(0f) }

    val finishOnce = remember {
        var finished = false
        val playerHolder = arrayOfNulls<MediaPlayer>(1)
        val stopAndRelease: () -> Unit = {
            playerHolder[0]?.let { mp ->
                runCatching {
                    if (mp.isPlaying) mp.stop()
                }
                runCatching { mp.reset() }
                runCatching { mp.release() }
            }
            playerHolder[0] = null
        }
        val complete: () -> Unit = {
            stopAndRelease()
            if (!finished) {
                finished = true
                onFinished()
            }
        }
        Triple(playerHolder, stopAndRelease, complete)
    }

    val playerHolder = finishOnce.first
    val stopAndRelease = finishOnce.second
    val completeSplash = finishOnce.third

    DisposableEffect(lifecycleOwner, context) {
        val player = runCatching {
            MediaPlayer.create(context.applicationContext, R.raw.splash_underwater)?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                isLooping = false
                setVolume(0.32f, 0.32f)
                start()
            }
        }.getOrNull()
        playerHolder[0] = player

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_DESTROY -> stopAndRelease()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopAndRelease()
        }
    }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(520, easing = FastOutSlowInEasing))
        scale.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
        delay(1900L)
        completeSplash()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OceanDeep)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = completeSplash
            )
            .testTag("splash_screen")
    ) {
        // Subtle maritime fish silhouettes matching the Stitch splash screen
        SplashFishBackground(
            color = OceanSky.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(5.dp, Color(0xFFD6E3FF)),
                    shadowElevation = 16.dp,
                    modifier = Modifier.size(168.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.my_crew_logo),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = stringResource(R.string.brand_app_title),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = s.appTagline,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.2.sp
                    ),
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.alpha(alpha.value)
            ) {
                Text(
                    text = "${s.appDeveloperLabel} ${stringResource(R.string.brand_company_name)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.brand_developer_name),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SplashFishBackground(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun drawFish(cx: Float, cy: Float, length: Float, facingRight: Boolean) {
            val dir = if (facingRight) 1f else -1f
            val bodyHalfH = length * 0.22f
            val bodyPath = Path().apply {
                moveTo(cx + dir * length * 0.48f, cy)
                cubicTo(
                    cx + dir * length * 0.20f, cy - bodyHalfH * 1.15f,
                    cx - dir * length * 0.22f, cy - bodyHalfH * 0.95f,
                    cx - dir * length * 0.36f, cy
                )
                cubicTo(
                    cx - dir * length * 0.22f, cy + bodyHalfH * 0.95f,
                    cx + dir * length * 0.20f, cy + bodyHalfH * 1.15f,
                    cx + dir * length * 0.48f, cy
                )
                close()
            }
            val tailPath = Path().apply {
                moveTo(cx - dir * length * 0.34f, cy)
                lineTo(cx - dir * length * 0.56f, cy - bodyHalfH * 0.72f)
                lineTo(cx - dir * length * 0.56f, cy + bodyHalfH * 0.72f)
                close()
            }
            drawPath(bodyPath, color)
            drawPath(tailPath, color)
        }

        // Top-left school
        drawFish(w * 0.08f, h * 0.09f, w * 0.09f, true)
        drawFish(w * 0.21f, h * 0.075f, w * 0.08f, true)
        drawFish(w * 0.23f, h * 0.105f, w * 0.095f, true)
        drawFish(w * 0.35f, h * 0.088f, w * 0.075f, true)

        // Upper-center school
        drawFish(w * 0.44f, h * 0.195f, w * 0.075f, false)
        drawFish(w * 0.58f, h * 0.185f, w * 0.085f, false)
        drawFish(w * 0.56f, h * 0.212f, w * 0.09f, false)
        drawFish(w * 0.69f, h * 0.196f, w * 0.11f, false)

        // Lower-right school
        drawFish(w * 0.42f, h * 0.73f, w * 0.16f, false)
        drawFish(w * 0.58f, h * 0.705f, w * 0.11f, false)
        drawFish(w * 0.60f, h * 0.745f, w * 0.11f, false)
        drawFish(w * 0.74f, h * 0.725f, w * 0.14f, false)
        drawFish(w * 0.84f, h * 0.70f, w * 0.095f, false)
        drawFish(w * 0.85f, h * 0.755f, w * 0.10f, false)

        // Bottom-center subtle school
        drawFish(w * 0.52f, h * 0.845f, w * 0.10f, false)
        drawFish(w * 0.65f, h * 0.835f, w * 0.08f, false)
        drawFish(w * 0.67f, h * 0.86f, w * 0.08f, false)
        drawFish(w * 0.77f, h * 0.845f, w * 0.075f, false)

        // Faint bubble dots for subtle depth
        drawCircle(color = color.copy(alpha = 0.08f), radius = w * 0.01f, center = Offset(w * 0.14f, h * 0.55f))
        drawCircle(color = color.copy(alpha = 0.06f), radius = w * 0.014f, center = Offset(w * 0.86f, h * 0.34f))
    }
}
