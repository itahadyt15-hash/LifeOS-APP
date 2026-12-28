package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LifeOsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireOwner(expectedUserId: String) {
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before writing data.")
        check(currentUid == expectedUserId) { "Signed-in account changed; refusing cross-user write." }
    }

    private fun userRoot(userId: String) = db.collection("users").document(userId)

    // --- Real-time streams ---

    fun observeTasks(userId: String): Flow<List<TaskItem>> =
        userRoot(userId).collection("tasks")
            .snapshots()
            .map { snap ->
                snap.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<TaskItem> { it.statusEnum == TaskStatus.DONE }
                            .thenBy { it.priorityEnum.ordinal }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
            }

    fun observeInbox(userId: String): Flow<List<InboxItem>> =
        userRoot(userId).collection("inbox")
            .snapshots()
            .map { snap ->
                snap.toObjects(InboxItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeEvents(userId: String): Flow<List<CalendarEventItem>> =
        userRoot(userId).collection("events")
            .snapshots()
            .map { snap ->
                snap.toObjects(CalendarEventItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<CalendarEventItem> { it.dateIso }.thenBy { it.timeLabel })
            }

    fun observeSecurityScans(userId: String): Flow<List<SecurityScanItem>> =
        userRoot(userId).collection("security_scans")
            .snapshots()
            .map { snap ->
                snap.toObjects(SecurityScanItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeDocuments(userId: String): Flow<List<DocumentItem>> =
        userRoot(userId).collection("documents")
            .snapshots()
            .map { snap ->
                snap.toObjects(DocumentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeMessages(userId: String): Flow<List<AssistantMessageItem>> =
        userRoot(userId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(AssistantMessageItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }

    fun observePreferences(userId: String): Flow<UserPreferencesItem?> =
        userRoot(userId).collection("preferences").document("profile")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserPreferencesItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }

    // --- Tasks ---

    suspend fun addTask(
        userId: String,
        title: String,
        subject: String = "",
        details: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        dueDateLabel: String = "",
        sourceLabel: String = "Manual",
        suggestedPlan: String = "",
    ): Result<String> {
        val cleanTitle = title.trim().take(160)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Task title cannot be empty."))
        val docRef = userRoot(userId).collection("tasks").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "title" to cleanTitle,
                "subject" to subject.trim().take(80),
                "details" to details.trim().take(2000),
                "priority" to priority.name,
                "status" to TaskStatus.TODO.name,
                "dueDateLabel" to dueDateLabel.trim().take(80),
                "sourceLabel" to sourceLabel.trim().take(120),
                "suggestedPlan" to suggestedPlan.trim().take(1500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun updateTaskStatus(userId: String, taskId: String, status: TaskStatus): Result<Unit> {
        val docRef = userRoot(userId).collection("tasks").document(taskId)
        return runWrite(OperationType.UPDATE, docRef.path) {
            requireOwner(userId)
            require(taskId.isNotBlank())
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun updateTaskPlan(userId: String, taskId: String, suggestedPlan: String): Result<Unit> {
        val docRef = userRoot(userId).collection("tasks").document(taskId)
        return runWrite(OperationType.UPDATE, docRef.path) {
            requireOwner(userId)
            docRef.update(
                mapOf(
                    "suggestedPlan" to suggestedPlan.trim().take(1500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docRef = userRoot(userId).collection("tasks").document(taskId)
        return runWrite(OperationType.DELETE, docRef.path) {
            requireOwner(userId)
            docRef.delete().await()
        }
    }

    // --- Inbox ---

    suspend fun addInboxItem(
        userId: String,
        sender: String,
        senderAddress: String,
        subject: String,
        preview: String,
        category: InboxCategory,
        riskLevel: RiskLevel,
        reason: String,
        source: String,
    ): Result<String> {
        val docRef = userRoot(userId).collection("inbox").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "sender" to sender.trim().ifEmpty { "Unknown sender" }.take(120),
                "senderAddress" to senderAddress.trim().take(200),
                "subject" to subject.trim().ifEmpty { "Triaged message" }.take(180),
                "preview" to preview.trim().take(2000),
                "category" to category.name,
                "riskLevel" to riskLevel.name,
                "reason" to reason.trim().take(500),
                "source" to source.trim().take(80),
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun markInboxRead(userId: String, itemId: String, read: Boolean): Result<Unit> {
        val docRef = userRoot(userId).collection("inbox").document(itemId)
        return runWrite(OperationType.UPDATE, docRef.path) {
            requireOwner(userId)
            docRef.update(mapOf("read" to read, "updatedAt" to FieldValue.serverTimestamp())).await()
        }
    }

    suspend fun updateInboxCategory(userId: String, itemId: String, category: InboxCategory): Result<Unit> {
        val docRef = userRoot(userId).collection("inbox").document(itemId)
        return runWrite(OperationType.UPDATE, docRef.path) {
            requireOwner(userId)
            docRef.update(mapOf("category" to category.name, "updatedAt" to FieldValue.serverTimestamp())).await()
        }
    }

    suspend fun deleteInboxItem(userId: String, itemId: String): Result<Unit> {
        val docRef = userRoot(userId).collection("inbox").document(itemId)
        return runWrite(OperationType.DELETE, docRef.path) {
            requireOwner(userId)
            docRef.delete().await()
        }
    }

    // --- Calendar Events ---

    suspend fun addEvent(
        userId: String,
        title: String,
        dateIso: String,
        timeLabel: String = "",
        location: String = "",
        notes: String = "",
        category: EventCategory = EventCategory.MEETING,
        linkedTaskId: String = "",
    ): Result<String> {
        val cleanTitle = title.trim().take(160)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Event title cannot be empty."))
        val docRef = userRoot(userId).collection("events").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "title" to cleanTitle,
                "dateIso" to dateIso.trim().ifEmpty { "2026-12-28" }.take(20),
                "timeLabel" to timeLabel.trim().take(60),
                "location" to location.trim().take(180),
                "notes" to notes.trim().take(1500),
                "category" to category.name,
                "linkedTaskId" to linkedTaskId.trim().take(128),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun deleteEvent(userId: String, eventId: String): Result<Unit> {
        val docRef = userRoot(userId).collection("events").document(eventId)
        return runWrite(OperationType.DELETE, docRef.path) {
            requireOwner(userId)
            docRef.delete().await()
        }
    }

    // --- Security Scans ---

    suspend fun addSecurityScan(
        userId: String,
        sourceText: String,
        sender: String,
        senderAddress: String,
        url: String,
        riskLevel: RiskLevel,
        confidenceScore: Int,
        identitySummary: String,
        contentSummary: String,
        indicators: List<String>,
    ): Result<String> {
        val cleanSource = sourceText.trim().take(4000)
        if (cleanSource.isEmpty()) return Result.failure(IllegalArgumentException("Message or link text cannot be empty."))
        val docRef = userRoot(userId).collection("security_scans").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "sourceText" to cleanSource,
                "sender" to sender.trim().take(160),
                "senderAddress" to senderAddress.trim().take(240),
                "url" to url.trim().take(1000),
                "riskLevel" to riskLevel.name,
                "confidenceScore" to confidenceScore.coerceIn(0, 100),
                "identitySummary" to identitySummary.trim().take(800),
                "contentSummary" to contentSummary.trim().take(1000),
                "indicators" to indicators.map { it.trim().take(160) }.filter { it.isNotEmpty() }.take(12),
                "userFeedback" to ScanFeedback.NONE.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun updateScanFeedback(userId: String, scanId: String, feedback: ScanFeedback): Result<Unit> {
        val docRef = userRoot(userId).collection("security_scans").document(scanId)
        return runWrite(OperationType.UPDATE, docRef.path) {
            requireOwner(userId)
            docRef.update(
                mapOf(
                    "userFeedback" to feedback.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun deleteSecurityScan(userId: String, scanId: String): Result<Unit> {
        val docRef = userRoot(userId).collection("security_scans").document(scanId)
        return runWrite(OperationType.DELETE, docRef.path) {
            requireOwner(userId)
            docRef.delete().await()
        }
    }

    // --- Documents & Learning ---

    suspend fun addDocument(
        userId: String,
        title: String,
        subject: String,
        content: String,
        summary: String,
        outline: List<String>,
        keyPoints: List<String>,
    ): Result<String> {
        val cleanTitle = title.trim().take(180)
        val cleanContent = content.trim().take(8000)
        if (cleanTitle.isEmpty() || cleanContent.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title and content are required."))
        }
        val docRef = userRoot(userId).collection("documents").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "title" to cleanTitle,
                "subject" to subject.trim().take(80),
                "content" to cleanContent,
                "summary" to summary.trim().take(2000),
                "outline" to outline.map { it.trim().take(200) }.filter { it.isNotEmpty() }.take(15),
                "keyPoints" to keyPoints.map { it.trim().take(240) }.filter { it.isNotEmpty() }.take(15),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun deleteDocument(userId: String, docId: String): Result<Unit> {
        val docRef = userRoot(userId).collection("documents").document(docId)
        return runWrite(OperationType.DELETE, docRef.path) {
            requireOwner(userId)
            docRef.delete().await()
        }
    }

    // --- Assistant Messages ---

    suspend fun addMessage(
        userId: String,
        role: String,
        text: String,
        toolActionSummary: String = "",
    ): Result<String> {
        val cleanText = text.trim().take(8000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message text cannot be empty."))
        val safeRole = if (role == "model") "model" else "user"
        val docRef = userRoot(userId).collection("messages").document()
        return runWrite(OperationType.CREATE, docRef.path) {
            requireOwner(userId)
            val payload = mapOf(
                "userId" to userId,
                "role" to safeRole,
                "text" to cleanText,
                "toolActionSummary" to toolActionSummary.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            docRef.id
        }
    }

    suspend fun clearConversation(userId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/$userId/messages") {
            requireOwner(userId)
            val docs = userRoot(userId).collection("messages").get().await().documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
        }

    // --- Preferences ---

    suspend fun savePreferences(
        userId: String,
        darkMode: Boolean,
        languageCode: String,
        reducedMotion: Boolean,
        localFirstOnly: Boolean,
        allowCloudAiFallback: Boolean,
        interests: List<String> = emptyList(),
    ): Result<Unit> {
        val docRef = userRoot(userId).collection("preferences").document("profile")
        val useHebrewRtl = languageCode == "he"
        return runWrite(OperationType.WRITE, docRef.path) {
            requireOwner(userId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "darkMode" to darkMode,
                        "useHebrewRtl" to useHebrewRtl,
                        "languageCode" to languageCode,
                        "reducedMotion" to reducedMotion,
                        "localFirstOnly" to localFirstOnly,
                        "allowCloudAiFallback" to allowCloudAiFallback,
                        "interests" to interests.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "darkMode" to darkMode,
                        "useHebrewRtl" to useHebrewRtl,
                        "languageCode" to languageCode,
                        "reducedMotion" to reducedMotion,
                        "localFirstOnly" to localFirstOnly,
                        "allowCloudAiFallback" to allowCloudAiFallback,
                        "interests" to interests.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
    }

    // --- Privacy Purge: Delete All Cloud Data ---

    suspend fun deleteAllUserData(userId: String): Result<Unit> =
        runWrite(OperationType.DELETE, "users/$userId") {
            requireOwner(userId)
            val subcollections = listOf("tasks", "inbox", "events", "security_scans", "documents", "messages", "preferences")
            for (name in subcollections) {
                val snap = userRoot(userId).collection(name).get().await()
                snap.documents.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
        }

    private suspend fun <T> runWrite(
        opType: OperationType,
        path: String,
        block: suspend () -> T,
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, opType, path)
        Result.failure(e)
    }
}
