package com.example.engine

import com.example.model.*

object MissionGrader {

    fun gradeSingleChoice(
        step: MissionStep.SingleChoice,
        selectedIndex: Int,
        hintsUsed: Int
    ): StepSubmissionRecord {
        val isCorrect = selectedIndex == step.correctIndex
        val chosenText = step.options.getOrNull(selectedIndex) ?: "No selection"
        val earned = calculateStepXp(step.xpWeight, isCorrect, hintsUsed)
        val feedback = if (isCorrect) {
            step.explanation
        } else {
            "${step.explanation}\n\nWhy the alternative falls short: ${step.alternativeNote}"
        }
        return StepSubmissionRecord(
            stepId = step.id,
            playerSummary = chosenText,
            isCorrect = isCorrect,
            earnedXp = earned,
            maxXp = step.xpWeight,
            hintsUsed = hintsUsed,
            feedbackText = feedback
        )
    }

    fun gradeMultiSelect(
        step: MissionStep.MultiSelect,
        selectedIndices: Set<Int>,
        hintsUsed: Int
    ): StepSubmissionRecord {
        val isCorrect = selectedIndices == step.correctIndices
        val overlap = selectedIndices.intersect(step.correctIndices).size
        val extraWrong = selectedIndices.subtract(step.correctIndices).size
        val partialRatio = if (step.correctIndices.isEmpty()) 0f else {
            ((overlap - extraWrong * 0.5f).coerceAtLeast(0f)) / step.correctIndices.size.toFloat()
        }
        val summary = selectedIndices.sorted()
            .mapNotNull { step.options.getOrNull(it) }
            .joinToString("\n• ", prefix = "• ")
        val earned = if (isCorrect) {
            calculateStepXp(step.xpWeight, true, hintsUsed)
        } else {
            (step.xpWeight * partialRatio * 0.6f).toInt().coerceAtLeast(if (overlap > 0) 5 else 0)
        }
        return StepSubmissionRecord(
            stepId = step.id,
            playerSummary = summary,
            isCorrect = isCorrect,
            earnedXp = earned,
            maxXp = step.xpWeight,
            hintsUsed = hintsUsed,
            feedbackText = step.explanation
        )
    }

    fun gradeTimelineOrder(
        step: MissionStep.TimelineOrder,
        orderedIds: List<String>,
        hintsUsed: Int
    ): StepSubmissionRecord {
        val isCorrect = orderedIds == step.correctOrderIds
        val matchingPositions = orderedIds.zip(step.correctOrderIds).count { it.first == it.second }
        val ratio = if (step.correctOrderIds.isEmpty()) 0f else {
            matchingPositions.toFloat() / step.correctOrderIds.size.toFloat()
        }
        val itemMap = step.items.associateBy { it.id }
        val summary = orderedIds.mapIndexedNotNull { index, id ->
            itemMap[id]?.let { "${index + 1}. ${it.label}" }
        }.joinToString("\n")
        val earned = if (isCorrect) {
            calculateStepXp(step.xpWeight, true, hintsUsed)
        } else {
            (step.xpWeight * ratio * 0.6f).toInt().coerceAtLeast(4)
        }
        return StepSubmissionRecord(
            stepId = step.id,
            playerSummary = summary,
            isCorrect = isCorrect,
            earnedXp = earned,
            maxXp = step.xpWeight,
            hintsUsed = hintsUsed,
            feedbackText = step.explanation
        )
    }

    fun gradeClassification(
        step: MissionStep.Classification,
        selections: Map<String, EpistemicLabel>,
        hintsUsed: Int
    ): StepSubmissionRecord {
        val total = step.statements.size.coerceAtLeast(1)
        val correctCount = step.statements.count { selections[it.id] == it.expected }
        val isCorrect = correctCount == total
        val summary = step.statements.joinToString("\n") { stmt ->
            val picked = selections[stmt.id]?.label ?: "UNSET"
            "[$picked] ${stmt.statement}"
        }
        val earned = if (isCorrect) {
            calculateStepXp(step.xpWeight, true, hintsUsed)
        } else {
            ((step.xpWeight * (correctCount.toFloat() / total)) * 0.65f).toInt().coerceAtLeast(4)
        }
        val detail = step.statements.joinToString("\n") { stmt ->
            "• ${stmt.expected.label}: ${stmt.rationale}"
        }
        return StepSubmissionRecord(
            stepId = step.id,
            playerSummary = summary,
            isCorrect = isCorrect,
            earnedXp = earned,
            maxXp = step.xpWeight,
            hintsUsed = hintsUsed,
            feedbackText = "${step.explanation}\n\n$detail"
        )
    }

    fun gradeShortFinding(
        step: MissionStep.ShortFinding,
        text: String,
        hintsUsed: Int
    ): StepSubmissionRecord {
        val lower = text.lowercase()
        val matchedGroups = mutableListOf<String>()
        val missedGroups = mutableListOf<String>()
        step.requiredConceptGroups.forEach { (label, keywords) ->
            if (keywords.any { kw -> lower.contains(kw) }) {
                matchedGroups.add(label)
            } else {
                missedGroups.add(label)
            }
        }
        val totalGroups = step.requiredConceptGroups.size.coerceAtLeast(1)
        val isStrong = matchedGroups.size == totalGroups && text.trim().length >= 30
        val ratio = matchedGroups.size.toFloat() / totalGroups.toFloat()
        val earned = if (isStrong) {
            calculateStepXp(step.xpWeight, true, hintsUsed)
        } else {
            (step.xpWeight * ratio * 0.7f).toInt().coerceAtLeast(6)
        }
        val rubricSummary = buildString {
            append(step.explanation)
            append("\n\nRubric check (${matchedGroups.size}/$totalGroups elements):")
            if (matchedGroups.isNotEmpty()) {
                append("\n✓ Covered: ${matchedGroups.joinToString("; ")}")
            }
            if (missedGroups.isNotEmpty()) {
                append("\n△ Missing: ${missedGroups.joinToString("; ")}")
            }
        }
        return StepSubmissionRecord(
            stepId = step.id,
            playerSummary = text.trim(),
            isCorrect = isStrong,
            earnedXp = earned,
            maxXp = step.xpWeight,
            hintsUsed = hintsUsed,
            feedbackText = rubricSummary
        )
    }

    private fun calculateStepXp(maxXp: Int, isCorrect: Boolean, hintsUsed: Int): Int {
        if (!isCorrect) return (maxXp * 0.2f).toInt().coerceAtLeast(3)
        val hintPenalty = (hintsUsed * 3).coerceAtMost(maxXp / 3)
        return (maxXp - hintPenalty).coerceAtLeast(5)
    }
}
