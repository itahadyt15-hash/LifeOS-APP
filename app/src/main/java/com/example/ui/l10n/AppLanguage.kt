package com.example.ui.l10n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class ScriptCategory {
    LATIN,
    HEBREW,
    ARABIC,
    DEVANAGARI,
    BENGALI,
    CJK,
    CYRILLIC,
}

@Immutable
enum class AppLanguage(
    val code: String,
    val shortBadge: String,
    val nativeName: String,
    val englishName: String,
    val aiLanguageName: String,
    val isRtl: Boolean,
    val scriptCategory: ScriptCategory,
) {
    ENGLISH("en", "EN", "English", "English", "English", false, ScriptCategory.LATIN),
    MANDARIN("zh", "中文", "简体中文", "Mandarin Chinese", "Simplified Mandarin Chinese", false, ScriptCategory.CJK),
    HINDI("hi", "हि", "हिन्दी", "Hindi", "Hindi", false, ScriptCategory.DEVANAGARI),
    SPANISH("es", "ES", "Español", "Spanish", "Spanish", false, ScriptCategory.LATIN),
    FRENCH("fr", "FR", "Français", "French", "French", false, ScriptCategory.LATIN),
    ARABIC("ar", "عر", "العربية", "Arabic (Standard)", "Modern Standard Arabic", true, ScriptCategory.ARABIC),
    BENGALI("bn", "বা", "বাংলা", "Bengali", "Bengali", false, ScriptCategory.BENGALI),
    PORTUGUESE("pt", "PT", "Português", "Portuguese", "Portuguese", false, ScriptCategory.LATIN),
    RUSSIAN("ru", "RU", "Русский", "Russian", "Russian", false, ScriptCategory.CYRILLIC),
    URDU("ur", "اردو", "اردو", "Urdu", "Urdu", true, ScriptCategory.ARABIC),
    HEBREW("he", "עב", "עברית", "Hebrew", "Hebrew", true, ScriptCategory.HEBREW),
    GERMAN("de", "DE", "Deutsch", "German", "German", false, ScriptCategory.LATIN),
    JAPANESE("ja", "日", "日本語", "Japanese", "Japanese", false, ScriptCategory.CJK);

    fun toJavaLocale(): Locale = Locale.forLanguageTag(code)

    companion object {
        val supportedCodes: Set<String> = entries.map { it.code }.toSet()

        fun fromCode(code: String?, legacyUseHebrewRtl: Boolean = false): AppLanguage {
            val normalized = code?.trim()?.lowercase(Locale.US)
            if (!normalized.isNullOrEmpty()) {
                entries.firstOrNull { it.code == normalized }?.let { return it }
            }
            return if (legacyUseHebrewRtl) HEBREW else ENGLISH
        }
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

/**
 * Isolates inherently left-to-right technical strings (URLs, email addresses, ISO dates,
 * confidence scores, monospace IDs) so they render in proper order inside RTL paragraphs.
 */
fun ltrIsolate(text: String): String {
    if (text.isEmpty()) return text
    return "\u2066$text\u2069"
}
