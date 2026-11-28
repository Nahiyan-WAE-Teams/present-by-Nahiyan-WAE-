package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.model.*
import com.example.ui.components.PlayerCustomAvatar
import com.example.ui.components.SignalBannerArtwork
import com.example.ui.theme.*
import com.example.viewmodel.SignalZeroUiState

@Composable
fun PlayerProfileScreen(
    state: SignalZeroUiState,
    onBack: () -> Unit,
    onOpenEditor: () -> Unit,
    onResetAvatarOnly: () -> Unit
) {
    val profile = state.profile
    val accent = parseHexColor(profile.accentColorHex, SignalCyan)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Journal", "Badges")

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
            // Centered Signal-Style Profile Header
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SignalBannerArtwork(
                        theme = profile.coverTheme,
                        accentColor = accent,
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
                        PlayerCustomAvatar(profile = profile, size = 92.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = CoolWhite)
                        Text(
                            text = "${profile.handle} · LV.${state.rankInfo.level} ${state.rankInfo.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        if (profile.bio.isNotBlank()) {
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (profile.genderPresentation != GenderPresentation.PREFER_NOT) {
                            Text(
                                text = profile.genderPresentation.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateDim
                            )
                        }
                    }
                }
            }

            // Signal Circular Action Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SignalContactActionButton(
                        icon = Icons.Rounded.Edit,
                        label = "Edit Profile",
                        tint = accent,
                        onClick = onOpenEditor,
                        modifier = Modifier.testTag("edit_profile_button")
                    )
                    SignalContactActionButton(
                        icon = Icons.Rounded.RestartAlt,
                        label = "Reset Avatar",
                        tint = CoolWhite,
                        onClick = onResetAvatarOnly,
                        modifier = Modifier.testTag("reset_avatar_button")
                    )
                    SignalContactActionButton(
                        icon = Icons.Rounded.WorkspacePremium,
                        label = "Badges",
                        tint = CoolWhite,
                        onClick = { selectedTab = 2 }
                    )
                }
            }

            // Grouped Stat Summary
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
                        StatChip("XP", "${state.totalXp}", Modifier.weight(1f))
                        StatChip("Missions", "${state.missionResults.size}/${MissionRepository.missions.size}", Modifier.weight(1f))
                        StatChip("Badges", "${state.earnedBadges.size}/${MissionRepository.badges.size}", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = VoidNavy,
                    contentColor = accent,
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
                        Surface(
                            color = DeepSlate,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("INVESTIGATION SKILL MAP", style = MaterialTheme.typography.labelMedium, color = SlateMuted)
                                SkillProgressRow("Clock & Evidence Handling", state.skills.fundamentals, SignalCyan)
                                SkillProgressRow("Network Forensics", state.skills.network, SignalViolet)
                                SkillProgressRow("Endpoint Process Ancestry", state.skills.endpoint, WarningAmber)
                                SkillProgressRow("Detection Engineering", state.skills.detection, VerifiedTeal)
                                SkillProgressRow("Cross-Source Corroboration", state.skills.corroboration, accent)
                            }
                        }
                    }
                }
                1 -> {
                    if (state.journalEntries.isEmpty()) {
                        item {
                            Surface(
                                color = DeepSlate,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = SlateDim, modifier = Modifier.size(32.dp))
                                    Text("Field Journal Empty", style = MaterialTheme.typography.titleMedium, color = CoolWhite)
                                    Text("Complete a mission to store your findings locally here.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                }
                            }
                        }
                    } else {
                        items(state.journalEntries, key = { it.missionId }) { entry ->
                            Surface(
                                color = DeepSlate,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 5.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${entry.channelSlug} · ${entry.missionTitle}", style = MaterialTheme.typography.titleSmall, color = accent)
                                        Text("+${entry.xpEarned} XP", style = MaterialTheme.typography.labelSmall, color = VerifiedTeal)
                                    }
                                    Text(entry.findingSummary, style = MaterialTheme.typography.bodySmall, color = CoolWhite)
                                    Text(entry.timestampLabel, style = MaterialTheme.typography.labelSmall, color = SlateDim)
                                }
                            }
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
                                MissionRepository.badges.forEachIndexed { idx, badge ->
                                    val unlocked = state.earnedBadges.contains(badge.id)
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(if (unlocked) SignalViolet.copy(alpha = 0.2f) else ElevatedSlate),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (unlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (unlocked) SignalViolet else SlateDim,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(badge.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) CoolWhite else SlateMuted)
                                            Text(badge.description, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                        }
                                        Text(badge.skillTag, style = MaterialTheme.typography.labelSmall, color = if (unlocked) SignalCyan else SlateDim)
                                    }
                                    if (idx < MissionRepository.badges.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 68.dp, end = 16.dp),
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
private fun SkillProgressRow(label: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = CoolWhite)
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = color)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = ElevatedSlate
        )
    }
}

