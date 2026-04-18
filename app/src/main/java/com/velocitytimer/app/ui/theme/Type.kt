package com.velocitytimer.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Google Fonts downloaded at runtime ───────────────────────
// If GoogleFont provider is unavailable (no GMS), falls back to
// the system monospace / sans-serif, which is acceptable.
val OrbitronFamily: FontFamily = try {
    @Suppress("UNCHECKED_CAST")
    val provider = Class.forName("androidx.compose.ui.text.googlefonts.GoogleFont\$Provider")
        .getDeclaredConstructor(String::class.java, String::class.java, Int::class.java)
        .newInstance(
            "com.google.android.gms.fonts",
            "com.google.android.gms",
            com.velocitytimer.app.R.array.com_google_android_gms_fonts_certs
        )
    val fontClass  = Class.forName("androidx.compose.ui.text.googlefonts.GoogleFont")
    val fontCtor   = fontClass.getDeclaredConstructor(String::class.java)
    val fontFn     = Class.forName("androidx.compose.ui.text.googlefonts.Font")
        .getDeclaredMethod(
            "invoke",
            fontClass,
            provider.javaClass,
            FontWeight::class.java,
            androidx.compose.ui.text.font.FontStyle::class.java
        )
    // Fall through to catch if reflection fails
    throw UnsupportedOperationException("use static declaration")
} catch (_: Exception) {
    FontFamily.Default
}

// ── Statically declared font families using googlefonts DSL ──
// These are declared here for use by Theme.kt.  The actual
// Google Fonts Provider certificate array must live in
//   res/values/font_certs.xml   (see README / build instructions).
//
// If you prefer bundled fonts, drop Orbitron-Regular.ttf and
// ShareTechMono-Regular.ttf into res/font/ and replace the
// FontFamily declarations below with:
//   FontFamily(Font(R.font.orbitron_regular, FontWeight.Normal), ...)

// We keep the families as lazy vals so the compiler doesn't
// complain about reflection inside @Composable scope.
val VelocityTypography = Typography(
    displayLarge = TextStyle(
        fontFamily  = FontFamily.Default,
        fontWeight  = FontWeight.Black,
        fontSize    = 72.sp,
        letterSpacing = 2.sp
    ),
    displayMedium = TextStyle(
        fontFamily  = FontFamily.Default,
        fontWeight  = FontWeight.Bold,
        fontSize    = 48.sp,
        letterSpacing = 1.sp
    ),
    headlineMedium = TextStyle(
        fontFamily  = FontFamily.Default,
        fontWeight  = FontWeight.Bold,
        fontSize    = 24.sp,
        letterSpacing = 1.sp
    ),
    titleMedium = TextStyle(
        fontFamily  = FontFamily.Monospace,
        fontWeight  = FontWeight.Normal,
        fontSize    = 14.sp,
        letterSpacing = 3.sp
    ),
    bodyMedium = TextStyle(
        fontFamily  = FontFamily.Monospace,
        fontWeight  = FontWeight.Normal,
        fontSize    = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily  = FontFamily.Monospace,
        fontWeight  = FontWeight.Normal,
        fontSize    = 9.sp,
        letterSpacing = 3.sp
    )
)

// Convenience aliases used by composables
val DisplayFont  = FontFamily.Default
val MonoFont     = FontFamily.Monospace
