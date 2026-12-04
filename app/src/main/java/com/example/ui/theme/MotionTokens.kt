package com.example.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset

/**
 * Centralized fast, responsive UI motion tokens for Malik Mobile IC.
 * - All durations are strictly bounded within 120ms–180ms.
 * - Uses EaseOut or fast springs for immediate tactile response.
 * - Animates GPU transform (scale/translation) and opacity only; avoids slow/heavy layout animations.
 */
object FastMotion {
    const val EXIT_DURATION_MS = 120
    const val MICRO_DURATION_MS = 150
    const val ENTER_DURATION_MS = 170

    fun <T> easeOutEnter(durationMillis: Int = MICRO_DURATION_MS): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis.coerceIn(120, 180), easing = EaseOut)

    fun <T> easeOutExit(durationMillis: Int = EXIT_DURATION_MS): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMillis.coerceIn(120, 180), easing = EaseOut)

    fun <T> fastSpring(
        dampingRatio: Float = Spring.DampingRatioNoBouncy,
        stiffness: Float = 1800f
    ): FiniteAnimationSpec<T> = spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness
    )

    fun <T> microBounceSpring(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 1800f
    )

    fun fastFadeScaleIn(
        initialScale: Float = 0.97f,
        durationMillis: Int = MICRO_DURATION_MS
    ): EnterTransition {
        val dur = durationMillis.coerceIn(120, 180)
        return fadeIn(tween(dur, easing = EaseOut)) +
            scaleIn(initialScale = initialScale, animationSpec = tween(dur, easing = EaseOut))
    }

    fun fastFadeScaleOut(
        targetScale: Float = 0.97f,
        durationMillis: Int = EXIT_DURATION_MS
    ): ExitTransition {
        val dur = durationMillis.coerceIn(120, 180)
        return fadeOut(tween(dur, easing = EaseOut)) +
            scaleOut(targetScale = targetScale, animationSpec = tween(dur, easing = EaseOut))
    }

    fun fastFadeSlideIn(
        offsetDivisor: Int = 10,
        fromTop: Boolean = true,
        durationMillis: Int = MICRO_DURATION_MS
    ): EnterTransition {
        val dur = durationMillis.coerceIn(120, 180)
        return fadeIn(tween(dur, easing = EaseOut)) +
            slideInVertically(tween(dur, easing = EaseOut)) { height ->
                if (fromTop) -(height / offsetDivisor) else (height / offsetDivisor)
            }
    }

    fun fastFadeSlideOut(
        offsetDivisor: Int = 10,
        toTop: Boolean = true,
        durationMillis: Int = EXIT_DURATION_MS
    ): ExitTransition {
        val dur = durationMillis.coerceIn(120, 180)
        return fadeOut(tween(dur, easing = EaseOut)) +
            slideOutVertically(tween(dur, easing = EaseOut)) { height ->
                if (toTop) -(height / offsetDivisor) else (height / offsetDivisor)
            }
    }

    fun placementSpring(): FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1800f
    )
}
