package com.velocitytimer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.velocitytimer.app.ui.theme.GlassCard as GlassCardColor
import com.velocitytimer.app.ui.theme.GlassCardBorder

/**
 * Reusable frosted-glass card surface.
 * Matches the `.glass-card` CSS utility from the original web app.
 */
@Composable
fun GlassCard(
    modifier:       Modifier  = Modifier,
    cornerRadius:   Dp        = 20.dp,
    contentPadding: Dp        = 16.dp,
    content:        @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassCardColor)
            .border(width = 1.dp, color = GlassCardBorder, shape = shape)
            .padding(contentPadding),
        content = content
    )
}