@Composable
fun AvatarEditorOverlay(
    initialProfile: PlayerProfile,
    onSave: (PlayerProfile) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)

    var draft by remember(initialProfile) { mutableStateOf(initialProfile) }
    val accent = parseHexColor(draft.accentColorHex, SignalCyan)
    val isNameValid = draft.displayName.trim().length in 2..20
    val isHandleValid = draft.handle.trim().startsWith("@") && draft.handle.trim().length in 3..22

    Surface(
        modifier = Modifier.fillMaxSize().testTag("avatar_editor_overlay"),
        color = VoidNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DockSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = SlateMuted)
                }
                Text("Edit Profile", style = MaterialTheme.typography.titleMedium, color = CoolWhite)
                Button(
                    onClick = {
                        onSave(
                            draft.copy(
                                displayName = draft.displayName.trim(),
                                handle = draft.handle.trim()
                            )
                        )
                    },
                    enabled = isNameValid && isHandleValid,
                    shape = CircleShape,
                    modifier = Modifier.testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = VoidNavy)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    color = DeepSlate,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        SignalBannerArtwork(
                            theme = draft.coverTheme,
                            accentColor = accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                        )
                        Row(
                            modifier = Modifier
                                .padding(start = 16.dp, top = 48.dp, end = 16.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PlayerCustomAvatar(profile = draft, size = 72.dp)
                            Column {
                                Text(draft.displayName.ifBlank { "Signal" }, style = MaterialTheme.typography.titleLarge, color = CoolWhite)
                                Text(draft.handle, style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.displayName,
                    onValueChange = { if (it.length <= 20) draft = draft.copy(displayName = it) },
                    label = { Text("Display Name / Callsign (2–20 chars)") },
                    isError = !isNameValid,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = draft.handle,
                    onValueChange = { raw ->
                        val cleaned = if (raw.startsWith("@")) raw else "@$raw"
                        if (cleaned.length <= 22) draft = draft.copy(handle = cleaned.lowercase().replace(" ", ""))
                    },
                    label = { Text("Local Handle") },
                    isError = !isHandleValid,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_handle_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = draft.bio,
                    onValueChange = { if (it.length <= 140) draft = draft.copy(bio = it) },
                    label = { Text("Bio (${draft.bio.length}/140)") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("editor_bio_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                Text("Gender Presentation (Optional · Cosmetic Only)", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GenderPresentation.entries.forEach { gp ->
                        FilterChip(
                            selected = draft.genderPresentation == gp,
                            onClick = { draft = draft.copy(genderPresentation = gp) },
                            label = { Text(gp.label) }
                        )
                    }
                }

                Text("Portrait Preset", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarPreset.entries.forEach { p ->
                        FilterChip(
                            selected = draft.avatarPreset == p,
                            onClick = { draft = draft.copy(avatarPreset = p) },
                            label = { Text(p.label) }
                        )
                    }
                }

                Text("Hair Style", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HairStyle.entries.forEach { h ->
                        FilterChip(
                            selected = draft.hairStyle == h,
                            onClick = { draft = draft.copy(hairStyle = h) },
                            label = { Text(h.label) }
                        )
                    }
                }

                Text("Accessory", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvatarAccessory.entries.forEach { a ->
                        FilterChip(
                            selected = draft.accessory == a,
                            onClick = { draft = draft.copy(accessory = a) },
                            label = { Text(a.label) }
                        )
                    }
                }

                Text("Cover Banner Theme", style = MaterialTheme.typography.titleSmall, color = CoolWhite)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoverTheme.entries.forEach { c ->
                        FilterChip(
                            selected = draft.coverTheme == c,
                            onClick = { draft = draft.copy(coverTheme = c) },
                            label = { Text(c.label) }
                        )
                    }
                }

                SwatchRow("Accent Color", AccentSwatches, draft.accentColorHex) {
                    draft = draft.copy(accentColorHex = it)
                }
                SwatchRow("Clothing Color", ClothingSwatches, draft.clothingColorHex) {
                    draft = draft.copy(clothingColorHex = it)
                }
                SwatchRow("Avatar Backdrop", AvatarBgSwatches, draft.backgroundColorHex) {
                    draft = draft.copy(backgroundColorHex = it)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SwatchRow(
    title: String,
    swatches: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = CoolWhite)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            swatches.forEach { hex ->
                val active = hex.equals(selectedHex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(if (active) 3.dp else 1.dp, if (active) CoolWhite else GlassBorder, CircleShape)
                        .clickable { onSelect(hex) }
                        .minimumInteractiveComponentSize()
                )
            }
        }
    }
}
