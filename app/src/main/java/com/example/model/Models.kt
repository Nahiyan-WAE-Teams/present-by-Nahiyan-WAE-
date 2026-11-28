package com.example.model

import androidx.compose.runtime.Immutable

enum class GenderPresentation(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    PREFER_NOT("Prefer not to display")
}

enum class AvatarPreset(val label: String) {
    OPERATIVE("Operative"),
    ANALYST("Analyst"),
    ARCHITECT("Architect"),
    SENTINEL("Sentinel")
}

enum class HairStyle(val label: String) {
    SHORT_CROP("Short Crop"),
    SIDE_SWEPT("Side Swept"),
    LONG_LAYER("Long Layer"),
    CURLY_TOP("Curly"),
    BUZZ("Buzz"),
    HOODED_COLLAR("Sleek Bob")
}

enum class AvatarAccessory(val label: String) {
    NONE("None"),
    GLASSES("Optic Glasses"),
    HEADSET("Comms Headset"),
    VISOR("Signal Visor"),
    EARPIECE("Mono Earpiece")
}

enum class CoverTheme(val label: String) {
    SIGNAL_GRID("Signal Grid"),
    TELEMETRY_WAVE("Telemetry Wave"),
    NODE_CONSTELLATION("Node Mesh"),
    PACKET_STREAM("Packet Stream")
}

@Immutable
data class PlayerProfile(
    val displayName: String = "Signal",
    val handle: String = "@signal.ops",
    val bio: String = "Learning digital forensics and evidence corroboration.",
    val genderPresentation: GenderPresentation = GenderPresentation.PREFER_NOT,
    val avatarPreset: AvatarPreset = AvatarPreset.OPERATIVE,
    val hairStyle: HairStyle = HairStyle.SIDE_SWEPT,
    val clothingColorHex: String = "#253B56",
    val backgroundColorHex: String = "#13263E",
    val accessory: AvatarAccessory = AvatarAccessory.NONE,
    val accentColorHex: String = "#39D5E5",
    val coverTheme: CoverTheme = CoverTheme.SIGNAL_GRID,
    val onboardingComplete: Boolean = false
)

@Immutable
data class AppSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.55f,
    val reduceMotion: Boolean = false,
    val largeText: Boolean = false
)

enum class ChannelIconType {
    SIGNAL_INTAKE,
    PACKET_TRAIL,
    ENDPOINT_ECHO,
    WEB_BREACH,
    THREAT_MAP,
    DETECTION_LAB,
    INCIDENT_ROOM
}

@Immutable
data class Channel(
    val id: String,
    val slug: String,
    val title: String,
    val subtitle: String,
    val skillsSummary: String,
    val iconType: ChannelIconType,
    val recommendedOrder: Int,
    val isLocked: Boolean = false,
    val lockReason: String = "",
    val latestPreview: String
)

enum class LineSeverity {
    NORMAL,
    HIGHLIGHT,
    WARNING,
    CORROBORATED
}

@Immutable
data class EvidenceLine(
    val id: String,
    val timestamp: String = "",
    val tag: String = "",
    val content: String,
    val severity: LineSeverity = LineSeverity.NORMAL
)

@Immutable
data class EvidenceArtifact(
    val id: String,
    val title: String,
    val artifactType: String,
    val sourceLabel: String,
    val sizeLabel: String,
    val analystNote: String,
    val lines: List<EvidenceLine>,
    val simulated: Boolean = true
)

enum class RubricCategory(val label: String, val maxXp: Int) {
    CORE_FINDING("Core Finding", 40),
    EVIDENCE_SELECTION("Evidence Selection", 20),
    TIMELINE_ACCURACY("Timeline Accuracy", 20),
    UNCERTAINTY_HANDLING("Uncertainty Handling", 10),
    OPTIONAL_CHALLENGE("Challenge Bonus", 10)
}

enum class EpistemicLabel(val label: String) {
    FACT("FACT"),
    INFERENCE("INFERENCE"),
    UNKNOWN("UNKNOWN")
}

@Immutable
data class TimelineEventItem(
    val id: String,
    val label: String,
    val sourceHint: String
)

@Immutable
data class ClassificationStatement(
    val id: String,
    val statement: String,
    val expected: EpistemicLabel,
    val rationale: String
)

