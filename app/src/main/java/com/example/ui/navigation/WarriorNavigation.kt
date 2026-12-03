package com.example.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.AcademySeedData
import com.example.data.model.HealingToolType
import com.example.data.model.JournalCategory
import com.example.data.model.OhanaBoard
import com.example.data.model.SubscriptionTier
import com.example.data.model.UiState
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.WarriorAiRepository
import com.example.firebase.signOutUser
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CourseLessonsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.OhanaScreen
import com.example.ui.screens.OnboardingPathScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SanctuaryHomeScreen
import com.example.ui.screens.SpecializedToolScreen
import com.example.ui.screens.WarriorAiHubScreen
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.WarriorCrownCrest
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.JournalViewModel
import com.example.ui.viewmodel.OhanaViewModel
import com.example.ui.viewmodel.SanctuaryViewModel
import com.example.ui.viewmodel.WarriorAiViewModel
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

object WarriorRoutes {
    const val SANCTUARY = "sanctuary"
    const val WARRIOR_AI = "warrior_ai"
    const val ACADEMY = "academy"
    const val JOURNAL = "journal"
    const val OHANA = "ohana"
    const val COURSE_LESSONS = "course_lessons/{courseId}"
    const val LESSON_DETAIL = "lesson_detail/{courseId}/{lessonId}"
    const val SPECIALIZED_TOOL = "specialized_tool/{toolName}"
    const val ONBOARDING = "onboarding"
    const val PROFILE = "profile"
    const val ADMIN = "admin"

    fun courseLessons(courseId: String) = "course_lessons/$courseId"
    fun lessonDetail(courseId: String, lessonId: String) = "lesson_detail/$courseId/$lessonId"
    fun specializedTool(tool: HealingToolType) = "specialized_tool/${tool.name}"
}

private enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    SANCTUARY(WarriorRoutes.SANCTUARY, "Sanctuary", Icons.Default.Home, "nav_sanctuary"),
    AI(WarriorRoutes.WARRIOR_AI, "Warrior AI", Icons.Default.AutoAwesome, "nav_warrior_ai"),
    ACADEMY(WarriorRoutes.ACADEMY, "Academy", Icons.Default.School, "nav_academy"),
    JOURNAL(WarriorRoutes.JOURNAL, "Journal", Icons.Default.Book, "nav_journal"),
    OHANA(WarriorRoutes.OHANA, "Ohana", Icons.Default.Groups, "nav_ohana")
}

private const val ADMIN_EMAIL = "godsredeemedwarrior@gmail.com"

