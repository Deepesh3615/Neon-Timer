package com.velocitytimer.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.velocitytimer.app.navigation.Screen
import com.velocitytimer.app.ui.components.*
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.viewmodel.TimerState
import com.velocitytimer.app.viewmodel.TimerViewModel

@Composable
fun TimerScreen(
    navController: NavController,
    vm: TimerViewModel = viewModel()
) {
    val ui by vm.uiState.collectAsStateWithLifecycle()

    // ── Derive LED colours from state ─────────────────────────
    val (leftLed, rightLed, blink) = when (ui.timerState) {
        TimerState.IDLE     -> Triple(LedColor.RED_DIM, LedColor.RED_DIM, false)
        TimerState.ONE_HAND -> Triple(
            if (ui.leftDown) LedColor.AMBER else LedColor.RED_DIM,
            if (ui.rightDown) LedColor.AMBER else LedColor.RED_DIM,
            true
        )
        TimerState.HOLDING  -> Triple(LedColor.RED,   LedColor.RED,   true)
        TimerState.READY    -> Triple(LedColor.GREEN,  LedColor.GREEN,  false)
        TimerState.RUNNING  -> Triple(LedColor.BLUE,   LedColor.BLUE,   false)
        TimerState.STOPPED  -> Triple(LedColor.WHITE,  LedColor.WHITE,  false)
    }

    val timerVariant = when (ui.timerState) {
        TimerState.READY, TimerState.RUNNING -> TimerVariant.GREEN
        TimerState.STOPPED                   -> TimerVariant.WHITE
        TimerState.HOLDING                   -> TimerVariant.AMBER
        else                                 -> TimerVariant.GREEN
    }

    val displayMs = when (ui.timerState) {
        TimerState.RUNNING, TimerState.STOPPED -> ui.displayMs
        else -> ui.lastSolveMs ?: 0L
    }

    val hintText = when (ui.timerState) {
        TimerState.IDLE     -> "HOLD BOTH PADS TO ARM"
        TimerState.ONE_HAND -> "PLACE BOTH HANDS"
        TimerState.HOLDING  -> "HOLDING…"
        TimerState.READY    -> "RELEASE TO START"
        TimerState.RUNNING  -> ""
        TimerState.STOPPED  -> "TOUCH ANY PAD TO RESET"
    }

    val hintColor = when (ui.timerState) {
        TimerState.READY   -> LedGreen.copy(alpha = 0.55f)
        TimerState.HOLDING -> LedRed.copy(alpha = 0.45f)
        else               -> TextMuted.copy(alpha = 0.38f)
    }

    // Hide FAB while hands are active
    val interacting = ui.leftDown || ui.rightDown || ui.timerState == TimerState.RUNNING

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // ── Layer 0: Full-screen touch pads ───────────────────
        Row(modifier = Modifier.fillMaxSize()) {
            GlassTouchPad(
                side          = "left",
                active        = ui.leftDown,
                onPressChange = { vm.onLeftDown(it) },
                modifier      = Modifier.weight(1f)
            )
            // Spine divider (visual only — 1 dp, no touch handling)
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(CyanGlow.copy(alpha = 0.07f))
            )
            GlassTouchPad(
                side          = "right",
                active        = ui.rightDown,
                onPressChange = { vm.onRightDown(it) },
                modifier      = Modifier.weight(1f)
            )
        }

        // ── Layer 1: UI overlay (pointer-passthrough) ─────────
        Column(
            modifier              = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── LED row + Timer ───────────────────────────────
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Left LED
                StatusLed(color = leftLed, blink = blink, size = 11.dp)

                // 7-segment timer
                LedTimer(
                    ms          = displayMs,
                    variant     = timerVariant,
                    digitHeight = 80.dp
                )

                // Right LED
                StatusLed(color = rightLed, blink = blink, size = 11.dp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── State hint ────────────────────────────────────
            AnimatedContent(
                targetState  = hintText,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                label        = "hint"
            ) { hint ->
                Text(
                    text          = hint,
                    color         = hintColor,
                    fontSize      = 9.sp,
                    fontFamily    = MonoFont,
                    letterSpacing = 2.5.sp,
                    textAlign     = TextAlign.Center,
                    modifier      = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // ── Scramble / menu FAB ───────────────────────────
            AnimatedVisibility(
                visible    = !interacting,
                enter      = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.80f),
                exit       = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.80f)
            ) {
                Box(
                    modifier         = Modifier
                        .padding(bottom = 32.dp)
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(CyanGlow.copy(alpha = 0.07f))
                        .clickable { navController.navigate(Screen.Scramble.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector  = Icons.Rounded.Shuffle,
                        contentDescription = "Open scramble",
                        tint         = CyanGlow.copy(alpha = 0.80f),
                        modifier     = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
