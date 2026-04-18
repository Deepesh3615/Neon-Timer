package com.velocitytimer.app.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.utils.TimeFormatter

// ── Segment bitmask for digits 0-9 ───────────────────────────
// Index: 0=top  1=top-right  2=bot-right  3=bottom
//        4=bot-left  5=top-left  6=middle
private val SEGMENTS: Map<Char, BooleanArray> = mapOf(
    '0' to booleanArrayOf(true,  true,  true,  true,  true,  true,  false),
    '1' to booleanArrayOf(false, true,  true,  false, false, false, false),
    '2' to booleanArrayOf(true,  true,  false, true,  true,  false, true),
    '3' to booleanArrayOf(true,  true,  true,  true,  false, false, true),
    '4' to booleanArrayOf(false, true,  true,  false, false, true,  true),
    '5' to booleanArrayOf(true,  false, true,  true,  false, true,  true),
    '6' to booleanArrayOf(true,  false, true,  true,  true,  true,  true),
    '7' to booleanArrayOf(true,  true,  true,  false, false, false, false),
    '8' to booleanArrayOf(true,  true,  true,  true,  true,  true,  true),
    '9' to booleanArrayOf(true,  true,  true,  true,  false, true,  true)
)

enum class TimerVariant { GREEN, AMBER, WHITE, RED, CYAN }

@Composable
fun LedTimer(
    ms: Long,
    variant: TimerVariant = TimerVariant.GREEN,
    digitHeight: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val color = when (variant) {
        TimerVariant.GREEN -> LedGreen
        TimerVariant.AMBER -> LedAmber
        TimerVariant.WHITE -> LedWhite
        TimerVariant.RED   -> LedRed
        TimerVariant.CYAN  -> CyanGlow
    }
    val text = TimeFormatter.format(ms)

    Row(
        modifier           = modifier,
        verticalAlignment  = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        for (ch in text) {
            when (ch) {
                '.' -> DecimalDot(color = color, height = digitHeight)
                ':' -> ColonSep(color = color, height = digitHeight)
                else -> SevenSegDigit(char = ch, color = color, height = digitHeight)
            }
        }
    }
}

// ── Single 7-segment digit ────────────────────────────────────
@Composable
private fun SevenSegDigit(char: Char, color: Color, height: Dp) {
    val segs = SEGMENTS[char] ?: return
    val w    = height * 0.56f

    Canvas(modifier = Modifier.size(w, height)) {
        val W = size.width
        val H = size.height
        val T = W * 0.165f     // segment thickness
        val G = W * 0.030f     // gap between segments
        val R = T * 0.38f      // corner radius

        // Segment geometry: [x, y, width, height]
        val defs = arrayOf(
            // a  top horizontal
            floatArrayOf(T + G,          G,           W - 2*T - 2*G,  T),
            // b  top-right vertical
            floatArrayOf(W - T,          T + G,       T,              H/2 - T - 2*G),
            // c  bot-right vertical
            floatArrayOf(W - T,          H/2 + G,     T,              H/2 - T - 2*G),
            // d  bottom horizontal
            floatArrayOf(T + G,          H - T - G,   W - 2*T - 2*G,  T),
            // e  bot-left vertical
            floatArrayOf(0f,             H/2 + G,     T,              H/2 - T - 2*G),
            // f  top-left vertical
            floatArrayOf(0f,             T + G,        T,             H/2 - T - 2*G),
            // g  middle horizontal
            floatArrayOf(T + G,          H/2 - T/2,   W - 2*T - 2*G,  T)
        )

        defs.forEachIndexed { i, d ->
            val on = segs[i]
            if (on) {
                // Soft glow behind active segment
                drawIntoCanvas { canvas ->
                    val glowPaint = Paint().asFrameworkPaint().apply {
                        isAntiAlias  = true
                        this.color   = color.copy(alpha = 0f).toArgb()
                        setShadowLayer(T * 2.8f, 0f, 0f, color.copy(alpha = 0.55f).toArgb())
                    }
                    canvas.nativeCanvas.drawRoundRect(
                        d[0] - G, d[1] - G,
                        d[0] + d[2] + G, d[1] + d[3] + G,
                        R * 2f, R * 2f,
                        glowPaint
                    )
                }
                // Solid core
                drawRoundRect(
                    color        = color.copy(alpha = 0.96f),
                    topLeft      = Offset(d[0], d[1]),
                    size         = Size(d[2], d[3]),
                    cornerRadius = CornerRadius(R, R)
                )
            } else {
                // Dim ghost segment
                drawRoundRect(
                    color        = color.copy(alpha = 0.055f),
                    topLeft      = Offset(d[0], d[1]),
                    size         = Size(d[2], d[3]),
                    cornerRadius = CornerRadius(R, R)
                )
            }
        }
    }
}

// ── Decimal dot separator ─────────────────────────────────────
@Composable
private fun DecimalDot(color: Color, height: Dp) {
    val dotSz = height * 0.13f
    Box(
        modifier          = Modifier
            .width(dotSz * 1.7f)
            .height(height)
            .padding(bottom = height * 0.03f),
        contentAlignment  = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.size(dotSz)) {
            val r = size.minDimension / 2f
            // Glow
            drawIntoCanvas { canvas ->
                val p = Paint().asFrameworkPaint().apply {
                    isAntiAlias = true
                    this.color  = color.copy(alpha = 0f).toArgb()
                    setShadowLayer(r * 3f, 0f, 0f, color.copy(alpha = 0.6f).toArgb())
                }
                canvas.nativeCanvas.drawCircle(r, r, r * 1.5f, p)
            }
            drawCircle(color = color.copy(alpha = 0.96f), radius = r)
        }
    }
}

// ── Colon separator (for minutes) ────────────────────────────
@Composable
private fun ColonSep(color: Color, height: Dp) {
    val dotSz = height * 0.10f
    Column(
        modifier              = Modifier
            .width(dotSz * 2f)
            .height(height),
        verticalArrangement   = Arrangement.Center,
        horizontalAlignment   = Alignment.CenterHorizontally
    ) {
        repeat(2) { idx ->
            Canvas(modifier = Modifier.size(dotSz)) {
                drawCircle(color = color.copy(alpha = 0.90f))
            }
            if (idx == 0) Spacer(modifier = Modifier.height(dotSz * 1.2f))
        }
    }
}
