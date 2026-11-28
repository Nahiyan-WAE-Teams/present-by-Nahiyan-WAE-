package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EvidenceArtifact
import com.example.model.LineSeverity
import com.example.ui.components.SimulatedEvidenceBadge
import com.example.ui.theme.*

@Composable
fun EvidenceViewerOverlay(
    artifacts: List<EvidenceArtifact>,
    selectedArtifactId: String?,
    onSelectArtifact: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val activeArtifact = remember(artifacts, selectedArtifactId) {
        artifacts.firstOrNull { it.id == selectedArtifactId } ?: artifacts.firstOrNull()
    }
    var searchQuery by remember { mutableStateOf("") }
    var allowSafeCopy by remember { mutableStateOf(false) }
    var copiedFeedback by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("evidence_viewer_overlay"),
        color = VoidNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Signal-Style Minimal Document Viewer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DockSurface)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_evidence_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.cd_close),
                            tint = CoolWhite
                        )
                    }
                    Column {
                        Text("Evidence Viewer", style = MaterialTheme.typography.titleMedium, color = CoolWhite)
                        Text("Read-only synthetic artifacts", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                    }
                }
                SimulatedEvidenceBadge(modifier = Modifier.padding(end = 6.dp))
            }

            // Artifact Pill Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DockSurface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                artifacts.forEach { artifact ->
                    val selected = artifact.id == activeArtifact?.id
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                searchQuery = ""
                                onSelectArtifact(artifact.id)
                            }
                            .testTag("evidence_tab_${artifact.id}"),
                        color = if (selected) SignalCyan.copy(alpha = 0.18f) else DeepSlate,
                        shape = CircleShape
                    ) {
                        Text(
                            text = artifact.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SignalCyan else SlateMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (activeArtifact != null) {
                val filteredLines = remember(activeArtifact, searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    if (q.isBlank()) activeArtifact.lines
                    else activeArtifact.lines.filter {
                        it.content.lowercase().contains(q) ||
                            it.timestamp.lowercase().contains(q) ||
                            it.tag.lowercase().contains(q)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    item {
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeArtifact.artifactType.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SignalCyan
                                    )
                                    Text(
                                        text = activeArtifact.sizeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted
                                    )
                                }
                                Text(
                                    text = activeArtifact.sourceLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CoolWhite
                                )
                                Text(
                                    text = activeArtifact.analystNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            color = DeepSlate,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = SlateDim, modifier = Modifier.size(18.dp))
                                TextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Filter lines, timestamps, IPs…", style = MaterialTheme.typography.bodyMedium, color = SlateDim) },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = CoolWhite,
                                        unfocusedTextColor = CoolWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    itemsIndexed(filteredLines, key = { _, line -> line.id }) { idx, line ->
                        val accentColor = when (line.severity) {
                            LineSeverity.NORMAL -> SlateDim
                            LineSeverity.HIGHLIGHT -> SignalCyan
                            LineSeverity.WARNING -> WarningAmber
                            LineSeverity.CORROBORATED -> VerifiedTeal
                        }
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .fillMaxHeight()
                                        .background(accentColor)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "#${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateDim
                                            )
                                            if (line.timestamp.isNotBlank()) {
                                                Text(
                                                    text = line.timestamp,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SignalCyan
                                                )
                                            }
                                        }
                                        if (line.tag.isNotBlank()) {
                                            Surface(
                                                color = accentColor.copy(alpha = 0.16f),
                                                shape = CircleShape
                                            ) {
                                                Text(
                                                    text = line.tag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (line.severity == LineSeverity.NORMAL) SlateMuted else accentColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = line.content,
                                        style = LocalMonoTextStyle.current,
                                        color = CoolWhite
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Safe Copy (Disabled by default)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CoolWhite
                                    )
                                    Text(
                                        text = if (copiedFeedback) "Simulated sample copied." else "Fictional records only—never execute externally.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (copiedFeedback) VerifiedTeal else SlateMuted
                                    )
                                }
                                if (!allowSafeCopy) {
                                    TextButton(onClick = { allowSafeCopy = true }) {
                                        Text("Unlock", color = SignalCyan)
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = {
                                            val dump = activeArtifact.lines.joinToString("\n") {
                                                "${it.timestamp} [${it.tag}] ${it.content}"
                                            }
                                            clipboard.setText(AnnotatedString("[SIMULATED EVIDENCE - ${activeArtifact.title}]\n$dump"))
                                            copiedFeedback = true
                                        },
                                        shape = CircleShape
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Copy", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
