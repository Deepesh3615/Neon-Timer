package com.velocitytimer.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.velocitytimer.app.navigation.Screen
import com.velocitytimer.app.ui.components.GlassCard
import com.velocitytimer.app.ui.components.StatCard
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.utils.TimeFormatter
import com.velocitytimer.app.viewmodel.ScrambleViewModel

@Composable
fun ScrambleScreen(
    navController: NavController,
    vm: ScrambleViewModel = viewModel()
) {
    val ui by vm.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    // ── Confirm-clear dialog ──────────────────────────────────
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text("Clear all solves?",
                    color      = TextPrimary,
                    fontFamily = MonoFont,
                    fontSize   = 16.sp)
            },
            text = {
                Text("This cannot be undone.",
                    color      = TextMuted,
                    fontFamily = MonoFont)
            },
            confirmButton = {
                TextButton(onClick = { vm.clearSolves(); showClearDialog = false }) {
                    Text("Clear", color = LedRed, fontFamily = MonoFont)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = CyanGlow, fontFamily = MonoFont)
                }
            },
            containerColor = SurfaceColor
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
    ) {
        // ── Sticky header ─────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.95f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = CyanGlow.copy(0.8f))
            }
            Text(
                "SCRAMBLE",
                color         = CyanGlow.copy(0.7f),
                fontSize      = 10.sp,
                fontFamily    = MonoFont,
                letterSpacing = 4.sp
            )
            Row {
                IconButton(onClick = { vm.newScramble() }) {
                    Icon(Icons.Rounded.Refresh, "New scramble", tint = CyanGlow.copy(0.8f))
                }
                IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                    Icon(Icons.Rounded.Person, "Profile", tint = CyanGlow.copy(0.8f))
                }
                IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                    Icon(Icons.Rounded.Settings, "Settings", tint = CyanGlow.copy(0.8f))
                }
            }
        }

        // ── Scrollable content ────────────────────────────────
        LazyColumn(
            modifier        = Modifier.fillMaxSize(),
            contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Scramble card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = 18.dp) {
                    Column {
                        Text(
                            "3×3 · WCA · ${ui.scramble.split(" ").size} MOVES",
                            color         = TextMuted,
                            fontSize      = 9.sp,
                            fontFamily    = MonoFont,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        // Colour-code modifiers: ' = amber, 2 = soft blue, plain = white
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            ui.scramble.split(" ").forEach { move ->
                                val col = when {
                                    move.endsWith("'") -> LedAmber.copy(0.9f)
                                    move.endsWith("2") -> LedBlue.copy(0.85f)
                                    else               -> TextPrimary
                                }
                                Text(
                                    text          = move,
                                    color         = col,
                                    fontSize      = 18.sp,
                                    fontFamily    = MonoFont,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Last + Best row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.015f))
                        .border(1.dp, CyanGlow.copy(0.12f), RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Column {
                        Text("LAST SOLVE", color = TextMuted, fontSize = 9.sp, fontFamily = MonoFont, letterSpacing = 2.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(TimeFormatter.format(ui.lastMs), color = LedGreen, fontSize = 36.sp, fontFamily = MonoFont)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BEST", color = TextMuted, fontSize = 9.sp, fontFamily = MonoFont, letterSpacing = 2.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(TimeFormatter.format(ui.bestMs), color = LedAmber, fontSize = 22.sp, fontFamily = MonoFont)
                    }
                }
            }

            // Section header — statistics
            item {
                Text(
                    "STATISTICS · ${ui.totalSolves} SOLVES",
                    color         = CyanGlow.copy(0.38f),
                    fontSize      = 8.sp,
                    fontFamily    = MonoFont,
                    letterSpacing = 3.sp,
                    modifier      = Modifier.padding(top = 4.dp, start = 2.dp)
                )
            }

            // ao5 + ao12
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ao5",  ui.ao5Ms,  accent = true, modifier = Modifier.weight(1f))
                    StatCard("ao12", ui.ao12Ms, accent = true, modifier = Modifier.weight(1f))
                }
            }
            // ao25 + ao50
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ao25", ui.ao25Ms, modifier = Modifier.weight(1f))
                    StatCard("ao50", ui.ao50Ms, modifier = Modifier.weight(1f))
                }
            }
            // ao100 + session mean
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ao100",       ui.ao100Ms, modifier = Modifier.weight(1f))
                    StatCard("Session avg", ui.meanMs,  modifier = Modifier.weight(1f))
                }
            }
            // Total solves
            item {
                StatCard(
                    label     = "Total solves",
                    valueMs   = null,
                    textValue = "${ui.totalSolves}",
                    modifier  = Modifier.fillMaxWidth()
                )
            }

            // Recent solves header
            item {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "RECENT SOLVES",
                        color         = CyanGlow.copy(0.38f),
                        fontSize      = 8.sp,
                        fontFamily    = MonoFont,
                        letterSpacing = 3.sp,
                        modifier      = Modifier.padding(start = 2.dp)
                    )
                    if (ui.solves.isNotEmpty()) {
                        TextButton(onClick = { showClearDialog = true }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = null,
                                tint     = LedRed.copy(0.65f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Clear", color = LedRed.copy(0.65f), fontSize = 11.sp, fontFamily = MonoFont)
                        }
                    }
                }
            }

            // Empty state
            if (ui.solves.isEmpty()) {
                item {
                    Box(
                        modifier         = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(GlassCard)
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No solves yet — go time one!",
                            color     = TextMuted,
                            fontSize  = 13.sp,
                            fontFamily = MonoFont,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Solve rows — newest first, up to 50
            val recent = ui.solves.asReversed().take(50)
            itemsIndexed(recent) { idx, solve ->
                val isBest = solve.effectiveTimeMs == ui.bestMs
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (idx == 0) CyanGlow.copy(alpha = 0.03f)
                            else          Color.White.copy(alpha = 0.012f)
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "#${ui.solves.size - idx}",
                        color      = TextDim,
                        fontSize   = 11.sp,
                        fontFamily = MonoFont
                    )
                    Text(
                        TimeFormatter.format(solve.effectiveTimeMs),
                        color      = if (isBest) LedGreen else TextPrimary.copy(0.85f),
                        fontSize   = 16.sp,
                        fontFamily = MonoFont,
                        fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
