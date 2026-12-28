package com.example.security

import com.example.data.RiskLevel
import com.example.ui.l10n.EnglishStrings
import com.example.ui.l10n.LifeOsStrings
import com.example.ui.l10n.ltrIsolate
import java.net.URI

data class HeuristicScanResult(
    val riskLevel: RiskLevel,
    val confidenceScore: Int,
    val extractedUrls: List<String>,
    val identitySummary: String,
    val contentSummary: String,
    val indicators: List<String>,
)

object PhishingHeuristics {
    private val URL_REGEX = Regex("""https?://[^\s<>"')\]]+|www\.[^\s<>"')\]]+""", RegexOption.IGNORE_CASE)
    private val IPV4_HOST_REGEX = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
    private val SUSPICIOUS_TLDS = setOf("zip", "mov", "xyz", "top", "click", "gq", "tk", "ml", "cf", "work", "support", "rest")
    private val URL_SHORTENERS = setOf("bit.ly", "tinyurl.com", "t.co", "is.gd", "cutt.ly", "rb.gy", "shorturl.at")

    // High-signal credential/OTP keywords across EN, HE, AR, UR, ES, FR, DE, PT, RU, HI, BN, ZH, JA
    private val CREDENTIAL_KEYWORDS = listOf(
        "password", "passcode", "otp", "one-time", "verification code", "2fa", "seed phrase",
        "login now", "verify your account", "confirm your identity", "sign in immediately",
        "סיסמה", "קוד אימות", "קוד חד פעמי", "אימות חשבון", "פרטי כרטיס", "מספר אשראי",
        "كلمة المرور", "رمز التحقق", "تأكيد الحساب", "تحقق من هويتك",
        "پاس ورڈ", "او ٹی پی", "تصدیقی کوڈ", "اکاؤنٹ کی تصدیق",
        "contraseña", "código de verificación", "verifica tu cuenta",
        "mot de passe", "code de vérification", "vérifiez votre compte",
        "passwort", "verifizierungscode", "konto bestätigen",
        "senha", "código de verificação", "verifique sua conta",
        "пароль", "код подтверждения", "подтвердите аккаунт",
        "पासवर्ड", "ओटीपी", "सत्यापन कोड", "खाता सत्यापित",
        "পাসওয়ার্ড", "ওটিপি", "যাচাইকরণ কোড",
        "密码", "验证码", "验证账户", "登录验证",
        "パスワード", "認証コード", "ワンタイム", "本人確認",
    )

    private val URGENCY_KEYWORDS = listOf(
        "urgent", "immediately", "suspended", "locked", "final warning", "act now", "24 hours",
        "within 1 hour", "account closed", "legal action", "penalty",
        "דחוף", "מיידי", "נחסם", "השעיה", "התראה אחרונה", "תוך 24 שעות",
        "عاجل", "فوراً", "تم إيقاف", "حسابك مغلق", "تحذير أخير",
        "فوری", "معطل", "بند", "آخری انتباہ",
        "urgente", "inmediatamente", "suspendida", "bloqueada", "último aviso",
        "immédiatement", "suspendu", "bloqué", "dernier avertissement",
        "dringend", "sofort", "gesperrt", "letzte warnung",
        "imediatamente", "suspensa", "bloqueada", "último aviso",
        "срочно", "немедленно", "заблокирован", "последнее предупреждение",
        "तुरंत", "अत्यावश्यक", "निलंबित", "अंतिम चेतावनी",
        "জরুরি", "স্থগিত", "ব্লক", "শেষ সতর্কতা",
        "紧急", "立即", "已冻结", "最后警告", "24小时内",
        "緊急", "至急", "停止", "凍結", "最終警告",
    )

    private val PAYMENT_KEYWORDS = listOf(
        "wire transfer", "gift card", "crypto", "customs fee", "parcel fee", "unpaid toll",
        "refund pending", "bank details", "cvv", "pin code",
        "תשלום מכס", "חבילה מעוכבת", "החזר כספי", "העברה בנקאית",
        "تحويل بنكي", "رسوم جمركية", "استرداد مبلغ", "بطاقة هدايا",
        "بینک ٹرانسفر", "کسٹم فیس", "گفٹ کارڈ",
        "transferencia", "tarjeta de regalo", "aduana", "reembolso",
        "virement", "carte cadeau", "frais de douane", "remboursement",
        "überweisung", "geschenkkarte", "zollgebühr", "rückerstattung",
        "transferência", "vale-presente", "alfândega", "reembolso",
        "перевод", "подарочная карта", "таможня", "возврат средств",
        "बैंक विवरण", "गिफ्ट कार्ड", "कस्टम शुल्क", "रिफंड",
        "ব্যাংক তথ্য", "গিফট কার্ড", "কাস্টমস ফি",
        "汇款", "礼品卡", "关税", "退款", "银行卡",
        "振込", "ギフトカード", "関税", "返金", "口座情報",
    )

    private val BRAND_SPOOF_TOKENS = listOf(
        "paypal", "apple", "google", "microsoft", "amazon", "bank", "dhl", "fedex",
        "post", "bit", "isracard", "leumi", "hapoalim",
    )

    fun extractUrls(text: String): List<String> =
        URL_REGEX.findAll(text).map { it.value.trimEnd('.', ',', ';') }.distinct().take(8).toList()

