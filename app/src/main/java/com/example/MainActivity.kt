package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiMessage
import com.example.data.AscentItem
import com.example.data.AscentRepository
import com.example.data.Profile
import com.example.data.configureAppCheck
import com.example.ui.AiGenerationState
import com.example.ui.AiMentorFeature
import com.example.ui.AiMentorTab
import com.example.ui.AppLockPinGateDialog
import com.example.ui.AscentViewModel
import com.example.ui.AuthScreen
import com.example.ui.DataUiState
import com.example.ui.ExportedJsonDialog
import com.example.ui.HomeDashboardTab
import com.example.ui.OnboardingWizardScreen
import com.example.ui.PlanModulesTab
import com.example.ui.ProfileAndDeliverablesTab
import com.example.ui.ProjectsTab
import com.example.ui.QuickAddEditItemDialog
import com.example.ui.components.BadgeTone
import com.example.ui.components.CrestBadge
import com.example.ui.signOut
import com.example.ui.theme.AscentTheme
import com.example.ui.theme.LocalAscentTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Mandatory App Check configuration with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            AscentTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AscentRootApp(
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        }
    }
}

enum class BottomNavTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Outlined.Home),
    PLAN("plan", "Plan", Icons.Outlined.CalendarMonth),
    PROJECTS("projects", "Projects", Icons.Outlined.FolderSpecial),
    MENTOR("mentor", "Mentor", Icons.Outlined.AutoAwesome),
    PROFILE("profile", "Profile", Icons.Outlined.PersonOutline)
}

@Composable
fun AscentRootApp(
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isPreviewMode by rememberSaveable { mutableStateOf(false) }
    var pendingAgeGroup by rememberSaveable { mutableStateOf("UNDER_18") }
    var pendingParentEmail by rememberSaveable { mutableStateOf("") }
    var pendingParentConsent by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null && !isPreviewMode) {
        AuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleDarkTheme = onToggleDarkTheme,
            onAuthSuccess = { ageGroup, parentEmail, parentConsent ->
                pendingAgeGroup = ageGroup
                pendingParentEmail = parentEmail
                pendingParentConsent = parentConsent
                currentUser = Firebase.auth.currentUser
            },
            onEnterPreviewGuestView = {
                isPreviewMode = true
            }
        )
    } else if (user != null) {
        key(user.uid) {
            AuthenticatedAscentWorkspace(
                currentUserId = user.uid,
                initialAgeGroup = pendingAgeGroup,
                initialParentEmail = pendingParentEmail,
                initialParentConsent = pendingParentConsent,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme
            )
        }
    } else {
        // Interactive Design & Feature Review Workspace when previewing on an emulator without a signed-in Google account
        PreviewDesignWorkspace(
            isDarkTheme = isDarkTheme,
            onToggleDarkTheme = onToggleDarkTheme,
            onReturnToLogin = { isPreviewMode = false }
        )
    }
}

