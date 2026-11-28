package com.example.data

import com.example.model.*

object MissionRepository {

    val channels: List<Channel> = listOf(
        Channel(
            id = "signal-intake",
            slug = "#signal-intake",
            title = "Signal Intake",
            subtitle = "Investigation fundamentals & clock integrity",
            skillsSummary = "Evidence handling, source reliability, hypotheses",
            iconType = ChannelIconType.SIGNAL_INTAKE,
            recommendedOrder = 1,
            isLocked = false,
            latestPreview = "Mission 01: The Clock That Lied"
        ),
        Channel(
            id = "packet-trail",
            slug = "#packet-trail",
            title = "Packet Trail",
            subtitle = "Network forensics & beacon analysis",
            skillsSummary = "IPs, ports, DNS, TLS metadata, cadence",
            iconType = ChannelIconType.PACKET_TRAIL,
            recommendedOrder = 2,
            isLocked = false,
            latestPreview = "Mission 02: The Quiet Beacon"
        ),
        Channel(
            id = "endpoint-echo",
            slug = "#endpoint-echo",
            title = "Endpoint Echo",
            subtitle = "Process trees & host telemetry",
            skillsSummary = "Parent-child lineage, EVT-4688, telemetry gaps",
            iconType = ChannelIconType.ENDPOINT_ECHO,
            recommendedOrder = 3,
            isLocked = false,
            latestPreview = "Mission 03: Parent Process"
        ),
        Channel(
            id = "detection-lab",
            slug = "#detection-lab",
            title = "Detection Lab",
            subtitle = "Sigma concepts & false-positive tuning",
            skillsSummary = "Rule conditions, baselines, blind spots",
            iconType = ChannelIconType.DETECTION_LAB,
            recommendedOrder = 4,
            isLocked = false,
            latestPreview = "Mission 05: Detection With a Blind Spot"
        ),
        Channel(
            id = "incident-room",
            slug = "#incident-room",
            title = "Incident Room",
            subtitle = "Purple Team cross-source investigations",
            skillsSummary = "Tampering detection, timelines, concise reporting",
            iconType = ChannelIconType.INCIDENT_ROOM,
            recommendedOrder = 5,
            isLocked = false,
            latestPreview = "Mission 04: The Convenient Log"
        ),
        Channel(
            id = "web-breach",
            slug = "#web-breach",
            title = "Web Breach",
            subtitle = "HTTP sessions, auth anomalies & secure fixes",
            skillsSummary = "HTTP request logs, auth validation, remediation",
            iconType = ChannelIconType.WEB_BREACH,
            recommendedOrder = 6,
            isLocked = true,
            lockReason = "Scheduled in Mission Pack 02. Complete the five Signal Zero core channels first to prepare for web-tier log analysis.",
            latestPreview = "Pack 02 · Prerequisite: Core Investigations"
        ),
        Channel(
            id = "threat-map",
            slug = "#threat-map",
            title = "Threat Map",
            subtitle = "IOC context & ATT&CK confidence mapping",
            skillsSummary = "Technique mapping, confidence tiers, intelligence",
            iconType = ChannelIconType.THREAT_MAP,
            recommendedOrder = 7,
            isLocked = true,
            lockReason = "Scheduled in Mission Pack 02. Builds on Endpoint Echo and Incident Room corroboration workflows.",
            latestPreview = "Pack 02 · Prerequisite: Purple Team Track"
        )
    )

    val missions: List<MissionData> = listOf(
        MissionContentPart1.missionClockThatLied,
        MissionContentPart1.missionQuietBeacon,
        MissionContentPart1.missionParentProcess,
        MissionContentPart2.missionDetectionBlindSpot,
        MissionContentPart2.missionConvenientLog
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "badge_first_signal",
            title = "First Signal",
            description = "Complete your first forensic investigation with WAE.",
            skillTag = "Fundamentals"
        ),
        BadgeDefinition(
            id = "badge_corroborator",
            title = "Corroborator",
            description = "Validate network periodicity using independent DNS, TLS, and host context.",
            skillTag = "Network"
        ),
        BadgeDefinition(
            id = "badge_timeline_builder",
            title = "Timeline Builder",
            description = "Reconstruct a multi-stage process execution chain accurately.",
            skillTag = "Endpoint"
        ),
        BadgeDefinition(
            id = "badge_skeptic",
            title = "Skeptic",
            description = "Expose a tampered local log using immutable off-box telemetry.",
            skillTag = "Validation"
        ),
        BadgeDefinition(
            id = "badge_fp_hunter",
            title = "False-Positive Hunter",
            description = "Tune an overbroad detection rule without blinding critical alerts.",
            skillTag = "Detection"
        ),
        BadgeDefinition(
            id = "badge_evidence_first",
            title = "Evidence First",
            description = "Inspect at least 10 simulated evidence artifacts and achieve 350+ XP.",
            skillTag = "Reasoning"
        )
    )

    val waeActivityPosts: List<WaeActivityPost> = listOf(
        WaeActivityPost(
            id = "wae_post_pinned",
            title = "Signal Protocol 01: Doubt Single Sources",
            tag = "PINNED BRIEF",
            body = "Welcome to Signal Zero. Everything in these channels is safely simulated so you can practice real investigative judgment. Never elevate a hypothesis to a fact until two independent logs agree.",
            isPinned = true,
            channelId = "signal-intake"
        ),
        WaeActivityPost(
            id = "wae_post_tip_1",
            title = "Field Note: NTP-Synced Infrastructure",
            tag = "FORENSIC TIP",
            body = "Endpoints can drift—or be pushed backward. Core DNS resolvers, egress proxies, and SIEM collectors give you an anchor when local timestamps disagree.",
            channelId = "signal-intake"
        ),
        WaeActivityPost(
            id = "wae_post_tip_2",
            title = "Channel Update: #packet-trail & #endpoint-echo",
            tag = "CHANNEL DROP",
            body = "Two telemetry packs are live: trace a 300-second outbound cadence on dev-12 and inspect a four-generation process tree on FIN-09.",
            channelId = "packet-trail"
        ),
        WaeActivityPost(
            id = "wae_post_tip_3",
            title = "Detection Lab: Rules Are Hypotheses",
            tag = "DETECTION NOTE",
            body = "Before deploying any Sigma-style condition, replay it against benign admin baselines. Noise blinds analysts faster than missing rules.",
            channelId = "detection-lab"
        )
    )

    fun missionForChannel(channelId: String): MissionData? =
        missions.firstOrNull { it.channelId == channelId }

    fun missionById(missionId: String): MissionData? =
        missions.firstOrNull { it.id == missionId }

    fun channelById(channelId: String): Channel? =
        channels.firstOrNull { it.id == channelId }
}
