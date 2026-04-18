package com.velocitytimer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.utils.TimeFormatter

/**
 * Compact glass-style statistic card.
 *
 * @param label     Short label displayed above the value (e.g. "ao5").
 * @param valueMs   Time in milliseconds — formatted automatically.
 *                  Pass null to display "—".
 * @param textValue Override string — used for non-time values like "42 solves".
 * @param accent    When true, renders value in LED-green with a cyan border.
 */
@Composable
fun StatCard(
    label:      String,
    valueMs:    Long?,
    textValue:  String?  = null,
    accent:     Boolean  = false,
    modifier:   Modifier = Modifier
) {
    val display = when {
        textValue != null -> textValue
        valueMs   == null -> "—"
        else              -> TimeFormatter.format(valueMs)
    }

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(GlassCard)
            .border(
                width  = 1.dp,
                color  = if (accent) CyanBorder else GlassCardBorder,
                shape  = shape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text          = label.uppercase(),
            color         = TextMuted,
            fontSize      = 9.sp,
            fontFamily    = MonoFont,
            letterSpacing = 2.5.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text          = display,
            color         = if (accent) LedGreen else TextPrimary,
            fontSize      = 22.sp,
            fontFamily    = MonoFont,
            letterSpacing = 0.5.sp
        )
    }
}