@Composable
fun AuthenticatedAscentWorkspace(
    currentUserId: String,
    initialAgeGroup: String,
    initialParentEmail: String,
    initialParentConsent: Boolean,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AscentViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AscentViewModel(AscentRepository(db), currentUserId)
            }
        }
    )

    val profileUiState by viewModel.profileState.collectAsStateWithLifecycle()
    val itemsUiState by viewModel.itemsState.collectAsStateWithLifecycle()
    val aiMessagesUiState by viewModel.aiMessagesState.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val exportedJson by viewModel.exportedJsonPreview.collectAsStateWithLifecycle()
    val suggestedAddition by viewModel.suggestedPlanAddition.collectAsStateWithLifecycle()

    val loadedProfile = (profileUiState as? DataUiState.Success)?.data
    val currentProfile = loadedProfile ?: Profile(
        userId = currentUserId,
        ageGroup = initialAgeGroup,
        parentGuardianEmail = initialParentEmail,
        parentConsentGranted = initialParentConsent
    )
    val items = (itemsUiState as? DataUiState.Success)?.data.orEmpty()
    val aiMessages = (aiMessagesUiState as? DataUiState.Success)?.data.orEmpty()

    var forceOnboarding by rememberSaveable { mutableStateOf(false) }

    val shouldShowOnboarding = forceOnboarding || (loadedProfile != null && !loadedProfile.onboardingCompleted) || (profileUiState is DataUiState.Success && loadedProfile == null)

    if (shouldShowOnboarding) {
        OnboardingWizardScreen(
            initialProfile = currentProfile,
            onSaveProgress = { updated, seed ->
                viewModel.saveProfileAndOptionallySeed(updated, seedRoadmap = seed)
            },
            onFinishOnboarding = { completedProfile ->
                forceOnboarding = false
                viewModel.saveProfileAndOptionallySeed(completedProfile, seedRoadmap = true)
            }
        )
    } else {
        AscentMainScaffold(
            profile = currentProfile,
            items = items,
            aiMessages = aiMessages,
            aiState = aiState,
            statusBanner = statusBanner,
            exportedJson = exportedJson,
            suggestedAddition = suggestedAddition,
            isDarkTheme = isDarkTheme,
            isCloudAuthenticated = true,
            onToggleDarkTheme = onToggleDarkTheme,
            onClearBanner = viewModel::clearBanner,
            onDismissExportJson = viewModel::dismissExportPreview,
            onApproveSuggestedAddition = viewModel::approveSuggestedPlanAddition,
            onDismissSuggestedAddition = viewModel::dismissSuggestedAddition,
            onSaveProfile = { viewModel.saveProfileAndOptionallySeed(it, false) },
            onAddOrUpdateItem = viewModel::addOrUpdateItem,
            onToggleItemDone = viewModel::toggleItemDone,
            onDeleteItem = viewModel::deleteItem,
            onReorderItem = viewModel::reorderItem,
            onRunAiRequest = { feature, input ->
                viewModel.runAiMentorRequest(feature, input, currentProfile, items)
            },
            onDeleteSingleAiMessage = viewModel::deleteAiMessage,
            onClearAllAiHistory = viewModel::clearAllAiHistory,
            onExportAllDataJson = viewModel::exportAllUserData,
            onReopenOnboarding = { forceOnboarding = true },
            onDeleteAccountAndAllData = {
                viewModel.deleteAllDataAndAccount {
                    signOut(credentialManager, scope)
                }
            },
            onSignOut = {
                signOut(credentialManager, scope)
            }
        )
    }
}

