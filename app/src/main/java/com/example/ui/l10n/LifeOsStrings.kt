package com.example.ui.l10n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.EventCategory
import com.example.data.InboxCategory
import com.example.data.RiskLevel
import com.example.data.ScanFeedback
import com.example.data.TaskPriority
import com.example.data.TaskStatus

@Immutable
data class NavStrings(
    val navHome: String,
    val navInbox: String,
    val navTasks: String,
    val navSecurity: String,
    val navAssistant: String,
    val navDocuments: String,
    val navIntegrations: String,
    val navSettings: String,
)

@Immutable
data class AuthHomeStrings(
    val appTagline: String,
    val signInGoogle: String,
    val signOut: String,
    val authHeroHeadline: String,
    val authIntroBody: String,
    val authCapSecurityTitle: String,
    val authCapSecurityDesc: String,
    val authCapAiTitle: String,
    val authCapAiDesc: String,
    val authCapPrivacyTitle: String,
    val authCapPrivacyDesc: String,
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val dashboardSubtitle: String,
    val metricOpen: String,
    val metricUnread: String,
    val metricFlagged: String,
    val quickActions: String,
    val actionTriage: String,
    val actionScan: String,
    val actionNewTask: String,
    val actionStudy: String,
    val todayPriorities: String,
    val highPriorityCountFormat: String,
    val viewAll: String,
    val securityOverview: String,
    val upcomingEvents: String,
    val homeAssistantCardDesc: String,
    val hubMenuTitle: String,
    val emptyTasksTitle: String,
    val emptyTasksBody: String,
    val emptyInboxTitle: String,
    val emptyInboxBody: String,
    val emptySecurityTitle: String,
    val emptySecurityBody: String,
    val emptyEventsTitle: String,
    val emptyEventsBody: String,
    val emptyDocsTitle: String,
    val emptyDocsBody: String,
    val inboxSubtitle: String,
    val inboxPastePrompt: String,
    val inboxSenderOptional: String,
)

@Immutable
data class InboxTaskStrings(
    val inboxMessageContent: String,
    val inboxCapturedTitle: String,
    val inboxCapturedSubtitle: String,
    val inboxFilterActive: String,
    val inboxWhyPrefix: String,
    val triageButton: String,
    val inboxImportShort: String,
    val cdMarkRead: String,
    val cdConvertToTask: String,
    val cdInspectSecurity: String,
    val cdArchive: String,
    val cdDelete: String,
    val tabTasks: String,
    val tabCalendar: String,
    val filterActiveOnly: String,
    val filterShowAll: String,
    val suggestedWorkPlan: String,
    val aiWorkPlanButton: String,
    val manualSourceLabel: String,
    val busyDateOverlapPrefix: String,
    val addEventButton: String,
    val newEventTitle: String,
    val fieldTaskTitle: String,
    val fieldSubjectProject: String,
    val fieldDueDate: String,
    val fieldDetails: String,
    val fieldEventTitle: String,
    val fieldTime: String,
    val fieldLocation: String,
    val fieldNotes: String,
    val cdToggleTask: String,
    val cdCycleTask: String,
    val cdDeleteTask: String,
    val cdDeleteEvent: String,
    val securityBannerTitle: String,
    val securityBannerSubtitle: String,
    val securityComposeTitle: String,
    val securityDisplayName: String,
)

@Immutable
data class SecurityStrings(
    val securityAddressNumber: String,
    val securityUrlHint: String,
    val securityMessageHint: String,
    val scanAnalyzeButton: String,
    val securityDisclaimer: String,
    val securityRecentTitle: String,
    val securitySavedCountFormat: String,
    val securityConfFormat: String,
    val securityIdentityPrefix: String,
    val securityContentPrefix: String,
    val cdDeleteScan: String,
    val heurIndNoSender: String,
    val heurIdNoSender: String,
    val heurIndPunycodeSender: String,
    val heurIdPunycodeSender: String,
    val heurIndBrandWebmail: String,
    val heurIdBrandWebmail: String,
    val heurIdInstitutional: String,
    val heurIdSyntaxValid: String,
    val heurIndHttpLink: String,
    val heurIndPunycodeUrl: String,
    val heurIndRawIp: String,
    val heurIndSuspiciousTld: String,
    val heurIndShortener: String,
    val heurIndAtTrick: String,
    val heurIndNestedHost: String,
    val heurIndCredential: String,
    val heurIndUrgency: String,
    val heurIndPayment: String,
    val heurSumHighRisk: String,
    val heurSumSuspicious: String,
    val heurSumVerified: String,
    val heurSumUnverified: String,
    val assistantTitle: String,
    val assistantPlaceholder: String,
    val assistantWelcome: String,
    val assistantSubtitle: String,
    val assistantStreamingLabel: String,
)

@Immutable
data class AssistantDocsStrings(
    val aiDisclaimer: String,
    val starterPrompts: List<String>,
    val proposedTaskLabel: String,
    val proposedEventLabel: String,
    val proposedScanLabel: String,
    val cdClearChat: String,
    val cdSendMessage: String,
    val docsTitle: String,
    val docsSubtitle: String,
    val docsAnalyzeButton: String,
    val docsTitleField: String,
    val docsSubjectField: String,
    val docsContentField: String,
    val docsSaveButton: String,
    val docsOutlineLabel: String,
    val docsKeyPointsLabel: String,
    val cdDeleteDoc: String,
    val integrationsSubtitle: String,
    val intSectionRuntime: String,
    val intFirebaseDesc: String,
    val intSectionNative: String,
    val intNotifTitle: String,
    val intNotifDesc: String,
)

