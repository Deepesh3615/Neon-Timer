package com.velocitytimer.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velocitytimer.app.ui.theme.*

enum class LedColor { OFF, RED_DIM, RED, AMBER, GREEN, BLUE, WHITE }

private data class LedStyle(val base: Color, val glow: Color, val baseAlpha: Float)

private fun styleFor(c: LedColor) = when (c) {
    LedColor.OFF     -> LedStyle(Color(0xFF222228), Color.Transparent,   0.40f)
    LedColor.RED_DIM -> LedStyle(Color(0xFF781E1E), LedRed.copy(0.28f),  0.70f)
    LedColor.RED     -> LedStyle(LedRed,            LedRed.copy(0.90f),  1.00f)
    LedColor.AMBER   -> LedStyle(LedAmber,          LedAmber.copy(0.88f),1.00f)
    LedColor.GREEN   -> LedStyle(LedGreen,          LedGreen.copy(1.0f), 1.00f)
    LedColor.BLUE    -> LedStyle(LedBlue,           LedBlue.copy(0.65f), 0.88f)
    LedColor.WHITE   -> LedStyle(LedWhite,          LedWhite.copy(1.0f), 1.00f)
}

/**
 * Tiny round LED indicator.
 *
 * @param color  Current LED state colour.
 * @param blink  When true the LED pulses using an infinite animation —
 *               matching the original CSS `animate-blink-soft` animation.
 * @param size   Diameter of the LED dot (default 11 dp).
 */
@Composable
fun StatusLed(
    color: LedColor,
    blink: Boolean  = false,
    size:  Dp       = 11.dp,
    modifier: Modifier = Modifier
) {
    val style = styleFor(color)

    val infiniteTransition = rememberInfiniteTransition(label = "led_blink")
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue    = 0.30f,
        targetValue     = 1.00f,
        animationSpec   = infiniteRepeatable(
            animation  = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label           = "blinkAlpha"
    )

    val effectiveAlpha = if (blink) blinkAlpha * style.baseAlpha else style.baseAlpha

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f

        // ── Soft glow ring ────────────────────────────────────
        if (style.glow != Color.Transparent && effectiveAlpha > 0.15f) {
            drawIntoCanvas { canvas ->
                val glowPaint = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                    this.color  = style.glow.copy(alpha = 0f).toArgb()
                    setShadowLayer(
                        r * 3.2f, 0f, 0f,
                        style.glow.copy(alpha = effectiveAlpha * 0.75f).toArgb()
                    )
                }
                canvas.nativeCanvas.drawCircle(r, r, r * 1.9f, glowPaint)
            }
        }

        // ── Solid core ────────────────────────────────────────
        drawCircle(
            color  = style.base.copy(alpha = effectiveAlpha),
            radius = r
        )

        // ── Specular highlight ────────────────────────────────
        drawCircle(
            color  = Color.White.copy(alpha = effectiveAlpha * 0.25f),
            radius = r * 0.45f,
            center = Offset(r * 0.60f, r * 0.55f)
        )
    }
}
