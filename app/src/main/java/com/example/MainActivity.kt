package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MissionRepository
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SignalZeroViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            WaeSignalZeroApp()
        }
    }
}

@Composable
fun WaeSignalZeroApp(
    viewModel: SignalZeroViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    WaeSignalTheme(
        reduceMotion = state.settings.reduceMotion,
        largeText = state.settings.largeText
    ) {
        val canHandleBack = state.openEvidenceMissionId != null ||
            state.showAvatarEditor ||
            state.lockedChannelSheet != null ||
            state.backStack.isNotEmpty() ||
            (state.currentScreen != AppScreen.Inbox &&
                state.currentScreen != AppScreen.Boot &&
                state.currentScreen != AppScreen.Onboarding)

        BackHandler(enabled = canHandleBack) {
            viewModel.navigateBack()
        }

        val isHubTab = state.currentScreen == AppScreen.Inbox ||
            state.currentScreen == AppScreen.Journal ||
            state.currentScreen == AppScreen.WaeProfile ||
            state.currentScreen == AppScreen.PlayerProfile

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidNavy)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = state.currentScreen,
                        transitionSpec = {
                            if (state.settings.reduceMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                val isPush = targetState is AppScreen.ChannelChat ||
                                    targetState is AppScreen.Debrief ||
                                    targetState == AppScreen.Settings
                                val isPop = (initialState is AppScreen.ChannelChat ||
                                    initialState is AppScreen.Debrief ||
                                    initialState == AppScreen.Settings) &&
                                    (targetState == AppScreen.Inbox || targetState == AppScreen.Journal)
                                when {
                                    isPush -> (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 4 } + fadeIn(tween(220))) togetherWith
                                        (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 8 } + fadeOut(tween(180)))
                                    isPop -> (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 8 } + fadeIn(tween(220))) togetherWith
                                        (slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 4 } + fadeOut(tween(180)))
                                    else -> fadeIn(tween(180)) togetherWith fadeOut(tween(160))
                                }
                            }
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.Boot -> {
                                BootScreen(
                                    isLoaded = state.isLoaded,
                                    onBootComplete = { viewModel.finishBoot() }
                                )
                            }
                            AppScreen.Onboarding -> {
                                OnboardingScreen(
                                    initialProfile = state.profile,
                                    onEnterChannels = { name, accent, preset ->
                                        viewModel.completeOnboarding(name, accent, preset)
                                    }
                                )
                            }
                            AppScreen.Inbox -> {
                                InboxScreen(
                                    state = state,
                                    onOpenChannel = { viewModel.openChannel(it) },
                                    onContinueMission = { viewModel.openRecommendedNextMission() },
                                    onOpenWaeProfile = { viewModel.switchMainTab(AppScreen.WaeProfile) },
                                    onOpenPlayerProfile = { viewModel.switchMainTab(AppScreen.PlayerProfile) },
                                    onOpenSettings = { viewModel.navigateTo(AppScreen.Settings) },
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onFilterChange = { viewModel.updateInboxFilter(it) },
                                    onDismissLockedSheet = { viewModel.dismissLockedChannelSheet() }
                                )
                            }
                            AppScreen.Journal -> {
                                JournalScreen(
                                    state = state,
                                    onOpenDebrief = { mId -> viewModel.openDebrief(mId) },
                                    onContinueMission = { viewModel.openRecommendedNextMission() }
                                )
                            }
                            is AppScreen.ChannelChat -> {
                                val mission = MissionRepository.missionForChannel(screen.channelId)
                                val session = mission?.let { state.activeSessions[it.id] }
                                ChannelConversationScreen(
                                    channelId = screen.channelId,
                                    profile = state.profile,
                                    session = session,
                                    isWaeTyping = state.isWaeTyping,
                                    onBack = { viewModel.navigateBack() },
                                    onOpenWaeProfile = { viewModel.navigateTo(AppScreen.WaeProfile) },
                                    onOpenPlayerProfile = { viewModel.navigateTo(AppScreen.PlayerProfile) },
                                    onOpenEvidence = { mId, aId -> viewModel.openEvidenceViewer(mId, aId) },
                                    onRequestHint = { mId -> viewModel.revealNextHint(mId) },
                                    onSubmitSingleChoice = { mId, idx -> viewModel.submitSingleChoice(mId, idx) },
                                    onSubmitMultiSelect = { mId, set -> viewModel.submitMultiSelect(mId, set) },
                                    onSubmitTimelineOrder = { mId, ids -> viewModel.submitTimelineOrder(mId, ids) },
                                    onSubmitClassification = { mId, map -> viewModel.submitClassification(mId, map) },
                                    onSubmitShortFinding = { mId, txt -> viewModel.submitShortFinding(mId, txt) },
                                    onOpenDebrief = { mId -> viewModel.openDebrief(mId) },
                                    onRestartMission = { mId -> viewModel.restartMission(mId) }
                                )
                            }
                            is AppScreen.Debrief -> {
                                DebriefScreen(
                                    missionId = screen.missionId,
                                    attempt = state.missionResults[screen.missionId],
                                    totalXp = state.totalXp,
                                    rankInfo = state.rankInfo,
                                    earnedBadges = state.earnedBadges,
                                    onBack = { viewModel.navigateBack() },
                                    onReviewEvidence = { mId -> viewModel.openEvidenceViewer(mId) },
                                    onNextMission = { viewModel.openRecommendedNextMission() }
                                )
                            }
                            AppScreen.WaeProfile -> {
                                WaeProfileScreen(
                                    onBack = { viewModel.switchMainTab(AppScreen.Inbox) },
                                    onMessageWae = { viewModel.openWaeChatFromProfile() },
                                    onOpenChannel = { viewModel.openChannel(it) }
                                )
                            }
                            AppScreen.PlayerProfile -> {
                                PlayerProfileScreen(
                                    state = state,
                                    onBack = { viewModel.switchMainTab(AppScreen.Inbox) },
                                    onOpenEditor = { viewModel.openAvatarEditor() },
                                    onResetAvatarOnly = { viewModel.resetAvatarOnly() }
                                )
                            }
                            AppScreen.Settings -> {
                                SettingsScreen(
                                    settings = state.settings,
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onResetAllProgress = { viewModel.resetAllProgress() },
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                        }
                    }
                }

                if (isHubTab) {
                    val unreadMissionsCount = (MissionRepository.missions.size - state.missionResults.size).coerceAtLeast(0)
                    MessengerBottomNavigation(
                        currentScreen = state.currentScreen,
                        unreadChatsCount = unreadMissionsCount,
                        onSelectTab = { viewModel.switchMainTab(it) }
                    )
                }
            }

            state.openEvidenceMissionId?.let { missionId ->
                val mission = MissionRepository.missionById(missionId)
                if (mission != null) {
                    EvidenceViewerOverlay(
                        artifacts = mission.evidence,
                        selectedArtifactId = state.openEvidenceArtifactId,
                        onSelectArtifact = { viewModel.selectEvidenceTab(it) },
                        onClose = { viewModel.closeEvidenceViewer() }
                    )
                }
            }

            if (state.showAvatarEditor) {
                AvatarEditorOverlay(
                    initialProfile = state.profile,
                    onSave = { viewModel.savePlayerProfile(it) },
                    onCancel = { viewModel.closeAvatarEditor() }
                )
            }
        }
    }
}

