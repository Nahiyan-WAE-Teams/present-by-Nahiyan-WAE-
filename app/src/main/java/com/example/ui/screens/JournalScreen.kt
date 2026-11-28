package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MissionRepository
import com.example.ui.theme.*
import com.example.viewmodel.SignalZeroUiState

@Composable
fun JournalScreen(
    state: SignalZeroUiState,
    onOpenDebrief: (String) -> Unit,
    onContinueMission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(state.profile.accentColorHex, SignalCyan)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text("Field Journal", style = MaterialTheme.typography.titleLarge, color = CoolWhite, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Local forensic findings · ${state.journalEntries.size}/${MissionRepository.missions.size} cases closed",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
        }

        if (state.journalEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(DeepSlate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = SignalCyan, modifier = Modifier.size(30.dp))
                    }
                    Text("No Findings Logged Yet", style = MaterialTheme.typography.titleLarge, color = CoolWhite)
                    Text(
                        text = "Complete an investigation with WAE in any channel to save your verified findings locally here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onContinueMission,
                        colors = ButtonDefaults.buttonColors(containerColor = SignalCyan, contentColor = VoidNavy),
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Start First Case", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp)
            ) {
                items(state.journalEntries, key = { it.missionId }) { entry ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenDebrief(entry.missionId) },
                        color = DeepSlate,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(VerifiedTeal.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = VerifiedTeal, modifier = Modifier.size(16.dp))
                                    }
                                    Text("${entry.channelSlug} · ${entry.missionTitle}", style = MaterialTheme.typography.titleSmall, color = accent)
                                }
                                Text("+${entry.xpEarned} XP", style = MaterialTheme.typography.labelMedium, color = VerifiedTeal)
                            }
                            Text(entry.findingSummary, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry.timestampLabel, style = MaterialTheme.typography.labelSmall, color = SlateDim)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Assessment, contentDescription = null, tint = SignalCyan, modifier = Modifier.size(14.dp))
                                    Text("View Debrief", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
