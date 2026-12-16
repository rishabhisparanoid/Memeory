package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.UpscPulseRepository
import com.example.notifications.WittyNotificationManager
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.TopPulseBar
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GlobeScreen
import com.example.ui.screens.ProfileEditSheetContent
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.UpscPulseTheme
import com.example.ui.viewmodel.UiState
import com.example.ui.viewmodel.UpscPulseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

class MainActivity : ComponentActivity() {
    private var requestedTabFromIntent by mutableIntStateOf(-1)
    private var notificationTapNonce by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WittyNotificationManager.ensureChannel(this)
        handleNotificationIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            UpscPulseTheme(darkTheme = true) {
                AppContent(
                    requestedTab = requestedTabFromIntent,
                    notificationTapNonce = notificationTapNonce
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val tab = intent?.getIntExtra(WittyNotificationManager.EXTRA_OPEN_TAB, -1) ?: -1
        if (tab in 0..3) {
            requestedTabFromIntent = tab
            notificationTapNonce++
        }
    }
}

@Composable
fun AppContent(
    requestedTab: Int = -1,
    notificationTapNonce: Int = 0,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            UpscPulseMainScreen(
                currentUserId = uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
                requestedTab = requestedTab,
                notificationTapNonce = notificationTapNonce
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpscPulseMainScreen(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    requestedTab: Int,
    notificationTapNonce: Int,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: UpscPulseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                UpscPulseViewModel(
                    repository = UpscPulseRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val discoverableState by viewModel.discoverableProfilesState.collectAsStateWithLifecycle()
    val followingState by viewModel.followingState.collectAsStateWithLifecycle()
    val readAffairsState by viewModel.readAffairsState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val studySessionsState by viewModel.studySessionsState.collectAsStateWithLifecycle()
    val activeSessionSeconds by viewModel.activeSessionSeconds.collectAsStateWithLifecycle()
    val affairs by viewModel.affairsState.collectAsStateWithLifecycle()
    val isRefreshingNews by viewModel.isRefreshingNews.collectAsStateWithLifecycle()
    val lastNewsSyncLabel by viewModel.lastNewsSyncLabel.collectAsStateWithLifecycle()
    val liveCountryNews by viewModel.liveCountryNewsState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()

    val myProfile = (myProfileState as? UiState.Success)?.data
    val discoverableProfiles = (discoverableState as? UiState.Success)?.data.orEmpty()
    val following = (followingState as? UiState.Success)?.data.orEmpty()
    val readAffairs = (readAffairsState as? UiState.Success)?.data.orEmpty()
    val quizAttempts = (quizAttemptsState as? UiState.Success)?.data.orEmpty()
    val studySessions = (studySessionsState as? UiState.Success)?.data.orEmpty()
    val readAffairIds = remember(readAffairs) { readAffairs.map { it.affairId }.toSet() }

    val tabs = remember {
        listOf(
            NavTab("Feed", Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_affairs"),
            NavTab("Quiz", Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_tab_quiz"),
            NavTab("Explore", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_tab_globe"),
            NavTab("Squad", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_tab_friends"),
        )
    }

    var selectedTab by remember {
        mutableIntStateOf(if (requestedTab in 0..3) requestedTab else 0)
    }
    var showProfileSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(notificationTapNonce) {
        if (requestedTab in 0..3) {
            selectedTab = requestedTab
            showProfileSheet = false
        }
    }

    var notificationsEnabled by remember {
        mutableStateOf(WittyNotificationManager.isRemindersEnabled(context))
    }
    var pendingSendPingAfterPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        WittyNotificationManager.setRemindersEnabled(context, granted)
        notificationsEnabled = WittyNotificationManager.isRemindersEnabled(context)
        if (granted) {
            val shouldSend = pendingSendPingAfterPermission
            pendingSendPingAfterPermission = false
            if (shouldSend) {
                WittyNotificationManager.showWittyNotification(
                    context = context,
                    liveHeadline = affairs.firstOrNull()?.title
                )
                scope.launch { snackbarHostState.showSnackbar("Witty pings unlocked! Check your notification shade.") }
            } else {
                scope.launch { snackbarHostState.showSnackbar("Witty daily study reminders enabled!") }
            }
        } else {
            pendingSendPingAfterPermission = false
            scope.launch { snackbarHostState.showSnackbar("Enable notifications in Settings to get daily meme pings.") }
        }
    }

    fun requestOrEnableNotifications(sendTestNow: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !WittyNotificationManager.hasNotificationPermission(context)
        ) {
            pendingSendPingAfterPermission = sendTestNow
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            WittyNotificationManager.setRemindersEnabled(context, true)
            notificationsEnabled = WittyNotificationManager.isRemindersEnabled(context)
            if (sendTestNow) {
                val posted = WittyNotificationManager.showWittyNotification(
                    context = context,
                    liveHeadline = affairs.firstOrNull()?.title
                )
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (posted) "Sent a witty UPSC ping to your notifications!" else "Check notification settings."
                    )
                }
            } else {
                scope.launch { snackbarHostState.showSnackbar("Witty daily study reminders enabled!") }
            }
        }
    }

    LaunchedEffect(affairs.firstOrNull()?.id, notificationsEnabled) {
        WittyNotificationManager.saveLatestHeadline(context, affairs.firstOrNull()?.title)
        if (notificationsEnabled) {
            WittyNotificationManager.scheduleDailyWittyReminders(context, true)
        }
    }

    val activeTopicLabel = myProfile?.currentlyStudying?.takeIf { it.isNotBlank() }
        ?: tabs[selectedTab].label
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, activeTopicLabel) {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.setStudyTrackingActive(true, activeTopicLabel)
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.setStudyTrackingActive(true, activeTopicLabel)
                    viewModel.refreshDailyNews(force = false)
                    notificationsEnabled = WittyNotificationManager.isRemindersEnabled(context)
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.setStudyTrackingActive(false, activeTopicLabel)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setStudyTrackingActive(false, activeTopicLabel)
        }
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    // Also surface stream errors cleanly without crashing
    val streamError = (myProfileState as? UiState.Error)?.message
        ?: (discoverableState as? UiState.Error)?.message
        ?: (followingState as? UiState.Error)?.message
    LaunchedEffect(streamError) {
        streamError?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (selectedTab != 0 && !showProfileSheet) {
        BackHandler { selectedTab = 0 }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = androidx.compose.ui.graphics.Color.Black,
            topBar = {
                TopPulseBar(
                    profile = myProfile,
                    onProfileClick = { showProfileSheet = true }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    Column {
                        HorizontalDivider(
                            color = androidx.compose.ui.graphics.Color(0xFF1F1F26),
                            thickness = 0.8.dp
                        )
                        NavigationBar(
                            containerColor = androidx.compose.ui.graphics.Color.Black,
                            tonalElevation = 0.dp
                        ) {
                            tabs.forEachIndexed { idx, tab ->
                                val selected = selectedTab == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectedTab = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                        selectedIconColor = androidx.compose.ui.graphics.Color.White,
                                        selectedTextColor = com.example.ui.theme.SaffronGold,
                                        indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                        unselectedIconColor = androidx.compose.ui.graphics.Color(0xFF8E8E93),
                                        unselectedTextColor = androidx.compose.ui.graphics.Color(0xFF8E8E93)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = androidx.compose.ui.graphics.Color.Black
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                    selectedIconColor = androidx.compose.ui.graphics.Color.White,
                                    selectedTextColor = com.example.ui.theme.SaffronGold,
                                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                    unselectedIconColor = androidx.compose.ui.graphics.Color(0xFF8E8E93),
                                    unselectedTextColor = androidx.compose.ui.graphics.Color(0xFF8E8E93)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        androidx.compose.animation.AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (androidx.compose.animation.fadeIn(
                                    androidx.compose.animation.core.tween(240)
                                ) + androidx.compose.animation.slideInHorizontally(
                                    androidx.compose.animation.core.tween(
                                        durationMillis = 280,
                                        easing = androidx.compose.animation.core.FastOutSlowInEasing
                                    )
                                ) { width -> direction * (width / 6) })
                                    .togetherWith(
                                        androidx.compose.animation.fadeOut(
                                            androidx.compose.animation.core.tween(180)
                                        ) + androidx.compose.animation.slideOutHorizontally(
                                            androidx.compose.animation.core.tween(220)
                                        ) { width -> -direction * (width / 8) }
                                    )
                            },
                            label = "mainTabTransition"
                        ) { tabIndex ->
                            when (tabIndex) {
                                0 -> FeedScreen(
                                    affairs = affairs,
                                    profile = myProfile,
                                    readAffairIds = readAffairIds,
                                    isRefreshingNews = isRefreshingNews,
                                    lastNewsSyncLabel = lastNewsSyncLabel,
                                    notificationsEnabled = notificationsEnabled,
                                    onRefreshNews = { viewModel.refreshDailyNews(force = true) },
                                    onEnableNotifications = { requestOrEnableNotifications(sendTestNow = true) },
                                    onMarkCompleted = { affair -> viewModel.markAffairCompleted(affair) },
                                    onJumpToQuiz = { selectedTab = 1 }
                                )
                                1 -> QuizScreen(
                                    questions = viewModel.getDailyQuiz(),
                                    pastAttempts = quizAttempts,
                                    onQuizCompleted = { score, total, xp ->
                                        viewModel.submitQuizCompletion(score, total, xp)
                                    }
                                )
                                2 -> GlobeScreen(
                                    countries = viewModel.getGlobeCountries(),
                                    readAffairIds = readAffairIds,
                                    liveCountryNews = liveCountryNews,
                                    onCountrySelected = { country -> viewModel.loadLiveCountryNews(country) },
                                    onClaimTopicXp = { countryId, title, paperTag ->
                                        viewModel.markGlobeTopicRead(countryId, title, paperTag)
                                    }
                                )
                                3 -> FriendsScreen(
                                    currentUserId = currentUserId,
                                    myProfile = myProfile,
                                    discoverableProfiles = discoverableProfiles,
                                    following = following,
                                    onToggleFollow = { target, isFollowing ->
                                        viewModel.toggleFollow(target, isFollowing)
                                    },
                                    onFollowByCode = { code, onDone ->
                                        viewModel.followByCode(code, onDone)
                                    },
                                    onCopiedStudyCode = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Study Code copied! Share it with friends.")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ProfileEditSheetContent(
                profile = myProfile,
                studySessions = studySessions,
                activeSessionSeconds = activeSessionSeconds,
                notificationsEnabled = notificationsEnabled,
                isSaving = isSavingProfile,
                onToggleNotifications = { enable ->
                    if (enable) {
                        requestOrEnableNotifications(sendTestNow = false)
                    } else {
                        WittyNotificationManager.setRemindersEnabled(context, false)
                        notificationsEnabled = false
                        scope.launch { snackbarHostState.showSnackbar("Study reminders paused.") }
                    }
                },
                onSendWittyTestNotification = {
                    requestOrEnableNotifications(sendTestNow = true)
                },
                onSaveProfile = { name, username, bio, exams, studying, avatarBase64 ->
                    viewModel.updateProfile(
                        displayName = name,
                        username = username,
                        bio = bio,
                        examsPreparing = exams,
                        currentlyStudying = studying,
                        avatarBase64 = avatarBase64,
                        onSaved = { showProfileSheet = false }
                    )
                },
                onSignOut = {
                    showProfileSheet = false
                    signOut(credentialManager, scope)
                },
                onClose = { showProfileSheet = false }
            )
        }
    }
}
