package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.ai.AiEngineRepository
import com.example.auth.signOutFromLifeOs
import com.example.data.LifeOsRepository
import com.example.data.LocalDisplayPrefs
import com.example.data.LocalPreferencesStore
import com.example.integrations.NotificationPreviewBridge
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.l10n.AppLanguage
import com.example.ui.l10n.LocalAppLanguage
import com.example.ui.l10n.LocalLifeOsStrings
import com.example.ui.l10n.stringsFor
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DocumentsHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.IntegrationsScreen
import com.example.ui.screens.SecurityCenterScreen
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.screens.TasksCalendarScreen
import com.example.ui.theme.LifeOsTheme
import com.example.ui.theme.LocalLifeOsColors
import com.example.ui.viewmodel.LifeOsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

enum class LifeOsDestination(val testTag: String) {
    HOME("nav_home"),
    INBOX("nav_inbox"),
    TASKS("nav_tasks"),
    SECURITY("nav_security"),
    ASSISTANT("nav_assistant"),
    DOCUMENTS("nav_documents"),
    INTEGRATIONS("nav_integrations"),
    SETTINGS("nav_settings"),
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun LifeOsRoot(
    sharedIncomingText: String?,
    onConsumeSharedText: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localPrefsStore = remember(context) { LocalPreferencesStore(context.applicationContext) }
    val localPrefs by localPrefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalDisplayPrefs())

    val auth = remember { Firebase.auth }
    val initialUser = remember(auth) { auth.currentUser }
    val authFlow = remember(auth) { auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = initialUser)