@Immutable
data class IntegrationsStrings(
    val intOpenAndroidSettings: String,
    val intShareTitle: String,
    val intShareDesc: String,
    val intSectionExternal: String,
    val intCalendarDesc: String,
    val intDriveDesc: String,
    val intWhatsAppDesc: String,
    val intWalletDesc: String,
    val intMoovitDesc: String,
    val intBadgePresent: String,
    val intBadgeFallback: String,
    val intBadgeConnected: String,
    val intBadgeEnabled: String,
    val intBadgeOff: String,
    val intBadgeActive: String,
    val intBadgeOauth: String,
    val intBadgeShareOnly: String,
    val intBadgePartner: String,
    val intBadgePending: String,
    val intSectionRecs: String,
    val intRecsSubtitle: String,
    val intRecsCloudTitle: String,
    val intRecsCloudDesc: String,
    val settingsTitle: String,
    val settingsAppearance: String,
    val settingsDarkMode: String,
    val settingsDarkModeSub: String,
    val settingsLanguage: String,
    val settingsLanguageSub: String,
)

@Immutable
data class SettingsPickerStrings(
    val settingsReducedMotion: String,
    val settingsReducedMotionSub: String,
    val settingsAiPrivacy: String,
    val settingsLocalFirst: String,
    val settingsLocalFirstSub: String,
    val settingsCloudFallback: String,
    val settingsCloudFallbackSub: String,
    val settingsPrivacyBoundariesTitle: String,
    val settingsPrivacyBoundariesBody: String,
    val settingsDeleteData: String,
    val settingsDeleteConfirmBody: String,
    val settingsDeleteConfirmAction: String,
    val googleAccountFallback: String,
    val pickerTitle: String,
    val pickerSearchPlaceholder: String,
    val pickerEmptyResults: String,
    val pickerClearSearch: String,
    val pickerLanguageChangedFormat: String,
    val pickerSyncFailed: String,
    val cdChangeLanguage: String,
    val saveLabel: String,
    val cancelLabel: String,
    val approveLabel: String,
    val dismissLabel: String,
    val processingLabel: String,
    val msgTaskAdded: String,
)

@Immutable
data class MessagesStrings(
    val msgTaskSaveFailed: String,
    val msgUpdateFailed: String,
    val msgEnableGeminiPlan: String,
    val msgBusyPlan: String,
    val msgPlanAttached: String,
    val msgPlanTimeout: String,
    val msgPlanFailed: String,
    val msgDeleteFailed: String,
    val msgEventSaved: String,
    val msgEventFailed: String,
    val msgBusyTriage: String,
    val msgTriagedTaskFormat: String,
    val msgTriagedCategoryFormat: String,
    val msgLocalOnlyTriage: String,
    val msgTriageTimeout: String,
    val msgTriageFailed: String,
    val msgArchived: String,
    val msgTaskFromMessage: String,
    val msgBusyScan: String,
    val msgScanSavedFormat: String,
    val msgScanTimeout: String,
    val msgScanFailed: String,
    val msgFeedbackSaved: String,
    val msgBusyDoc: String,
    val msgDocAnalyzed: String,
    val msgDocSavedLocal: String,
    val msgDocLocalSummary: String,
    val msgDocTimeout: String,
    val msgDocFailed: String,
    val msgEnableGeminiChat: String,
    val msgBusyThinking: String,
    val msgAssistantEmpty: String,
    val msgAssistantTimeout: String,
    val msgAssistantFailed: String,
    val msgChatCleared: String,
    val msgBusyDeleting: String,
    val msgAllDeleted: String,
    val msgDeleteAllFailed: String,
    val priorityHigh: String,
    val priorityMedium: String,
    val priorityLow: String,
    val statusTodo: String,
    val statusInProgress: String,
    val statusDone: String,
    val catImportant: String,
)

@Immutable
data class EnumLabelStrings(
    val catTask: String,
    val catAppointment: String,
    val catDocument: String,
    val catNotification: String,
    val catPromotion: String,
    val catSpam: String,
    val catSuspicious: String,
    val catArchived: String,
    val riskVerified: String,
    val riskUnverified: String,
    val riskSuspicious: String,
    val riskHighRisk: String,
    val eventMeeting: String,
    val eventDeadline: String,
    val eventStudy: String,
    val eventPersonal: String,
    val eventReminder: String,
    val fbNone: String,
    val fbCorrect: String,
    val fbFalsePositive: String,
    val fbConfirmedThreat: String,
)

