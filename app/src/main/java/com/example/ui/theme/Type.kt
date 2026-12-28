package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.l10n.ScriptCategory

val DisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
)

// Heebo renders both modern English and crisp Hebrew seamlessly
val BodyFontFamily = FontFamily(
    Font(R.font.heebo, FontWeight.Normal),
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
)

private val LatinTypography: Typography by lazy {
    buildTypography(
        headingFont = DisplayFontFamily,
        bodyFont = BodyFontFamily,
        lineHeightScale = 1.0f,
        tightTracking = true,
    )
}

private val HebrewTypography: Typography by lazy {
    buildTypography(
        headingFont = BodyFontFamily,
        bodyFont = BodyFontFamily,
        lineHeightScale = 1.05f,
        tightTracking = false,
    )
}

// System sans-serif provides full native shaping for Arabic/Urdu ligatures,
// Devanagari matras, Bengali conjuncts, Cyrillic, and CJK glyphs with zero APK bloat.
private val ComplexScriptTypography: Typography by lazy {
    buildTypography(
        headingFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        lineHeightScale = 1.18f,
        tightTracking = false,
    )
}

private val CjkTypography: Typography by lazy {
    buildTypography(
        headingFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        lineHeightScale = 1.14f,
        tightTracking = false,
    )
}

private val CyrillicTypography: Typography by lazy {
    buildTypography(
        headingFont = FontFamily.SansSerif,
        bodyFont = FontFamily.SansSerif,
        lineHeightScale = 1.06f,
        tightTracking = false,
    )
}

fun lifeOsTypography(script: ScriptCategory = ScriptCategory.LATIN): Typography = when (script) {
    ScriptCategory.LATIN -> LatinTypography
    ScriptCategory.HEBREW -> HebrewTypography
    ScriptCategory.ARABIC, ScriptCategory.DEVANAGARI, ScriptCategory.BENGALI -> ComplexScriptTypography
    ScriptCategory.CJK -> CjkTypography
    ScriptCategory.CYRILLIC -> CyrillicTypography
}

private fun buildTypography(
    headingFont: FontFamily,
    bodyFont: FontFamily,
    lineHeightScale: Float,
    tightTracking: Boolean,
): Typography {
    fun lh(base: Float) = (base * lineHeightScale).sp
    return Typography(
        displaySmall = TextStyle(
            fontFamily = headingFont,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = lh(36f),
            letterSpacing = if (tightTracking) (-0.5).sp else 0.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = lh(30f),
            letterSpacing = if (tightTracking) (-0.3).sp else 0.sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = lh(26f),
            letterSpacing = if (tightTracking) (-0.2).sp else 0.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = lh(24f),
        ),
        titleMedium = TextStyle(
            fontFamily = headingFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = lh(22f),
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = lh(20f),
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = lh(22f),
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = lh(20f),
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = lh(17f),
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = lh(18f),
            letterSpacing = if (tightTracking) 0.1.sp else 0.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = lh(16f),
            letterSpacing = if (tightTracking) 0.2.sp else 0.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = if (tightTracking) MonoFontFamily else bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = lh(14f),
            letterSpacing = if (tightTracking) 0.25.sp else 0.sp,
        ),
    )
}

val Typography = lifeOsTypography(ScriptCategory.LATIN)
