package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelConversationScreen(
    channelId: String,
    profile: PlayerProfile,
    session: SavedMissionSession?,
    isWaeTyping: Boolean,
    onBack: () -> Unit,
    onOpenWaeProfile: () -> Unit,
    onOpenPlayerProfile: () -> Unit,
    onOpenEvidence: (missionId: String, artifactId: String) -> Unit,
    onRequestHint: (missionId: String) -> Unit,
    onSubmitSingleChoice: (missionId: String, selectedIndex: Int) -> Unit,
    onSubmitMultiSelect: (missionId: String, selectedIndices: Set<Int>) -> Unit,
    onSubmitTimelineOrder: (missionId: String, orderedIds: List<String>) -> Unit,
    onSubmitClassification: (missionId: String, selections: Map<String, EpistemicLabel>) -> Unit,
    onSubmitShortFinding: (missionId: String, text: String) -> Unit,
    onOpenDebrief: (missionId: String) -> Unit,
    onRestartMission: (missionId: String) -> Unit
) {
    val channel = MissionRepository.channelById(channelId)
    val mission = MissionRepository.missionForChannel(channelId)
    if (channel == null || mission == null || session == null) {
        Box(modifier = Modifier.fillMaxSize().background(VoidNavy), contentAlignment = Alignment.Center) {
            Text("Channel unavailable", color = CoolWhite)
        }
        return
    }

    var showVisualizer by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(session.transcript.size, isWaeTyping) {
        val target = session.transcript.size + (if (isWaeTyping) 1 else 0)
        if (target > 0) {
            listState.animateScrollToItem(target)
        }
    }

    val currentStep = mission.steps.getOrNull(session.currentStepIndex)
    val totalSteps = mission.steps.size.coerceAtLeast(1)
    val completedSteps = session.currentStepIndex.coerceAtMost(totalSteps)
    val playerAccent = parseHexColor(profile.accentColorHex, SignalCyan)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatWallpaper)
            .imePadding()
    ) {
        // Authentic Signal Conversation Header
        Surface(
            color = DockSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(id = R.string.cd_back),
                                tint = CoolWhite
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenWaeProfile)
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                                .testTag("chat_wae_profile_trigger")
                        ) {
                            WaeSignalAvatar(size = 38.dp, showPulse = false)
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = channel.slug,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CoolWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = SignalCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (isWaeTyping) "WAE is typing…" else "WAE · ${mission.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isWaeTyping) SignalCyan else SlateMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = SignalCyan,
                                    contentColor = VoidNavy
                                ) {
                                    Text("${mission.evidence.size}")
                                }
                            },
                            modifier = Modifier.padding(end = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    mission.evidence.firstOrNull()?.let { onOpenEvidence(mission.id, it.id) }
                                },
                                modifier = Modifier.testTag("top_evidence_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = "Open simulated evidence",
                                    tint = CoolWhite
                                )
                            }
                        }

                        IconButton(onClick = { showVisualizer = !showVisualizer }) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Toggle telemetry visualizer",
                                tint = if (showVisualizer) SignalCyan else CoolWhite
                            )
                        }

                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Conversation options",
                                    tint = CoolWhite
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = ElevatedSlate
                            ) {
                                DropdownMenuItem(
                                    text = { Text("WAE Contact Info", color = CoolWhite) },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = SignalCyan) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenWaeProfile()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Restart Case", color = CoolWhite) },
                                    leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = WarningAmber) },
                                    modifier = Modifier.testTag("restart_mission_button"),
                                    onClick = {
                                        menuExpanded = false
                                        onRestartMission(mission.id)
                                    }
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { completedSteps.toFloat() / totalSteps },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = if (currentStep == null) VerifiedTeal else SignalCyan,
                    trackColor = SubtleDivider
                )
            }
        }

        // Collapsible Telemetry Scope Drawer
        AnimatedVisibility(visible = showVisualizer) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DockSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                MissionSignatureVisualCard(
                    animationType = mission.animationType,
                    missionTitle = mission.title,
                    currentStepIndex = session.currentStepIndex
                )
            }
        }

        // Clean Signal Chat Canvas
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 14.dp)
        ) {
            // Signature Signal Contact & Safety Intro Header inside the stream
            item(key = "signal_thread_intro") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WaeSignalAvatar(size = 56.dp, showPulse = false)
                    Text(
                        text = "${channel.slug} · ${mission.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = CoolWhite,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = DeepSlate,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = SignalCyan, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Simulated local investigation · ${mission.topic}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            itemsIndexed(session.transcript, key = { _, m -> m.id }) { idx, msg ->
                val prevSameSender = idx > 0 && session.transcript[idx - 1].isFromWae == msg.isFromWae
                val nextSameSender = idx < session.transcript.lastIndex && session.transcript[idx + 1].isFromWae == msg.isFromWae
                SignalBubbleItem(
                    message = msg,
                    mission = mission,
                    playerAccent = playerAccent,
                    showSenderHeader = !prevSameSender,
                    showAvatarTail = !nextSameSender,
                    timeLabel = "10:${(40 + idx * 2).coerceAtMost(59)}",
                    onOpenWaeProfile = onOpenWaeProfile,
                    onOpenEvidence = { artifactId -> onOpenEvidence(mission.id, artifactId) }
                )
            }

            if (isWaeTyping) {
                item(key = "wae_typing_bubble") {
                    WaeTypingBubble(modifier = Modifier.padding(top = 6.dp))
                }
            }
        }

        // Signature Signal Bottom Composer Bar
        Surface(
            color = ChatWallpaper,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                if (currentStep == null && !isWaeTyping) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onOpenDebrief(mission.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_debrief_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedTeal, contentColor = VoidNavy)
                        ) {
                            Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("View Mission Debrief", fontWeight = FontWeight.Bold)
                        }
                        FilledTonalIconButton(
                            onClick = { onRestartMission(mission.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Replay case", tint = SignalCyan)
                        }
                    }
                } else if (currentStep != null && !isWaeTyping) {
                    // Sleek floating quick-reply pills for SingleChoice
                    if (currentStep is MissionStep.SingleChoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentStep.options.forEachIndexed { idx, option ->
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onSubmitSingleChoice(mission.id, idx) }
                                        .testTag("quick_reply_$idx"),
                                    color = DeepSlate,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, GlassBorder)
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoolWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .widthIn(max = 230.dp)
                                            .padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Signal Android Compose Row (+ | [Signal message ... Lightbulb] | Send)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                mission.evidence.firstOrNull()?.let { onOpenEvidence(mission.id, it.id) }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DeepSlate)
                                .testTag("composer_evidence_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Inspect evidence", tint = CoolWhite)
                        }

                        val remainingHints = (currentStep.hints.size - session.hintsRevealedForCurrentStep).coerceAtLeast(0)

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp)
                                .clip(CircleShape)
                                .clickable { showTaskSheet = true }
                                .testTag("composer_open_button"),
                            color = DeepSlate,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Signal message · Task ${completedSteps + 1}/$totalSteps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                BadgedBox(
                                    badge = {
                                        if (remainingHints > 0) {
                                            Badge(containerColor = WarningAmber, contentColor = VoidNavy) {
                                                Text("$remainingHints")
                                            }
                                        }
                                    }
                                ) {
                                    IconButton(
                                        onClick = { onRequestHint(mission.id) },
                                        enabled = remainingHints > 0,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("hint_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = "Request hint",
                                            tint = if (remainingHints > 0) WarningAmber else SlateDim,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SignalCyan)
                                .clickable { showTaskSheet = true }
                                .testTag("composer_send_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Open response panel",
                                tint = VoidNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTaskSheet && currentStep != null) {
        ModalBottomSheet(
            onDismissRequest = { showTaskSheet = false },
            containerColor = DeepSlate,
            contentColor = CoolWhite
        ) {
            InteractiveStepSheetContent(
                step = currentStep,
                stepNumber = completedSteps + 1,
                totalSteps = totalSteps,
                playerAccent = playerAccent,
                onSubmitSingleChoice = { idx ->
                    showTaskSheet = false
                    onSubmitSingleChoice(mission.id, idx)
                },
                onSubmitMultiSelect = { set ->
                    showTaskSheet = false
                    onSubmitMultiSelect(mission.id, set)
                },
                onSubmitTimelineOrder = { ids ->
                    showTaskSheet = false
                    onSubmitTimelineOrder(mission.id, ids)
                },
                onSubmitClassification = { map ->
                    showTaskSheet = false
                    onSubmitClassification(mission.id, map)
                },
                onSubmitShortFinding = { txt ->
                    showTaskSheet = false
                    onSubmitShortFinding(mission.id, txt)
                }
            )
        }
    }
}

@Composable
private fun SignalBubbleItem(
    message: ChatTranscriptMessage,
    mission: MissionData,
    playerAccent: Color,
    showSenderHeader: Boolean,
    showAvatarTail: Boolean,
    timeLabel: String,
    onOpenWaeProfile: () -> Unit,
    onOpenEvidence: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current

    val content: @Composable () -> Unit = {
        if (message.isFromWae) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (showSenderHeader) 8.dp else 1.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Bottom
            ) {
                if (showAvatarTail) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenWaeProfile)
                    ) {
                        WaeSignalAvatar(size = 28.dp, showPulse = false)
                    }
                } else {
                    Spacer(Modifier.width(28.dp))
                }
                Spacer(Modifier.width(8.dp))

                val bubbleShape = RoundedCornerShape(
                    topStart = if (showSenderHeader) 18.dp else 5.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = if (showAvatarTail) 5.dp else 5.dp
                )
                val bgColor = when {
                    message.isHint -> WarningAmberDim.copy(alpha = 0.55f)
                    message.isPositive == true -> VerifiedTealDim.copy(alpha = 0.50f)
                    else -> IncomingBubble
                }

                Surface(
                    color = bgColor,
                    shape = bubbleShape,
                    modifier = Modifier.widthIn(max = 310.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (message.tagLabel != null) {
                            Text(
                                text = message.tagLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    message.isHint -> WarningAmber
                                    message.isPositive == true -> VerifiedTeal
                                    else -> SignalCyan
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolWhite
                        )

                        if (message.attachedEvidenceIds.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                message.attachedEvidenceIds.forEach { evId ->
                                    val artifact = mission.evidence.firstOrNull { it.id == evId } ?: return@forEach
                                    val ext = artifact.title.substringAfterLast('.', "DAT").uppercase()
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenEvidence(artifact.id) }
                                            .testTag("evidence_card_${artifact.id}"),
                                        color = VoidNavy.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(SignalCyan.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = ext.take(4),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SignalCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = artifact.title,
                                                    style = LocalMonoTextStyle.current,
                                                    color = CoolWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${artifact.sizeLabel} · SIMULATED",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SlateMuted
                                                )
                                            }
                                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Open evidence", tint = SlateMuted, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = SlateDim)
                        }
                    }
                }
            }
        } else {
            // Signal Outgoing Bubble: Right-aligned, clean rich color, inline time + double check, zero redundant avatar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (showSenderHeader) 8.dp else 1.dp),
                horizontalArrangement = Arrangement.End
            ) {
                val bubbleShape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = if (showSenderHeader) 18.dp else 5.dp,
                    bottomEnd = if (showAvatarTail) 5.dp else 5.dp,
                    bottomStart = 18.dp
                )
                Box(
                    modifier = Modifier
                        .widthIn(max = 295.dp)
                        .clip(bubbleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    OutgoingBubbleStart,
                                    OutgoingBubbleEnd.copy(alpha = 0.9f)
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolWhite
                        )
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            message.tagLabel?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = playerAccent)
                            }
                            Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = CoolWhite.copy(alpha = 0.7f))
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = "Read",
                                tint = CoolWhite.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (reduceMotion) {
        content()
    } else {
        var shown by remember(message.id) { mutableStateOf(false) }
        LaunchedEffect(message.id) { shown = true }
        AnimatedVisibility(
            visible = shown,
            enter = fadeIn() + slideInVertically { it / 6 }
        ) {
            content()
        }
    }
}