sealed interface MissionStep {
    val id: String
    val waePrompt: String
    val instruction: String
    val hints: List<String>
    val explanation: String
    val rubricCategory: RubricCategory
    val xpWeight: Int

    @Immutable
    data class SingleChoice(
        override val id: String,
        override val waePrompt: String,
        override val instruction: String,
        val options: List<String>,
        val correctIndex: Int,
        override val hints: List<String>,
        override val explanation: String,
        val alternativeNote: String,
        override val rubricCategory: RubricCategory,
        override val xpWeight: Int
    ) : MissionStep

    @Immutable
    data class MultiSelect(
        override val id: String,
        override val waePrompt: String,
        override val instruction: String,
        val options: List<String>,
        val correctIndices: Set<Int>,
        override val hints: List<String>,
        override val explanation: String,
        override val rubricCategory: RubricCategory,
        override val xpWeight: Int
    ) : MissionStep

    @Immutable
    data class TimelineOrder(
        override val id: String,
        override val waePrompt: String,
        override val instruction: String,
        val items: List<TimelineEventItem>,
        val correctOrderIds: List<String>,
        override val hints: List<String>,
        override val explanation: String,
        override val rubricCategory: RubricCategory,
        override val xpWeight: Int
    ) : MissionStep

    @Immutable
    data class Classification(
        override val id: String,
        override val waePrompt: String,
        override val instruction: String,
        val statements: List<ClassificationStatement>,
        override val hints: List<String>,
        override val explanation: String,
        override val rubricCategory: RubricCategory,
        override val xpWeight: Int
    ) : MissionStep

    @Immutable
    data class ShortFinding(
        override val id: String,
        override val waePrompt: String,
        override val instruction: String,
        val placeholder: String,
        val quickStarters: List<String>,
        val requiredConceptGroups: List<Pair<String, List<String>>>,
        val sampleStrongFinding: String,
        override val hints: List<String>,
        override val explanation: String,
        override val rubricCategory: RubricCategory,
        override val xpWeight: Int
    ) : MissionStep
}

enum class MissionAnimationType {
    CLOCK_OFFSET,
    BEACON_PULSE,
    PROCESS_TREE,
    CONVENIENT_LOG,
    DETECTION_GATE
}

@Immutable
data class MissionData(
    val id: String,
    val channelId: String,
    val title: String,
    val topic: String,
    val estimatedMinutes: Int,
    val animationType: MissionAnimationType,
    val waeIntroSignal: String,
    val briefing: String,
    val objectives: List<String>,
    val evidence: List<EvidenceArtifact>,
    val steps: List<MissionStep>,
    val coreLesson: String,
    val observedFacts: List<String>,
    val corroboratedFacts: List<String>,
    val inferences: List<String>,
    val unknowns: List<String>,
    val badgeId: String
)

@Immutable
data class StepSubmissionRecord(
    val stepId: String,
    val playerSummary: String,
    val isCorrect: Boolean,
    val earnedXp: Int,
    val maxXp: Int,
    val hintsUsed: Int,
    val feedbackText: String
)

@Immutable
data class MissionAttemptResult(
    val missionId: String,
    val totalXpEarned: Int,
    val maxPossibleXp: Int,
    val stepResults: List<StepSubmissionRecord>,
    val completedAtEpochMs: Long,
    val playerFindingNote: String = ""
)

@Immutable
data class JournalEntry(
    val missionId: String,
    val missionTitle: String,
    val channelSlug: String,
    val xpEarned: Int,
    val findingSummary: String,
    val timestampLabel: String
)

@Immutable
data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val skillTag: String
)

@Immutable
data class WaeActivityPost(
    val id: String,
    val title: String,
    val tag: String,
    val body: String,
    val isPinned: Boolean = false,
    val channelId: String? = null
)

@Immutable
data class ChatTranscriptMessage(
    val id: String,
    val isFromWae: Boolean,
    val text: String,
    val tagLabel: String? = null,
    val isHint: Boolean = false,
    val isPositive: Boolean? = null,
    val attachedEvidenceIds: List<String> = emptyList()
)

@Immutable
data class SavedMissionSession(
    val missionId: String,
    val currentStepIndex: Int,
    val hintsRevealedForCurrentStep: Int,
    val stepRecords: List<StepSubmissionRecord>,
    val transcript: List<ChatTranscriptMessage>
)