@Composable
fun WarriorSanctuaryApp(
    currentUser: FirebaseUser,
    preferencesRepository: PreferencesRepository
) {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val uid = currentUser.uid
    val isAdmin = currentUser.email.equals(ADMIN_EMAIL, ignoreCase = true) && currentUser.isEmailVerified

    val firestoreRepository = remember(app) {
        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
        FirestoreRepository(db = db)
    }
    val aiRepository = remember { WarriorAiRepository() }

    val sanctuaryViewModel: SanctuaryViewModel = viewModel(
        key = "sanctuary_$uid",
        factory = viewModelFactory {
            initializer {
                SanctuaryViewModel(
                    repository = firestoreRepository,
                    preferencesRepository = preferencesRepository,
                    currentUserId = uid,
                    initialDisplayName = currentUser.displayName ?: "Warrior",
                    initialEmail = currentUser.email
                )
            }
        }
    )

    val warriorAiViewModel: WarriorAiViewModel = viewModel(
        key = "ai_$uid",
        factory = viewModelFactory {
            initializer {
                WarriorAiViewModel(
                    firestoreRepository = firestoreRepository,
                    aiRepository = aiRepository,
                    currentUserId = uid
                )
            }
        }
    )

    val academyViewModel: AcademyViewModel = viewModel(
        key = "academy_$uid",
        factory = viewModelFactory {
            initializer {
                AcademyViewModel(
                    repository = firestoreRepository,
                    currentUserId = uid
                )
            }
        }
    )

    val journalViewModel: JournalViewModel = viewModel(
        key = "journal_$uid",
        factory = viewModelFactory {
            initializer {
                JournalViewModel(
                    repository = firestoreRepository,
                    currentUserId = uid
                )
            }
        }
    )

    val ohanaViewModel: OhanaViewModel = viewModel(
        key = "ohana_$uid",
        factory = viewModelFactory {
            initializer {
                OhanaViewModel(
                    repository = firestoreRepository,
                    currentUserId = uid
                )
            }
        }
    )

    val profileState by sanctuaryViewModel.profileState.collectAsStateWithLifecycle()
    val appSettings by sanctuaryViewModel.appSettings.collectAsStateWithLifecycle()
    val billingRequests by sanctuaryViewModel.billingRequests.collectAsStateWithLifecycle()
    val darkSanctuaryMode by sanctuaryViewModel.darkSanctuaryMode.collectAsStateWithLifecycle()
    val reminderWindow by sanctuaryViewModel.dailyReminderWindow.collectAsStateWithLifecycle()
    val sanctuaryActionMessage by sanctuaryViewModel.actionMessage.collectAsStateWithLifecycle()

    val companionHistory by warriorAiViewModel.companionHistory.collectAsStateWithLifecycle()
    val ephemeralAiMessages by warriorAiViewModel.ephemeralMessages.collectAsStateWithLifecycle()
    val companionStreamState by warriorAiViewModel.companionStreamState.collectAsStateWithLifecycle()
    val toolStreamState by warriorAiViewModel.toolStreamState.collectAsStateWithLifecycle()
    val crisisAlertVisible by warriorAiViewModel.crisisAlertVisible.collectAsStateWithLifecycle()

    val coursesState by academyViewModel.coursesState.collectAsStateWithLifecycle()
    val progressMap by academyViewModel.progressMap.collectAsStateWithLifecycle()
    val activeLessons by academyViewModel.activeLessons.collectAsStateWithLifecycle()
    val academyBanner by academyViewModel.statusBanner.collectAsStateWithLifecycle()

    val journalEntriesState by journalViewModel.entriesState.collectAsStateWithLifecycle()
    val selectedJournalCategory by journalViewModel.selectedCategory.collectAsStateWithLifecycle()
    val journalFeedback by journalViewModel.feedback.collectAsStateWithLifecycle()

    val ohanaPostsState by ohanaViewModel.postsState.collectAsStateWithLifecycle()
    val selectedOhanaBoard by ohanaViewModel.selectedBoard.collectAsStateWithLifecycle()
    val ohanaFeedback by ohanaViewModel.feedback.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(sanctuaryActionMessage) {
        sanctuaryActionMessage?.let {
            snackbarHostState.showSnackbar(it)
            sanctuaryViewModel.clearActionMessage()
        }
    }
    LaunchedEffect(academyBanner) {
        academyBanner?.let {
            snackbarHostState.showSnackbar(it)
            academyViewModel.clearBanner()
        }
    }
    LaunchedEffect(journalFeedback) {
        journalFeedback?.let {
            snackbarHostState.showSnackbar(it)
            journalViewModel.clearFeedback()
        }
    }
    LaunchedEffect(ohanaFeedback) {
        ohanaFeedback?.let {
            snackbarHostState.showSnackbar(it)
            ohanaViewModel.clearFeedback()
        }
    }

    var onboardingSkippedLocally by remember(uid) { mutableStateOf(false) }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    WarriorCrownCrest(size = 44.dp, tint = ChampagneGold)
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator(color = DeepMagenta)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Entering your sanctuary...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WarriorCrownCrest(size = 44.dp)
                    Text(
                        text = "Unable to open your sanctuary profile right now.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = pState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = {
                        signOutUser(credentialManager, scope)
                    }) {
                        Text("Return to Sign In")
                    }
                }
            }
            return
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile != null && !profile.onboardingCompleted && !onboardingSkippedLocally) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        OnboardingPathScreen(
                            profile = profile,
                            onComplete = { name, areas, goal, faith, memory, notifs ->
                                onboardingSkippedLocally = true
                                sanctuaryViewModel.savePreferences(
                                    displayName = name,
                                    focusAreas = areas,
                                    personalGoal = goal,
                                    faithContentEnabled = faith,
                                    aiMemoryConsent = memory,
                                    notificationsEnabled = notifs,
                                    onboardingCompleted = true
                                )
                            },
                            onSkip = {
                                onboardingSkippedLocally = true
                                sanctuaryViewModel.savePreferences(
                                    displayName = profile.displayName,
                                    focusAreas = profile.focusAreas,
                                    personalGoal = profile.personalGoal,
                                    faithContentEnabled = profile.faithContentEnabled,
                                    aiMemoryConsent = profile.aiMemoryConsent,
                                    notificationsEnabled = profile.notificationsEnabled,
                                    onboardingCompleted = true
                                )
                            }
                        )
                    }
                }
                return
            }
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevelRoutes = remember { BottomNavDestination.entries.map { it.route }.toSet() }
    val showNavigationChrome = currentRoute in topLevelRoutes

    val courses = (coursesState as? UiState.Success)?.data ?: AcademySeedData.defaultCourses()
    val journalCount = (journalEntriesState as? UiState.Success)?.data?.size ?: 0
    val recommendedCourseIds = remember(profile?.focusAreas) {
        AcademySeedData.recommendedCoursesForFocusAreas(profile?.focusAreas.orEmpty())
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail && showNavigationChrome) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Spacer(Modifier.height(16.dp))
                    WarriorCrownCrest(size = 30.dp, tint = ChampagneGold)
                    Spacer(Modifier.height(16.dp))
                    BottomNavDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(WarriorRoutes.SANCTUARY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = {
                                Text(
                                    text = dest.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = DeepMagenta,
                                selectedTextColor = DeepMagenta,
                                indicatorColor = BlushPink
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail && showNavigationChrome) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            BottomNavDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(WarriorRoutes.SANCTUARY) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DeepMagenta,
                                        selectedTextColor = DeepMagenta,
                                        indicatorColor = BlushPink
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = WarriorRoutes.SANCTUARY,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(WarriorRoutes.SANCTUARY) {
                        SanctuaryHomeScreen(
                            profile = profile,
                            appSettings = appSettings,
                            inspiration = sanctuaryViewModel.todayInspiration,
                            courses = courses,
                            progressMap = progressMap,
                            journalCount = journalCount,
                            onOpenWarriorAi = {
                                navController.navigate(WarriorRoutes.WARRIOR_AI) {
                                    popUpTo(WarriorRoutes.SANCTUARY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenJournal = {
                                navController.navigate(WarriorRoutes.JOURNAL) {
                                    popUpTo(WarriorRoutes.SANCTUARY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenCourse = { courseId ->
                                academyViewModel.selectCourse(courseId)
                                navController.navigate(WarriorRoutes.courseLessons(courseId))
                            },
                            onOpenOhana = {
                                navController.navigate(WarriorRoutes.OHANA) {
                                    popUpTo(WarriorRoutes.SANCTUARY) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenProfile = {
                                navController.navigate(WarriorRoutes.PROFILE)
                            },
                            onEditPathway = {
                                navController.navigate(WarriorRoutes.ONBOARDING)
                            },
                            onQuickSaveReflection = { text ->
                                journalViewModel.saveEntry(
                                    category = JournalCategory.REFLECTION,
                                    title = "Daily Sanctuary Reflection",
                                    content = text,
                                    mood = "Grounded",
                                    moodIntensity = 3,
                                    gratitudeNote = "",
                                    triggerNote = "",
                                    boundaryNote = ""
                                )
                            }
                        )
                    }

                    composable(WarriorRoutes.WARRIOR_AI) {
                        val activeHistory = if (profile?.aiMemoryConsent != false) {
                            companionHistory
                        } else {
                            ephemeralAiMessages
                        }
                        WarriorAiHubScreen(
                            profile = profile,
                            appSettings = appSettings,
                            companionMessages = activeHistory,
                            companionStreamState = companionStreamState,
                            crisisAlertVisible = crisisAlertVisible,
                            onSendMessage = { message ->
                                warriorAiViewModel.sendCompanionMessage(
                                    message = message,
                                    faithEnabled = profile?.faithContentEnabled ?: true,
                                    aiMemoryConsent = profile?.aiMemoryConsent ?: true,
                                    ownerToneNote = appSettings.aiSystemToneNote
                                )
                            },
                            onClearHistory = { warriorAiViewModel.clearCompanionHistory() },
                            onDismissCrisis = { warriorAiViewModel.dismissCrisisAlert() },
                            onOpenTool = { tool ->
                                warriorAiViewModel.resetToolState()
                                navController.navigate(WarriorRoutes.specializedTool(tool))
                            },
                            onSaveAiInsightToJournal = { insightText ->
                                journalViewModel.saveEntry(
                                    category = JournalCategory.REFLECTION,
                                    title = "Warrior Within AI Reflection",
                                    content = insightText,
                                    mood = "Reflective",
                                    moodIntensity = 3,
                                    gratitudeNote = "",
                                    triggerNote = "",
                                    boundaryNote = ""
                                )
                            }
                        )
                    }

                    composable(
                        route = WarriorRoutes.SPECIALIZED_TOOL,
                        arguments = listOf(navArgument("toolName") { type = NavType.StringType })
                    ) { entry ->
                        val toolName = entry.arguments?.getString("toolName")
                        val tool = HealingToolType.entries.firstOrNull { it.name == toolName }
                            ?: HealingToolType.EMOTIONAL_DECODER
                        SpecializedToolScreen(
                            tool = tool,
                            streamState = toolStreamState,
                            crisisAlertVisible = crisisAlertVisible,
                            onRunTool = { primary, secondary ->
                                warriorAiViewModel.runSpecializedTool(
                                    tool = tool,
                                    primaryInput = primary,
                                    secondaryInput = secondary,
                                    faithEnabled = profile?.faithContentEnabled ?: true
                                )
                            },
                            onSaveToJournal = { content ->
                                journalViewModel.saveEntry(
                                    category = JournalCategory.REFLECTION,
                                    title = "${tool.title} Reflection",
                                    content = content,
                                    mood = "Clear",
                                    moodIntensity = 3,
                                    gratitudeNote = "",
                                    triggerNote = "",
                                    boundaryNote = ""
                                )
                            },
                            onDismissCrisis = { warriorAiViewModel.dismissCrisisAlert() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(WarriorRoutes.ACADEMY) {
                        AcademyScreen(
                            courses = courses,
                            progressMap = progressMap,
                            recommendedCourseIds = recommendedCourseIds,
                            onOpenCourse = { courseId ->
                                academyViewModel.selectCourse(courseId)
                                navController.navigate(WarriorRoutes.courseLessons(courseId))
                            }
                        )
                    }

                    composable(
                        route = WarriorRoutes.COURSE_LESSONS,
                        arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                    ) { entry ->
                        val courseId = entry.arguments?.getString("courseId") ?: "course_1"
                        LaunchedEffect(courseId) {
                            academyViewModel.selectCourse(courseId)
                        }
                        val course = courses.firstOrNull { it.id == courseId }
                        val lessons = activeLessons.ifEmpty { academyViewModel.getLessonsForCourse(courseId) }
                        CourseLessonsScreen(
                            course = course,
                            lessons = lessons,
                            progress = progressMap[courseId],
                            activeTier = SubscriptionTier.fromRaw(profile?.subscriptionTier),
                            onOpenBilling = { navController.navigate(WarriorRoutes.PROFILE) },
                            onSelectLesson = { lesson ->
                                academyViewModel.markLessonVisited(courseId, lesson.id)
                                navController.navigate(WarriorRoutes.lessonDetail(courseId, lesson.id))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = WarriorRoutes.LESSON_DETAIL,
                        arguments = listOf(
                            navArgument("courseId") { type = NavType.StringType },
                            navArgument("lessonId") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val courseId = entry.arguments?.getString("courseId") ?: "course_1"
                        val lessonId = entry.arguments?.getString("lessonId") ?: ""
                        LaunchedEffect(courseId) {
                            academyViewModel.selectCourse(courseId)
                        }
                        val lessons = activeLessons.ifEmpty { academyViewModel.getLessonsForCourse(courseId) }
                        val lesson = lessons.firstOrNull { it.id == lessonId } ?: lessons.firstOrNull()
                        val progress = progressMap[courseId]
                        if (lesson != null) {
                            LessonDetailScreen(
                                lesson = lesson,
                                existingNotes = progress?.reflectionNotes.orEmpty(),
                                isCompleted = lesson.id in (progress?.completedLessonIds.orEmpty()),
                                onSaveAndComplete = { score, notes ->
                                    academyViewModel.completeLessonAndSaveNotes(
                                        courseId = courseId,
                                        lessonId = lesson.id,
                                        quizScorePercent = score,
                                        reflectionNotes = notes
                                    )
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(onClick = { navController.popBackStack() }) {
                                    Text("Return to Course")
                                }
                            }
                        }
                    }

                    composable(WarriorRoutes.JOURNAL) {
                        JournalScreen(
                            entriesState = journalEntriesState,
                            selectedCategory = selectedJournalCategory,
                            onSelectCategory = { journalViewModel.setCategoryFilter(it) },
                            onSaveEntry = { existingId, cat, title, content, mood, intensity, gratitude, trigger, boundary ->
                                journalViewModel.saveEntry(
                                    existingId = existingId,
                                    category = cat,
                                    title = title,
                                    content = content,
                                    mood = mood,
                                    moodIntensity = intensity,
                                    gratitudeNote = gratitude,
                                    triggerNote = trigger,
                                    boundaryNote = boundary
                                )
                            },
                            onDeleteEntry = { journalViewModel.deleteEntry(it) },
                            onShareMilestoneToOhana = { title, content ->
                                ohanaViewModel.publishPost(
                                    displayName = profile?.displayName ?: "Warrior",
                                    anonymousPost = false,
                                    board = OhanaBoard.MILESTONES,
                                    title = title,
                                    content = content
                                )
                            }
                        )
                    }

                    composable(WarriorRoutes.OHANA) {
                        OhanaScreen(
                            currentUserId = uid,
                            displayName = profile?.displayName ?: "Warrior",
                            postsState = ohanaPostsState,
                            selectedBoard = selectedOhanaBoard,
                            onSelectBoard = { ohanaViewModel.selectBoard(it) },
                            onCreatePost = { anonymous, board, title, content ->
                                ohanaViewModel.publishPost(
                                    displayName = profile?.displayName ?: "Warrior",
                                    anonymousPost = anonymous,
                                    board = board,
                                    title = title,
                                    content = content
                                )
                            },
                            onHeartPost = { ohanaViewModel.sendHeart(it) },
                            onDeletePost = { ohanaViewModel.deleteOwnPost(it) },
                            onReportPost = { postId, reason -> ohanaViewModel.reportPost(postId, reason) },
                            onBlockAuthor = { authorId -> ohanaViewModel.blockAuthor(authorId) }
                        )
                    }

                    composable(WarriorRoutes.ONBOARDING) {
                        OnboardingPathScreen(
                            profile = profile,
                            onComplete = { name, areas, goal, faith, memory, notifs ->
                                sanctuaryViewModel.savePreferences(
                                    displayName = name,
                                    focusAreas = areas,
                                    personalGoal = goal,
                                    faithContentEnabled = faith,
                                    aiMemoryConsent = memory,
                                    notificationsEnabled = notifs,
                                    onboardingCompleted = true
                                )
                                navController.popBackStack()
                            },
                            onSkip = { navController.popBackStack() }
                        )
                    }

                    composable(WarriorRoutes.PROFILE) {
                        ProfileSettingsScreen(
                            profile = profile,
                            appSettings = appSettings,
                            billingRequests = billingRequests,
                            darkSanctuaryMode = darkSanctuaryMode,
                            reminderWindow = reminderWindow,
                            isAdmin = isAdmin,
                            onSavePreferences = { name, areas, goal, faith, memory, notifs, completed ->
                                sanctuaryViewModel.savePreferences(
                                    displayName = name,
                                    focusAreas = areas,
                                    personalGoal = goal,
                                    faithContentEnabled = faith,
                                    aiMemoryConsent = memory,
                                    notificationsEnabled = notifs,
                                    onboardingCompleted = completed
                                )
                            },
                            onToggleDarkMode = { sanctuaryViewModel.setDarkMode(it) },
                            onSelectReminderWindow = { sanctuaryViewModel.setReminderWindow(it) },
                            onSubmitPayPalVerification = { tier, reference, amountUsd ->
                                sanctuaryViewModel.submitPayPalVerification(
                                    tier = tier,
                                    paypalReference = reference,
                                    amountUsd = amountUsd
                                )
                            },
                            onCancelBillingRequest = { requestId ->
                                sanctuaryViewModel.cancelBillingRequest(requestId)
                            },
                            onOpenPathwayEditor = { navController.navigate(WarriorRoutes.ONBOARDING) },
                            onOpenAdminDashboard = {
                                if (isAdmin) {
                                    navController.navigate(WarriorRoutes.ADMIN)
                                }
                            },
                            onSignOut = { signOutUser(credentialManager, scope) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(WarriorRoutes.ADMIN) {
                        if (isAdmin) {
                            val adminViewModel: AdminViewModel = viewModel(
                                key = "admin_$uid",
                                factory = viewModelFactory {
                                    initializer { AdminViewModel(firestoreRepository) }
                                }
                            )
                            val users by adminViewModel.users.collectAsStateWithLifecycle()
                            val posts by adminViewModel.posts.collectAsStateWithLifecycle()
                            val reports by adminViewModel.reports.collectAsStateWithLifecycle()
                            val remoteCourses by adminViewModel.remoteCourses.collectAsStateWithLifecycle()
                            val adminSettings by adminViewModel.settings.collectAsStateWithLifecycle()
                            val adminBillingRequests by adminViewModel.billingRequests.collectAsStateWithLifecycle()
                            val adminFeedback by adminViewModel.adminFeedback.collectAsStateWithLifecycle()

                            LaunchedEffect(adminFeedback) {
                                adminFeedback?.let {
                                    snackbarHostState.showSnackbar(it)
                                    adminViewModel.clearFeedback()
                                }
                            }

                            AdminDashboardScreen(
                                users = users,
                                posts = posts,
                                reports = reports,
                                remoteCourses = remoteCourses,
                                billingRequests = adminBillingRequests,
                                settings = adminSettings,
                                onSaveSettings = { plusPrice, elitePrice, paymentsActive, paypalHandle, plusUrl, eliteUrl, manageUrl, aiTone, banner ->
                                    adminViewModel.saveSettings(
                                        plusPrice = plusPrice,
                                        elitePrice = elitePrice,
                                        paymentsActive = paymentsActive,
                                        paypalBusinessHandle = paypalHandle,
                                        paypalPlusCheckoutUrl = plusUrl,
                                        paypalEliteCheckoutUrl = eliteUrl,
                                        paypalManageUrl = manageUrl,
                                        aiToneNote = aiTone,
                                        welcomeBanner = banner
                                    )
                                },
                                onApproveBillingRequest = { request, note ->
                                    adminViewModel.approveBillingRequest(request, note)
                                },
                                onDeclineBillingRequest = { request, note ->
                                    adminViewModel.declineBillingRequest(request, note)
                                },
                                onCreateCourse = { title, subtitle, desc, order, tier, published ->
                                    adminViewModel.createCourse(title, subtitle, desc, order, tier, published)
                                },
                                onAddLesson = { courseId, title, summary, teaching, videoTitle, activity, reflection, worksheet, quizQ, optA, optB, optC, correctIdx ->
                                    adminViewModel.addLessonToCourse(
                                        courseId = courseId,
                                        title = title,
                                        summary = summary,
                                        teachingText = teaching,
                                        videoTitle = videoTitle,
                                        activityPrompt = activity,
                                        reflectionQuestion = reflection,
                                        worksheetPrompt = worksheet,
                                        quizQuestion = quizQ,
                                        quizOptionA = optA,
                                        quizOptionB = optB,
                                        quizOptionC = optC,
                                        correctIndex = correctIdx
                                    )
                                },
                                onHidePostAndResolve = { postId, reportId ->
                                    adminViewModel.hidePostAndResolve(postId, reportId)
                                },
                                onDismissReport = { reportId ->
                                    adminViewModel.dismissReport(reportId)
                                },
                                onToggleCoursePublished = { course ->
                                    adminViewModel.toggleCoursePublished(course)
                                },
                                onUpdateUserTier = { targetUserId, tier ->
                                    adminViewModel.updateUserTier(targetUserId, tier)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(onClick = { navController.popBackStack() }) {
                                    Text("Return to Sanctuary")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