@Composable
private fun InteractiveStepSheetContent(
    step: MissionStep,
    stepNumber: Int,
    totalSteps: Int,
    playerAccent: Color,
    onSubmitSingleChoice: (Int) -> Unit,
    onSubmitMultiSelect: (Set<Int>) -> Unit,
    onSubmitTimelineOrder: (List<String>) -> Unit,
    onSubmitClassification: (Map<String, EpistemicLabel>) -> Unit,
    onSubmitShortFinding: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("TASK $stepNumber OF $totalSteps", style = MaterialTheme.typography.labelSmall, color = SignalCyan)
        Text(step.instruction, style = MaterialTheme.typography.titleMedium, color = CoolWhite)

        when (step) {
            is MissionStep.SingleChoice -> {
                var selected by remember(step.id) { mutableStateOf<Int?>(null) }
                step.options.forEachIndexed { idx, opt ->
                    val active = selected == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = idx }
                            .testTag("option_single_$idx"),
                        color = if (active) playerAccent.copy(alpha = 0.18f) else ElevatedSlate,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = active,
                                onClick = { selected = idx },
                                colors = RadioButtonDefaults.colors(selectedColor = playerAccent)
                            )
                            Text(opt, style = MaterialTheme.typography.bodyMedium, color = CoolWhite)
                        }
                    }
                }
                Button(
                    onClick = { selected?.let(onSubmitSingleChoice) },
                    enabled = selected != null,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_step_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = playerAccent, contentColor = VoidNavy)
                ) {
                    Text("Send Response", fontWeight = FontWeight.Bold)
                }
            }

            is MissionStep.MultiSelect -> {
                var selectedSet by remember(step.id) { mutableStateOf(emptySet<Int>()) }
                step.options.forEachIndexed { idx, opt ->
                    val active = selectedSet.contains(idx)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedSet = if (active) selectedSet - idx else selectedSet + idx
                            }
                            .testTag("option_multi_$idx"),
                        color = if (active) playerAccent.copy(alpha = 0.18f) else ElevatedSlate,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = active,
                                onCheckedChange = {
                                    selectedSet = if (active) selectedSet - idx else selectedSet + idx
                                },
                                colors = CheckboxDefaults.colors(checkedColor = playerAccent, checkmarkColor = VoidNavy)
                            )
                            Text(opt, style = MaterialTheme.typography.bodyMedium, color = CoolWhite)
                        }
                    }
                }
                Button(
                    onClick = { onSubmitMultiSelect(selectedSet) },
                    enabled = selectedSet.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_step_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = playerAccent, contentColor = VoidNavy)
                ) {
                    Text("Send Selection (${selectedSet.size})", fontWeight = FontWeight.Bold)
                }
            }

            is MissionStep.TimelineOrder -> {
                var orderedIds by remember(step.id) { mutableStateOf(step.items.map { it.id }) }
                val itemMap = remember(step.id) { step.items.associateBy { it.id } }
                orderedIds.forEachIndexed { index, id ->
                    val item = itemMap[id] ?: return@forEachIndexed
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = playerAccent.copy(alpha = 0.2f), shape = CircleShape) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = playerAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.label, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                                Text(item.sourceHint, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            }
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val m = orderedIds.toMutableList()
                                        val tmp = m[index - 1]; m[index - 1] = m[index]; m[index] = tmp
                                        orderedIds = m
                                    }
                                },
                                enabled = index > 0,
                                modifier = Modifier.testTag("timeline_up_$index")
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up", tint = if (index > 0) SignalCyan else SlateDim)
                            }
                            IconButton(
                                onClick = {
                                    if (index < orderedIds.lastIndex) {
                                        val m = orderedIds.toMutableList()
                                        val tmp = m[index + 1]; m[index + 1] = m[index]; m[index] = tmp
                                        orderedIds = m
                                    }
                                },
                                enabled = index < orderedIds.lastIndex,
                                modifier = Modifier.testTag("timeline_down_$index")
                            ) {
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down", tint = if (index < orderedIds.lastIndex) SignalCyan else SlateDim)
                            }
                        }
                    }
                }
                Button(
                    onClick = { onSubmitTimelineOrder(orderedIds) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_step_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = playerAccent, contentColor = VoidNavy)
                ) {
                    Text("Send Timeline Sequence", fontWeight = FontWeight.Bold)
                }
            }

            is MissionStep.Classification -> {
                var selections by remember(step.id) { mutableStateOf<Map<String, EpistemicLabel>>(emptyMap()) }
                step.statements.forEach { stmt ->
                    val picked = selections[stmt.id]
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(stmt.statement, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EpistemicLabel.entries.forEach { label ->
                                    val isPicked = picked == label
                                    val tint = when (label) {
                                        EpistemicLabel.FACT -> VerifiedTeal
                                        EpistemicLabel.INFERENCE -> SignalCyan
                                        EpistemicLabel.UNKNOWN -> WarningAmber
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selections = selections + (stmt.id to label) }
                                            .minimumInteractiveComponentSize()
                                            .testTag("classify_${stmt.id}_${label.name}"),
                                        color = if (isPicked) tint.copy(alpha = 0.24f) else VoidNavy,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(label.label, style = MaterialTheme.typography.labelSmall, color = if (isPicked) tint else SlateMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = { onSubmitClassification(selections) },
                    enabled = selections.size == step.statements.size,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_step_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = playerAccent, contentColor = VoidNavy)
                ) {
                    Text("Send Classifications", fontWeight = FontWeight.Bold)
                }
            }

            is MissionStep.ShortFinding -> {
                var text by remember(step.id) { mutableStateOf("") }
                step.quickStarters.forEachIndexed { idx, starter ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { text = starter },
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Starter ${idx + 1}: $starter",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 320) text = it },
                    placeholder = { Text(step.placeholder, color = SlateDim) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("short_finding_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = { onSubmitShortFinding(text) },
                    enabled = text.trim().length >= 12,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_step_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = playerAccent, contentColor = VoidNavy)
                ) {
                    Text("Send Finding", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