@Composable
private fun MessengerBottomNavigation(
    currentScreen: AppScreen,
    unreadChatsCount: Int,
    onSelectTab: (AppScreen) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(DockSurface)) {
        HorizontalDivider(thickness = 0.5.dp, color = SubtleDivider)
        NavigationBar(
            containerColor = DockSurface,
            contentColor = CoolWhite,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            val navColors = NavigationBarItemDefaults.colors(
                selectedIconColor = CoolWhite,
                selectedTextColor = CoolWhite,
                indicatorColor = SignalCyan.copy(alpha = 0.22f),
                unselectedIconColor = SlateMuted,
                unselectedTextColor = SlateMuted
            )
            NavigationBarItem(
                selected = currentScreen == AppScreen.Inbox,
                onClick = { onSelectTab(AppScreen.Inbox) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (unreadChatsCount > 0) {
                                Badge(containerColor = SignalCyan, contentColor = VoidNavy) {
                                    Text("$unreadChatsCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (currentScreen == AppScreen.Inbox) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Chats"
                        )
                    }
                },
                label = { Text("Chats") },
                colors = navColors,
                modifier = Modifier.testTag("nav_tab_chats")
            )
            NavigationBarItem(
                selected = currentScreen == AppScreen.Journal,
                onClick = { onSelectTab(AppScreen.Journal) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen == AppScreen.Journal) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                        contentDescription = "Journal"
                    )
                },
                label = { Text("Journal") },
                colors = navColors,
                modifier = Modifier.testTag("nav_tab_journal")
            )
            NavigationBarItem(
                selected = currentScreen == AppScreen.WaeProfile,
                onClick = { onSelectTab(AppScreen.WaeProfile) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen == AppScreen.WaeProfile) Icons.Rounded.Sensors else Icons.Outlined.Sensors,
                        contentDescription = "WAE"
                    )
                },
                label = { Text("WAE") },
                colors = navColors,
                modifier = Modifier.testTag("nav_tab_wae")
            )
            NavigationBarItem(
                selected = currentScreen == AppScreen.PlayerProfile,
                onClick = { onSelectTab(AppScreen.PlayerProfile) },
                icon = {
                    Icon(
                        imageVector = if (currentScreen == AppScreen.PlayerProfile) Icons.Rounded.Person else Icons.Outlined.Person,
                        contentDescription = "Profile"
                    )
                },
                label = { Text("Me") },
                colors = navColors,
                modifier = Modifier.testTag("nav_tab_profile")
            )
        }
    }
}
