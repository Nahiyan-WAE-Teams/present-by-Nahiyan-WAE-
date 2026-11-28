package com.example.engine

import com.example.data.MissionRepository
import com.example.model.MissionAttemptResult

data class RankInfo(
    val level: Int,
    val title: String,
    val minXp: Int,
    val nextLevelXp: Int
)

data class SkillMetrics(
    val fundamentals: Float,
    val network: Float,
    val endpoint: Float,
    val detection: Float,
    val corroboration: Float
)

object ProgressionEngine {

    private val ranks = listOf(
        1 to "Signal Listener" to 0,
        2 to "Evidence Scout" to 90,
        3 to "Packet Analyst" to 180,
        4 to "Endpoint Investigator" to 280,
        5 to "Threat Hunter" to 380,
        6 to "Detection Engineer" to 460,
        7 to "Purple Operator" to 550
    )

    fun calculateTotalXp(results: Map<String, MissionAttemptResult>): Int {
        return results.values.sumOf { it.totalXpEarned }
    }

    fun rankForXp(xp: Int): RankInfo {
        var currentIndex = 0
        for (i in ranks.indices) {
            if (xp >= ranks[i].second) currentIndex = i
        }
        val (pair, minXp) = ranks[currentIndex]
        val nextXp = if (currentIndex + 1 < ranks.size) ranks[currentIndex + 1].second else minXp + 100
        return RankInfo(
            level = pair.first,
            title = pair.second,
            minXp = minXp,
            nextLevelXp = nextXp
        )
    }

    fun computeEarnedBadges(
        results: Map<String, MissionAttemptResult>,
        inspectedEvidenceIds: Set<String>
    ): Set<String> {
        val earned = mutableSetOf<String>()
        if (results.isNotEmpty()) {
            earned.add("badge_first_signal")
        }
        results.keys.forEach { missionId ->
            MissionRepository.missionById(missionId)?.badgeId?.let { badgeId ->
                earned.add(badgeId)
            }
        }
        val totalXp = calculateTotalXp(results)
        if (inspectedEvidenceIds.size >= 8 || totalXp >= 350) {
            earned.add("badge_evidence_first")
        }
        return earned
    }

    fun computeSkills(results: Map<String, MissionAttemptResult>): SkillMetrics {
        fun ratioFor(missionId: String): Float {
            val res = results[missionId] ?: return 0.08f
            if (res.maxPossibleXp <= 0) return 0.1f
            return (res.totalXpEarned.toFloat() / res.maxPossibleXp.toFloat()).coerceIn(0.15f, 1f)
        }
        return SkillMetrics(
            fundamentals = ratioFor("mission_01_clock"),
            network = ratioFor("mission_02_beacon"),
            endpoint = ratioFor("mission_03_parent"),
            detection = ratioFor("mission_05_detection"),
            corroboration = ratioFor("mission_04_convenient")
        )
    }
}
