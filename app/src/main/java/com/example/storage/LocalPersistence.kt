package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "wae_settings")

data class PersistedGameState(
    val profile: PlayerProfile = PlayerProfile(),
    val missionResults: Map<String, MissionAttemptResult> = emptyMap(),
    val inspectedEvidenceIds: Set<String> = emptySet(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val activeSessions: Map<String, SavedMissionSession> = emptyMap()
)

class LocalPersistence(private val context: Context) {

    private val soundKey = booleanPreferencesKey("sound_enabled")
    private val musicKey = booleanPreferencesKey("music_enabled")
    private val musicVolumeKey = floatPreferencesKey("music_volume")
    private val reduceMotionKey = booleanPreferencesKey("reduce_motion")
    private val largeTextKey = booleanPreferencesKey("large_text")

    private val stateFile: File
        get() = File(context.filesDir, "wae_signal_zero_v1.json")

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            soundEnabled = prefs[soundKey] ?: true,
            musicEnabled = prefs[musicKey] ?: true,
            musicVolume = prefs[musicVolumeKey] ?: 0.55f,
            reduceMotion = prefs[reduceMotionKey] ?: false,
            largeText = prefs[largeTextKey] ?: false
        )
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[soundKey] = settings.soundEnabled
            prefs[musicKey] = settings.musicEnabled
            prefs[musicVolumeKey] = settings.musicVolume
            prefs[reduceMotionKey] = settings.reduceMotion
            prefs[largeTextKey] = settings.largeText
        }
    }

    suspend fun loadGameState(): PersistedGameState = withContext(Dispatchers.IO) {
        try {
            if (!stateFile.exists()) return@withContext PersistedGameState()
            val raw = stateFile.readText()
            if (raw.isBlank()) return@withContext PersistedGameState()
            val root = JSONObject(raw)
            val profile = decodeProfile(root.optJSONObject("profile"))
            val results = decodeResults(root.optJSONArray("missionResults"))
            val inspected = decodeStringSet(root.optJSONArray("inspectedEvidenceIds"))
            val journal = decodeJournal(root.optJSONArray("journalEntries"))
            val sessions = decodeSessions(root.optJSONArray("activeSessions"))
            PersistedGameState(
                profile = profile,
                missionResults = results,
                inspectedEvidenceIds = inspected,
                journalEntries = journal,
                activeSessions = sessions
            )
        } catch (_: Exception) {
            PersistedGameState()
        }
    }

    suspend fun saveGameState(state: PersistedGameState) = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject()
            root.put("version", 1)
            root.put("profile", encodeProfile(state.profile))
            root.put("missionResults", encodeResults(state.missionResults))
            root.put("inspectedEvidenceIds", JSONArray(state.inspectedEvidenceIds.toList()))
            root.put("journalEntries", encodeJournal(state.journalEntries))
            root.put("activeSessions", encodeSessions(state.activeSessions))

            val tempFile = File(context.filesDir, "wae_signal_zero_v1.tmp")
            tempFile.writeText(root.toString())
            if (stateFile.exists()) {
                stateFile.delete()
            }
            tempFile.renameTo(stateFile)
        } catch (_: Exception) {
            // Keep resilient if disk write fails transiently
        }
    }

    suspend fun clearAllGameState() = withContext(Dispatchers.IO) {
        try {
            if (stateFile.exists()) stateFile.delete()
        } catch (_: Exception) {
        }
    }

    private fun encodeProfile(p: PlayerProfile): JSONObject = JSONObject().apply {
        put("displayName", p.displayName)
        put("handle", p.handle)
        put("bio", p.bio)
        put("genderPresentation", p.genderPresentation.name)
        put("avatarPreset", p.avatarPreset.name)
        put("hairStyle", p.hairStyle.name)
        put("clothingColorHex", p.clothingColorHex)
        put("backgroundColorHex", p.backgroundColorHex)
        put("accessory", p.accessory.name)
        put("accentColorHex", p.accentColorHex)
        put("coverTheme", p.coverTheme.name)
        put("onboardingComplete", p.onboardingComplete)
    }

    private fun decodeProfile(obj: JSONObject?): PlayerProfile {
        if (obj == null) return PlayerProfile()
        return PlayerProfile(
            displayName = obj.optString("displayName", "Signal").ifBlank { "Signal" },
            handle = obj.optString("handle", "@signal.ops").ifBlank { "@signal.ops" },
            bio = obj.optString("bio", "Learning digital forensics and evidence corroboration."),
            genderPresentation = enumOrDefault(obj.optString("genderPresentation"), GenderPresentation.PREFER_NOT),
            avatarPreset = enumOrDefault(obj.optString("avatarPreset"), AvatarPreset.OPERATIVE),
            hairStyle = enumOrDefault(obj.optString("hairStyle"), HairStyle.SIDE_SWEPT),
            clothingColorHex = obj.optString("clothingColorHex", "#253B56"),
            backgroundColorHex = obj.optString("backgroundColorHex", "#13263E"),
            accessory = enumOrDefault(obj.optString("accessory"), AvatarAccessory.NONE),
            accentColorHex = obj.optString("accentColorHex", "#39D5E5"),
            coverTheme = enumOrDefault(obj.optString("coverTheme"), CoverTheme.SIGNAL_GRID),
            onboardingComplete = obj.optBoolean("onboardingComplete", false)
        )
    }

    private fun encodeResults(results: Map<String, MissionAttemptResult>): JSONArray = JSONArray().apply {
        results.values.forEach { res ->
            put(JSONObject().apply {
                put("missionId", res.missionId)
                put("totalXpEarned", res.totalXpEarned)
                put("maxPossibleXp", res.maxPossibleXp)
                put("completedAtEpochMs", res.completedAtEpochMs)
                put("playerFindingNote", res.playerFindingNote)
                put("stepResults", encodeStepRecords(res.stepResults))
            })
        }
    }

    private fun decodeResults(arr: JSONArray?): Map<String, MissionAttemptResult> {
        if (arr == null) return emptyMap()
        val map = mutableMapOf<String, MissionAttemptResult>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val missionId = obj.optString("missionId")
            if (missionId.isBlank()) continue
            map[missionId] = MissionAttemptResult(
                missionId = missionId,
                totalXpEarned = obj.optInt("totalXpEarned", 0),
                maxPossibleXp = obj.optInt("maxPossibleXp", 100),
                stepResults = decodeStepRecords(obj.optJSONArray("stepResults")),
                completedAtEpochMs = obj.optLong("completedAtEpochMs", 0L),
                playerFindingNote = obj.optString("playerFindingNote", "")
            )
        }
        return map
    }

    private fun encodeStepRecords(records: List<StepSubmissionRecord>): JSONArray = JSONArray().apply {
        records.forEach { r ->
            put(JSONObject().apply {
                put("stepId", r.stepId)
                put("playerSummary", r.playerSummary)
                put("isCorrect", r.isCorrect)
                put("earnedXp", r.earnedXp)
                put("maxXp", r.maxXp)
                put("hintsUsed", r.hintsUsed)
                put("feedbackText", r.feedbackText)
            })
        }
    }

    private fun decodeStepRecords(arr: JSONArray?): List<StepSubmissionRecord> {
        if (arr == null) return emptyList()
        val list = mutableListOf<StepSubmissionRecord>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                StepSubmissionRecord(
                    stepId = obj.optString("stepId"),
                    playerSummary = obj.optString("playerSummary"),
                    isCorrect = obj.optBoolean("isCorrect", false),
                    earnedXp = obj.optInt("earnedXp", 0),
                    maxXp = obj.optInt("maxXp", 25),
                    hintsUsed = obj.optInt("hintsUsed", 0),
                    feedbackText = obj.optString("feedbackText")
                )
            )
        }
        return list
    }

    private fun encodeJournal(entries: List<JournalEntry>): JSONArray = JSONArray().apply {
        entries.forEach { e ->
            put(JSONObject().apply {
                put("missionId", e.missionId)
                put("missionTitle", e.missionTitle)
                put("channelSlug", e.channelSlug)
                put("xpEarned", e.xpEarned)
                put("findingSummary", e.findingSummary)
                put("timestampLabel", e.timestampLabel)
            })
        }
    }

    private fun decodeJournal(arr: JSONArray?): List<JournalEntry> {
        if (arr == null) return emptyList()
        val list = mutableListOf<JournalEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                JournalEntry(
                    missionId = obj.optString("missionId"),
                    missionTitle = obj.optString("missionTitle"),
                    channelSlug = obj.optString("channelSlug"),
                    xpEarned = obj.optInt("xpEarned", 0),
                    findingSummary = obj.optString("findingSummary"),
                    timestampLabel = obj.optString("timestampLabel")
                )
            )
        }
        return list
    }

    private fun encodeSessions(sessions: Map<String, SavedMissionSession>): JSONArray = JSONArray().apply {
        sessions.values.forEach { s ->
            put(JSONObject().apply {
                put("missionId", s.missionId)
                put("currentStepIndex", s.currentStepIndex)
                put("hintsRevealedForCurrentStep", s.hintsRevealedForCurrentStep)
                put("stepRecords", encodeStepRecords(s.stepRecords))
                put("transcript", JSONArray().apply {
                    s.transcript.forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("isFromWae", m.isFromWae)
                            put("text", m.text)
                            put("tagLabel", m.tagLabel ?: "")
                            put("isHint", m.isHint)
                            put("isPositive", when (m.isPositive) {
                                true -> 1
                                false -> 0
                                null -> -1
                            })
                            put("attachedEvidenceIds", JSONArray(m.attachedEvidenceIds))
                        })
                    }
                })
            })
        }
    }

    private fun decodeSessions(arr: JSONArray?): Map<String, SavedMissionSession> {
        if (arr == null) return emptyMap()
        val map = mutableMapOf<String, SavedMissionSession>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val missionId = obj.optString("missionId")
            if (missionId.isBlank()) continue
            val transcriptArr = obj.optJSONArray("transcript")
            val transcript = mutableListOf<ChatTranscriptMessage>()
            if (transcriptArr != null) {
                for (j in 0 until transcriptArr.length()) {
                    val m = transcriptArr.optJSONObject(j) ?: continue
                    val posFlag = m.optInt("isPositive", -1)
                    transcript.add(
                        ChatTranscriptMessage(
                            id = m.optString("id"),
                            isFromWae = m.optBoolean("isFromWae", true),
                            text = m.optString("text"),
                            tagLabel = m.optString("tagLabel").ifBlank { null },
                            isHint = m.optBoolean("isHint", false),
                            isPositive = when (posFlag) {
                                1 -> true
                                0 -> false
                                else -> null
                            },
                            attachedEvidenceIds = decodeStringList(m.optJSONArray("attachedEvidenceIds"))
                        )
                    )
                }
            }
            map[missionId] = SavedMissionSession(
                missionId = missionId,
                currentStepIndex = obj.optInt("currentStepIndex", 0),
                hintsRevealedForCurrentStep = obj.optInt("hintsRevealedForCurrentStep", 0),
                stepRecords = decodeStepRecords(obj.optJSONArray("stepResults").takeIf { it != null } ?: obj.optJSONArray("stepRecords")),
                transcript = transcript
            )
        }
        return map
    }

    private fun decodeStringSet(arr: JSONArray?): Set<String> =
        decodeStringList(arr).toSet()

    private fun decodeStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i)
            if (v.isNotBlank()) list.add(v)
        }
        return list
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return try {
            enumValueOf<T>(raw)
        } catch (_: Exception) {
            default
        }
    }
}
