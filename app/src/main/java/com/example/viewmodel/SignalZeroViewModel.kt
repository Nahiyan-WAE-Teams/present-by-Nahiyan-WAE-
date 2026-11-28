package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MissionRepository
import com.example.engine.BackgroundMusicManager
import com.example.engine.MissionGrader
import com.example.engine.ProgressionEngine
import com.example.engine.RankInfo
import com.example.engine.SkillMetrics
import com.example.engine.SoundEffects
import com.example.model.*
import com.example.storage.LocalPersistence
import com.example.storage.PersistedGameState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AppScreen {
    data object Boot : AppScreen
    data object Onboarding : AppScreen
    data object Inbox : AppScreen
    data object Journal : AppScreen
    data class ChannelChat(val channelId: String) : AppScreen
    data class Debrief(val missionId: String) : AppScreen
    data object WaeProfile : AppScreen
    data object PlayerProfile : AppScreen
    data object Settings : AppScreen
}

data class SignalZeroUiState(
    val isLoaded: Boolean = false,
    val currentScreen: AppScreen = AppScreen.Boot,
    val backStack: List<AppScreen> = emptyList(),
    val profile: PlayerProfile = PlayerProfile(),
    val settings: AppSettings = AppSettings(),
    val missionResults: Map<String, MissionAttemptResult> = emptyMap(),
    val inspectedEvidenceIds: Set<String> = emptySet(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val activeSessions: Map<String, SavedMissionSession> = emptyMap(),
    val openEvidenceMissionId: String? = null,
    val openEvidenceArtifactId: String? = null,
    val showAvatarEditor: Boolean = false,
    val lockedChannelSheet: Channel? = null,
    val totalXp: Int = 0,
    val rankInfo: RankInfo = ProgressionEngine.rankForXp(0),
    val earnedBadges: Set<String> = emptySet(),
    val skills: SkillMetrics = ProgressionEngine.computeSkills(emptyMap()),
    val searchQuery: String = "",
    val selectedInboxFilter: String = "ALL",
    val isWaeTyping: Boolean = false,
    val recentUnlockedBadgeId: String? = null
)

class SignalZeroViewModel(application: Application) : AndroidViewModel(application) {

    private val persistence = LocalPersistence(application.applicationContext)
    private val musicManager = BackgroundMusicManager(application.applicationContext)
    private val _uiState = MutableStateFlow(SignalZeroUiState())
    val uiState: StateFlow<SignalZeroUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            persistence.settingsFlow.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
                musicManager.setVolume(settings.musicVolume)
                musicManager.setEnabled(settings.musicEnabled)
            }
        }
        viewModelScope.launch {
            val loaded = persistence.loadGameState()
            applyPersistedState(loaded, isInitialLoad = true)
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        musicManager.onForegroundChanged(foreground)
    }

    override fun onCleared() {
        super.onCleared()
        musicManager.release()
    }

    private fun applyPersistedState(loaded: PersistedGameState, isInitialLoad: Boolean) {
        val totalXp = ProgressionEngine.calculateTotalXp(loaded.missionResults)
        val badges = ProgressionEngine.computeEarnedBadges(loaded.missionResults, loaded.inspectedEvidenceIds)
        _uiState.update {
            it.copy(
                isLoaded = true,
                profile = loaded.profile,
                missionResults = loaded.missionResults,
                inspectedEvidenceIds = loaded.inspectedEvidenceIds,
                journalEntries = loaded.journalEntries,
                activeSessions = loaded.activeSessions,
                totalXp = totalXp,
                rankInfo = ProgressionEngine.rankForXp(totalXp),
                earnedBadges = badges,
                skills = ProgressionEngine.computeSkills(loaded.missionResults),
                currentScreen = if (isInitialLoad) AppScreen.Boot else it.currentScreen
            )
        }
    }

    private fun persistCurrentState() {
        val s = _uiState.value
        viewModelScope.launch {
            persistence.saveGameState(
                PersistedGameState(
                    profile = s.profile,
                    missionResults = s.missionResults,
                    inspectedEvidenceIds = s.inspectedEvidenceIds,
                    journalEntries = s.journalEntries,
                    activeSessions = s.activeSessions
                )
            )
        }
    }

    fun finishBoot() {
        val state = _uiState.value
        val next = if (state.profile.onboardingComplete) AppScreen.Inbox else AppScreen.Onboarding
        _uiState.update { it.copy(currentScreen = next, backStack = emptyList()) }
    }

    fun completeOnboarding(callsign: String, accentHex: String, preset: AvatarPreset) {
        val cleanName = callsign.trim().ifBlank { "Signal" }.take(20)
        val sanitizedHandle = "@" + cleanName.lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .ifBlank { "signal" }
            .take(16) + ".ops"
        SoundEffects.playSignalPing(_uiState.value.settings.soundEnabled)
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = cleanName,
                    handle = sanitizedHandle,
                    accentColorHex = accentHex,
                    avatarPreset = preset,
                    onboardingComplete = true
                ),
                currentScreen = AppScreen.Inbox,
                backStack = emptyList()
            )
        }
        persistCurrentState()
    }

    fun navigateTo(screen: AppScreen) {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update { state ->
            if (state.currentScreen == screen) state
            else state.copy(
                backStack = state.backStack + state.currentScreen,
                currentScreen = screen
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.openEvidenceMissionId != null) {
            closeEvidenceViewer()
            return true
        }
        if (state.showAvatarEditor) {
            closeAvatarEditor()
            return true
        }
        if (state.lockedChannelSheet != null) {
            dismissLockedChannelSheet()
            return true
        }
        if (state.backStack.isEmpty()) {
            if (state.currentScreen != AppScreen.Inbox && state.profile.onboardingComplete) {
                _uiState.update { it.copy(currentScreen = AppScreen.Inbox) }
                return true
            }
            return false
        }
        val prev = state.backStack.last()
        _uiState.update {
            it.copy(
                currentScreen = prev,
                backStack = it.backStack.dropLast(1)
            )
        }
        return true
    }

    fun openChannel(channel: Channel) {
        if (channel.isLocked) {
            SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
            _uiState.update { it.copy(lockedChannelSheet = channel) }
            return
        }
        val mission = MissionRepository.missionForChannel(channel.id)
        if (mission != null) {
            ensureMissionSessionInitialized(mission)
        }
        SoundEffects.playSignalPing(_uiState.value.settings.soundEnabled)
        navigateTo(AppScreen.ChannelChat(channel.id))
    }

    fun openRecommendedNextMission() {
        val completed = _uiState.value.missionResults.keys
        val nextMission = MissionRepository.missions.firstOrNull { !completed.contains(it.id) }
            ?: MissionRepository.missions.first()
        val channel = MissionRepository.channelById(nextMission.channelId) ?: return
        openChannel(channel)
    }

    fun openWaeChatFromProfile() {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Inbox,
                backStack = emptyList()
            )
        }
    }

    fun dismissLockedChannelSheet() {
        _uiState.update { it.copy(lockedChannelSheet = null) }
    }

    fun updateSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun updateInboxFilter(filter: String) {
        _uiState.update { it.copy(selectedInboxFilter = filter) }
    }

    fun switchMainTab(screen: AppScreen) {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update {
            it.copy(
                currentScreen = screen,
                backStack = emptyList()
            )
        }
    }

    fun openEvidenceViewer(missionId: String, artifactId: String? = null) {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        val mission = MissionRepository.missionById(missionId)
        val targetId = artifactId ?: mission?.evidence?.firstOrNull()?.id
        _uiState.update { state ->
            val newInspected = if (targetId != null) state.inspectedEvidenceIds + targetId else state.inspectedEvidenceIds
            val badges = ProgressionEngine.computeEarnedBadges(state.missionResults, newInspected)
            state.copy(
                openEvidenceMissionId = missionId,
                openEvidenceArtifactId = targetId,
                inspectedEvidenceIds = newInspected,
                earnedBadges = badges
            )
        }
        persistCurrentState()
    }

    fun selectEvidenceTab(artifactId: String) {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update { state ->
            val newInspected = state.inspectedEvidenceIds + artifactId
            val badges = ProgressionEngine.computeEarnedBadges(state.missionResults, newInspected)
            state.copy(
                openEvidenceArtifactId = artifactId,
                inspectedEvidenceIds = newInspected,
                earnedBadges = badges
            )
        }
        persistCurrentState()
    }

    fun closeEvidenceViewer() {
        _uiState.update { it.copy(openEvidenceMissionId = null, openEvidenceArtifactId = null) }
    }

    private fun ensureMissionSessionInitialized(mission: MissionData) {
        val existing = _uiState.value.activeSessions[mission.id]
        if (existing != null) return
        val firstStep = mission.steps.firstOrNull()
        val initialMessages = buildList {
            add(
                ChatTranscriptMessage(
                    id = "${mission.id}_intro",
                    isFromWae = true,
                    text = mission.waeIntroSignal,
                    tagLabel = "SIGNAL LOCKED"
                )
            )
            add(
                ChatTranscriptMessage(
                    id = "${mission.id}_brief",
                    isFromWae = true,
                    text = mission.briefing,
                    tagLabel = "MISSION BRIEF · ${mission.title.uppercase()}",
                    attachedEvidenceIds = mission.evidence.map { it.id }
                )
            )
            if (firstStep != null) {
                add(
                    ChatTranscriptMessage(
                        id = "${mission.id}_prompt_0",
                        isFromWae = true,
                        text = firstStep.waePrompt,
                        tagLabel = "TASK 1 OF ${mission.steps.size}"
                    )
                )
            }
        }
        val session = SavedMissionSession(
            missionId = mission.id,
            currentStepIndex = 0,
            hintsRevealedForCurrentStep = 0,
            stepRecords = emptyList(),
            transcript = initialMessages
        )
        _uiState.update { state ->
            state.copy(activeSessions = state.activeSessions + (mission.id to session))
        }
        persistCurrentState()
    }

    fun restartMission(missionId: String) {
        val mission = MissionRepository.missionById(missionId) ?: return
        _uiState.update { state ->
            state.copy(activeSessions = state.activeSessions - missionId)
        }
        ensureMissionSessionInitialized(mission)
    }

    fun revealNextHint(missionId: String) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) ?: return
        val nextHintIndex = session.hintsRevealedForCurrentStep
        if (nextHintIndex >= step.hints.size) return

        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        val hintText = step.hints[nextHintIndex]
        val hintMsg = ChatTranscriptMessage(
            id = "${missionId}_hint_${session.currentStepIndex}_$nextHintIndex",
            isFromWae = true,
            text = hintText,
            tagLabel = "HINT ${nextHintIndex + 1}/${step.hints.size}",
            isHint = true
        )
        val updated = session.copy(
            hintsRevealedForCurrentStep = nextHintIndex + 1,
            transcript = session.transcript + hintMsg
        )
        _uiState.update { state ->
            state.copy(activeSessions = state.activeSessions + (missionId to updated))
        }
        persistCurrentState()
    }

    fun submitSingleChoice(missionId: String, selectedIndex: Int) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) as? MissionStep.SingleChoice ?: return
        val record = MissionGrader.gradeSingleChoice(step, selectedIndex, session.hintsRevealedForCurrentStep)
        applyStepSubmission(mission, session, record)
    }

    fun submitMultiSelect(missionId: String, selectedIndices: Set<Int>) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) as? MissionStep.MultiSelect ?: return
        val record = MissionGrader.gradeMultiSelect(step, selectedIndices, session.hintsRevealedForCurrentStep)
        applyStepSubmission(mission, session, record)
    }

    fun submitTimelineOrder(missionId: String, orderedIds: List<String>) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) as? MissionStep.TimelineOrder ?: return
        val record = MissionGrader.gradeTimelineOrder(step, orderedIds, session.hintsRevealedForCurrentStep)
        applyStepSubmission(mission, session, record)
    }

    fun submitClassification(missionId: String, selections: Map<String, EpistemicLabel>) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) as? MissionStep.Classification ?: return
        val record = MissionGrader.gradeClassification(step, selections, session.hintsRevealedForCurrentStep)
        applyStepSubmission(mission, session, record)
    }

    fun submitShortFinding(missionId: String, findingText: String) {
        val mission = MissionRepository.missionById(missionId) ?: return
        val session = _uiState.value.activeSessions[missionId] ?: return
        val step = mission.steps.getOrNull(session.currentStepIndex) as? MissionStep.ShortFinding ?: return
        val record = MissionGrader.gradeShortFinding(step, findingText, session.hintsRevealedForCurrentStep)
        applyStepSubmission(mission, session, record, findingNote = findingText.trim())
    }

    private fun applyStepSubmission(
        mission: MissionData,
        session: SavedMissionSession,
        record: StepSubmissionRecord,
        findingNote: String = ""
    ) {
        val soundOn = _uiState.value.settings.soundEnabled
        val reduceMotion = _uiState.value.settings.reduceMotion
        SoundEffects.playUiTick(soundOn)

        val playerBubble = ChatTranscriptMessage(
            id = "${mission.id}_ans_${session.currentStepIndex}",
            isFromWae = false,
            text = record.playerSummary,
            tagLabel = "+${record.earnedXp} XP"
        )

        // Immediately append the player's outgoing message bubble & show WAE typing state
        val interimSession = session.copy(
            transcript = session.transcript + playerBubble
        )
        _uiState.update { state ->
            state.copy(
                activeSessions = state.activeSessions + (mission.id to interimSession),
                isWaeTyping = !reduceMotion
            )
        }

        viewModelScope.launch {
            if (!reduceMotion) {
                delay(420L)
            }
            if (record.isCorrect) SoundEffects.playSuccessChime(soundOn) else SoundEffects.playSignalPing(soundOn)

            val feedbackHeader = if (record.isCorrect) "CONFIRMED REASONING" else "NEEDS REVIEW · +${record.earnedXp} XP"
            val waeFeedback = ChatTranscriptMessage(
                id = "${mission.id}_fb_${session.currentStepIndex}",
                isFromWae = true,
                text = record.feedbackText,
                tagLabel = feedbackHeader,
                isPositive = record.isCorrect
            )

            val nextStepIndex = session.currentStepIndex + 1
            val nextStep = mission.steps.getOrNull(nextStepIndex)
            val extraPrompt = if (nextStep != null) {
                listOf(
                    ChatTranscriptMessage(
                        id = "${mission.id}_prompt_$nextStepIndex",
                        isFromWae = true,
                        text = nextStep.waePrompt,
                        tagLabel = "TASK ${nextStepIndex + 1} OF ${mission.steps.size}"
                    )
                )
            } else {
                listOf(
                    ChatTranscriptMessage(
                        id = "${mission.id}_complete",
                        isFromWae = true,
                        text = "Investigation sequence complete. Tap View Debrief below to inspect corroborated facts, uncertainty boundaries, and earned XP.",
                        tagLabel = "CASE CLOSED",
                        isPositive = true
                    )
                )
            }

            val updatedRecords = session.stepRecords + record
            val updatedSession = interimSession.copy(
                currentStepIndex = nextStepIndex,
                hintsRevealedForCurrentStep = 0,
                stepRecords = updatedRecords,
                transcript = interimSession.transcript + waeFeedback + extraPrompt
            )

            if (nextStep == null) {
                val totalEarned = updatedRecords.sumOf { it.earnedXp }
                val maxPossible = mission.steps.sumOf { it.xpWeight }
                val prevAttempt = _uiState.value.missionResults[mission.id]
                val bestXp = maxOf(prevAttempt?.totalXpEarned ?: 0, totalEarned)
                val attempt = MissionAttemptResult(
                    missionId = mission.id,
                    totalXpEarned = bestXp,
                    maxPossibleXp = maxPossible,
                    stepResults = updatedRecords,
                    completedAtEpochMs = System.currentTimeMillis(),
                    playerFindingNote = findingNote.ifBlank { mission.coreLesson }
                )
                val channelSlug = MissionRepository.channelById(mission.channelId)?.slug ?: "#signal"
                val dateLabel = SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(Date())
                val journalEntry = JournalEntry(
                    missionId = mission.id,
                    missionTitle = mission.title,
                    channelSlug = channelSlug,
                    xpEarned = bestXp,
                    findingSummary = attempt.playerFindingNote,
                    timestampLabel = dateLabel
                )

                _uiState.update { state ->
                    val newResults = state.missionResults + (mission.id to attempt)
                    val prevBadges = state.earnedBadges
                    val newBadges = ProgressionEngine.computeEarnedBadges(newResults, state.inspectedEvidenceIds)
                    val newlyUnlocked = (newBadges - prevBadges).firstOrNull()
                    val newTotalXp = ProgressionEngine.calculateTotalXp(newResults)
                    val filteredJournal = state.journalEntries.filterNot { it.missionId == mission.id }
                    state.copy(
                        activeSessions = state.activeSessions + (mission.id to updatedSession),
                        missionResults = newResults,
                        journalEntries = listOf(journalEntry) + filteredJournal,
                        totalXp = newTotalXp,
                        rankInfo = ProgressionEngine.rankForXp(newTotalXp),
                        earnedBadges = newBadges,
                        skills = ProgressionEngine.computeSkills(newResults),
                        recentUnlockedBadgeId = newlyUnlocked,
                        isWaeTyping = false
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        activeSessions = state.activeSessions + (mission.id to updatedSession),
                        isWaeTyping = false
                    )
                }
            }
            persistCurrentState()
        }
    }

    fun openDebrief(missionId: String) {
        _uiState.update { it.copy(recentUnlockedBadgeId = null) }
        navigateTo(AppScreen.Debrief(missionId))
    }

    fun openAvatarEditor() {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update { it.copy(showAvatarEditor = true) }
    }

    fun closeAvatarEditor() {
        _uiState.update { it.copy(showAvatarEditor = false) }
    }

    fun savePlayerProfile(updated: PlayerProfile) {
        SoundEffects.playSuccessChime(_uiState.value.settings.soundEnabled)
        _uiState.update { state ->
            state.copy(
                profile = updated.copy(onboardingComplete = true),
                showAvatarEditor = false
            )
        }
        persistCurrentState()
    }

    fun resetAvatarOnly() {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(
                    avatarPreset = AvatarPreset.OPERATIVE,
                    hairStyle = HairStyle.SIDE_SWEPT,
                    clothingColorHex = "#253B56",
                    backgroundColorHex = "#13263E",
                    accessory = AvatarAccessory.NONE,
                    accentColorHex = "#39D5E5",
                    coverTheme = CoverTheme.SIGNAL_GRID
                )
            )
        }
        persistCurrentState()
    }

    fun updateSettings(updated: AppSettings) {
        _uiState.update { it.copy(settings = updated) }
        viewModelScope.launch {
            persistence.saveSettings(updated)
        }
    }

    fun resetAllProgress() {
        SoundEffects.playUiTick(_uiState.value.settings.soundEnabled)
        viewModelScope.launch {
            persistence.clearAllGameState()
            _uiState.update { state ->
                state.copy(
                    profile = PlayerProfile(onboardingComplete = false),
                    missionResults = emptyMap(),
                    inspectedEvidenceIds = emptySet(),
                    journalEntries = emptyList(),
                    activeSessions = emptyMap(),
                    totalXp = 0,
                    rankInfo = ProgressionEngine.rankForXp(0),
                    earnedBadges = emptySet(),
                    skills = ProgressionEngine.computeSkills(emptyMap()),
                    currentScreen = AppScreen.Onboarding,
                    backStack = emptyList(),
                    showAvatarEditor = false,
                    openEvidenceMissionId = null
                )
            }
        }
    }
}
