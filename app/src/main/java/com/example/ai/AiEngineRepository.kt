package com.example.ai

import android.util.Log
import com.example.data.EventCategory
import com.example.data.InboxCategory
import com.example.data.RiskLevel
import com.example.data.TaskPriority
import com.example.security.HeuristicScanResult
import com.example.ui.l10n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LifeOsAiEngine"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("""\b(?:429|503|504)\b""")
private val NON_TRANSIENT_HTTP_REGEX = Regex("""\b(?:400|401|403)\b""")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded",
)

data class AiTriageResult(
    val sender: String,
    val subject: String,
    val category: InboxCategory,
    val riskLevel: RiskLevel,
    val reason: String,
    val extractedTaskTitle: String,
    val extractedDeadline: String,
    val extractedSubject: String,
    val suggestedPlan: String,
)

data class AiSecurityResult(
    val riskLevel: RiskLevel,
    val confidenceScore: Int,
    val identitySummary: String,
    val contentSummary: String,
    val indicators: List<String>,
)

data class AiDocumentAnalysis(
    val title: String,
    val subject: String,
    val summary: String,
    val outline: List<String>,
    val keyPoints: List<String>,
)

data class ProposedToolAction(
    val type: String, // "CREATE_TASK", "CREATE_EVENT", "SCAN_SECURITY"
    val title: String,
    val details: String,
    val dateOrDue: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val eventCategory: EventCategory = EventCategory.REMINDER,
)

data class AiChatResult(
    val replyText: String,
    val proposedAction: ProposedToolAction? = null,
)

class AiEngineRepository {
    private val systemPrompt = content {
        text(
            "You are LifeOS, a calm, concise, privacy-respecting personal intelligence operating system. " +
                "Always follow the requested target response language specified in each prompt. " +
                "Keep JSON enum fields strictly in their uppercase English enum names. " +
                "Never claim 100% security safety. Separate sender identity verification from content analysis. " +
                "Never fabricate sources, URLs, or facts. Never claim access to private accounts you don't have."
        )
    }

    private fun languageDirective(language: AppLanguage): String =
        "CRITICAL LANGUAGE RULE: Write ALL human-readable prose fields strictly in ${language.aiLanguageName} (${language.code}). " +
            "Do not switch languages even if the input text is in another language. Keep enum identifiers in uppercase English."

    private val chatPrimary by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = systemPrompt,
        )
    }

    private val chatFallback by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = systemPrompt,
        )
    }

    private val triageSchema = Schema.obj(
        properties = mapOf(
            "sender" to Schema.string(description = "Detected sender or source label"),
            "subject" to Schema.string(description = "Concise subject line"),
            "category" to Schema.enumeration(InboxCategory.entries.map { it.name }),
            "riskLevel" to Schema.enumeration(RiskLevel.entries.map { it.name }),
            "reason" to Schema.string(description = "Short explanation of why it was categorized this way"),
            "extractedTaskTitle" to Schema.string(description = "Actionable task title if one exists, else empty string"),
            "extractedDeadline" to Schema.string(description = "Due date or deadline if mentioned, else empty string"),
            "extractedSubject" to Schema.string(description = "Topic, course, or project label if mentioned, else empty string"),
            "suggestedPlan" to Schema.string(description = "Brief 2-3 step plan if a task exists, else empty string"),
        )
    )

    private val securitySchema = Schema.obj(
        properties = mapOf(
            "riskLevel" to Schema.enumeration(RiskLevel.entries.map { it.name }),
            "confidenceScore" to Schema.integer(description = "Confidence score from 0 to 100"),
            "identitySummary" to Schema.string(description = "Evaluation of sender identity vs display name"),
            "contentSummary" to Schema.string(description = "Evaluation of message content, urgency, credential/payment requests"),
            "indicators" to Schema.array(items = Schema.string(), description = "Up to 8 concise risk or trust indicators"),
        )
    )

    private val documentSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Clear document title"),
            "subject" to Schema.string(description = "Academic or work subject"),
            "summary" to Schema.string(description = "Concise accurate summary grounded only in the provided text"),
            "outline" to Schema.array(items = Schema.string(), description = "3 to 8 structured outline headings"),
            "keyPoints" to Schema.array(items = Schema.string(), description = "3 to 8 key takeaways or study starting points"),
        )
    )

    private val toolChatSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(description = "Helpful natural language answer for the user"),
            "actionType" to Schema.enumeration(listOf("NONE", "CREATE_TASK", "CREATE_EVENT", "SCAN_SECURITY")),
            "actionTitle" to Schema.string(description = "Short title if actionType != NONE, else empty"),
            "actionDetails" to Schema.string(description = "Details or message text for the proposed action"),
            "actionDateOrDue" to Schema.string(description = "ISO date YYYY-MM-DD or short due label if relevant"),
            "actionPriority" to Schema.enumeration(listOf("LOW", "MEDIUM", "HIGH")),
        )
    )

    private fun structuredModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemPrompt,
        )

    private val triagePrimary by lazy { structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, triageSchema) }
    private val triageFallback by lazy { structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, triageSchema) }

    private val securityPrimary by lazy { structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, securitySchema) }
    private val securityFallback by lazy { structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, securitySchema) }

    private val docPrimary by lazy { structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, documentSchema) }
    private val docFallback by lazy { structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, documentSchema) }

    private val toolChatPrimary by lazy { structuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, toolChatSchema) }
    private val toolChatFallback by lazy { structuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, toolChatSchema) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        if (raw.isBlank()) throw IllegalStateException("AI returned an empty response.")
        return JSONObject(raw)
    }

    suspend fun triageMessage(
        text: String,
        senderHint: String = "",
        language: AppLanguage = AppLanguage.ENGLISH,
    ): AiTriageResult {
        val prompt = buildString {
            append(languageDirective(language)).append("\n\n")
            append("Classify and extract actionable structure from the following incoming message.\n")
            if (senderHint.isNotBlank()) append("Sender hint: $senderHint\n")
            append("Message:\n$text")
        }
        val json = streamJson(triagePrimary, triageFallback, prompt)
        return AiTriageResult(
            sender = json.optString("sender").ifBlank { senderHint.ifBlank { "Unknown" } },
            subject = json.optString("subject").ifBlank { text.lines().firstOrNull()?.take(60).orEmpty().ifBlank { "Message" } },
            category = InboxCategory.safeParse(json.optString("category")),
            riskLevel = RiskLevel.safeParse(json.optString("riskLevel")),
            reason = json.optString("reason"),
            extractedTaskTitle = json.optString("extractedTaskTitle"),
            extractedDeadline = json.optString("extractedDeadline"),
            extractedSubject = json.optString("extractedSubject"),
            suggestedPlan = json.optString("suggestedPlan"),
        )
    }

    suspend fun analyzeSecurity(
        sourceText: String,
        sender: String,
        senderAddress: String,
        url: String,
        localResult: HeuristicScanResult,
        language: AppLanguage = AppLanguage.ENGLISH,
    ): AiSecurityResult {
        val prompt = buildString {
            append(languageDirective(language)).append("\n\n")
            append("Analyze this message/link for phishing, impersonation, OTP theft, or scam risk.\n")
            append("Sender display name: $sender\n")
            append("Sender address/number: $senderAddress\n")
            append("Explicit URL: $url\n")
            append("Local heuristic findings: ${localResult.indicators.joinToString("; ")}\n")
            append("Message content:\n$sourceText\n")
            append("Remember: never claim 100% safety and clearly separate identity verification from content analysis.")
        }
        val json = streamJson(securityPrimary, securityFallback, prompt)
        val aiIndicators = buildList {
            val arr = json.optJSONArray("indicators")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }
        val mergedIndicators = (localResult.indicators + aiIndicators).distinct().take(12)
        val aiRisk = RiskLevel.safeParse(json.optString("riskLevel"))
        // Conservative merge: never downgrade a local HIGH_RISK signal.
        val finalRisk = if (localResult.riskLevel == RiskLevel.HIGH_RISK) RiskLevel.HIGH_RISK else aiRisk
        return AiSecurityResult(
            riskLevel = finalRisk,
            confidenceScore = json.optInt("confidenceScore", localResult.confidenceScore).coerceIn(0, 100),
            identitySummary = json.optString("identitySummary").ifBlank { localResult.identitySummary },
            contentSummary = json.optString("contentSummary").ifBlank { localResult.contentSummary },
            indicators = mergedIndicators,
        )
    }

    suspend fun analyzeDocument(
        titleHint: String,
        subjectHint: String,
        contentText: String,
        language: AppLanguage = AppLanguage.ENGLISH,
    ): AiDocumentAnalysis {
        val prompt = buildString {
            append(languageDirective(language)).append("\n\n")
            append("Summarize this document or assignment strictly based on the text below. Do not invent citations.\n")
            if (titleHint.isNotBlank()) append("Title hint: $titleHint\n")
            if (subjectHint.isNotBlank()) append("Subject hint: $subjectHint\n")
            append("Text:\n$contentText")
        }
        val json = streamJson(docPrimary, docFallback, prompt)
        val outline = json.optJSONArray("outline")?.let { arr ->
            (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf(String::isNotEmpty) }
        }.orEmpty()
        val keyPoints = json.optJSONArray("keyPoints")?.let { arr ->
            (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf(String::isNotEmpty) }
        }.orEmpty()
        return AiDocumentAnalysis(
            title = json.optString("title").ifBlank { titleHint.ifBlank { "Document" } },
            subject = json.optString("subject").ifBlank { subjectHint },
            summary = json.optString("summary"),
            outline = outline.take(15),
            keyPoints = keyPoints.take(15),
        )
    }

    suspend fun chatStreaming(
        history: List<Pair<String, String>>,
        userMessage: String,
        contextSnapshot: String,
        language: AppLanguage = AppLanguage.ENGLISH,
        onDelta: (String) -> Unit,
    ): String {
        val chatHistory: List<Content> = history.takeLast(12).map { (role, text) ->
            content(if (role == "model") "model" else "user") { text(text) }
        }
        val contextualPrompt = "${languageDirective(language)}\n\n" +
            "Current LifeOS user workspace summary:\n$contextSnapshot\n\nUser request:\n$userMessage"
        return runWithFallback(chatPrimary, chatFallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val sb = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onDelta(sb.toString())
                }
            }
            sb.toString()
        }
    }

    suspend fun suggestToolAction(
        userMessage: String,
        contextSnapshot: String,
        language: AppLanguage = AppLanguage.ENGLISH,
    ): AiChatResult {
        val prompt = buildString {
            append(languageDirective(language)).append("\n\n")
            append("User workspace summary:\n$contextSnapshot\n\n")
            append("User message:\n$userMessage\n\n")
            append("Decide if the user wants to create a task, schedule a calendar event, or run a phishing scan. ")
            append("Set actionType accordingly and give a helpful reply. If purely informational, set actionType to NONE.")
        }
        val json = streamJson(toolChatPrimary, toolChatFallback, prompt)
        val reply = json.optString("reply").ifBlank { "..." }
        val actionType = json.optString("actionType", "NONE")
        val proposed = if (actionType in setOf("CREATE_TASK", "CREATE_EVENT", "SCAN_SECURITY") &&
            json.optString("actionTitle").isNotBlank()
        ) {
            ProposedToolAction(
                type = actionType,
                title = json.optString("actionTitle"),
                details = json.optString("actionDetails"),
                dateOrDue = json.optString("actionDateOrDue"),
                priority = TaskPriority.safeParse(json.optString("actionPriority")),
                eventCategory = if (actionType == "CREATE_EVENT") EventCategory.MEETING else EventCategory.REMINDER,
            )
        } else {
            null
        }
        return AiChatResult(replyText = reply, proposedAction = proposed)
    }

    suspend fun generateTaskPlan(
        title: String,
        details: String,
        dueDate: String,
        language: AppLanguage = AppLanguage.ENGLISH,
    ): String {
        val prompt = "${languageDirective(language)}\n\n" +
            "Create a concise 3-step actionable work plan (plain text, under 90 words) for task: '$title'. Details: '$details'. Due: '$dueDate'."
        return runWithFallback(chatPrimary, chatFallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }.trim().take(1500)
    }
}
