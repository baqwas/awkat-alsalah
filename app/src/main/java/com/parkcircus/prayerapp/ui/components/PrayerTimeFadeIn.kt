package com.parkcircus.prayerapp.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun PrayerTimeFadeIn(
    transitionKey: String,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reducedMotion = remember {
        val resolver = context.contentResolver
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f ||
            Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) == 0f
    }
    var visible by remember(transitionKey, index) { mutableStateOf(reducedMotion) }

    LaunchedEffect(transitionKey, index, reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else {
            delay((index * 55).milliseconds)
            visible = true
        }
    }

    val enter = if (reducedMotion) {
        EnterTransition.None
    } else {
        val easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        fadeIn(animationSpec = tween(280, easing = easing)) +
            slideInVertically(
                initialOffsetY = { with(density) { 2.5.dp.roundToPx() } },
                animationSpec = tween(280, easing = easing)
            )
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter
    ) {
        content()
    }
}