@Immutable
data class LifeOsStrings(
    val language: AppLanguage,
    val nav: NavStrings,
    val authHome: AuthHomeStrings,
    val inboxTask: InboxTaskStrings,
    val security: SecurityStrings,
    val assistantDocs: AssistantDocsStrings,
    val integrations: IntegrationsStrings,
    val settingsPicker: SettingsPickerStrings,
    val messages: MessagesStrings,
    val labels: EnumLabelStrings,
) {

    val isRtl: Boolean get() = language.isRtl

    fun label(priority: TaskPriority): String = when (priority) {
        TaskPriority.HIGH -> priorityHigh
        TaskPriority.MEDIUM -> priorityMedium
        TaskPriority.LOW -> priorityLow
    }

    fun label(status: TaskStatus): String = when (status) {
        TaskStatus.TODO -> statusTodo
        TaskStatus.IN_PROGRESS -> statusInProgress
        TaskStatus.DONE -> statusDone
    }

    fun label(category: InboxCategory): String = when (category) {
        InboxCategory.IMPORTANT -> catImportant
        InboxCategory.TASK -> catTask
        InboxCategory.APPOINTMENT -> catAppointment
        InboxCategory.DOCUMENT -> catDocument
        InboxCategory.NOTIFICATION -> catNotification
        InboxCategory.PROMOTION -> catPromotion
        InboxCategory.SPAM -> catSpam
        InboxCategory.SUSPICIOUS -> catSuspicious
        InboxCategory.ARCHIVED -> catArchived
    }

    fun label(risk: RiskLevel): String = when (risk) {
        RiskLevel.VERIFIED -> riskVerified
        RiskLevel.UNVERIFIED -> riskUnverified
        RiskLevel.SUSPICIOUS -> riskSuspicious
        RiskLevel.HIGH_RISK -> riskHighRisk
    }

    fun label(category: EventCategory): String = when (category) {
        EventCategory.MEETING -> eventMeeting
        EventCategory.DEADLINE -> eventDeadline
        EventCategory.STUDY -> eventStudy
        EventCategory.PERSONAL -> eventPersonal
        EventCategory.REMINDER -> eventReminder
    }

    fun label(feedback: ScanFeedback): String = when (feedback) {
        ScanFeedback.NONE -> fbNone
        ScanFeedback.CORRECT -> fbCorrect
        ScanFeedback.FALSE_POSITIVE -> fbFalsePositive
        ScanFeedback.CONFIRMED_THREAT -> fbConfirmedThreat
    }

    val navHome: String get() = nav.navHome
    val navInbox: String get() = nav.navInbox
    val navTasks: String get() = nav.navTasks
    val navSecurity: String get() = nav.navSecurity
    val navAssistant: String get() = nav.navAssistant
    val navDocuments: String get() = nav.navDocuments
    val navIntegrations: String get() = nav.navIntegrations
    val navSettings: String get() = nav.navSettings
    val appTagline: String get() = authHome.appTagline
    val signInGoogle: String get() = authHome.signInGoogle
    val signOut: String get() = authHome.signOut
    val authHeroHeadline: String get() = authHome.authHeroHeadline
    val authIntroBody: String get() = authHome.authIntroBody
    val authCapSecurityTitle: String get() = authHome.authCapSecurityTitle
    val authCapSecurityDesc: String get() = authHome.authCapSecurityDesc
    val authCapAiTitle: String get() = authHome.authCapAiTitle
    val authCapAiDesc: String get() = authHome.authCapAiDesc
    val authCapPrivacyTitle: String get() = authHome.authCapPrivacyTitle
    val authCapPrivacyDesc: String get() = authHome.authCapPrivacyDesc
    val greetingMorning: String get() = authHome.greetingMorning
    val greetingAfternoon: String get() = authHome.greetingAfternoon
    val greetingEvening: String get() = authHome.greetingEvening
    val dashboardSubtitle: String get() = authHome.dashboardSubtitle
    val metricOpen: String get() = authHome.metricOpen
    val metricUnread: String get() = authHome.metricUnread
    val metricFlagged: String get() = authHome.metricFlagged
    val quickActions: String get() = authHome.quickActions
    val actionTriage: String get() = authHome.actionTriage
    val actionScan: String get() = authHome.actionScan
    val actionNewTask: String get() = authHome.actionNewTask
    val actionStudy: String get() = authHome.actionStudy
    val todayPriorities: String get() = authHome.todayPriorities
    val highPriorityCountFormat: String get() = authHome.highPriorityCountFormat
    val viewAll: String get() = authHome.viewAll
    val securityOverview: String get() = authHome.securityOverview
    val upcomingEvents: String get() = authHome.upcomingEvents
    val homeAssistantCardDesc: String get() = authHome.homeAssistantCardDesc
    val hubMenuTitle: String get() = authHome.hubMenuTitle
    val emptyTasksTitle: String get() = authHome.emptyTasksTitle
    val emptyTasksBody: String get() = authHome.emptyTasksBody
    val emptyInboxTitle: String get() = authHome.emptyInboxTitle
    val emptyInboxBody: String get() = authHome.emptyInboxBody
    val emptySecurityTitle: String get() = authHome.emptySecurityTitle
    val emptySecurityBody: String get() = authHome.emptySecurityBody
    val emptyEventsTitle: String get() = authHome.emptyEventsTitle
    val emptyEventsBody: String get() = authHome.emptyEventsBody
    val emptyDocsTitle: String get() = authHome.emptyDocsTitle
    val emptyDocsBody: String get() = authHome.emptyDocsBody
    val inboxSubtitle: String get() = authHome.inboxSubtitle
    val inboxPastePrompt: String get() = authHome.inboxPastePrompt
    val inboxSenderOptional: String get() = authHome.inboxSenderOptional
    val inboxMessageContent: String get() = inboxTask.inboxMessageContent
    val inboxCapturedTitle: String get() = inboxTask.inboxCapturedTitle
    val inboxCapturedSubtitle: String get() = inboxTask.inboxCapturedSubtitle
    val inboxFilterActive: String get() = inboxTask.inboxFilterActive
    val inboxWhyPrefix: String get() = inboxTask.inboxWhyPrefix
    val triageButton: String get() = inboxTask.triageButton
    val inboxImportShort: String get() = inboxTask.inboxImportShort
    val cdMarkRead: String get() = inboxTask.cdMarkRead
    val cdConvertToTask: String get() = inboxTask.cdConvertToTask
    val cdInspectSecurity: String get() = inboxTask.cdInspectSecurity
    val cdArchive: String get() = inboxTask.cdArchive
    val cdDelete: String get() = inboxTask.cdDelete
    val tabTasks: String get() = inboxTask.tabTasks
    val tabCalendar: String get() = inboxTask.tabCalendar
    val filterActiveOnly: String get() = inboxTask.filterActiveOnly
    val filterShowAll: String get() = inboxTask.filterShowAll
    val suggestedWorkPlan: String get() = inboxTask.suggestedWorkPlan
    val aiWorkPlanButton: String get() = inboxTask.aiWorkPlanButton
    val manualSourceLabel: String get() = inboxTask.manualSourceLabel
    val busyDateOverlapPrefix: String get() = inboxTask.busyDateOverlapPrefix
    val addEventButton: String get() = inboxTask.addEventButton
    val newEventTitle: String get() = inboxTask.newEventTitle
    val fieldTaskTitle: String get() = inboxTask.fieldTaskTitle
    val fieldSubjectProject: String get() = inboxTask.fieldSubjectProject
    val fieldDueDate: String get() = inboxTask.fieldDueDate
    val fieldDetails: String get() = inboxTask.fieldDetails
    val fieldEventTitle: String get() = inboxTask.fieldEventTitle
    val fieldTime: String get() = inboxTask.fieldTime
    val fieldLocation: String get() = inboxTask.fieldLocation
    val fieldNotes: String get() = inboxTask.fieldNotes
    val cdToggleTask: String get() = inboxTask.cdToggleTask
    val cdCycleTask: String get() = inboxTask.cdCycleTask
    val cdDeleteTask: String get() = inboxTask.cdDeleteTask
    val cdDeleteEvent: String get() = inboxTask.cdDeleteEvent
    val securityBannerTitle: String get() = inboxTask.securityBannerTitle
    val securityBannerSubtitle: String get() = inboxTask.securityBannerSubtitle
    val securityComposeTitle: String get() = inboxTask.securityComposeTitle
    val securityDisplayName: String get() = inboxTask.securityDisplayName
    val securityAddressNumber: String get() = security.securityAddressNumber
    val securityUrlHint: String get() = security.securityUrlHint
    val securityMessageHint: String get() = security.securityMessageHint
    val scanAnalyzeButton: String get() = security.scanAnalyzeButton
    val securityDisclaimer: String get() = security.securityDisclaimer
    val securityRecentTitle: String get() = security.securityRecentTitle
    val securitySavedCountFormat: String get() = security.securitySavedCountFormat
    val securityConfFormat: String get() = security.securityConfFormat
    val securityIdentityPrefix: String get() = security.securityIdentityPrefix
    val securityContentPrefix: String get() = security.securityContentPrefix
    val cdDeleteScan: String get() = security.cdDeleteScan
    val heurIndNoSender: String get() = security.heurIndNoSender
    val heurIdNoSender: String get() = security.heurIdNoSender
    val heurIndPunycodeSender: String get() = security.heurIndPunycodeSender
    val heurIdPunycodeSender: String get() = security.heurIdPunycodeSender
    val heurIndBrandWebmail: String get() = security.heurIndBrandWebmail
    val heurIdBrandWebmail: String get() = security.heurIdBrandWebmail
    val heurIdInstitutional: String get() = security.heurIdInstitutional
    val heurIdSyntaxValid: String get() = security.heurIdSyntaxValid
    val heurIndHttpLink: String get() = security.heurIndHttpLink
    val heurIndPunycodeUrl: String get() = security.heurIndPunycodeUrl
    val heurIndRawIp: String get() = security.heurIndRawIp
    val heurIndSuspiciousTld: String get() = security.heurIndSuspiciousTld
    val heurIndShortener: String get() = security.heurIndShortener
    val heurIndAtTrick: String get() = security.heurIndAtTrick
    val heurIndNestedHost: String get() = security.heurIndNestedHost
    val heurIndCredential: String get() = security.heurIndCredential
    val heurIndUrgency: String get() = security.heurIndUrgency
    val heurIndPayment: String get() = security.heurIndPayment
    val heurSumHighRisk: String get() = security.heurSumHighRisk
    val heurSumSuspicious: String get() = security.heurSumSuspicious
    val heurSumVerified: String get() = security.heurSumVerified
    val heurSumUnverified: String get() = security.heurSumUnverified
    val assistantTitle: String get() = security.assistantTitle
    val assistantPlaceholder: String get() = security.assistantPlaceholder
    val assistantWelcome: String get() = security.assistantWelcome
    val assistantSubtitle: String get() = security.assistantSubtitle
    val assistantStreamingLabel: String get() = security.assistantStreamingLabel
    val aiDisclaimer: String get() = assistantDocs.aiDisclaimer
    val starterPrompts: List<String> get() = assistantDocs.starterPrompts
    val proposedTaskLabel: String get() = assistantDocs.proposedTaskLabel
    val proposedEventLabel: String get() = assistantDocs.proposedEventLabel
    val proposedScanLabel: String get() = assistantDocs.proposedScanLabel
    val cdClearChat: String get() = assistantDocs.cdClearChat
    val cdSendMessage: String get() = assistantDocs.cdSendMessage
    val docsTitle: String get() = assistantDocs.docsTitle
    val docsSubtitle: String get() = assistantDocs.docsSubtitle
    val docsAnalyzeButton: String get() = assistantDocs.docsAnalyzeButton
    val docsTitleField: String get() = assistantDocs.docsTitleField
    val docsSubjectField: String get() = assistantDocs.docsSubjectField
    val docsContentField: String get() = assistantDocs.docsContentField
    val docsSaveButton: String get() = assistantDocs.docsSaveButton
    val docsOutlineLabel: String get() = assistantDocs.docsOutlineLabel
    val docsKeyPointsLabel: String get() = assistantDocs.docsKeyPointsLabel
    val cdDeleteDoc: String get() = assistantDocs.cdDeleteDoc
    val integrationsSubtitle: String get() = assistantDocs.integrationsSubtitle
    val intSectionRuntime: String get() = assistantDocs.intSectionRuntime
    val intFirebaseDesc: String get() = assistantDocs.intFirebaseDesc
    val intSectionNative: String get() = assistantDocs.intSectionNative
    val intNotifTitle: String get() = assistantDocs.intNotifTitle
    val intNotifDesc: String get() = assistantDocs.intNotifDesc
    val intOpenAndroidSettings: String get() = integrations.intOpenAndroidSettings
    val intShareTitle: String get() = integrations.intShareTitle
    val intShareDesc: String get() = integrations.intShareDesc
    val intSectionExternal: String get() = integrations.intSectionExternal
    val intCalendarDesc: String get() = integrations.intCalendarDesc
    val intDriveDesc: String get() = integrations.intDriveDesc
    val intWhatsAppDesc: String get() = integrations.intWhatsAppDesc
    val intWalletDesc: String get() = integrations.intWalletDesc
    val intMoovitDesc: String get() = integrations.intMoovitDesc
    val intBadgePresent: String get() = integrations.intBadgePresent
    val intBadgeFallback: String get() = integrations.intBadgeFallback
    val intBadgeConnected: String get() = integrations.intBadgeConnected
    val intBadgeEnabled: String get() = integrations.intBadgeEnabled
    val intBadgeOff: String get() = integrations.intBadgeOff
    val intBadgeActive: String get() = integrations.intBadgeActive
    val intBadgeOauth: String get() = integrations.intBadgeOauth
    val intBadgeShareOnly: String get() = integrations.intBadgeShareOnly
    val intBadgePartner: String get() = integrations.intBadgePartner
    val intBadgePending: String get() = integrations.intBadgePending
    val intSectionRecs: String get() = integrations.intSectionRecs
    val intRecsSubtitle: String get() = integrations.intRecsSubtitle
    val intRecsCloudTitle: String get() = integrations.intRecsCloudTitle
    val intRecsCloudDesc: String get() = integrations.intRecsCloudDesc
    val settingsTitle: String get() = integrations.settingsTitle
    val settingsAppearance: String get() = integrations.settingsAppearance
    val settingsDarkMode: String get() = integrations.settingsDarkMode
    val settingsDarkModeSub: String get() = integrations.settingsDarkModeSub
    val settingsLanguage: String get() = integrations.settingsLanguage
    val settingsLanguageSub: String get() = integrations.settingsLanguageSub
    val settingsReducedMotion: String get() = settingsPicker.settingsReducedMotion
    val settingsReducedMotionSub: String get() = settingsPicker.settingsReducedMotionSub
    val settingsAiPrivacy: String get() = settingsPicker.settingsAiPrivacy
    val settingsLocalFirst: String get() = settingsPicker.settingsLocalFirst
    val settingsLocalFirstSub: String get() = settingsPicker.settingsLocalFirstSub
    val settingsCloudFallback: String get() = settingsPicker.settingsCloudFallback
    val settingsCloudFallbackSub: String get() = settingsPicker.settingsCloudFallbackSub
    val settingsPrivacyBoundariesTitle: String get() = settingsPicker.settingsPrivacyBoundariesTitle
    val settingsPrivacyBoundariesBody: String get() = settingsPicker.settingsPrivacyBoundariesBody
    val settingsDeleteData: String get() = settingsPicker.settingsDeleteData
    val settingsDeleteConfirmBody: String get() = settingsPicker.settingsDeleteConfirmBody
    val settingsDeleteConfirmAction: String get() = settingsPicker.settingsDeleteConfirmAction
    val googleAccountFallback: String get() = settingsPicker.googleAccountFallback
    val pickerTitle: String get() = settingsPicker.pickerTitle
    val pickerSearchPlaceholder: String get() = settingsPicker.pickerSearchPlaceholder
    val pickerEmptyResults: String get() = settingsPicker.pickerEmptyResults
    val pickerClearSearch: String get() = settingsPicker.pickerClearSearch
    val pickerLanguageChangedFormat: String get() = settingsPicker.pickerLanguageChangedFormat
    val pickerSyncFailed: String get() = settingsPicker.pickerSyncFailed
    val cdChangeLanguage: String get() = settingsPicker.cdChangeLanguage
    val saveLabel: String get() = settingsPicker.saveLabel
    val cancelLabel: String get() = settingsPicker.cancelLabel
    val approveLabel: String get() = settingsPicker.approveLabel
    val dismissLabel: String get() = settingsPicker.dismissLabel
    val processingLabel: String get() = settingsPicker.processingLabel
    val msgTaskAdded: String get() = settingsPicker.msgTaskAdded
    val msgTaskSaveFailed: String get() = messages.msgTaskSaveFailed
    val msgUpdateFailed: String get() = messages.msgUpdateFailed
    val msgEnableGeminiPlan: String get() = messages.msgEnableGeminiPlan
    val msgBusyPlan: String get() = messages.msgBusyPlan
    val msgPlanAttached: String get() = messages.msgPlanAttached
    val msgPlanTimeout: String get() = messages.msgPlanTimeout
    val msgPlanFailed: String get() = messages.msgPlanFailed
    val msgDeleteFailed: String get() = messages.msgDeleteFailed
    val msgEventSaved: String get() = messages.msgEventSaved
    val msgEventFailed: String get() = messages.msgEventFailed
    val msgBusyTriage: String get() = messages.msgBusyTriage
    val msgTriagedTaskFormat: String get() = messages.msgTriagedTaskFormat
    val msgTriagedCategoryFormat: String get() = messages.msgTriagedCategoryFormat
    val msgLocalOnlyTriage: String get() = messages.msgLocalOnlyTriage
    val msgTriageTimeout: String get() = messages.msgTriageTimeout
    val msgTriageFailed: String get() = messages.msgTriageFailed
    val msgArchived: String get() = messages.msgArchived
    val msgTaskFromMessage: String get() = messages.msgTaskFromMessage
    val msgBusyScan: String get() = messages.msgBusyScan
    val msgScanSavedFormat: String get() = messages.msgScanSavedFormat
    val msgScanTimeout: String get() = messages.msgScanTimeout
    val msgScanFailed: String get() = messages.msgScanFailed
    val msgFeedbackSaved: String get() = messages.msgFeedbackSaved
    val msgBusyDoc: String get() = messages.msgBusyDoc
    val msgDocAnalyzed: String get() = messages.msgDocAnalyzed
    val msgDocSavedLocal: String get() = messages.msgDocSavedLocal
    val msgDocLocalSummary: String get() = messages.msgDocLocalSummary
    val msgDocTimeout: String get() = messages.msgDocTimeout
    val msgDocFailed: String get() = messages.msgDocFailed
    val msgEnableGeminiChat: String get() = messages.msgEnableGeminiChat
    val msgBusyThinking: String get() = messages.msgBusyThinking
    val msgAssistantEmpty: String get() = messages.msgAssistantEmpty
    val msgAssistantTimeout: String get() = messages.msgAssistantTimeout
    val msgAssistantFailed: String get() = messages.msgAssistantFailed
    val msgChatCleared: String get() = messages.msgChatCleared
    val msgBusyDeleting: String get() = messages.msgBusyDeleting
    val msgAllDeleted: String get() = messages.msgAllDeleted
    val msgDeleteAllFailed: String get() = messages.msgDeleteAllFailed
    val priorityHigh: String get() = messages.priorityHigh
    val priorityMedium: String get() = messages.priorityMedium
    val priorityLow: String get() = messages.priorityLow
    val statusTodo: String get() = messages.statusTodo
    val statusInProgress: String get() = messages.statusInProgress
    val statusDone: String get() = messages.statusDone
    val catImportant: String get() = messages.catImportant
    val catTask: String get() = labels.catTask
    val catAppointment: String get() = labels.catAppointment
    val catDocument: String get() = labels.catDocument
    val catNotification: String get() = labels.catNotification
    val catPromotion: String get() = labels.catPromotion
    val catSpam: String get() = labels.catSpam
    val catSuspicious: String get() = labels.catSuspicious
    val catArchived: String get() = labels.catArchived
    val riskVerified: String get() = labels.riskVerified
    val riskUnverified: String get() = labels.riskUnverified
    val riskSuspicious: String get() = labels.riskSuspicious
    val riskHighRisk: String get() = labels.riskHighRisk
    val eventMeeting: String get() = labels.eventMeeting
    val eventDeadline: String get() = labels.eventDeadline
    val eventStudy: String get() = labels.eventStudy
    val eventPersonal: String get() = labels.eventPersonal
    val eventReminder: String get() = labels.eventReminder
    val fbNone: String get() = labels.fbNone
    val fbCorrect: String get() = labels.fbCorrect
    val fbFalsePositive: String get() = labels.fbFalsePositive
    val fbConfirmedThreat: String get() = labels.fbConfirmedThreat
}

