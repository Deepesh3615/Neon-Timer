package com.velocitytimer.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.velocitytimer.app.navigation.Screen
import com.velocitytimer.app.ui.components.StatCard
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.utils.TimeFormatter
import com.velocitytimer.app.viewmodel.ProfileViewModel
import com.velocitytimer.app.viewmodel.ScrambleViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    profileVm:     ProfileViewModel  = viewModel(),
    solveVm:       ScrambleViewModel = viewModel()
) {
    val profile by profileVm.profile.collectAsStateWithLifecycle()
    val stats   by solveVm.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Redirect to create-profile if none exists
    LaunchedEffect(profile) {
        if (profile == null) {
            navController.navigate(Screen.CreateProfile.route) {
                popUpTo(Screen.Profile.route) { inclusive = true }
            }
        }
    }

    // ── Logout dialog ─────────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text("Sign out?", color = TextPrimary, fontFamily = MonoFont, fontSize = 16.sp)
            },
            text = {
                Text("This will clear your local profile. Your solve history is kept.",
                    color = TextMuted, fontFamily = MonoFont)
            },
            confirmButton = {
                TextButton(onClick = {
                    profileVm.deleteProfile()
                    showLogoutDialog = false
                    navController.navigate(Screen.CreateProfile.route) {
                        popUpTo(Screen.Timer.route) { inclusive = false }
                    }
                }) { Text("Sign out", color = LedRed, fontFamily = MonoFont) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = CyanGlow, fontFamily = MonoFont)
                }
            },
            containerColor = SurfaceColor
        )
    }

    profile?.let { p ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Header ────────────────────────────────────────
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
                Text("PROFILE", color = CyanGlow.copy(0.7f), fontSize = 10.sp, fontFamily = MonoFont, letterSpacing = 4.sp)
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(Icons.Rounded.Logout, "Sign out", tint = CyanGlow.copy(0.8f))
                }
            }

            // ── Avatar hero card ──────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(CyanGlow.copy(0.07f), Color.Transparent),
                            radius = 420f
                        )
                    )
                    .border(1.dp, CyanGlow.copy(0.15f), RoundedCornerShape(24.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar circle with glow
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(CyanGlow.copy(0.40f), CyanGlow.copy(0.05f))
                            )
                        )
                        .border(1.dp, CyanGlow.copy(0.52f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(p.avatar, fontSize = 44.sp)
                }
                Spacer(Modifier.height(14.dp))
                Text(p.username, color = TextPrimary, fontSize = 20.sp, fontFamily = MonoFont, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Local profile · ready for cloud sync",
                    color      = TextMuted,
                    fontSize   = 10.sp,
                    fontFamily = MonoFont,
                    textAlign  = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))

            // ── Personal best highlight ───────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.Black)
                    .border(1.dp, CyanGlow.copy(0.22f), RoundedCornerShape(22.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "PERSONAL BEST",
                        color         = TextMuted,
                        fontSize      = 9.sp,
                        fontFamily    = MonoFont,
                        letterSpacing = 3.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        TimeFormatter.format(stats.bestMs),
                        color     = LedGreen,
                        fontSize  = 52.sp,
                        fontFamily = MonoFont,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Stat cards ────────────────────────────────────
            Column(
                modifier            = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ao5",  stats.ao5Ms,  accent = true, modifier = Modifier.weight(1f))
                    StatCard("ao12", stats.ao12Ms, accent = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("ao100",       stats.ao100Ms, modifier = Modifier.weight(1f))
                    StatCard("Session avg", stats.meanMs,  modifier = Modifier.weight(1f))
                }
                StatCard(
                    label     = "Total solves",
                    valueMs   = null,
                    textValue = "${stats.totalSolves}",
                    modifier  = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))

            // Link to full session
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(GlassCard)
                    .border(1.dp, CyanGlow.copy(0.22f), RoundedCornerShape(18.dp))
                    .clickable { navController.navigate(Screen.Scramble.route) }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "View full session →",
                    color         = CyanGlow.copy(0.75f),
                    fontSize      = 11.sp,
                    fontFamily    = MonoFont,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}