    val activeLanguage = AppLanguage.fromCode(localPrefs.languageCode, localPrefs.useHebrewRtl)
    val strings = remember(activeLanguage) { stringsFor(activeLanguage) }
    val layoutDir = if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides activeLanguage,
        LocalLifeOsStrings provides strings,
        LocalLayoutDirection provides layoutDir,
    ) {
        LifeOsTheme(
            darkTheme = localPrefs.darkMode,
            scriptCategory = activeLanguage.scriptCategory,
            reducedMotion = localPrefs.reducedMotion,
        ) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    currentLanguage = activeLanguage,
                    onSelectLanguage = { lang ->
                        scope.launch { localPrefsStore.setLanguageCode(lang.code) }
                    },
                    onAuthSuccess = {},
                )
            } else {
                androidx.compose.runtime.key(user.uid) {
                    AuthenticatedLifeOsShell(
                        user = user,
                        localPrefsStore = localPrefsStore,
                        localPrefs = localPrefs,
                        activeLanguage = activeLanguage,
                        sharedIncomingText = sharedIncomingText,
                        onConsumeSharedText = onConsumeSharedText,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedLifeOsShell(
    user: FirebaseUser,
    localPrefsStore: LocalPreferencesStore,
    localPrefs: LocalDisplayPrefs,
    activeLanguage: AppLanguage,
    sharedIncomingText: String?,
    onConsumeSharedText: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: LifeOsViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                LifeOsViewModel(
                    repository = LifeOsRepository(db),
                    aiEngine = AiEngineRepository(),
                    localPrefs = localPrefsStore,
                    currentUserId = user.uid,
                    initialLanguage = activeLanguage,
                )
            }
        },
    )

    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val inboxState by viewModel.inboxState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val scansState by viewModel.securityScansState.collectAsStateWithLifecycle()
    val docsState by viewModel.documentsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val remotePrefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val pendingAction by viewModel.pendingAction.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val notificationPreviews by NotificationPreviewBridge.previews.collectAsStateWithLifecycle()

    // Reconcile synced remote languageCode into local store once when cloud profile loads
    var didSyncInitialRemoteLang by remember(user.uid) { mutableStateOf(false) }
    LaunchedEffect(remotePrefs) {
        val prefs = remotePrefs ?: return@LaunchedEffect
        if (!didSyncInitialRemoteLang) {
            didSyncInitialRemoteLang = true
            viewModel.syncRemoteLanguageToLocalIfNeeded(prefs)
        }
    }
    LaunchedEffect(activeLanguage) {
        viewModel.setActiveLanguageCache(activeLanguage)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeStatusMessage()
    }

    var destination by remember { mutableStateOf(LifeOsDestination.HOME) }
    var tasksInitialTab by remember { mutableIntStateOf(0) }
    var securityPrefillText by remember { mutableStateOf<String?>(null) }
    var securityPrefillSender by remember { mutableStateOf<String?>(null) }
    var inboxSharedText by remember { mutableStateOf<String?>(null) }
    var showHubSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }

    LaunchedEffect(sharedIncomingText) {
        if (!sharedIncomingText.isNullOrBlank()) {
            if (sharedIncomingText.contains("http", ignoreCase = true)) {
                securityPrefillText = sharedIncomingText
                destination = LifeOsDestination.SECURITY
            } else {
                inboxSharedText = sharedIncomingText
                destination = LifeOsDestination.INBOX
            }
            onConsumeSharedText()
        }
    }

    if (destination != LifeOsDestination.HOME) {
        BackHandler { destination = LifeOsDestination.HOME }
    }

    val s = LocalLifeOsStrings.current
    val c = LocalLifeOsColors.current

    val primaryNavItems = listOf(
        NavSpec(LifeOsDestination.HOME, s.navHome, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        NavSpec(LifeOsDestination.INBOX, s.navInbox, Icons.Rounded.Inbox, Icons.Outlined.Inbox),
        NavSpec(LifeOsDestination.TASKS, s.navTasks, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
        NavSpec(LifeOsDestination.SECURITY, s.navSecurity, Icons.Rounded.Shield, Icons.Outlined.Shield),
        NavSpec(LifeOsDestination.ASSISTANT, s.navAssistant, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    )

    val secondaryNavItems = listOf(
        NavSpec(LifeOsDestination.DOCUMENTS, s.navDocuments, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
        NavSpec(LifeOsDestination.INTEGRATIONS, s.navIntegrations, Icons.Rounded.Extension, Icons.Outlined.Extension),
        NavSpec(LifeOsDestination.SETTINGS, s.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings),
    )

    val darkMode = remotePrefs?.darkMode ?: localPrefs.darkMode
    val reducedMotion = remotePrefs?.reducedMotion ?: localPrefs.reducedMotion
    val localFirst = remotePrefs?.localFirstOnly ?: true
    val cloudAi = remotePrefs?.allowCloudAiFallback ?: true

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        primaryNavItems.forEach { item ->
                            val selected = destination == item.dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { destination = item.dest },
                                modifier = Modifier.testTag(item.dest.testTag),
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        header = {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, c.violetAccent))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = stringResource(R.string.cd_lifeos_logo), tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        },
                    ) {
                        (primaryNavItems + secondaryNavItems).forEach { item ->
                            val selected = destination == item.dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { destination = item.dest },
                                modifier = Modifier.testTag(item.dest.testTag),
                                icon = { Icon(if (selected) item.selectedIcon else item.unselectedIcon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Compact Top Bar: brand + quick Language Picker + Hub/Settings
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, c.violetAccent))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                "LifeOS",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showLanguageSheet = true },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("topbar_language_button"),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, c.cardBorderStrong),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Language,
                                    contentDescription = s.cdChangeLanguage,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = activeLanguage.shortBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                )
                            }
                            if (!isExpanded) {
                                IconButton(
                                    onClick = { showHubSheet = true },
                                    modifier = Modifier.testTag("open_workspace_hub"),
                                ) {
                                    Icon(Icons.Rounded.GridView, contentDescription = s.hubMenuTitle, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(
                                    onClick = { destination = LifeOsDestination.SETTINGS },
                                    modifier = Modifier.testTag("topbar_settings_button"),
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = s.navSettings, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 840.dp),
                    ) {
                        AnimatedContent(
                            targetState = destination,
                            transitionSpec = {
                                if (reducedMotion) fadeIn(androidx.compose.animation.core.snap()) togetherWith fadeOut(androidx.compose.animation.core.snap())
                                else fadeIn() togetherWith fadeOut()
                            },
                            label = "lifeos_screen_transition",
                        ) { dest ->
                            when (dest) {
                                LifeOsDestination.HOME -> HomeScreen(
                                    displayName = user.displayName.orEmpty(),
                                    tasksState = tasksState,
                                    inboxState = inboxState,
                                    eventsState = eventsState,
                                    scansState = scansState,
                                    onOpenTriage = { destination = LifeOsDestination.INBOX },
                                    onOpenSecurity = { destination = LifeOsDestination.SECURITY },
                                    onOpenTasks = {
                                        tasksInitialTab = 0
                                        destination = LifeOsDestination.TASKS
                                    },
                                    onOpenCalendar = {
                                        tasksInitialTab = 1
                                        destination = LifeOsDestination.TASKS
                                    },
                                    onOpenDocuments = { destination = LifeOsDestination.DOCUMENTS },
                                    onOpenAssistant = { destination = LifeOsDestination.ASSISTANT },
                                    onToggleTaskDone = { viewModel.toggleTaskStatus(it) },
                                )
                                LifeOsDestination.INBOX -> InboxScreen(
                                    inboxState = inboxState,
                                    aiState = aiState,
                                    notificationPreviews = notificationPreviews,
                                    initialSharedText = inboxSharedText,
                                    onConsumeSharedText = { inboxSharedText = null },
                                    onTriageText = { text, sender -> viewModel.triageIncomingText(text, sender) },
                                    onImportNotification = { viewModel.importNotificationPreview(it) },
                                    onToggleRead = { viewModel.toggleInboxRead(it) },
                                    onArchive = { viewModel.archiveInboxItem(it) },
                                    onConvertToTask = { viewModel.convertInboxToTask(it) },
                                    onInspectInSecurity = { item ->
                                        securityPrefillText = item.preview.ifBlank { item.subject }
                                        securityPrefillSender = item.sender
                                        destination = LifeOsDestination.SECURITY
                                    },
                                    onDelete = { viewModel.deleteInboxItem(it) },
                                    onDismissError = { viewModel.clearAiError() },
                                )
                                LifeOsDestination.TASKS -> TasksCalendarScreen(
                                    tasksState = tasksState,
                                    eventsState = eventsState,
                                    aiState = aiState,
                                    initialTab = tasksInitialTab,
                                    onCreateTask = { title, sub, det, prio, due -> viewModel.createTask(title, sub, det, prio, due) },
                                    onToggleTask = { viewModel.toggleTaskStatus(it) },
                                    onGeneratePlan = { viewModel.generatePlanForTask(it) },
                                    onDeleteTask = { viewModel.deleteTask(it) },
                                    onCreateEvent = { t, d, time, loc, notes, cat -> viewModel.createEvent(t, d, time, loc, notes, cat) },
                                    onDeleteEvent = { viewModel.deleteEvent(it) },
                                    onDismissError = { viewModel.clearAiError() },
                                )
                                LifeOsDestination.SECURITY -> SecurityCenterScreen(
                                    scansState = scansState,
                                    aiState = aiState,
                                    prefillText = securityPrefillText,
                                    prefillSender = securityPrefillSender,
                                    onConsumePrefill = {
                                        securityPrefillText = null
                                        securityPrefillSender = null
                                    },
                                    onRunScan = { text, sender, addr, url -> viewModel.runSecurityScan(text, sender, addr, url) },
                                    onFeedback = { id, fb -> viewModel.submitScanFeedback(id, fb) },
                                    onDeleteScan = { viewModel.deleteSecurityScan(it) },
                                    onDismissError = { viewModel.clearAiError() },
                                )
                                LifeOsDestination.ASSISTANT -> AssistantScreen(
                                    messagesState = messagesState,
                                    streamingReply = streamingReply,
                                    pendingAction = pendingAction,
                                    aiState = aiState,
                                    onSendMessage = { viewModel.sendAssistantMessage(it) },
                                    onApproveAction = { viewModel.approvePendingAction() },
                                    onDismissAction = { viewModel.dismissPendingAction() },
                                    onClearChat = { viewModel.clearChatHistory() },
                                    onDismissError = { viewModel.clearAiError() },
                                )
                                LifeOsDestination.DOCUMENTS -> DocumentsHubScreen(
                                    docsState = docsState,
                                    aiState = aiState,
                                    onAnalyzeDocument = { t, sub, content -> viewModel.analyzeAndSaveDocument(t, sub, content) },
                                    onDeleteDocument = { viewModel.deleteDocument(it) },
                                    onDismissError = { viewModel.clearAiError() },
                                )
                                LifeOsDestination.INTEGRATIONS -> IntegrationsScreen()
                                LifeOsDestination.SETTINGS -> SettingsPrivacyScreen(
                                    userEmail = user.email.orEmpty(),
                                    userDisplayName = user.displayName.orEmpty(),
                                    darkMode = darkMode,
                                    currentLanguage = activeLanguage,
                                    reducedMotion = reducedMotion,
                                    localFirstOnly = localFirst,
                                    allowCloudAiFallback = cloudAi,
                                    onToggleDarkMode = { viewModel.updatePreferences(darkMode = it) },
                                    onOpenLanguagePicker = { showLanguageSheet = true },
                                    onToggleReducedMotion = { viewModel.updatePreferences(reducedMotion = it) },
                                    onToggleLocalFirst = { viewModel.updatePreferences(localFirstOnly = it) },
                                    onToggleCloudAi = { viewModel.updatePreferences(allowCloudAiFallback = it) },
                                    onDeleteAllData = { viewModel.deleteAllCloudData() },
                                    onSignOut = { signOutFromLifeOs(credentialManager, scope) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        LanguagePickerSheet(
            currentLanguage = activeLanguage,
            onSelectLanguage = { lang ->
                showLanguageSheet = false
                viewModel.updatePreferences(languageCode = lang.code)
            },
            onDismiss = { showLanguageSheet = false },
        )
    }

    if (showHubSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHubSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(s.hubMenuTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                secondaryNavItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showHubSheet = false
                                destination = item.dest
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("hub_${item.dest.testTag}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(item.selectedIcon, contentDescription = item.label, tint = MaterialTheme.colorScheme.primary)
                        Text(item.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private data class NavSpec(
    val dest: LifeOsDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
