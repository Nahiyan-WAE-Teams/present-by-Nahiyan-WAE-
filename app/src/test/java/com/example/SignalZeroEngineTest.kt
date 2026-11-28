package com.example

import com.example.data.MissionRepository
import com.example.engine.MissionGrader
import com.example.engine.ProgressionEngine
import com.example.model.EpistemicLabel
import com.example.model.MissionAttemptResult
import com.example.model.MissionStep
import org.junit.Assert.*
import org.junit.Test

class SignalZeroEngineTest {

    @Test
    fun allFiveMissionsPresentWithSimulatedEvidence() {
        assertEquals(5, MissionRepository.missions.size)
        assertEquals(7, MissionRepository.channels.size)
        MissionRepository.missions.forEach { mission ->
            assertTrue("Mission ${mission.id} must have evidence", mission.evidence.isNotEmpty())
            assertTrue("Mission ${mission.id} must have steps", mission.steps.size >= 4)
            mission.evidence.forEach { ev ->
                assertTrue("Evidence ${ev.id} must be marked simulated", ev.simulated)
            }
        }
    }

    @Test
    fun missionOneDeterministicGradingAwardsFullXpWhenCorrect() {
        val m1 = MissionRepository.missionById("mission_01_clock")!!
        val s1 = m1.steps[0] as MissionStep.SingleChoice
        val s2 = m1.steps[1] as MissionStep.MultiSelect
        val s3 = m1.steps[2] as MissionStep.TimelineOrder
        val s4 = m1.steps[3] as MissionStep.Classification

        val r1 = MissionGrader.gradeSingleChoice(s1, s1.correctIndex, hintsUsed = 0)
        val r2 = MissionGrader.gradeMultiSelect(s2, s2.correctIndices, hintsUsed = 0)
        val r3 = MissionGrader.gradeTimelineOrder(s3, s3.correctOrderIds, hintsUsed = 0)
        val r4 = MissionGrader.gradeClassification(
            s4,
            s4.statements.associate { it.id to it.expected },
            hintsUsed = 0
        )

        assertTrue(r1.isCorrect && r2.isCorrect && r3.isCorrect && r4.isCorrect)
        val total = r1.earnedXp + r2.earnedXp + r3.earnedXp + r4.earnedXp
        assertEquals(100, total)
    }

    @Test
    fun hintsReduceXpSlightlyWithoutBlockingCompletion() {
        val m1 = MissionRepository.missionById("mission_01_clock")!!
        val s1 = m1.steps[0] as MissionStep.SingleChoice
        val withHint = MissionGrader.gradeSingleChoice(s1, s1.correctIndex, hintsUsed = 1)
        assertTrue(withHint.isCorrect)
        assertTrue(withHint.earnedXp in 5 until s1.xpWeight)
    }

    @Test
    fun shortFindingRubricEvaluatesAllConceptGroups() {
        val m4 = MissionRepository.missionById("mission_04_convenient")!!
        val s4 = m4.steps[3] as MissionStep.ShortFinding
        val strong = MissionGrader.gradeShortFinding(s4, s4.sampleStrongFinding, hintsUsed = 0)
        assertTrue(strong.isCorrect)
        assertEquals(s4.xpWeight, strong.earnedXp)

        val weak = MissionGrader.gradeShortFinding(s4, "Something happened on the server", hintsUsed = 0)
        assertFalse(weak.isCorrect)
        assertTrue(weak.earnedXp < s4.xpWeight)
    }

    @Test
    fun progressionEngineUnlocksRanksAndBadges() {
        val results = mapOf(
            "mission_01_clock" to MissionAttemptResult("mission_01_clock", 100, 100, emptyList(), 1L),
            "mission_02_beacon" to MissionAttemptResult("mission_02_beacon", 100, 100, emptyList(), 2L),
            "mission_03_parent" to MissionAttemptResult("mission_03_parent", 100, 100, emptyList(), 3L),
            "mission_04_convenient" to MissionAttemptResult("mission_04_convenient", 100, 100, emptyList(), 4L)
        )
        val xp = ProgressionEngine.calculateTotalXp(results)
        assertEquals(400, xp)
        val rank = ProgressionEngine.rankForXp(xp)
        assertEquals(5, rank.level)
        assertEquals("Threat Hunter", rank.title)
        val badges = ProgressionEngine.computeEarnedBadges(results, emptySet())
        assertTrue(badges.contains("badge_first_signal"))
        assertTrue(badges.contains("badge_evidence_first"))
    }
}
