package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiEngineRepository
import com.example.ai.ProposedToolAction
import com.example.data.AssistantMessageItem
import com.example.data.CalendarEventItem
import com.example.data.DocumentItem
import com.example.data.EventCategory
import com.example.data.InboxCategory
import com.example.data.InboxItem
import com.example.data.LifeOsRepository
import com.example.data.LocalPreferencesStore
import com.example.data.RiskLevel
import com.example.data.ScanFeedback
import com.example.data.SecurityScanItem
import com.example.data.TaskItem
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.data.UiState
import com.example.data.UserPreferencesItem
import com.example.integrations.CapturedNotificationPreview
import com.example.security.PhishingHeuristics
import com.example.ui.l10n.AppLanguage
import com.example.ui.l10n.EnglishStrings
import com.example.ui.l10n.LifeOsStrings
import com.example.ui.l10n.stringsFor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LifeOsViewModel"
private const val STOP_TIMEOUT_MS = 5000L

data class AiOperationState(
    val busy: Boolean = false,
    val label: String = "",
    val error: String? = null,
)

class LifeOsViewModel(
    private val repository: LifeOsRepository,
    private val aiEngine: AiEngineRepository,
    private val localPrefs: LocalPreferencesStore,
    private val currentUserId: String,
    initialLanguage: AppLanguage = AppLanguage.ENGLISH,
) : ViewModel() {

    private var activeLanguage: AppLanguage = initialLanguage
    private fun activeStrings(): LifeOsStrings = stringsFor(activeLanguage)

    fun setActiveLanguageCache(language: AppLanguage) {
        activeLanguage = language
    }

    private fun <T> Flow<T>.toSafeUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val tasksState: StateFlow<UiState<List<TaskItem>>> =
        repository.observeTasks(currentUserId).toSafeUiState("tasks")

    val inboxState: StateFlow<UiState<List<InboxItem>>> =
        repository.observeInbox(currentUserId).toSafeUiState("inbox")

    val eventsState: StateFlow<UiState<List<CalendarEventItem>>> =
        repository.observeEvents(currentUserId).toSafeUiState("events")

    val securityScansState: StateFlow<UiState<List<SecurityScanItem>>> =
        repository.observeSecurityScans(currentUserId).toSafeUiState("security scans")

    val documentsState: StateFlow<UiState<List<DocumentItem>>> =
        repository.observeDocuments(currentUserId).toSafeUiState("documents")

    val messagesState: StateFlow<UiState<List<AssistantMessageItem>>> =
        repository.observeMessages(currentUserId).toSafeUiState("messages")

    val preferencesState: StateFlow<UserPreferencesItem?> =
        repository.observePreferences(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Failed observing preferences", error)
                emit(null)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private val _aiState = MutableStateFlow(AiOperationState())
    val aiState: StateFlow<AiOperationState> = _aiState.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _pendingAction = MutableStateFlow<ProposedToolAction?>(null)
    val pendingAction: StateFlow<ProposedToolAction?> = _pendingAction.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _lastScanResult = MutableStateFlow<SecurityScanItem?>(null)
    val lastScanResult: StateFlow<SecurityScanItem?> = _lastScanResult.asStateFlow()

    private fun cloudAiAllowed(): Boolean = preferencesState.value?.allowCloudAiFallback ?: true
    private fun localFirstPreferred(): Boolean = preferencesState.value?.localFirstOnly ?: true

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }

    fun clearAiError() {
        _aiState.value = _aiState.value.copy(error = null)
    }

    fun clearLastScan() {
        _lastScanResult.value = null
    }

    // --- Tasks ---

    fun createTask(
        title: String,
        subject: String,
        details: String,
        priority: TaskPriority,
        dueDateLabel: String,
        sourceLabel: String = activeStrings().manualSourceLabel,
    ) {
        val s = activeStrings()
        viewModelScope.launch {
            val res = repository.addTask(currentUserId, title, subject, details, priority, dueDateLabel, sourceLabel)
            res.onSuccess { _statusMessage.value = s.msgTaskAdded }
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgTaskSaveFailed }
        }
    }

    fun toggleTaskStatus(task: TaskItem) {
        val s = activeStrings()
        val next = when (task.statusEnum) {
            TaskStatus.TODO -> TaskStatus.IN_PROGRESS
            TaskStatus.IN_PROGRESS -> TaskStatus.DONE
            TaskStatus.DONE -> TaskStatus.TODO
        }
        viewModelScope.launch {
            repository.updateTaskStatus(currentUserId, task.id, next)
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgUpdateFailed }
        }
    }

    fun setTaskDone(task: TaskItem, done: Boolean) {
        val s = activeStrings()
        val next = if (done) TaskStatus.DONE else TaskStatus.TODO
        viewModelScope.launch {
            repository.updateTaskStatus(currentUserId, task.id, next)
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgUpdateFailed }
        }
    }

    fun generatePlanForTask(task: TaskItem) {
        val lang = activeLanguage
        val s = stringsFor(lang)
        if (!cloudAiAllowed()) {
            _statusMessage.value = s.msgEnableGeminiPlan
            return
        }
        viewModelScope.launch {
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyPlan)
            try {
                val plan = aiEngine.generateTaskPlan(task.title, task.details, task.dueDateLabel, lang)
                repository.updateTaskPlan(currentUserId, task.id, plan)
                _statusMessage.value = s.msgPlanAttached
                _aiState.value = AiOperationState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Task plan timed out", e)
                _aiState.value = AiOperationState(error = s.msgPlanTimeout)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Task plan failed", e)
                _aiState.value = AiOperationState(error = e.localizedMessage ?: s.msgPlanFailed)
            }
        }
    }

    fun deleteTask(taskId: String) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.deleteTask(currentUserId, taskId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgDeleteFailed }
        }
    }

    // --- Calendar Events ---

    fun createEvent(
        title: String,
        dateIso: String,
        timeLabel: String,
        location: String,
        notes: String,
        category: EventCategory,
        linkedTaskId: String = "",
    ) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.addEvent(currentUserId, title, dateIso, timeLabel, location, notes, category, linkedTaskId)
                .onSuccess { _statusMessage.value = s.msgEventSaved }
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgEventFailed }
        }
    }

    fun deleteEvent(eventId: String) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.deleteEvent(currentUserId, eventId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: s.msgDeleteFailed }
        }
    }

    // --- Inbox Intelligence & Triage ---

    fun triageIncomingText(rawText: String, senderHint: String = "", source: String = "Pasted text") {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val lang = activeLanguage
        val s = stringsFor(lang)
        viewModelScope.launch {
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyTriage)
            try {
                val localRisk = PhishingHeuristics.analyze(text, sender = senderHint, strings = s)
                if (cloudAiAllowed()) {
                    val triage = aiEngine.triageMessage(text, senderHint, lang)
                    val mergedRisk = if (localRisk.riskLevel == RiskLevel.HIGH_RISK) RiskLevel.HIGH_RISK else triage.riskLevel
                    val mergedCategory = if (mergedRisk == RiskLevel.HIGH_RISK) InboxCategory.SUSPICIOUS else triage.category
                    repository.addInboxItem(
                        userId = currentUserId,
                        sender = triage.sender,
                        senderAddress = senderHint,
                        subject = triage.subject,
                        preview = text.take(2000),
                        category = mergedCategory,
                        riskLevel = mergedRisk,
                        reason = triage.reason.ifBlank { localRisk.contentSummary },
                        source = source,
                    )
                    if (triage.extractedTaskTitle.isNotBlank() && mergedRisk != RiskLevel.HIGH_RISK) {
                        repository.addTask(
                            userId = currentUserId,
                            title = triage.extractedTaskTitle,
                            subject = triage.extractedSubject,
                            details = text.take(1500),
                            priority = if (mergedCategory == InboxCategory.IMPORTANT) TaskPriority.HIGH else TaskPriority.MEDIUM,
                            dueDateLabel = triage.extractedDeadline,
                            sourceLabel = "${s.navInbox}: ${triage.sender}",
                            suggestedPlan = triage.suggestedPlan,
                        )
                        _statusMessage.value = String.format(s.msgTriagedTaskFormat, triage.extractedTaskTitle)
                    } else {
                        _statusMessage.value = String.format(s.msgTriagedCategoryFormat, s.label(mergedCategory))
                    }
                } else {
                    val fallbackCategory = when (localRisk.riskLevel) {
                        RiskLevel.HIGH_RISK, RiskLevel.SUSPICIOUS -> InboxCategory.SUSPICIOUS
                        else -> InboxCategory.NOTIFICATION
                    }
                    repository.addInboxItem(
                        userId = currentUserId,
                        sender = senderHint.ifBlank { s.manualSourceLabel },
                        senderAddress = "",
                        subject = text.lines().firstOrNull()?.take(80).orEmpty().ifBlank { s.navInbox },
                        preview = text.take(2000),
                        category = fallbackCategory,
                        riskLevel = localRisk.riskLevel,
                        reason = localRisk.contentSummary,
                        source = source,
                    )
                    _statusMessage.value = s.msgLocalOnlyTriage
                }
                _aiState.value = AiOperationState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Triage timed out", e)
                _aiState.value = AiOperationState(error = s.msgTriageTimeout)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Triage failed", e)
                _aiState.value = AiOperationState(error = e.localizedMessage ?: s.msgTriageFailed)
            }
        }
    }

    fun importNotificationPreview(preview: CapturedNotificationPreview) {
        val text = listOf(preview.title, preview.text).filter { it.isNotBlank() }.joinToString("\n")
        triageIncomingText(rawText = text, senderHint = preview.appPackage, source = "Notification")
    }

    fun toggleInboxRead(item: InboxItem) {
        viewModelScope.launch {
            repository.markInboxRead(currentUserId, item.id, !item.read)
        }
    }

    fun archiveInboxItem(item: InboxItem) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.updateInboxCategory(currentUserId, item.id, InboxCategory.ARCHIVED)
                .onSuccess { _statusMessage.value = s.msgArchived }
        }
    }

    fun convertInboxToTask(item: InboxItem) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.addTask(
                userId = currentUserId,
                title = item.subject,
                details = item.preview,
                priority = if (item.categoryEnum == InboxCategory.IMPORTANT) TaskPriority.HIGH else TaskPriority.MEDIUM,
                sourceLabel = "${s.navInbox}: ${item.sender}",
            ).onSuccess {
                _statusMessage.value = s.msgTaskFromMessage
            }
        }
    }

    fun deleteInboxItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteInboxItem(currentUserId, itemId)
        }
    }

    // --- Security Center ---

    fun runSecurityScan(
        messageText: String,
        sender: String,
        senderAddress: String,
        url: String,
    ) {
        val trimmed = messageText.trim().ifBlank { url.trim() }
        if (trimmed.isEmpty()) return
        val lang = activeLanguage
        val s = stringsFor(lang)
        viewModelScope.launch {
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyScan)
            try {
                val localResult = PhishingHeuristics.analyze(trimmed, sender, senderAddress, url, s)
                val useCloud = cloudAiAllowed() && !(localFirstPreferred() && localResult.riskLevel == RiskLevel.HIGH_RISK && localResult.confidenceScore >= 90)
                val (risk, confidence, idSum, contentSum, indicators) = if (useCloud) {
                    val aiRes = aiEngine.analyzeSecurity(trimmed, sender, senderAddress, url, localResult, lang)
                    SecurityResultBundle(aiRes.riskLevel, aiRes.confidenceScore, aiRes.identitySummary, aiRes.contentSummary, aiRes.indicators)
                } else {
                    SecurityResultBundle(localResult.riskLevel, localResult.confidenceScore, localResult.identitySummary, localResult.contentSummary, localResult.indicators)
                }
                val detectedUrl = url.trim().ifBlank { localResult.extractedUrls.firstOrNull().orEmpty() }
                val saveRes = repository.addSecurityScan(
                    userId = currentUserId,
                    sourceText = trimmed,
                    sender = sender,
                    senderAddress = senderAddress,
                    url = detectedUrl,
                    riskLevel = risk,
                    confidenceScore = confidence,
                    identitySummary = idSum,
                    contentSummary = contentSum,
                    indicators = indicators,
                )
                saveRes.onSuccess { id ->
                    _lastScanResult.value = SecurityScanItem(
                        id = id,
                        userId = currentUserId,
                        sourceText = trimmed,
                        sender = sender,
                        senderAddress = senderAddress,
                        url = detectedUrl,
                        riskLevel = risk.name,
                        confidenceScore = confidence.toLong(),
                        identitySummary = idSum,
                        contentSummary = contentSum,
                        indicators = indicators,
                        userFeedback = ScanFeedback.NONE.name,
                    )
                    _statusMessage.value = String.format(s.msgScanSavedFormat, s.label(risk))
                }
                _aiState.value = AiOperationState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Security scan timed out", e)
                _aiState.value = AiOperationState(error = s.msgScanTimeout)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Security scan failed", e)
                _aiState.value = AiOperationState(error = e.localizedMessage ?: s.msgScanFailed)
            }
        }
    }

    fun submitScanFeedback(scanId: String, feedback: ScanFeedback) {
        val s = activeStrings()
        viewModelScope.launch {
            repository.updateScanFeedback(currentUserId, scanId, feedback)
                .onSuccess { _statusMessage.value = s.msgFeedbackSaved }
        }
    }

    fun deleteSecurityScan(scanId: String) {
        viewModelScope.launch {
            repository.deleteSecurityScan(currentUserId, scanId)
        }
    }

    // --- Documents & Educational Assistant ---

    fun analyzeAndSaveDocument(titleHint: String, subjectHint: String, contentText: String) {
        val text = contentText.trim()
        if (text.isEmpty()) return
        val lang = activeLanguage
        val s = stringsFor(lang)
        viewModelScope.launch {
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyDoc)
            try {
                if (cloudAiAllowed()) {
                    val result = aiEngine.analyzeDocument(titleHint, subjectHint, text, lang)
                    repository.addDocument(
                        userId = currentUserId,
                        title = result.title,
                        subject = result.subject,
                        content = text,
                        summary = result.summary,
                        outline = result.outline,
                        keyPoints = result.keyPoints,
                    ).onSuccess { _statusMessage.value = s.msgDocAnalyzed }
                } else {
                    repository.addDocument(
                        userId = currentUserId,
                        title = titleHint.ifBlank { text.lines().firstOrNull()?.take(80).orEmpty().ifBlank { s.catDocument } },
                        subject = subjectHint,
                        content = text,
                        summary = s.msgDocLocalSummary,
                        outline = emptyList(),
                        keyPoints = emptyList(),
                    ).onSuccess { _statusMessage.value = s.msgDocSavedLocal }
                }
                _aiState.value = AiOperationState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Doc analysis timed out", e)
                _aiState.value = AiOperationState(error = s.msgDocTimeout)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Doc analysis failed", e)
                _aiState.value = AiOperationState(error = e.localizedMessage ?: s.msgDocFailed)
            }
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteDocument(currentUserId, docId)
        }
    }

    // --- AI Assistant with Approval-Gated Tools ---

    private fun buildWorkspaceSnapshot(): String {
        val tasks = (tasksState.value as? UiState.Success)?.data.orEmpty()
        val openTasks = tasks.filter { it.statusEnum != TaskStatus.DONE }.take(6)
        val events = (eventsState.value as? UiState.Success)?.data.orEmpty().take(5)
        val scans = (securityScansState.value as? UiState.Success)?.data.orEmpty()
        val riskyCount = scans.count { it.riskEnum == RiskLevel.HIGH_RISK || it.riskEnum == RiskLevel.SUSPICIOUS }
        return buildString {
            append("Open tasks (${openTasks.size}): ")
            append(openTasks.joinToString("; ") { "${it.title} [${it.priority}] ${it.dueDateLabel}" }.ifBlank { "None" })
            append("\nUpcoming events (${events.size}): ")
            append(events.joinToString("; ") { "${it.title} on ${it.dateIso} ${it.timeLabel}" }.ifBlank { "None" })
            append("\nSecurity alerts recorded: $riskyCount flagged out of ${scans.size} total scans.")
        }
    }

    fun sendAssistantMessage(userText: String, useToolMode: Boolean = true) {
        val text = userText.trim()
        if (text.isEmpty()) return
        val lang = activeLanguage
        val s = stringsFor(lang)
        if (!cloudAiAllowed()) {
            _statusMessage.value = s.msgEnableGeminiChat
            return
        }
        viewModelScope.launch {
            repository.addMessage(currentUserId, "user", text)
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyThinking)
            _streamingReply.value = ""
            try {
                val snapshot = buildWorkspaceSnapshot()
                val lower = text.lowercase()
                val intentKeywords = listOf(
                    "task", "remind", "schedule", "event", "meeting", "deadline", "scan", "phishing", "check link",
                    "משימה", "פגישה", "תזכורת", "סרוק", "חשוד",
                    "مهمة", "موعد", "اجتماع", "فحص", "مشبوه",
                    "کام", "میٹنگ", "اسکین", "یاد دہانی",
                    "tarea", "reunión", "recordatorio", "escanear",
                    "tâche", "réunion", "rappel", "scanner",
                    "aufgabe", "termin", "erinnerung", "prüfen",
                    "tarefa", "reunião", "lembrete", "verificar",
                    "задач", "встреч", "напомн", "провер",
                    "कार्य", "बैठक", "स्कैन", "रिमाइंडर",
                    "কাজ", "মিটিং", "স্ক্যান",
                    "任务", "日程", "会议", "扫描", "提醒",
                    "タスク", "予定", "会議", "診断", "作成",
                )
                val looksLikeToolRequest = useToolMode && intentKeywords.any { it in lower }

                if (looksLikeToolRequest) {
                    val result = aiEngine.suggestToolAction(text, snapshot, lang)
                    _pendingAction.value = result.proposedAction
                    val actionSummary = result.proposedAction?.let { "${it.type} — ${it.title}" }.orEmpty()
                    repository.addMessage(currentUserId, "model", result.replyText, actionSummary)
                } else {
                    val history = (messagesState.value as? UiState.Success)?.data.orEmpty()
                        .map { it.role to it.text }
                    val reply = aiEngine.chatStreaming(history, text, snapshot, lang) { partial ->
                        _streamingReply.value = partial
                    }
                    if (reply.isNotBlank()) {
                        repository.addMessage(currentUserId, "model", reply)
                    } else {
                        _aiState.value = AiOperationState(error = s.msgAssistantEmpty)
                        _streamingReply.value = null
                        return@launch
                    }
                }
                _streamingReply.value = null
                _aiState.value = AiOperationState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant timed out", e)
                _streamingReply.value = null
                _aiState.value = AiOperationState(error = s.msgAssistantTimeout)
            } catch (e: CancellationException) {
                _streamingReply.value = null
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant failed", e)
                _streamingReply.value = null
                _aiState.value = AiOperationState(error = e.localizedMessage ?: s.msgAssistantFailed)
            }
        }
    }

    fun approvePendingAction() {
        val action = _pendingAction.value ?: return
        _pendingAction.value = null
        val s = activeStrings()
        when (action.type) {
            "CREATE_TASK" -> createTask(
                title = action.title,
                subject = "",
                details = action.details,
                priority = action.priority,
                dueDateLabel = action.dateOrDue,
                sourceLabel = s.assistantTitle,
            )
            "CREATE_EVENT" -> createEvent(
                title = action.title,
                dateIso = action.dateOrDue.ifBlank { "2026-12-29" },
                timeLabel = "",
                location = "",
                notes = action.details,
                category = action.eventCategory,
            )
            "SCAN_SECURITY" -> runSecurityScan(
                messageText = action.details.ifBlank { action.title },
                sender = "",
                senderAddress = "",
                url = "",
            )
        }
    }

    fun dismissPendingAction() {
        _pendingAction.value = null
    }

    fun clearChatHistory() {
        val s = activeStrings()
        viewModelScope.launch {
            repository.clearConversation(currentUserId)
                .onSuccess { _statusMessage.value = s.msgChatCleared }
        }
    }

    // --- Preferences & Privacy ---

    fun syncRemoteLanguageToLocalIfNeeded(remotePrefs: UserPreferencesItem) {
        val resolved = AppLanguage.fromCode(remotePrefs.languageCode, remotePrefs.useHebrewRtl)
        if (resolved != activeLanguage) {
            activeLanguage = resolved
            viewModelScope.launch {
                localPrefs.setLanguageCode(resolved.code)
            }
        }
    }

    fun updatePreferences(
        darkMode: Boolean? = null,
        languageCode: String? = null,
        reducedMotion: Boolean? = null,
        localFirstOnly: Boolean? = null,
        allowCloudAiFallback: Boolean? = null,
        interests: List<String>? = null,
    ) {
        val cur = preferencesState.value
        val nextDark = darkMode ?: cur?.darkMode ?: true
        val nextLang = languageCode?.let { AppLanguage.fromCode(it) }
            ?: cur?.let { AppLanguage.fromCode(it.languageCode, it.useHebrewRtl) }
            ?: activeLanguage
        val nextReduced = reducedMotion ?: cur?.reducedMotion ?: false
        val nextLocal = localFirstOnly ?: cur?.localFirstOnly ?: true
        val nextCloud = allowCloudAiFallback ?: cur?.allowCloudAiFallback ?: true
        val nextInterests = interests ?: cur?.interests ?: emptyList()

        if (languageCode != null) {
            activeLanguage = nextLang
        }

        viewModelScope.launch {
            darkMode?.let { localPrefs.setDarkMode(it) }
            languageCode?.let { localPrefs.setLanguageCode(nextLang.code) }
            reducedMotion?.let { localPrefs.setReducedMotion(it) }
            val res = repository.savePreferences(
                userId = currentUserId,
                darkMode = nextDark,
                languageCode = nextLang.code,
                reducedMotion = nextReduced,
                localFirstOnly = nextLocal,
                allowCloudAiFallback = nextCloud,
                interests = nextInterests,
            )
            if (languageCode != null) {
                val s = stringsFor(nextLang)
                _statusMessage.value = if (res.isSuccess) {
                    String.format(s.pickerLanguageChangedFormat, nextLang.nativeName)
                } else {
                    s.pickerSyncFailed
                }
            }
        }
    }

    fun deleteAllCloudData() {
        val s = activeStrings()
        viewModelScope.launch {
            _aiState.value = AiOperationState(busy = true, label = s.msgBusyDeleting)
            val res = repository.deleteAllUserData(currentUserId)
            res.onSuccess {
                _statusMessage.value = s.msgAllDeleted
                _aiState.value = AiOperationState()
            }.onFailure {
                _aiState.value = AiOperationState(error = it.localizedMessage ?: s.msgDeleteAllFailed)
            }
        }
    }

    private data class SecurityResultBundle(
        val risk: RiskLevel,
        val confidence: Int,
        val identitySummary: String,
        val contentSummary: String,
        val indicators: List<String>,
    )
}
