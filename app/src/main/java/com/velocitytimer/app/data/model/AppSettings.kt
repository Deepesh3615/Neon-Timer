package com.velocitytimer.app.data.model

data class AppSettings(
    val keepAwake:       Boolean = true,
    val inspection:      Boolean = false,
    val holdMs:          Int     = 500,
    val sound:           Boolean = false,
    val vibration:       Boolean = true,
    val accent:          String  = "cyan"   // "cyan" | "green" | "amber" | "violet"
)
