package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TaskPriority(val labelEn: String, val labelHe: String) {
    HIGH("High", "גבוהה"),
    MEDIUM("Medium", "בינונית"),
    LOW("Low", "נמוכה");

    companion object {
        fun safeParse(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: MEDIUM
    }
}

enum class TaskStatus(val labelEn: String, val labelHe: String) {
    TODO("To do", "לביצוע"),
    IN_PROGRESS("In progress", "בתהליך"),
    DONE("Done", "הושלם");

    companion object {
        fun safeParse(raw: String?): TaskStatus =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: TODO
    }
}

enum class InboxCategory(val labelEn: String, val labelHe: String) {
    IMPORTANT("Important", "חשוב"),
    TASK("Task", "משימה"),
    APPOINTMENT("Appointment", "פגישה"),
    DOCUMENT("Document", "מסמך"),
    NOTIFICATION("Notification", "התראה"),
    PROMOTION("Promotion", "שיווקי"),
    SPAM("Spam", "ספאם"),
    SUSPICIOUS("Suspicious", "חשוד"),
    ARCHIVED("Archived", "בארכיון");

    companion object {
        fun safeParse(raw: String?): InboxCategory =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: NOTIFICATION
    }
}

enum class RiskLevel(val labelEn: String, val labelHe: String) {
    VERIFIED("Verified", "מאומת"),
    UNVERIFIED("Unverified", "לא מאומת"),
    SUSPICIOUS("Suspicious", "חשוד"),
    HIGH_RISK("High risk", "סיכון גבוה");

    companion object {
        fun safeParse(raw: String?): RiskLevel =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: UNVERIFIED
    }
}

enum class EventCategory(val labelEn: String, val labelHe: String) {
    MEETING("Meeting", "פגישה"),
    DEADLINE("Deadline", "יעד"),
    STUDY("Study", "למידה"),
    PERSONAL("Personal", "אישי"),
    REMINDER("Reminder", "תזכורת");

    companion object {
        fun safeParse(raw: String?): EventCategory =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: MEETING
    }
}

enum class ScanFeedback(val labelEn: String, val labelHe: String) {
    NONE("None", "ללא"),
    CORRECT("Accurate", "מדויק"),
    FALSE_POSITIVE("False alarm", "התראת שווא"),
    CONFIRMED_THREAT("Confirmed threat", "איום מאומת");

    companion object {
        fun safeParse(raw: String?): ScanFeedback =
            entries.firstOrNull { it.name == raw?.uppercase() } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class TaskItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val details: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.TODO.name,
    val dueDateLabel: String = "",
    val sourceLabel: String = "",
    val suggestedPlan: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val priorityEnum: TaskPriority get() = TaskPriority.safeParse(priority)
    val statusEnum: TaskStatus get() = TaskStatus.safeParse(status)
}

@Keep
@IgnoreExtraProperties
data class InboxItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "",
    val senderAddress: String = "",
    val subject: String = "",
    val preview: String = "",
    val category: String = InboxCategory.NOTIFICATION.name,
    val riskLevel: String = RiskLevel.UNVERIFIED.name,
    val reason: String = "",
    val source: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: InboxCategory get() = InboxCategory.safeParse(category)
    val riskEnum: RiskLevel get() = RiskLevel.safeParse(riskLevel)
}

@Keep
@IgnoreExtraProperties
data class CalendarEventItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateIso: String = "",
    val timeLabel: String = "",
    val location: String = "",
    val notes: String = "",
    val category: String = EventCategory.MEETING.name,
    val linkedTaskId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: EventCategory get() = EventCategory.safeParse(category)
}

@Keep
@IgnoreExtraProperties
data class SecurityScanItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sourceText: String = "",
    val sender: String = "",
    val senderAddress: String = "",
    val url: String = "",
    val riskLevel: String = RiskLevel.UNVERIFIED.name,
    val confidenceScore: Long = 50L,
    val identitySummary: String = "",
    val contentSummary: String = "",
    val indicators: List<String> = emptyList(),
    val userFeedback: String = ScanFeedback.NONE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val riskEnum: RiskLevel get() = RiskLevel.safeParse(riskLevel)
    val feedbackEnum: ScanFeedback get() = ScanFeedback.safeParse(userFeedback)
}

@Keep
@IgnoreExtraProperties
data class DocumentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val content: String = "",
    val summary: String = "",
    val outline: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AssistantMessageItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    val toolActionSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserPreferencesItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val darkMode: Boolean = true,
    val useHebrewRtl: Boolean = false,
    val languageCode: String = "",
    val reducedMotion: Boolean = false,
    val localFirstOnly: Boolean = true,
    val allowCloudAiFallback: Boolean = true,
    val interests: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
