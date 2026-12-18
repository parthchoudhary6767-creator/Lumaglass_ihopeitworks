package com.lumaglass.keyboard.animation

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically

object LumaGlassMotion {

    fun isSystemReducedMotion(context: Context): Boolean {
        return runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
            scale == 0f
        }.getOrDefault(false)
    }

    fun effectiveIntensity(
        intensity: Float,
        respectReducedMotion: Boolean,
        systemReducedMotion: Boolean,
    ): Float {
        if (respectReducedMotion && systemReducedMotion) return 0f
        return intensity.coerceIn(0f, 1f)
    }

    fun <T> keySpringSpec(intensity: Float): FiniteAnimationSpec<T> {
        if (intensity <= 0.05f) return tween(durationMillis = 0)
        val stiffness = Spring.StiffnessMediumLow + (1f - intensity) * 400f
        return spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = stiffness,
        )
    }

    fun <T> gentleSpringSpec(intensity: Float): FiniteAnimationSpec<T> {
        if (intensity <= 0.05f) return tween(durationMillis = 0)
        return spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow,
        )
    }

    fun panelEnter(intensity: Float): EnterTransition {
        if (intensity <= 0.05f) return EnterTransition.None
        val duration = (140 + (intensity * 100)).toInt()
        return fadeIn(tween(duration)) + slideInVertically(tween(duration)) { it / 8 }
    }

    fun panelExit(intensity: Float): ExitTransition {
        if (intensity <= 0.05f) return ExitTransition.None
        val duration = (110 + (intensity * 80)).toInt()
        return fadeOut(tween(duration)) + slideOutVertically(tween(duration)) { it / 10 }
    }

    fun chipEnter(intensity: Float): EnterTransition {
        if (intensity <= 0.05f) return EnterTransition.None
        val duration = (120 + (intensity * 90)).toInt()
        return fadeIn(tween(duration)) + scaleIn(tween(duration), initialScale = 0.92f)
    }

    fun chipExit(intensity: Float): ExitTransition {
        if (intensity <= 0.05f) return ExitTransition.None
        val duration = (90 + (intensity * 60)).toInt()
        return fadeOut(tween(duration)) + scaleOut(tween(duration), targetScale = 0.92f)
    }

    fun expandPanel(intensity: Float): EnterTransition {
        if (intensity <= 0.05f) return EnterTransition.None
        return fadeIn(tween(150)) + expandVertically(tween(180))
    }

    fun collapsePanel(intensity: Float): ExitTransition {
        if (intensity <= 0.05f) return ExitTransition.None
        return fadeOut(tween(120)) + shrinkVertically(tween(150))
    }
}
