package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.model.Channel
import com.example.model.CoverTheme
import com.example.ui.components.ChannelEmblem
import com.example.ui.components.SignalBannerArtwork
import com.example.ui.components.WaeSignalAvatar
import com.example.ui.theme.*

@Composable
fun WaeProfileScreen(
    onBack: () -> Unit,
    onMessageWae: () -> Unit,
    onOpenChannel: (Channel) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Activity", "Channels")
    val totalArtifacts = remember { MissionRepository.missions.sumOf { it.evidence.size } }
    val openChannelsCount = remember { MissionRepository.channels.count { !it.isLocked } }

    Scaffold(
        containerColor = VoidNavy,
        contentWindowInsets = WindowInsets.statusBars
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Signal Contact-Info Centered Header over Smooth Fading Artwork
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SignalBannerArtwork(
                        theme = CoverTheme.SIGNAL_GRID,
                        accentColor = SignalCyan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to VoidNavy.copy(alpha = 0.25f),
                                    0.65f to VoidNavy.copy(alpha = 0.65f),
                                    1f to VoidNavy
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(VoidNavy.copy(alpha = 0.55f))
                            .align(Alignment.TopStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = CoolWhite
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 62.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WaeSignalAvatar(size = 92.dp)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("WAE", style = MaterialTheme.typography.headlineMedium, color = CoolWhite)
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "System Guide",
                                tint = SignalCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "@wae.signal · SYSTEM GUIDE",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignalCyan
                        )
                        Text(
                            text = "Forensic mentor & mission controller. Teaching evidence corroboration, timelines, and calm uncertainty handling.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Signature Signal Circular Action Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SignalContactActionButton(
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        label = "Message",
                        tint = SignalCyan,
                        onClick = onMessageWae,
                        modifier = Modifier.testTag("message_wae_button")
                    )
                    SignalContactActionButton(
                        icon = Icons.Rounded.DynamicFeed,
                        label = "Updates",
                        tint = CoolWhite,
                        onClick = { selectedTab = 1 }
                    )
                    SignalContactActionButton(
                        icon = Icons.Rounded.Forum,
                        label = "Channels",
                        tint = CoolWhite,
                        onClick = { selectedTab = 2 }
                    )
                }
            }

            // Stats Strip (Grouped Rounded Surface, No Heavy Borders)
            item {
                Surface(
                    color = DeepSlate,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip("Channels", "$openChannelsCount / ${MissionRepository.channels.size}", Modifier.weight(1f))
                        StatChip("Missions", "${MissionRepository.missions.size}", Modifier.weight(1f))
                        StatChip("Artifacts", "$totalArtifacts", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Clean Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = VoidNavy,
                    contentColor = SignalCyan,
                    divider = { HorizontalDivider(thickness = 0.5.dp, color = SubtleDivider) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            when (selectedTab) {
                0 -> {
                    item {
                        val pinned = MissionRepository.waeActivityPosts.first { it.isPinned }
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WaePostCard(post = pinned, onOpenChannel = { chId ->
                                MissionRepository.channelById(chId)?.let(onOpenChannel)
                            })

                            Surface(
                                color = DeepSlate,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("GUIDANCE TOPICS", style = MaterialTheme.typography.labelMedium, color = SignalCyan)
                                    val topics = listOf(
                                        "Timestamp drift & NTP anchor corroboration",
                                        "Distinguishing fact, inference, and unknown",
                                        "Process ancestry & telemetry gaps",
                                        "Detection validation against benign baselines"
                                    )
                                    topics.forEachIndexed { i, topic ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(SignalCyan)
                                            )
                                            Text(topic, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                                        }
                                        if (i < topics.lastIndex) {
                                            HorizontalDivider(thickness = 0.5.dp, color = SubtleDivider)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    itemsIndexed(MissionRepository.waeActivityPosts, key = { _, p -> p.id }) { _, post ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                            WaePostCard(post = post, onOpenChannel = { chId ->
                                MissionRepository.channelById(chId)?.let(onOpenChannel)
                            })
                        }
                    }
                }
                2 -> {
                    item {
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column {
                                MissionRepository.channels.forEachIndexed { idx, channel ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChannel(channel) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ChannelEmblem(
                                            iconType = channel.iconType,
                                            isLocked = channel.isLocked,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(channel.slug, style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                                            Text(channel.subtitle, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                        }
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SlateDim)
                                    }
                                    if (idx < MissionRepository.channels.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 70.dp, end = 14.dp),
                                            thickness = 0.5.dp,
                                            color = SubtleDivider
                                        )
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

@Composable
fun SignalContactActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(DeepSlate),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = CoolWhite)
    }
}

@Composable
private fun WaePostCard(
    post: com.example.model.WaeActivityPost,
    onOpenChannel: (String) -> Unit
) {
    Surface(
        color = DeepSlate,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (post.isPinned) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = SignalCyan, modifier = Modifier.size(14.dp))
                }
                Text(post.tag, style = MaterialTheme.typography.labelSmall, color = SignalCyan)
            }
            Text(post.title, style = MaterialTheme.typography.titleMedium, color = CoolWhite)
            Text(post.body, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
            post.channelId?.let { chId ->
                TextButton(
                    onClick = { onOpenChannel(chId) },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Open #$chId", style = MaterialTheme.typography.labelLarge, color = SignalCyan)
                }
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = CoolWhite, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
    }
}