    fun analyze(
        messageText: String,
        sender: String = "",
        senderAddress: String = "",
        explicitUrl: String = "",
        strings: LifeOsStrings = EnglishStrings,
    ): HeuristicScanResult {
        val combined = listOf(messageText, sender, senderAddress, explicitUrl).joinToString(" ")
        val lower = combined.lowercase()
        val urls = (extractUrls(messageText) + listOfNotNull(explicitUrl.trim().takeIf { it.isNotEmpty() }))
            .distinct()
            .take(8)

        var score = 0
        val indicators = mutableListOf<String>()

        // 1. Identity verification signals
        val addressLower = senderAddress.trim().lowercase()
        val senderLower = sender.trim().lowercase()
        var identityVerifiedEvidence = false
        val identityNote = when {
            addressLower.isBlank() -> {
                indicators += strings.heurIndNoSender
                score += 10
                strings.heurIdNoSender
            }
            addressLower.contains("xn--") -> {
                indicators += strings.heurIndPunycodeSender
                score += 35
                strings.heurIdPunycodeSender
            }
            BRAND_SPOOF_TOKENS.any { token -> senderLower.contains(token) } &&
                addressLower.contains("@") &&
                listOf("gmail.com", "yahoo.com", "hotmail.com", "outlook.com").any { addressLower.endsWith("@$it") } -> {
                indicators += strings.heurIndBrandWebmail
                score += 32
                strings.heurIdBrandWebmail
            }
            addressLower.matches(Regex("""^[a-z0-9._%+\-]+@[a-z0-9.\-]+\.(gov|gov\.il|edu|ac\.il)$""")) -> {
                identityVerifiedEvidence = true
                strings.heurIdInstitutional
            }
            else -> strings.heurIdSyntaxValid
        }

        // 2. URL & Link destination inspection (never opens URLs!)
        urls.forEach { rawUrl ->
            val normalized = if (rawUrl.startsWith("http", ignoreCase = true)) rawUrl else "https://$rawUrl"
            val host = try {
                URI(normalized).host?.lowercase().orEmpty()
            } catch (_: Exception) {
                ""
            }
            val safeHost = ltrIsolate(host.ifBlank { rawUrl.take(40) })
            if (rawUrl.startsWith("http://", ignoreCase = true)) {
                indicators += String.format(strings.heurIndHttpLink, safeHost)
                score += 18
            }
            if (host.contains("xn--")) {
                indicators += String.format(strings.heurIndPunycodeUrl, safeHost)
                score += 40
            }
            if (IPV4_HOST_REGEX.matches(host)) {
                indicators += String.format(strings.heurIndRawIp, safeHost)
                score += 40
            }
            val tld = host.substringAfterLast('.', "")
            if (tld in SUSPICIOUS_TLDS) {
                indicators += String.format(strings.heurIndSuspiciousTld, ltrIsolate(tld))
                score += 22
            }
            if (URL_SHORTENERS.any { host == it || host.endsWith(".$it") }) {
                indicators += String.format(strings.heurIndShortener, safeHost)
                score += 20
            }
            if (rawUrl.contains("@")) {
                indicators += strings.heurIndAtTrick
                score += 30
            }
            if (host.count { it == '-' } >= 3 || host.count { it == '.' } >= 4) {
                indicators += String.format(strings.heurIndNestedHost, safeHost)
                score += 18
            }
        }

        // 3. Content analysis signals
        val credHits = CREDENTIAL_KEYWORDS.filter { it in lower }
        if (credHits.isNotEmpty()) {
            indicators += String.format(strings.heurIndCredential, credHits.first())
            score += 30
        }
        val urgencyHits = URGENCY_KEYWORDS.filter { it in lower }
        if (urgencyHits.isNotEmpty()) {
            indicators += String.format(strings.heurIndUrgency, urgencyHits.first())
            score += 20
        }
        val paymentHits = PAYMENT_KEYWORDS.filter { it in lower }
        if (paymentHits.isNotEmpty()) {
            indicators += String.format(strings.heurIndPayment, paymentHits.first())
            score += 25
        }

        val cappedScore = score.coerceIn(0, 100)
        val riskLevel = when {
            cappedScore >= 60 -> RiskLevel.HIGH_RISK
            cappedScore >= 28 -> RiskLevel.SUSPICIOUS
            identityVerifiedEvidence && cappedScore == 0 -> RiskLevel.VERIFIED
            else -> RiskLevel.UNVERIFIED
        }

        val confidence = when {
            cappedScore >= 60 -> (75 + (cappedScore - 60) / 2).coerceAtMost(96)
            cappedScore >= 28 -> (58 + (cappedScore - 28) / 2).coerceAtMost(84)
            identityVerifiedEvidence && cappedScore == 0 -> 72
            else -> 55
        }

        val contentSummary = when (riskLevel) {
            RiskLevel.HIGH_RISK -> strings.heurSumHighRisk
            RiskLevel.SUSPICIOUS -> strings.heurSumSuspicious
            RiskLevel.VERIFIED -> strings.heurSumVerified
            RiskLevel.UNVERIFIED -> strings.heurSumUnverified
        }

        return HeuristicScanResult(
            riskLevel = riskLevel,
            confidenceScore = confidence,
            extractedUrls = urls,
            identitySummary = identityNote,
            contentSummary = contentSummary,
            indicators = indicators.distinct().take(12),
        )
    }
}
