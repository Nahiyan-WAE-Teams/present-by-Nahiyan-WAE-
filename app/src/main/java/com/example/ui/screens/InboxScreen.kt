package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.model.Channel
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.PlayerCustomAvatar
import com.example.ui.components.WaeSignalAvatar
import com.example.ui.theme.*
import com.example.viewmodel.SignalZeroUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    state: SignalZeroUiState,
    onOpenChannel: (Channel) -> Unit,
    onContinueMission: () -> Unit,
    onOpenWaeProfile: () -> Unit,
    onOpenPlayerProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onDismissLockedSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedMissions = state.missionResults.keys
    var searchExpanded by remember { mutableStateOf(false) }

    val filteredChannels = remember(state.searchQuery, state.selectedInboxFilter, completedMissions, state.activeSessions) {
        val q = state.searchQuery.trim().lowercase()
        MissionRepository.channels.filter { ch ->
            val mission = MissionRepository.missionForChannel(ch.id)
            val isDone = mission != null && completedMissions.contains(mission.id)
            val isActive = mission != null && state.activeSessions.containsKey(mission.id) && !isDone
            val matchesFilter = when (state.selectedInboxFilter) {
                "UNREAD" -> !ch.isLocked && !isDone
                "ACTIVE" -> isActive
                "CLOSED" -> isDone
                else -> true
            }
            val matchesQuery = q.isBlank() ||
                ch.slug.lowercase().contains(q) ||
                ch.title.lowercase().contains(q) ||
                ch.subtitle.lowercase().contains(q) ||
                ch.latestPreview.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val nextMission = remember(completedMissions) {
        MissionRepository.missions.firstOrNull { !completedMissions.contains(it.id) }
            ?: MissionRepository.missions.first()
    }
    val nextMissionChannel = remember(nextMission) {
        MissionRepository.channelById(nextMission.channelId)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Signal-Style Minimal Top Bar
            Surface(
                color = VoidNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (searchExpanded || state.searchQuery.isNotEmpty()) {
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = {
                                    searchExpanded = false
                                    onSearchChange("")
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Close search",
                                        tint = CoolWhite
                                    )
                                }
                                TextField(
                                    value = state.searchQuery,
                                    onValueChange = onSearchChange,
                                    placeholder = {
                                        Text("Search", style = MaterialTheme.typography.bodyLarge, color = SlateDim)
                                    },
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
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = SlateMuted)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenPlayerProfile)
                                    .testTag("inbox_player_avatar")
                            ) {
                                PlayerCustomAvatar(profile = state.profile, size = 34.dp)
                            }
                            Text(
                                text = "Signal Zero",
                                style = MaterialTheme.typography.titleLarge,
                                color = CoolWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(onClick = { searchExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search channels",
                                    tint = CoolWhite
                                )
                            }
                            IconButton(
                                onClick = onOpenWaeProfile,
                                modifier = Modifier.testTag("inbox_wae_profile_trigger")
                            ) {
                                WaeSignalAvatar(size = 26.dp, showPulse = false)
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(id = R.string.cd_settings),
                                    tint = CoolWhite
                                )
                            }
                        }
                    }
                }
            }

            // Signal Filter Pills Strip
            val filters = listOf("ALL" to "All", "UNREAD" to "Unread", "ACTIVE" to "Active", "CLOSED" to "Closed")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label) ->
                    val selected = state.selectedInboxFilter == key
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onFilterChange(key) },
                        color = if (selected) SignalCyan.copy(alpha = 0.18f) else DeepSlate,
                        shape = CircleShape
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) SignalCyan else SlateMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 6.dp, bottom = 92.dp)
            ) {
                // Signal Pinned Thread Section (shown on All without active search)
                if (state.selectedInboxFilter == "ALL" && state.searchQuery.isBlank() && nextMissionChannel != null) {
                    item(key = "pinned_header") {
                        Text(
                            text = "Pinned",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    item(key = "pinned_case_row") {
                        val isDone = completedMissions.contains(nextMission.id)
                        val session = state.activeSessions[nextMission.id]
                        val preview = session?.transcript?.lastOrNull()?.let { msg ->
                            if (msg.isFromWae) "WAE: ${msg.text}" else "You: ${msg.text}"
                        } ?: "WAE: ${nextMission.waeIntroSignal}"

                        SignalThreadRow(
                            channel = nextMissionChannel,
                            titleOverride = "${nextMissionChannel.slug} · ${nextMission.title}",
                            previewLine = preview,
                            timeLabel = if (session != null) "Active" else "Now",
                            unreadCount = if (isDone) 0 else if (session != null) 1 else nextMission.evidence.size.coerceAtMost(3),
                            isCompleted = isDone,
                            isPinned = true,
                            onClick = onContinueMission,
                            testTag = "continue_investigation_button"
                        )
                    }
                    item(key = "chats_header") {
                        Text(
                            text = "Channels",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp)
                        )
                    }
                }

                if (filteredChannels.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = SlateDim, modifier = Modifier.size(36.dp))
                            Text("No conversations", style = MaterialTheme.typography.titleMedium, color = CoolWhite)
                            Text("Try another filter or clear your search.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                    }
                } else {
                    items(filteredChannels, key = { it.id }) { channel ->
                        val mission = MissionRepository.missionForChannel(channel.id)
                        val isDone = mission != null && completedMissions.contains(mission.id)
                        val session = mission?.let { state.activeSessions[it.id] }
                        val lastTranscriptText = session?.transcript?.lastOrNull()?.let { msg ->
                            if (msg.isFromWae) "WAE: ${msg.text}" else "You: ${msg.text}"
                        } ?: if (channel.isLocked) channel.latestPreview else "WAE: ${mission?.waeIntroSignal ?: channel.latestPreview}"

                        val unreadCount = when {
                            channel.isLocked -> 0
                            isDone -> 0
                            session != null -> 1
                            else -> mission?.evidence?.size?.coerceAtMost(3) ?: 1
                        }

                        val timeLabel = when {
                            channel.isLocked -> "Pack 02"
                            isDone -> "Closed"
                            session != null -> "Active"
                            else -> "New"
                        }

                        SignalThreadRow(
                            channel = channel,
                            titleOverride = channel.slug,
                            previewLine = lastTranscriptText,
                            timeLabel = timeLabel,
                            unreadCount = unreadCount,
                            isCompleted = isDone,
                            isPinned = false,
                            onClick = { onOpenChannel(channel) },
                            testTag = "channel_row_${channel.id}"
                        )
                    }
                }
            }
        }

        // Signature Signal Bottom-Right Squircle Compose FAB
        FloatingActionButton(
            onClick = onContinueMission,
            shape = RoundedCornerShape(16.dp),
            containerColor = SignalCyan,
            contentColor = VoidNavy,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("new_signal_action")
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Jump to active case"
            )
        }
    }

    state.lockedChannelSheet?.let { locked ->
        ModalBottomSheet(
            onDismissRequest = onDismissLockedSheet,
            containerColor = DeepSlate,
            contentColor = CoolWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ChannelEmblem(iconType = locked.iconType, isLocked = true, modifier = Modifier.size(52.dp))
                    Column {
                        Text(locked.slug, style = MaterialTheme.typography.labelMedium, color = SignalViolet)
                        Text(locked.title, style = MaterialTheme.typography.titleLarge, color = CoolWhite)
                    }
                }
                Text(locked.lockReason, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                Text("Topics: ${locked.skillsSummary}", style = MaterialTheme.typography.bodySmall, color = SignalCyan)
                Button(
                    onClick = onDismissLockedSheet,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalCyan, contentColor = VoidNavy),
                    shape = CircleShape
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SignalThreadRow(
    channel: Channel,
    titleOverride: String,
    previewLine: String,
    timeLabel: String,
    unreadCount: Int,
    isCompleted: Boolean,
    isPinned: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            ChannelEmblem(
                iconType = channel.iconType,
                isLocked = channel.isLocked,
                modifier = Modifier.size(52.dp)
            )
            if (!channel.isLocked && isCompleted) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(VoidNavy)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(VerifiedTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = VoidNavy,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titleOverride,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (channel.isLocked) SlateMuted else CoolWhite,
                    fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = SlateMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unreadCount > 0) SignalCyan else SlateDim
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = previewLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (unreadCount > 0) CoolWhite.copy(alpha = 0.88f) else SlateMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                when {
                    unreadCount > 0 -> {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 21.dp, minHeight = 21.dp)
                                .clip(CircleShape)
                                .background(SignalCyan),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = VoidNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = "Case closed",
                            tint = VerifiedTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = SlateDim,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