val EnglishStrings: LifeOsStrings =
    LifeOsStrings(
        language = AppLanguage.ENGLISH,
        nav = NavStrings(
            navHome = "Home",
            navInbox = "Inbox",
            navTasks = "Tasks",
            navSecurity = "Security",
            navAssistant = "Assistant",
            navDocuments = "Learning",
            navIntegrations = "Integrations",
            navSettings = "Settings",
        ),
        authHome = AuthHomeStrings(
            appTagline = "Personal AI Operating System",
            signInGoogle = "Sign in with Google",
            signOut = "Sign out",
            authHeroHeadline = "Less noise.\nSharper focus.",
            authIntroBody = "One calm workspace for your tasks, triaged messages, anti-phishing defense, calendar, and study notes.",
            authCapSecurityTitle = "Anti-Phishing Security Center",
            authCapSecurityDesc = "Separates sender verification from content cues before you click.",
            authCapAiTitle = "Approval-Gated AI Intelligence",
            authCapAiDesc = "Local heuristics first, Gemini cloud analysis only with your consent.",
            authCapPrivacyTitle = "Privacy-First Architecture",
            authCapPrivacyDesc = "No banking credentials or scraping. Delete your data anytime.",
            greetingMorning = "Good morning",
            greetingAfternoon = "Good afternoon",
            greetingEvening = "Good evening",
            dashboardSubtitle = "Your prioritized intelligence overview",
            metricOpen = "Open",
            metricUnread = "Unread",
            metricFlagged = "Flagged",
            quickActions = "Quick actions",
            actionTriage = "Triage text",
            actionScan = "Scan message",
            actionNewTask = "Add task",
            actionStudy = "Study doc",
            todayPriorities = "Active priorities",
            highPriorityCountFormat = "%d high priority",
            viewAll = "View all",
            securityOverview = "Security pulse",
            upcomingEvents = "Upcoming schedule",
            homeAssistantCardDesc = "Plan your week, analyze a document, or inspect a suspicious message.",
            hubMenuTitle = "LifeOS workspace",
            emptyTasksTitle = "No tasks yet",
            emptyTasksBody = "Add a task manually or paste a message in Inbox to extract deadlines automatically.",
            emptyInboxTitle = "Inbox is clear",
            emptyInboxBody = "Paste or share any message, email, or assignment text to triage it with LifeOS intelligence.",
            emptySecurityTitle = "Ready to inspect",
            emptySecurityBody = "Paste a suspicious message or URL above to evaluate sender identity, links, and social-engineering cues.",
            emptyEventsTitle = "No scheduled events",
            emptyEventsBody = "Add meetings, deadlines, or study blocks. LifeOS highlights overlapping dates automatically.",
            emptyDocsTitle = "No study documents yet",
            emptyDocsBody = "Paste lecture notes, an assignment prompt, or an article to generate an outline and key takeaways.",
            inboxSubtitle = "Smart classification with clear reasoning",
            inboxPastePrompt = "Paste message, email, or assignment text",
            inboxSenderOptional = "Sender (optional)",
        ),
        inboxTask = InboxTaskStrings(
            inboxMessageContent = "Message content",
            inboxCapturedTitle = "Captured notification previews",
            inboxCapturedSubtitle = "Held locally until you import",
            inboxFilterActive = "Active",
            inboxWhyPrefix = "Why: ",
            triageButton = "Triage with AI",
            inboxImportShort = "Triage",
            cdMarkRead = "Mark read",
            cdConvertToTask = "Convert to task",
            cdInspectSecurity = "Inspect security",
            cdArchive = "Archive",
            cdDelete = "Delete",
            tabTasks = "Tasks",
            tabCalendar = "Calendar",
            filterActiveOnly = "Active only",
            filterShowAll = "Show all",
            suggestedWorkPlan = "Suggested work plan",
            aiWorkPlanButton = "AI work plan",
            manualSourceLabel = "Manual",
            busyDateOverlapPrefix = "Busy date overlap detected on: ",
            addEventButton = "Add event",
            newEventTitle = "New event",
            fieldTaskTitle = "Task title",
            fieldSubjectProject = "Subject / project",
            fieldDueDate = "Due date label",
            fieldDetails = "Details",
            fieldEventTitle = "Event title",
            fieldTime = "Time",
            fieldLocation = "Location",
            fieldNotes = "Notes",
            cdToggleTask = "Toggle task completion",
            cdCycleTask = "Cycle task status",
            cdDeleteTask = "Delete task",
            cdDeleteEvent = "Delete event",
            securityBannerTitle = "Anti-Phishing & Link Defense",
            securityBannerSubtitle = "Local heuristics + Gemini without opening links",
            securityComposeTitle = "Inspect message, sender, or link",
            securityDisplayName = "Display name",
        ),
        security = SecurityStrings(
            securityAddressNumber = "Address / number",
            securityUrlHint = "URL to inspect (never opened)",
            securityMessageHint = "Message text to analyze",
            scanAnalyzeButton = "Inspect message",
            securityDisclaimer = "No automated tool can guarantee 100% safety. LifeOS separates sender verification from content analysis and never opens suspicious links.",
            securityRecentTitle = "Recent analyses",
            securitySavedCountFormat = "%d saved inspections",
            securityConfFormat = "%d%% conf.",
            securityIdentityPrefix = "Identity check: ",
            securityContentPrefix = "Content analysis: ",
            cdDeleteScan = "Delete scan",
            heurIndNoSender = "No verifiable sender address or domain provided",
            heurIdNoSender = "Unverified identity: only text or display name was provided. Display names can be spoofed.",
            heurIndPunycodeSender = "Sender uses punycode/IDN lookalike domain",
            heurIdPunycodeSender = "Suspicious identity: sender domain uses punycode encoding (xn--), often used for homograph spoofing.",
            heurIndBrandWebmail = "Brand display name paired with free webmail address",
            heurIdBrandWebmail = "Identity mismatch: sender claims a brand or institution while using a public webmail domain.",
            heurIdInstitutional = "Domain format matches a restricted institutional TLD (.gov/.edu). Always verify headers (SPF/DKIM) in your mail client.",
            heurIdSyntaxValid = "Sender address format is syntactically valid, but cryptographic auth (SPF/DKIM/DMARC) cannot be confirmed locally.",
            heurIndHttpLink = "Unencrypted HTTP link detected (%s)",
            heurIndPunycodeUrl = "Punycode lookalike link domain (%s)",
            heurIndRawIp = "Link points to a raw IP address (%s)",
            heurIndSuspiciousTld = "High-abuse top-level domain (.%s)",
            heurIndShortener = "Shortened URL hides final destination (%s)",
            heurIndAtTrick = "URL contains '@' authority trick",
            heurIndNestedHost = "Overly nested or hyphenated hostname (%s)",
            heurIndCredential = "Requests credentials, OTP, or sensitive verification (%s)",
            heurIndUrgency = "High-urgency pressure tactic (%s)",
            heurIndPayment = "Unexpected payment, customs, or banking cue (%s)",
            heurSumHighRisk = "Multiple high-risk phishing or scam indicators detected locally. Do not click links or share codes.",
            heurSumSuspicious = "Caution advised: message contains pressure cues, obfuscated links, or unverified requests.",
            heurSumVerified = "No local scam indicators found. Still verify unexpected requests directly through official channels.",
            heurSumUnverified = "No strong phishing patterns matched locally, but absence of local flags does not guarantee safety.",
            assistantTitle = "LifeOS Assistant",
            assistantPlaceholder = "Ask to plan, triage, analyze, or create...",
            assistantWelcome = "Calm intelligence for your day",
            assistantSubtitle = "Ask LifeOS to organize priorities, draft work plans, inspect suspicious cues, or study documents. External writes always require your approval.",
            assistantStreamingLabel = "LifeOS · streaming",
        ),
        assistantDocs = AssistantDocsStrings(
            aiDisclaimer = "Powered by Firebase AI Logic when enabled. Verify important details independently.",
            starterPrompts = listOf(
        "Prioritize my open tasks for today",
        "Create a task to submit my lab report Friday",
        "Explain how to verify a suspicious bank SMS",
    ),
            proposedTaskLabel = "Proposed task",
            proposedEventLabel = "Proposed calendar event",
            proposedScanLabel = "Proposed security scan",
            cdClearChat = "Clear conversation",
            cdSendMessage = "Send message",
            docsTitle = "Documents & Learning",
            docsSubtitle = "Grounded summaries, outlines, and study takeaways",
            docsAnalyzeButton = "Analyze",
            docsTitleField = "Document title",
            docsSubjectField = "Subject / course",
            docsContentField = "Paste notes, article, or assignment text",
            docsSaveButton = "Summarize & save",
            docsOutlineLabel = "Outline",
            docsKeyPointsLabel = "Key takeaways",
            cdDeleteDoc = "Delete document",
            integrationsSubtitle = "Honest status for every native and external integration",
            intSectionRuntime = "Intelligence runtime",
            intFirebaseDesc = "Active with App Check attestation and Google Sign-In. Records are strictly isolated per user.",
            intSectionNative = "Native Android capabilities",
            intNotifTitle = "Notification Listener",
            intNotifDesc = "Captures only notification previews exposed legitimately by Android. Never scrapes private message databases.",
        ),
        integrations = IntegrationsStrings(
            intOpenAndroidSettings = "Open Android settings",
            intShareTitle = "Android Share Target",
            intShareDesc = "Share any text or link from WhatsApp, SMS, or email straight into LifeOS for instant triage or anti-phishing inspection.",
            intSectionExternal = "External services",
            intCalendarDesc = "LifeOS's built-in calendar is live. Direct Google Calendar sync requires separate OAuth scope authorization.",
            intDriveDesc = "Paste documents in Learning today. Direct Google Drive file access requires separate OAuth approval.",
            intWhatsAppDesc = "Zero private scraping or reverse engineering. Supported legitimately via Share Sheet and notification previews.",
            intWalletDesc = "Personal payment data requires partner approval and is intentionally excluded. LifeOS never collects bank credentials or cards.",
            intMoovitDesc = "Direct transit API access requires commercial partner approval and is not connected in this build.",
            intBadgePresent = "AICORE PRESENT",
            intBadgeFallback = "CLOUD FALLBACK",
            intBadgeConnected = "CONNECTED",
            intBadgeEnabled = "ENABLED",
            intBadgeOff = "OFF",
            intBadgeActive = "ACTIVE",
            intBadgeOauth = "OAUTH REQUIRED",
            intBadgeShareOnly = "SHARE ONLY",
            intBadgePartner = "PARTNER API",
            intBadgePending = "PENDING APPROVAL",
            intSectionRecs = "Service recommendations",
            intRecsSubtitle = "Public info only · Not sponsored · No auto-purchase",
            intRecsCloudTitle = "Cloud Storage & Sync",
            intRecsCloudDesc = "Google One / Proton Drive — evaluate storage caps, end-to-end encryption options, and regional pricing before subscribing. LifeOS never tracks your purchases.",
            settingsTitle = "Settings & Privacy",
            settingsAppearance = "Appearance & Language",
            settingsDarkMode = "Dark theme",
            settingsDarkModeSub = "Midnight navy dark or crisp light mode",
            settingsLanguage = "App language",
            settingsLanguageSub = "Changes interface, layout direction (RTL/LTR), and AI replies",
        ),
        settingsPicker = SettingsPickerStrings(
            settingsReducedMotion = "Reduce motion",
            settingsReducedMotionSub = "Minimize layout transitions and animations",
            settingsAiPrivacy = "Intelligence & Privacy",
            settingsLocalFirst = "Prefer local heuristics first",
            settingsLocalFirstSub = "Run deterministic phishing heuristics locally before cloud calls",
            settingsCloudFallback = "Enable Gemini cloud analysis",
            settingsCloudFallbackSub = "Enable Gemini summaries, triage, and assistant via Firebase AI Logic",
            settingsPrivacyBoundariesTitle = "LifeOS privacy boundaries",
            settingsPrivacyBoundariesBody = "• No bank passwords, credit card numbers, or transaction histories are collected.\n• Private credentials are never transmitted to external verification services.\n• All cloud records are isolated under your personal Google account UID.",
            settingsDeleteData = "Delete all cloud data",
            settingsDeleteConfirmBody = "This permanently deletes all your tasks, inbox items, events, security scans, documents, and chat history from Firestore.",
            settingsDeleteConfirmAction = "Delete permanently",
            googleAccountFallback = "Google Account",
            pickerTitle = "Choose language",
            pickerSearchPlaceholder = "Search language or code...",
            pickerEmptyResults = "No matching languages found",
            pickerClearSearch = "Clear search",
            pickerLanguageChangedFormat = "Language set to %s",
            pickerSyncFailed = "Saved on this device. Cloud sync will retry when online.",
            cdChangeLanguage = "Change language",
            saveLabel = "Save",
            cancelLabel = "Cancel",
            approveLabel = "Approve action",
            dismissLabel = "Dismiss",
            processingLabel = "Processing...",
            msgTaskAdded = "Task added.",
        ),
        messages = MessagesStrings(
            msgTaskSaveFailed = "Could not save task.",
            msgUpdateFailed = "Update failed.",
            msgEnableGeminiPlan = "Enable Gemini cloud analysis in Settings to generate work plans.",
            msgBusyPlan = "Drafting work plan...",
            msgPlanAttached = "Work plan attached to task.",
            msgPlanTimeout = "Plan generation timed out. Please retry.",
            msgPlanFailed = "Failed to generate work plan.",
            msgDeleteFailed = "Could not delete.",
            msgEventSaved = "Event scheduled.",
            msgEventFailed = "Could not save event.",
            msgBusyTriage = "Analyzing and triaging...",
            msgTriagedTaskFormat = "Triaged and extracted task: %s",
            msgTriagedCategoryFormat = "Triaged into %s.",
            msgLocalOnlyTriage = "Saved using local-only triage.",
            msgTriageTimeout = "Triage timed out. Try again.",
            msgTriageFailed = "Failed to triage message.",
            msgArchived = "Archived.",
            msgTaskFromMessage = "Created task from message.",
            msgBusyScan = "Running security inspection...",
            msgScanSavedFormat = "Inspection saved (%s).",
            msgScanTimeout = "Cloud analysis timed out; try again or review local indicators.",
            msgScanFailed = "Security scan failed.",
            msgFeedbackSaved = "Feedback saved.",
            msgBusyDoc = "Analyzing document...",
            msgDocAnalyzed = "Document analyzed & saved.",
            msgDocSavedLocal = "Document saved.",
            msgDocLocalSummary = "Saved locally without cloud summarization (enable Gemini in Settings for AI outlines).",
            msgDocTimeout = "Document analysis timed out. Please retry.",
            msgDocFailed = "Failed to analyze document.",
            msgEnableGeminiChat = "Enable Gemini cloud analysis in Settings to chat with the AI Assistant.",
            msgBusyThinking = "Thinking...",
            msgAssistantEmpty = "Model returned an empty response.",
            msgAssistantTimeout = "Assistant request timed out. Please try again.",
            msgAssistantFailed = "Assistant request failed.",
            msgChatCleared = "Conversation cleared.",
            msgBusyDeleting = "Deleting all cloud data...",
            msgAllDeleted = "All LifeOS cloud records deleted.",
            msgDeleteAllFailed = "Delete failed.",
            priorityHigh = "High",
            priorityMedium = "Medium",
            priorityLow = "Low",
            statusTodo = "To do",
            statusInProgress = "In progress",
            statusDone = "Done",
            catImportant = "Important",
        ),
        labels = EnumLabelStrings(
            catTask = "Task",
            catAppointment = "Appointment",
            catDocument = "Document",
            catNotification = "Notification",
            catPromotion = "Promotion",
            catSpam = "Spam",
            catSuspicious = "Suspicious",
            catArchived = "Archived",
            riskVerified = "Verified",
            riskUnverified = "Unverified",
            riskSuspicious = "Suspicious",
            riskHighRisk = "High risk",
            eventMeeting = "Meeting",
            eventDeadline = "Deadline",
            eventStudy = "Study",
            eventPersonal = "Personal",
            eventReminder = "Reminder",
            fbNone = "None",
            fbCorrect = "Accurate",
            fbFalsePositive = "False alarm",
            fbConfirmedThreat = "Confirmed threat",
        ),
    )

fun stringsFor(language: AppLanguage): LifeOsStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.MANDARIN -> MandarinStrings
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.SPANISH -> SpanishStrings
    AppLanguage.FRENCH -> FrenchStrings
    AppLanguage.ARABIC -> ArabicStrings
    AppLanguage.BENGALI -> BengaliStrings
    AppLanguage.PORTUGUESE -> PortugueseStrings
    AppLanguage.RUSSIAN -> RussianStrings
    AppLanguage.URDU -> UrduStrings
    AppLanguage.HEBREW -> HebrewStrings
    AppLanguage.GERMAN -> GermanStrings
    AppLanguage.JAPANESE -> JapaneseStrings
}

val LocalLifeOsStrings = staticCompositionLocalOf { EnglishStrings }
