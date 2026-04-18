package com.velocitytimer.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.velocitytimer.app.navigation.Screen
import com.velocitytimer.app.ui.components.GlassCard
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.viewmodel.SettingsViewModel

private val ACCENTS = listOf(
    "cyan"   to Color(0xFF00E5FF),
    "green"  to Color(0xFF00FF88),
    "amber"  to Color(0xFFFFB400),
    "violet" to Color(0xFFBB44FF)
)

@Composable
fun SettingsScreen(
    navController: NavController,
    vm: SettingsViewModel = viewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = CyanGlow.copy(0.8f))
            }
            Text("SETTINGS", color = CyanGlow.copy(0.7f), fontSize = 10.sp, fontFamily = MonoFont, letterSpacing = 4.sp)
            TextButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                Text("Profile →", color = CyanGlow.copy(0.55f), fontSize = 10.sp, fontFamily = MonoFont)
            }
        }

        Column(
            modifier            = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // ── DISPLAY ───────────────────────────────────────
            SectionLabel("DISPLAY")
            ToggleRow(
                label   = "Keep screen awake",
                sub     = "Prevents display dimming during solves",
                checked = settings.keepAwake
            ) { vm.update(settings.copy(keepAwake = it)) }

            // ── TIMER ─────────────────────────────────────────
            SectionLabel("TIMER")
            ToggleRow(
                label   = "Inspection timer",
                sub     = "WCA-style 15-second inspection countdown",
                checked = settings.inspection
            ) { vm.update(settings.copy(inspection = it)) }

            // Hold sensitivity slider
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                "Hold sensitivity",
                                color         = TextPrimary.copy(0.85f),
                                fontSize      = 12.sp,
                                fontFamily    = MonoFont,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                "Time both pads must be held before READY",
                                color      = TextMuted,
                                fontSize   = 10.sp,
                                fontFamily = MonoFont
                            )
                        }
                        Text(
                            "${settings.holdMs} ms",
                            color      = LedGreen,
                            fontSize   = 13.sp,
                            fontFamily = MonoFont
                        )
                    }
                    Slider(
                        value         = settings.holdMs.toFloat(),
                        onValueChange = { vm.update(settings.copy(holdMs = it.toInt())) },
                        valueRange    = 200f..1000f,
                        steps         = 15,   // (1000-200)/50 - 1
                        colors        = SliderDefaults.colors(
                            thumbColor       = CyanGlow,
                            activeTrackColor = CyanGlow
                        ),
                        modifier      = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // ── FEEDBACK ──────────────────────────────────────
            SectionLabel("FEEDBACK")
            ToggleRow("Sound", "Audio cues on state changes", settings.sound) {
                vm.update(settings.copy(sound = it))
            }
            ToggleRow("Vibration", "Haptic feedback on stop", settings.vibration) {
                vm.update(settings.copy(vibration = it))
            }

            // ── THEME ACCENT ──────────────────────────────────
            SectionLabel("THEME ACCENT")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Glow colour", color = TextPrimary.copy(0.85f), fontSize = 12.sp, fontFamily = MonoFont, letterSpacing = 0.5.sp)
                    Text("Touch pad and UI highlights", color = TextMuted, fontSize = 10.sp, fontFamily = MonoFont)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ACCENTS.forEach { (id, col) ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .border(
                                        width  = if (settings.accent == id) 2.dp else 0.dp,
                                        color  = Color.White,
                                        shape  = CircleShape
                                    )
                                    .clickable { vm.update(settings.copy(accent = id)) }
                            )
                        }
                    }
                }
            }

            // ── DATA ──────────────────────────────────────────
            SectionLabel("DATA")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cloud sync", color = TextPrimary.copy(0.85f), fontSize = 12.sp, fontFamily = MonoFont, letterSpacing = 0.5.sp)
                        Text("Cross-device backup (coming soon)", color = TextMuted, fontSize = 10.sp, fontFamily = MonoFont)
                    }
                    Text("SOON", color = TextMuted.copy(0.35f), fontSize = 8.sp, fontFamily = MonoFont, letterSpacing = 3.sp)
                }
            }

            // ── APP ───────────────────────────────────────────
            SectionLabel("APP")
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", color = TextPrimary.copy(0.7f), fontSize = 12.sp, fontFamily = MonoFont)
                    Text("1.0.0", color = TextMuted, fontSize = 12.sp, fontFamily = MonoFont)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color         = CyanGlow.copy(0.38f),
        fontSize      = 8.sp,
        fontFamily    = MonoFont,
        letterSpacing = 3.sp,
        modifier      = Modifier.padding(top = 6.dp, start = 2.dp)
    )
}

@Composable
private fun ToggleRow(
    label:     String,
    sub:       String,
    checked:   Boolean,
    onToggle:  (Boolean) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(label, color = TextPrimary.copy(0.85f), fontSize = 12.sp, fontFamily = MonoFont, letterSpacing = 0.5.sp)
                Text(sub,   color = TextMuted,               fontSize = 10.sp, fontFamily = MonoFont)
            }
            Switch(
                checked         = checked,
                onCheckedChange = onToggle,
                colors          = SwitchDefaults.colors(
                    checkedThumbColor   = Color.Black,
                    checkedTrackColor   = CyanGlow,
                    uncheckedTrackColor = Color.White.copy(0.10f),
                    uncheckedThumbColor = TextMuted
                )
            )
        }
    }
}