@Composable
fun PreviewDesignWorkspace(
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onReturnToLogin: () -> Unit
) {
    var previewProfile by remember {
        mutableStateOf(
            Profile(
                fullName = "Aarav Sharma",
                country = "India",
                schoolName = "St. Xavier's Collegiate School",
                curriculum = "ISC",
                currentGrade = "Grade 11",
                graduationYear = 2028L,
                entryYear = 2028L,
                applicationPlan = "ED + RD",
                intendedMajors = "Computer Science & Public Policy",
                targetUniversities = "Columbia University, University of Oxford, Ashoka University",
                needsFinancialAid = true,
                flagshipInterests = "Urban Air Quality Sensing, Classical Debate, Open-Source Civic Data",
                onboardingStep = 7L,
                onboardingCompleted = true,
                aiEnabled = false,
                aiSharingLevel = "MINIMAL",
                aiTone = "BALANCED",
                parentConsentGranted = true
            )
        )
    }
    var showOnboardingInPreview by rememberSaveable { mutableStateOf(false) }
    var previewItems by remember {
        mutableStateOf(
            listOf(
                AscentItem(
                    id = "p1",
                    moduleType = "MILESTONES",
                    title = "Complete ISC Mid-Year Mock Examinations",
                    subtitle = "Academic Checkpoint • Entry 2028 Roadmap",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = 20809L,
                    notes = "Focus on Mathematics, Physics, and Economics paper analysis.",
                    quarterTag = "Q1",
                    sortOrder = 1L
                ),
                AscentItem(
                    id = "p2",
                    moduleType = "PROJECTS",
                    title = "Urban Air Quality Sensor Network",
                    subtitle = "Low-cost PM2.5 civic telemetry across 6 school transit corridors",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = 20816L,
                    notes = "Calibrated 6 solar nodes; published open CSV dataset for local municipal ward.",
                    metricValue = 420.0,
                    secondaryMetric = 6.0,
                    quarterTag = "Q2",
                    validationCategory = "Faculty Outreach & Pilot",
                    customFieldsSummary = "Advisor: Dr. Sen (Env. Eng.) | Citation: Student Civic Journal",
                    sortOrder = 2L
                ),
                AscentItem(
                    id = "p3",
                    moduleType = "EXTRACURRICULARS",
                    title = "Captain, Parliamentary Debate Society",
                    subtitle = "Trained 38 novices in policy analysis; won 2 national championships; hosted inter-school tournament for 140 delegates.",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = 20825L,
                    metricValue = 8.0,
                    secondaryMetric = 40.0,
                    quarterTag = "Q1",
                    customFieldsSummary = "Common App Activity #1 | 118/150 chars",
                    sortOrder = 3L
                ),
                AscentItem(
                    id = "p4",
                    moduleType = "ESSAYS",
                    title = "Common App Personal Statement — Draft v2",
                    subtitle = "Prompt #1: Background, identity, or interest",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = 20807L,
                    metricValue = 584.0,
                    secondaryMetric = 650.0,
                    quarterTag = "Q2",
                    customFieldsSummary = "Version: v2.1 | Feedback: Tighten paragraph 3 transition",
                    sortOrder = 4L
                ),
                AscentItem(
                    id = "p5",
                    moduleType = "COLLEGE_LIST",
                    title = "Columbia University",
                    subtitle = "Early Decision (ED) • Nov 1 Deadline",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = 20885L,
                    notes = "Verify international need-blind/need-aware policy on official Columbia Financial Aid portal.",
                    quarterTag = "ED",
                    validationCategory = "Unverified: Check Official Site",
                    customFieldsSummary = "Major: Computer Science | Aid Requested: Yes",
                    sortOrder = 5L
                ),
                AscentItem(
                    id = "p6",
                    moduleType = "RECOMMENDERS",
                    title = "Deliver Academic Brag Sheet to Physics Teacher",
                    subtitle = "Recommender Packet • Dr. Mehta",
                    status = "OVERDUE",
                    priority = "HIGH",
                    dueDateEpochDay = 20793L,
                    quarterTag = "Q1",
                    sortOrder = 6L
                )
            )
        )
    }
    var previewAiMessages by remember {
        mutableStateOf(
            listOf(
                AiMessage(
                    id = "m1",
                    featureMode = "ESSAY_ACTIVITY_CRITIQUE",
                    senderRole = "MENTOR",
                    contentText = "Activity Entry Critique (118/150 chars): Strong quantification ('38 novices', '2 national championships', '140 delegates'). Consider replacing 'Trained' with a sharper active verb like 'Mentored' or 'Coached', and clarify the selection scale of the national tournament. (Note: I provide feedback and options only—never writing application text for you.)",
                    sharingLevelUsed = "PLAN_ONLY"
                )
            )
        )
    }
    var previewBanner by remember { mutableStateOf<String?>(null) }

    BackHandler {
        onReturnToLogin()
    }

    if (showOnboardingInPreview) {
        OnboardingWizardScreen(
            initialProfile = previewProfile,
            onSaveProgress = { updated, _ -> previewProfile = updated },
            onFinishOnboarding = { completed ->
                previewProfile = completed
                showOnboardingInPreview = false
            }
        )
    } else {
        AscentMainScaffold(
            profile = previewProfile,
            items = previewItems,
            aiMessages = previewAiMessages,
            aiState = AiGenerationState.Idle,
            statusBanner = previewBanner,
            exportedJson = null,
            suggestedAddition = null,
            isDarkTheme = isDarkTheme,
            isCloudAuthenticated = false,
            onToggleDarkTheme = onToggleDarkTheme,
            onClearBanner = { previewBanner = null },
            onDismissExportJson = {},
            onApproveSuggestedAddition = {},
            onDismissSuggestedAddition = {},
            onSaveProfile = {
                previewProfile = it
                previewBanner = "Updated profile settings."
            },
            onAddOrUpdateItem = { item ->
                previewItems = if (item.id.isBlank()) {
                    previewItems + item.copy(id = "p_${previewItems.size + 1}")
                } else {
                    previewItems.map { if (it.id == item.id) item else it }
                }
                previewBanner = "Saved \"${item.title}\"."
            },
            onToggleItemDone = { item ->
                val nextStatus = if (item.status == "DONE") "IN_PROGRESS" else "DONE"
                previewItems = previewItems.map { if (it.id == item.id) it.copy(status = nextStatus) else it }
            },
            onDeleteItem = { id ->
                previewItems = previewItems.filterNot { it.id == id }
            },
            onReorderItem = { item, delta ->
                previewItems = previewItems.map {
                    if (it.id == item.id) it.copy(sortOrder = (it.sortOrder + delta).coerceAtLeast(0L)) else it
                }.sortedBy { it.sortOrder }
            },
            onRunAiRequest = { feature, input ->
                previewAiMessages = previewAiMessages + listOf(
                    AiMessage(
                        id = "u_${previewAiMessages.size + 1}",
                        featureMode = feature.key,
                        senderRole = "USER",
                        contentText = input,
                        sharingLevelUsed = previewProfile.aiSharingLevel
                    ),
                    AiMessage(
                        id = "a_${previewAiMessages.size + 2}",
                        featureMode = feature.key,
                        senderRole = "MENTOR",
                        contentText = if (input.contains("write a complete", ignoreCase = true)) {
                            "Polite Refusal: Applications must be your own original work, so I never write or rewrite submittable essays or activity entries. Instead, here are 3 guiding structural questions to help you shape your opening paragraph yourself..."
                        } else {
                            "[${feature.title} • ${previewProfile.aiTone} Tone • Shared: ${previewProfile.aiSharingLevel}] Based on your allowed context, prioritize clearing the overdue Physics Recommender Brag Sheet before starting Q2 sensor expansion. All college aid policies & external competitions are marked [Unverified: check the official site]."
                        },
                        sharingLevelUsed = previewProfile.aiSharingLevel
                    )
                )
            },
            onDeleteSingleAiMessage = { id ->
                previewAiMessages = previewAiMessages.filterNot { it.id == id }
            },
            onClearAllAiHistory = {
                previewAiMessages = emptyList()
            },
            onExportAllDataJson = {
                previewBanner = "Sign in with Google to export live cloud JSON records."
            },
            onReopenOnboarding = { showOnboardingInPreview = true },
            onDeleteAccountAndAllData = onReturnToLogin,
            onSignOut = onReturnToLogin
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AscentMainScaffold(
    profile: Profile,
    items: List<AscentItem>,
    aiMessages: List<AiMessage>,
    aiState: AiGenerationState,
    statusBanner: String?,
    exportedJson: String?,
    suggestedAddition: AscentItem?,
    isDarkTheme: Boolean,
    isCloudAuthenticated: Boolean,
    onToggleDarkTheme: () -> Unit,
    onClearBanner: () -> Unit,
    onDismissExportJson: () -> Unit,
    onApproveSuggestedAddition: () -> Unit,
    onDismissSuggestedAddition: () -> Unit,
    onSaveProfile: (Profile) -> Unit,
    onAddOrUpdateItem: (AscentItem) -> Unit,
    onToggleItemDone: (AscentItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onReorderItem: (AscentItem, Int) -> Unit,
    onRunAiRequest: (AiMentorFeature, String) -> Unit,
    onDeleteSingleAiMessage: (String) -> Unit,
    onClearAllAiHistory: () -> Unit,
    onExportAllDataJson: () -> Unit,
    onReopenOnboarding: () -> Unit,
    onDeleteAccountAndAllData: () -> Unit,
    onSignOut: () -> Unit
) {
    val tokens = LocalAscentTokens.current
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by rememberSaveable { mutableStateOf(BottomNavTab.HOME) }
    var selectedPlanModuleFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedAiFeature by rememberSaveable { mutableStateOf(AiMentorFeature.ASK_ASCENT) }

    var showQuickAddModal by rememberSaveable { mutableStateOf(false) }
    var quickAddDefaultModule by rememberSaveable { mutableStateOf("MILESTONES") }
    var editingItem by remember { mutableStateOf<AscentItem?>(null) }

    var isAppLocked by rememberSaveable(profile.appLockPin) {
        mutableStateOf(profile.appLockPin.isNotBlank())
    }

    BackHandler(enabled = activeTab != BottomNavTab.HOME) {
        activeTab = BottomNavTab.HOME
    }

    LaunchedEffect(statusBanner) {
        if (!statusBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBanner)
            onClearBanner()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Ascent",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        CrestBadge(
                            text = if (isCloudAuthenticated) "CLOUD RLS SYNC" else "PREVIEW MODE",
                            tone = if (isCloudAuthenticated) BadgeTone.DONE_SAGE else BadgeTone.BRASS_CREST,
                            showCrestIcon = true
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onReopenOnboarding,
                        modifier = Modifier.testTag("top_guided_setup_button")
                    ) {
                        Text("7-Step Setup", style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(
                        onClick = onToggleDarkTheme,
                        modifier = Modifier.testTag("top_theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle light and dark theme"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingItem = null
                    quickAddDefaultModule = when (activeTab) {
                        BottomNavTab.PROJECTS -> "PROJECTS"
                        BottomNavTab.PLAN -> if (selectedPlanModuleFilter == "ALL") "MILESTONES" else selectedPlanModuleFilter
                        else -> "MILESTONES"
                    }
                    showQuickAddModal = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(14.dp),
                icon = {
                    Icon(Icons.Filled.Add, contentDescription = "Quick add entry")
                },
                text = {
                    Text("Quick Add", style = MaterialTheme.typography.labelLarge)
                },
                modifier = Modifier.testTag("floating_quick_add_fab")
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("bottom_tab_${tab.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                BottomNavTab.HOME -> {
                    HomeDashboardTab(
                        profile = profile,
                        items = items,
                        onToggleItemDone = onToggleItemDone,
                        onEditItem = {
                            editingItem = it
                            showQuickAddModal = true
                        },
                        onOpenQuickAdd = { defaultMod ->
                            editingItem = null
                            quickAddDefaultModule = defaultMod
                            showQuickAddModal = true
                        },
                        onNavigateToMentor = { feature ->
                            selectedAiFeature = feature
                            activeTab = BottomNavTab.MENTOR
                        },
                        onNavigateToPlanModule = { modKey ->
                            selectedPlanModuleFilter = modKey
                            activeTab = BottomNavTab.PLAN
                        }
                    )
                }
                BottomNavTab.PLAN -> {
                    PlanModulesTab(
                        profile = profile,
                        items = items,
                        selectedModuleFilter = selectedPlanModuleFilter,
                        onSelectModuleFilter = { selectedPlanModuleFilter = it },
                        onToggleItemDone = onToggleItemDone,
                        onEditItem = {
                            editingItem = it
                            showQuickAddModal = true
                        },
                        onDeleteItem = onDeleteItem,
                        onReorderItem = onReorderItem,
                        onOpenQuickAdd = { modKey ->
                            editingItem = null
                            quickAddDefaultModule = modKey
                            showQuickAddModal = true
                        }
                    )
                }
                BottomNavTab.PROJECTS -> {
                    ProjectsTab(
                        items = items,
                        onEditItem = {
                            editingItem = it
                            showQuickAddModal = true
                        },
                        onDeleteItem = onDeleteItem,
                        onToggleItemDone = onToggleItemDone,
                        onReorderItem = onReorderItem,
                        onOpenQuickAddProject = {
                            editingItem = null
                            quickAddDefaultModule = "PROJECTS"
                            showQuickAddModal = true
                        }
                    )
                }
                BottomNavTab.MENTOR -> {
                    AiMentorTab(
                        profile = profile,
                        items = items,
                        aiMessages = aiMessages,
                        aiState = aiState,
                        selectedFeature = selectedAiFeature,
                        onSelectFeature = { selectedAiFeature = it },
                        suggestedPlanAddition = suggestedAddition,
                        onApproveSuggestedAddition = onApproveSuggestedAddition,
                        onDismissSuggestedAddition = onDismissSuggestedAddition,
                        onUpdateProfilePrivacy = onSaveProfile,
                        onRunAiRequest = onRunAiRequest,
                        onDeleteSingleAiMessage = onDeleteSingleAiMessage,
                        onClearAllAiHistory = onClearAllAiHistory
                    )
                }
                BottomNavTab.PROFILE -> {
                    ProfileAndDeliverablesTab(
                        profile = profile,
                        items = items,
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = onToggleDarkTheme,
                        onReopenOnboarding = onReopenOnboarding,
                        onSaveProfile = onSaveProfile,
                        onAddShareInvite = onAddOrUpdateItem,
                        onRevokeShareInvite = onDeleteItem,
                        onExportAllDataJson = onExportAllDataJson,
                        onDeleteAccountAndAllData = onDeleteAccountAndAllData,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }

    if (showQuickAddModal) {
        QuickAddEditItemDialog(
            initialItem = editingItem,
            defaultModuleType = quickAddDefaultModule,
            onDismiss = {
                showQuickAddModal = false
                editingItem = null
            },
            onSave = { saved ->
                onAddOrUpdateItem(saved)
                showQuickAddModal = false
                editingItem = null
            }
        )
    }

    if (!exportedJson.isNullOrBlank()) {
        ExportedJsonDialog(
            jsonContent = exportedJson,
            onDismiss = onDismissExportJson
        )
    }

    if (isAppLocked && profile.appLockPin.isNotBlank()) {
        AppLockPinGateDialog(
            expectedPin = profile.appLockPin,
            onUnlocked = { isAppLocked = false }
        )
    }
}
