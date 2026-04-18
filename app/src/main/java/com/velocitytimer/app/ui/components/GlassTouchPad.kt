package com.velocitytimer.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.*
import com.velocitytimer.app.ui.theme.CyanGlow

/**
 * Full-height glass touch pad.
 *
 * Multi-touch is handled by tracking all active [PointerId]s in a mutable set.
 * The pad is "held" as long as any pointer is down — matching the behaviour of
 * the original React component which used a Set<number> for pointer IDs.
 *
 * @param side       "left" or "right" — affects glow gradient direction.
 * @param active     Whether this pad is currently being held.
 * @param accentColor Optional accent override (default CyanGlow).
 * @param onPressChange Callback with true when first pointer down, false when last lifts.
 */
@Composable
fun GlassTouchPad(
    side: String,
    active: Boolean,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanGlow
) {
    // Track active pointers so multi-finger placement keeps pad "held"
    val activePointers = remember { mutableStateOf(mutableSetOf<PointerId>()) }

    val glowAlpha by animateFloatAsState(
        targetValue      = if (active) 0.20f else 0.035f,
        animationSpec    = tween(durationMillis = 80),
        label            = "glowAlpha"
    )
    val borderAlpha by animateFloatAsState(
        targetValue      = if (active) 0.65f else 0.22f,
        animationSpec    = tween(durationMillis = 80),
        label            = "borderAlpha"
    )
    val edgeAlpha by animateFloatAsState(
        targetValue      = if (active) 0.85f else 0.0f,
        animationSpec    = tween(durationMillis = 100),
        label            = "edgeAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .drawBehind {
                val w = size.width
                val h = size.height

                // ── Base glass gradient ──────────────────────
                val gradStart = if (side == "left") Offset(0f, 0f) else Offset(w, 0f)
                val gradEnd   = if (side == "left") Offset(w * 0.65f, h) else Offset(w * 0.35f, h)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = glowAlpha),
                            accentColor.copy(alpha = glowAlpha * 0.35f),
                            Color.Transparent
                        ),
                        start = gradStart,
                        end   = gradEnd
                    )
                )

                // ── Top glare highlight ──────────────────────
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (active) 0.055f else 0.018f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY   = h * 0.22f
                    )
                )

                // ── Inner edge glow (active only) ────────────
                val edgeW = 2.5f
                if (edgeAlpha > 0f) {
                    val edgeX = if (side == "left") w - edgeW else 0f
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = edgeAlpha * 0.4f),
                                accentColor.copy(alpha = edgeAlpha),
                                accentColor.copy(alpha = edgeAlpha * 0.4f)
                            )
                        ),
                        topLeft = Offset(edgeX, 0f),
                        size    = Size(edgeW, h)
                    )
                }

                // ── Outer border ─────────────────────────────
                drawRect(
                    color = accentColor.copy(alpha = borderAlpha),
                    style = Stroke(width = 1f)
                )

                // ── Bloom glow when active ───────────────────
                if (active) {
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            color       = accentColor.copy(alpha = 0.0f).toArgb()
                            setShadowLayer(
                                80f, 0f, 0f,
                                accentColor.copy(alpha = 0.30f).toArgb()
                            )
                        }
                        canvas.nativeCanvas.drawRect(0f, 0f, w, h, paint)
                    }
                }
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        var changed = false
                        event.changes.forEach { change ->
                            change.consume()
                            if (change.pressed) {
                                if (activePointers.value.add(change.id)) changed = true
                            } else {
                                if (activePointers.value.remove(change.id)) changed = true
                            }
                        }
                        if (changed) {
                            onPressChange(activePointers.value.isNotEmpty())
                        }
                    }
                }
            }
    )
}
