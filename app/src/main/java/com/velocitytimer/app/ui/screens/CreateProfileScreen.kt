package com.velocitytimer.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.velocitytimer.app.navigation.Screen
import com.velocitytimer.app.ui.theme.*
import com.velocitytimer.app.viewmodel.ProfileViewModel

private val AVATARS = listOf(
    "🧊", "🟦", "🟥", "🟨", "🟩", "🟧",
    "⚡", "🔥", "🌀", "💎", "🚀", "🧠"
)

@Composable
fun CreateProfileScreen(
    navController: NavController,
    vm: ProfileViewModel = viewModel()
) {
    var username     by remember { mutableStateOf("") }
    var avatar       by remember { mutableStateOf("🧊") }
    val focusManager = LocalFocusManager.current

    fun submit() {
        focusManager.clearFocus()
        vm.createProfile(username, avatar)
        navController.navigate(Screen.Profile.route) {
            popUpTo(Screen.CreateProfile.route) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))

        // ── Header ────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = CyanGlow.copy(0.8f))
            }
            Text(
                "NEW PROFILE",
                color         = CyanGlow.copy(0.7f),
                fontSize      = 10.sp,
                fontFamily    = MonoFont,
                letterSpacing = 4.sp
            )
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(32.dp))

        // ── Welcome text ──────────────────────────────────────
        Text(
            "Welcome, cuber.",
            color         = TextPrimary,
            fontSize      = 24.sp,
            fontFamily    = MonoFont,
            letterSpacing = 1.sp,
            modifier      = Modifier.fillMaxWidth(),
            textAlign     = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Set up your local profile.\nCloud sync coming soon.",
            color      = TextMuted,
            fontSize   = 13.sp,
            fontFamily = MonoFont,
            modifier   = Modifier.fillMaxWidth(),
            textAlign  = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(28.dp))

        // ── Avatar preview ────────────────────────────────────
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(CyanGlow.copy(0.40f), CyanGlow.copy(0.04f))
                        )
                    )
                    .border(1.dp, CyanGlow.copy(0.52f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(avatar, fontSize = 52.sp)
            }
        }

        Spacer(Modifier.height(28.dp))

        // ── Username field ────────────────────────────────────
        Text(
            "USERNAME",
            color         = TextMuted,
            fontSize      = 9.sp,
            fontFamily    = MonoFont,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value         = username,
            onValueChange = { if (it.length <= 20) username = it },
            placeholder   = {
                Text("speedcuber", color = TextMuted.copy(0.45f), fontFamily = MonoFont)
            },
            singleLine    = true,
            modifier      = Modifier.fillMaxWidth(),
            shape         = RoundedCornerShape(14.dp),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = CyanGlow,
                unfocusedBorderColor = GlassCardBorder,
                focusedTextColor     = TextPrimary,
                unfocusedTextColor   = TextPrimary,
                cursorColor          = CyanGlow,
                focusedContainerColor   = GlassCard,
                unfocusedContainerColor = GlassCard
            ),
            textStyle     = TextStyle(
                fontFamily    = MonoFont,
                fontSize      = 16.sp,
                letterSpacing = 1.sp,
                color         = TextPrimary
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        Spacer(Modifier.height(24.dp))

        // ── Avatar grid ───────────────────────────────────────
        Text(
            "CHOOSE AVATAR",
            color         = TextMuted,
            fontSize      = 9.sp,
            fontFamily    = MonoFont,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(12.dp))

        val cols = 6
        val rows = (AVATARS.size + cols - 1) / cols
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(rows) { row ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(cols) { col ->
                        val idx = row * cols + col
                        if (idx < AVATARS.size) {
                            val a       = AVATARS[idx]
                            val selected = a == avatar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) CyanGlow.copy(0.14f) else GlassCard
                                    )
                                    .border(
                                        width  = if (selected) 1.dp else 0.5.dp,
                                        color  = if (selected) CyanGlow.copy(0.65f) else GlassCardBorder,
                                        shape  = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { avatar = a },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(a, fontSize = 26.sp)
                            }
                        } else {
                            // Empty cell for grid alignment
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(36.dp))

        // ── Create button ─────────────────────────────────────
        Button(
            onClick   = ::submit,
            modifier  = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape     = RoundedCornerShape(16.dp),
            colors    = ButtonDefaults.buttonColors(
                containerColor = CyanGlow.copy(0.88f),
                contentColor   = Color.Black
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(
                "CREATE PROFILE",
                fontSize      = 11.sp,
                fontFamily    = MonoFont,
                letterSpacing = 3.sp
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}
