package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.engine.RankInfo
import com.example.model.MissionAttemptResult
import com.example.ui.components.WaeSignalAvatar
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebriefScreen(
    missionId: String,
    attempt: MissionAttemptResult?,
    totalXp: Int,
    rankInfo: RankInfo,
    earnedBadges: Set<String>,
    onBack: () -> Unit,
    onReviewEvidence: (missionId: String) -> Unit,
    onNextMission: () -> Unit
) {
    val mission = MissionRepository.missionById(missionId) ?: return
    val reduceMotion = LocalReduceMotion.current
    val earnedXpTarget = attempt?.totalXpEarned ?: 0
    val maxXp = attempt?.maxPossibleXp ?: mission.steps.sumOf { it.xpWeight }

    val animatedXp = remember(earnedXpTarget) { Animatable(if (reduceMotion) earnedXpTarget.toFloat() else 0f) }
    LaunchedEffect(earnedXpTarget, reduceMotion) {
        if (reduceMotion) {
            animatedXp.snapTo(earnedXpTarget.toFloat())
        } else {
            animatedXp.animateTo(
                targetValue = earnedXpTarget.toFloat(),
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
        }
    }

    val badge = MissionRepository.badges.firstOrNull { it.id == mission.badgeId }
    val hasBadge = badge != null && earnedBadges.contains(badge.id)

    Scaffold(
        containerColor = VoidNavy,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Mission Debrief", color = CoolWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = CoolWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VoidNavy)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                Surface(
                    color = DeepSlate,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.linearGradient(
                                colors = listOf(DeepSlate, VerifiedTealDim.copy(alpha = 0.36f))
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WaeSignalAvatar(size = 46.dp, showPulse = false)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("CASE DEBRIEF · CLOSED", style = MaterialTheme.typography.labelSmall, color = VerifiedTeal)
                                    Text(mission.title, style = MaterialTheme.typography.titleLarge, color = CoolWhite)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${animatedXp.value.toInt()} XP",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SignalCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "of $maxXp XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted
                                    )
                                }
                            }
                            Text(mission.coreLesson, style = MaterialTheme.typography.bodyMedium, color = CoolWhite)
                            HorizontalDivider(thickness = 0.5.dp, color = SubtleDivider)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total XP: $totalXp", style = MaterialTheme.typography.labelMedium, color = SignalCyan)
                                Text("LV.${rankInfo.level} · ${rankInfo.title}", style = MaterialTheme.typography.labelMedium, color = VerifiedTeal)
                            }
                        }
                    }
                }
            }

            if (hasBadge && badge != null) {
                item {
                    Surface(
                        color = DeepSlate,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SignalViolet.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SignalViolet)
                            }
                            Column {
                                Text("BADGE EARNED · ${badge.title.uppercase()}", style = MaterialTheme.typography.labelSmall, color = SignalViolet)
                                Text(badge.description, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                            }
                        }
                    }
                }
            }

            item {
                EpistemicBreakdownCard("OBSERVED FACTS", VerifiedTeal, mission.observedFacts)
            }
            item {
                EpistemicBreakdownCard("CORROBORATED FACTS", SignalCyan, mission.corroboratedFacts)
            }
            item {
                EpistemicBreakdownCard("INFERENCES", SignalViolet, mission.inferences)
            }
            item {
                EpistemicBreakdownCard("UNKNOWN / UNPROVEN", WarningAmber, mission.unknowns)
            }

            if (attempt != null && attempt.stepResults.isNotEmpty()) {
                item {
                    Text(
                        text = "REASONING REVIEW",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                itemsIndexed(attempt.stepResults) { idx, rec ->
                    val statusTint = if (rec.isCorrect) VerifiedTeal else WarningAmber
                    Surface(
                        color = DeepSlate,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .background(statusTint)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Task ${idx + 1} · ${if (rec.isCorrect) "Supported" else "Reviewed"}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = statusTint
                                    )
                                    Text("+${rec.earnedXp}/${rec.maxXp} XP", style = MaterialTheme.typography.labelMedium, color = SignalCyan)
                                }
                                Text(rec.feedbackText, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onReviewEvidence(mission.id) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, SignalCyan)
                    ) {
                        Text("Review Evidence", color = SignalCyan)
                    }
                    Button(
                        onClick = onNextMission,
                        modifier = Modifier.weight(1f).height(50.dp).testTag("debrief_next_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SignalCyan, contentColor = VoidNavy)
                    ) {
                        Text("Next Mission", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun EpistemicBreakdownCard(
    title: String,
    accent: Color,
    items: List<String>
) {
    Surface(
        color = DeepSlate,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = accent)
                items.forEach { line ->
                    Text("• $line", style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                }
            }
        }
    }
}
