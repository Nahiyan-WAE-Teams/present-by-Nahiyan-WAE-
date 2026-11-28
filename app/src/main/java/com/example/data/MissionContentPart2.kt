package com.example.data

import com.example.model.*

internal object MissionContentPart2 {

    val missionConvenientLog = MissionData(
        id = "mission_04_convenient",
        channelId = "incident-room",
        title = "The Convenient Log",
        topic = "Log tampering & cross-source validation",
        estimatedMinutes = 8,
        animationType = MissionAnimationType.CONVENIENT_LOG,
        waeIntroSignal = "Incident Room alert: an application log claims nothing happened—but three external records disagree.",
        briefing = "Following an anomalous database export alert on Portal-02, the application's own text log shows a tidy maintenance session with zero errors. Cross-check the application log against the egress proxy, filesystem journal, and NTP drift report to spot tampering and avoid overclaiming.",
        objectives = listOf(
            "Detect contradictions across independent evidence sources.",
            "Reconstruct a confidence-rated timeline.",
            "Separate confirmed records from suspected tampering.",
            "Write a concise, non-overclaiming incident finding."
        ),
        evidence = listOf(
            EvidenceArtifact(
                id = "ev_04_applog",
                title = "app-portal.log",
                artifactType = "Application Log",
                sourceLabel = "Portal-02 Local Text Log (Editable)",
                sizeLabel = "1.4 KB · SIMULATED",
                analystNote = "Writable plain-text log stored locally on Portal-02.",
                lines = listOf(
                    EvidenceLine("al1", "14:00:00Z", "INFO", "Scheduled maintenance start user=svc_maint status=OK", LineSeverity.NORMAL),
                    EvidenceLine("al2", "14:04:12Z", "INFO", "Zero external transfers; health check passed.", LineSeverity.WARNING),
                    EvidenceLine("al3", "14:05:00Z", "INFO", "Maintenance window closed cleanly.", LineSeverity.NORMAL)
                )
            ),
            EvidenceArtifact(
                id = "ev_04_proxy",
                title = "proxy-egress.log",
                artifactType = "Proxy Summary",
                sourceLabel = "Egress Proxy px-01.corp.example (Read-Only SIEM)",
                sizeLabel = "1.9 KB · SIMULATED",
                analystNote = "Forward-shipped immediately to immutable SIEM storage.",
                lines = listOf(
                    EvidenceLine("px1", "14:01:18Z", "POST", "src=192.0.2.15 dst=https://archive-sink.example/upload bytes_out=18400200 status=200", LineSeverity.CORROBORATED),
                    EvidenceLine("px2", "14:01:22Z", "META", "user_agent=curl-sim/8.0 auth_header=absent", LineSeverity.HIGHLIGHT)
                )
            ),
            EvidenceArtifact(
                id = "ev_04_mft",
                title = "mft-journal.txt",
                artifactType = "Filesystem Journal Extract",
                sourceLabel = "Portal-02 Kernel USN Journal",
                sizeLabel = "1.5 KB · SIMULATED",
                analystNote = "Kernel-level journal records actual file operations.",
                lines = listOf(
                    EvidenceLine("mf1", "14:00:44Z", "FILE_CREATE", "/var/tmp/export_sim.tar.gz size=18400000", LineSeverity.CORROBORATED),
                    EvidenceLine("mf2", "14:02:10Z", "FILE_TRUNCATE", "/var/log/app-portal.log truncated & rewritten (inode_mtime_delta=128s)", LineSeverity.WARNING),
                    EvidenceLine("mf3", "14:02:15Z", "FILE_DELETE", "/var/tmp/export_sim.tar.gz unlinked", LineSeverity.HIGHLIGHT)
                )
            ),
            EvidenceArtifact(
                id = "ev_04_ntp",
                title = "ntp-skew.txt",
                artifactType = "Time-Offset Note",
                sourceLabel = "SIEM Ingestion Audit",
                sizeLabel = "0.5 KB · SIMULATED",
                analystNote = "Clock alignment check across all three sources.",
                lines = listOf(
                    EvidenceLine("nt1", "14:05:30Z", "SYNC", "Portal-02 and px-01 clocks within +/- 1.5s of UTC stratum-1.", LineSeverity.CORROBORATED)
                )
            )
        ),
        steps = listOf(
            MissionStep.SingleChoice(
                id = "m4_s1",
                waePrompt = "Compare app-portal.log against the proxy and filesystem journal. What concrete contradiction exposes the deception?",
                instruction = "Identify the direct contradiction between sources.",
                options = listOf(
                    "app-portal.log claims zero external transfers while proxy-egress.log shows an 18.4 MB upload and USN journal shows app-portal.log was truncated and rewritten",
                    "The clocks are 6 hours apart due to timezone misconfiguration",
                    "curl-sim/8.0 is incompatible with HTTPS",
                    "The maintenance window lasted 5 minutes instead of 10"
                ),
                correctIndex = 0,
                hints = listOf(
                    "Look at line 14:04:12Z in app-portal.log and compare it to 14:01:18Z in proxy-egress.log and 14:02:10Z in mft-journal.txt.",
                    "Both the read-only proxy log (18.4 MB upload) and kernel journal (FILE_TRUNCATE on app-portal.log) contradict the text log."
                ),
                explanation = "app-portal.log asserts zero external transfers, yet px-01 recorded an 18.4 MB POST upload at 14:01:18Z and the kernel USN journal caught app-portal.log being truncated and rewritten at 14:02:10Z.",
                alternativeNote = "ntp-skew.txt confirms the clocks are aligned within 1.5 seconds, ruling out timezone drift.",
                rubricCategory = RubricCategory.CORE_FINDING,
                xpWeight = 30
            ),
            MissionStep.TimelineOrder(
                id = "m4_s2",
                waePrompt = "Using the un-tampered kernel journal and immutable proxy logs, order the actual sequence on Portal-02.",
                instruction = "Arrange the corroborated events chronologically.",
                items = listOf(
                    TimelineEventItem("c_del", "export_sim.tar.gz unlinked from /var/tmp", "USN 14:02:15Z"),
                    TimelineEventItem("c_trunc", "app-portal.log truncated and rewritten", "USN 14:02:10Z"),
                    TimelineEventItem("c_exp", "export_sim.tar.gz (18.4 MB) created", "USN 14:00:44Z"),
                    TimelineEventItem("c_up", "18.4 MB POST upload to archive-sink.example", "Proxy 14:01:18Z")
                ),
                correctOrderIds = listOf("c_exp", "c_up", "c_trunc", "c_del"),
                hints = listOf(
                    "Follow the UTC timestamps from 14:00:44Z to 14:02:15Z.",
                    "Create archive (14:00:44Z) -> Upload via proxy (14:01:18Z) -> Truncate app log (14:02:10Z) -> Delete archive (14:02:15Z)."
                ),
                explanation = "The sequence shows archive staging, external POST transfer, local log alteration, and staging cleanup within 91 seconds.",
                rubricCategory = RubricCategory.TIMELINE_ACCURACY,
                xpWeight = 25
            ),
            MissionStep.Classification(
                id = "m4_s3",
                waePrompt = "Before writing your incident summary, classify what is proven versus inferred.",
                instruction = "Label each claim accurately.",
                statements = listOf(
                    ClassificationStatement(
                        id = "m4_c1",
                        statement = "app-portal.log was truncated and rewritten at 14:02:10Z.",
                        expected = EpistemicLabel.FACT,
                        rationale = "Directly observed in the kernel USN journal."
                    ),
                    ClassificationStatement(
                        id = "m4_c2",
                        statement = "The 18.4 MB upload likely transmitted export_sim.tar.gz.",
                        expected = EpistemicLabel.INFERENCE,
                        rationale = "Exact matching byte count (~18.4 MB) and 34-second gap make this a strong inference, though proxy metadata lacks payload hash."
                    ),
                    ClassificationStatement(
                        id = "m4_c3",
                        statement = "An external nation-state actor operated the svc_maint account.",
                        expected = EpistemicLabel.UNKNOWN,
                        rationale = "Attribution to a specific external actor is completely unsupported by local logs alone."
                    )
                ),
                hints = listOf(
                    "Kernel journal entry = Fact; matching 18.4 MB archive & upload = Inference; actor identity = Unknown.",
                    "Never speculate on threat-actor attribution without verified intelligence."
                ),
                explanation = "Strong incident reports anchor to corroborated kernel/SIEM facts, clearly mark payload-equivalence inferences, and refuse unsupported attribution.",
                rubricCategory = RubricCategory.UNCERTAINTY_HANDLING,
                xpWeight = 20
            ),
            MissionStep.ShortFinding(
                id = "m4_s4",
                waePrompt = "Now draft a concise finding for the Incident Room journal. Include what was corroborated, that the local log was altered, and what remains unknown.",
                instruction = "Write a 1–3 sentence evidence-based finding (or tap a structured starter to customize).",
                placeholder = "e.g., Corroborated proxy and USN journal records show an 18.4 MB upload while app-portal.log was truncated...",
                quickStarters = listOf(
                    "Corroborated proxy and kernel USN journal records show an 18.4 MB upload at 14:01Z, contradicting app-portal.log which was truncated at 14:02Z. Exact archive contents and operator identity remain unknown.",
                    "Evidence indicates log tampering on app-portal.log after an 18.4 MB export and proxy POST to archive-sink.example; actor attribution requires further auth telemetry."
                ),
                requiredConceptGroups = listOf(
                    "Corroborated egress (proxy / 18.4 MB / upload)" to listOf("proxy", "18.4", "upload", "egress", "post", "transfer"),
                    "Log tampering / contradiction (truncated / altered / rewritten)" to listOf("truncat", "tamper", "rewrit", "alter", "contradict", "modif"),
                    "Uncertainty / unknown (unknown / unverified / attribution / content)" to listOf("unknown", "unverified", "remain", "attribution", "content", "cannot confirm", "uncertain", "further")
                ),
                sampleStrongFinding = "Corroborated proxy-egress and kernel USN journal records show an 18.4 MB upload at 14:01Z while app-portal.log was truncated and rewritten at 14:02Z; exact payload contents and operator identity remain unverified.",
                hints = listOf(
                    "Make sure your finding mentions three points: (1) the proxy 18.4 MB upload, (2) app-portal.log truncation/tampering, and (3) what remains unknown.",
                    "You can tap a structured starter chip below and edit it to ensure all three rubric points are clear."
                ),
                explanation = "A concise Purple Team finding cites corroborated telemetry, flags log tampering explicitly, and states remaining uncertainty without overclaiming.",
                rubricCategory = RubricCategory.OPTIONAL_CHALLENGE,
                xpWeight = 25
            )
        ),
        coreLesson = "When a writable local log looks suspiciously clean, validate it against immutable kernel journals and off-box SIEM telemetry.",
        observedFacts = listOf(
            "px-01 recorded an 18.4 MB POST to archive-sink.example at 14:01:18Z.",
            "Kernel USN journal recorded creation of export_sim.tar.gz (18.4 MB), truncation of app-portal.log, and deletion of the archive."
        ),
        corroboratedFacts = listOf(
            "Both independent off-box proxy and kernel journal contradict app-portal.log within aligned UTC clocks."
        ),
        inferences = listOf(
            "export_sim.tar.gz was likely the payload uploaded via curl-sim/8.0, and app-portal.log was rewritten to conceal it."
        ),
        unknowns = listOf(
            "Whether svc_maint was compromised or abused by an insider, and the exact files packaged inside export_sim.tar.gz."
        ),
        badgeId = "badge_skeptic"
    )

    val missionDetectionBlindSpot = MissionData(
        id = "mission_05_detection",
        channelId = "detection-lab",
        title = "Detection With a Blind Spot",
        topic = "Detection logic & false-positive validation",
        estimatedMinutes = 7,
        animationType = MissionAnimationType.DETECTION_GATE,
        waeIntroSignal = "Detection Lab: our new draft rule fires on malicious shells—but also pages the SOC on nightly backups.",
        briefing = "A teammate drafted a Sigma-style rule to catch suspicious archive-staging tools, but it is generating noisy alerts. Inspect the synthetic process dataset, tune the rule fields, test which events trigger, and spot the remaining false-positive risk.",
        objectives = listOf(
            "Select high-signal event fields for detection.",
            "Build a balanced conceptual detection condition.",
            "Predict matches across benign and suspicious samples.",
            "Identify one false-positive or blind-spot risk."
        ),
        evidence = listOf(
            EvidenceArtifact(
                id = "ev_05_events",
                title = "sigma-test-events.jsonl",
                artifactType = "Synthetic Process Events",
                sourceLabel = "Detection Lab Replay Dataset (SIMULATED)",
                sizeLabel = "2.1 KB · SIMULATED",
                analystNote = "Four representative process events (2 benign, 2 suspicious).",
                lines = listOf(
                    EvidenceLine("e1", "EV-A (Benign)", "BACKUP", "parent=cron_sim.exe image=tar_sim.exe cmd='--create /var/backups/daily.tar'", LineSeverity.NORMAL),
                    EvidenceLine("e2", "EV-B (Benign)", "IT-ADMIN", "parent=services.exe image=arcpack.exe cmd='--verify C:\\Packages\\patch.dat'", LineSeverity.HIGHLIGHT),
                    EvidenceLine("e3", "EV-C (Suspicious)", "OFFICE", "parent=winword.exe image=pwsh_sim.exe cmd='-File C:\\Users\\Public\\pack.ps1'", LineSeverity.WARNING),
                    EvidenceLine("e4", "EV-D (Suspicious)", "STAGE", "parent=winword.exe image=arcpack.exe cmd='--quiet C:\\Users\\Public\\stage.dat'", LineSeverity.CORROBORATED)
                )
            ),
            EvidenceArtifact(
                id = "ev_05_draft",
                title = "rule-draft-05.yml",
                artifactType = "Candidate Detection Rule",
                sourceLabel = "Detection Lab v0.1 (SIMULATED)",
                sizeLabel = "0.7 KB · SIMULATED",
                analystNote = "Notice why v0.1 is far too noisy.",
                lines = listOf(
                    EvidenceLine("r1", "TITLE", "YAML", "title: Suspicious Archive Tool Execution", LineSeverity.NORMAL),
                    EvidenceLine("r2", "SELECTION", "YAML", "detection: selection: Image|endswith: 'arcpack.exe'", LineSeverity.WARNING),
                    EvidenceLine("r3", "CONDITION", "YAML", "condition: selection  # Fires on EVERY arcpack.exe run!", LineSeverity.WARNING)
                )
            ),
            EvidenceArtifact(
                id = "ev_05_notes",
                title = "soc-fp-notes.txt",
                artifactType = "Alert Triage Notes",
                sourceLabel = "SOC Shift Review",
                sizeLabel = "0.8 KB · SIMULATED",
                analystNote = "Baseline behavior observed across 200 endpoints.",
                lines = listOf(
                    EvidenceLine("sn1", "BASELINE", "INFO", "IT patch automation runs 'arcpack.exe --verify C:\\Packages\\...' nightly from services.exe.", LineSeverity.HIGHLIGHT),
                    EvidenceLine("sn2", "RISK", "INFO", "Legitimate users never launch archive tools or shells from winword.exe or write to C:\\Users\\Public.", LineSeverity.CORROBORATED)
                )
            )
        ),
        steps = listOf(
            MissionStep.MultiSelect(
                id = "m5_s1",
                waePrompt = "Rule v0.1 only checks `Image` = `arcpack.exe`, so it pages on nightly IT patching (EV-B). Which TWO additional fields add the context needed to separate EV-B from EV-D?",
                instruction = "Select the two highest-signal contextual fields.",
                options = listOf(
                    "ParentImage (e.g., winword.exe vs services.exe)",
                    "CommandLine arguments & path (e.g., C:\\Users\\Public vs C:\\Packages)",
                    "Screen resolution of the monitor",
                    "Desktop wallpaper theme"
                ),
                correctIndices = setOf(0, 1),
                hints = listOf(
                    "Look at how EV-B (services.exe + --verify C:\\Packages) differs from EV-D (winword.exe + --quiet C:\\Users\\Public).",
                    "ParentImage and CommandLine distinguish legitimate IT automation from Office-spawned public staging."
                ),
                explanation = "Adding ParentImage and CommandLine separates routine services.exe patch verification from Office-spawned staging in C:\\Users\\Public.",
                rubricCategory = RubricCategory.EVIDENCE_SELECTION,
                xpWeight = 20
            ),
            MissionStep.SingleChoice(
                id = "m5_s2",
                waePrompt = "Now assemble the conceptual detection logic so it catches EV-C and EV-D while ignoring EV-A and EV-B.",
                instruction = "Choose the strongest detection rule condition.",
                options = listOf(
                    "Image endswith 'arcpack.exe' OR Image endswith 'tar_sim.exe'",
                    "ParentImage endswith 'winword.exe' AND (Image endswith ('pwsh_sim.exe', 'arcpack.exe'))",
                    "CommandLine contains '--create'",
                    "ParentImage endswith 'services.exe'"
                ),
                correctIndex = 1,
                hints = listOf(
                    "You want to match both suspicious Office-spawned events (EV-C and EV-D) without matching cron_sim.exe or services.exe.",
                    "Look for ParentImage = winword.exe combined with shell or archive child processes."
                ),
                explanation = "Matching winword.exe spawning pwsh_sim.exe or arcpack.exe catches both suspicious events (EV-C, EV-D) and eliminates both benign baselines (EV-A, EV-B).",
                alternativeNote = "Alerting on tar_sim.exe or services.exe creates immediate false-positive storms.",
                rubricCategory = RubricCategory.CORE_FINDING,
                xpWeight = 35
            ),
            MissionStep.MultiSelect(
                id = "m5_s3",
                waePrompt = "Let's test the tuned rule (`ParentImage = winword.exe` AND `Image in [pwsh_sim.exe, arcpack.exe]`) against all four replay events. Which events pass through the detection gate?",
                instruction = "Select the exact events that trigger an alert.",
                options = listOf(
                    "EV-A: cron_sim.exe -> tar_sim.exe",
                    "EV-B: services.exe -> arcpack.exe --verify",
                    "EV-C: winword.exe -> pwsh_sim.exe",
                    "EV-D: winword.exe -> arcpack.exe --quiet"
                ),
                correctIndices = setOf(2, 3),
                hints = listOf(
                    "Check each event's ParentImage and Image against the tuned rule.",
                    "Only EV-C and EV-D have winword.exe as ParentImage."
                ),
                explanation = "EV-C and EV-D match both clauses and fire cleanly; EV-A and EV-B are filtered out as expected benign behavior.",
                rubricCategory = RubricCategory.TIMELINE_ACCURACY,
                xpWeight = 25
            ),
            MissionStep.SingleChoice(
                id = "m5_s4",
                waePrompt = "Every detection rule has a trade-off. What residual blind spot or false-positive risk remains in this tuned rule?",
                instruction = "Identify the key limitation of the tuned rule.",
                options = listOf(
                    "Blind spot: if an attacker launches arcpack.exe from an unmonitored parent (e.g., excel_sim.exe or browser), winword.exe-only logic misses it",
                    "The rule requires internet access to function",
                    "The rule will delete C:\\Users\\Public automatically",
                    "It guarantees 100% coverage of all future threats"
                ),
                correctIndex = 0,
                hints = listOf(
                    "Think like a Purple Teamer: what happens if the same tool is spawned by a spreadsheet app or PDF reader instead of winword.exe?",
                    "Narrowing tightly to winword.exe lowers false positives, but creates a blind spot for other Office/browser parents."
                ),
                explanation = "Detections are hypotheses: narrowing to winword.exe cures the services.exe false positive, so we should broaden the parent list to all Office/document viewers (or pair with C:\\Users\\Public path anomalies) to close the blind spot.",
                alternativeNote = "Detection rules never guarantee 100% coverage and do not execute remediation actions on their own.",
                rubricCategory = RubricCategory.UNCERTAINTY_HANDLING,
                xpWeight = 20
            )
        ),
        coreLesson = "A detection rule is a testable hypothesis—validate it against both benign baselines and attack variants, and always document its blind spots.",
        observedFacts = listOf(
            "v0.1 alerted on EV-B (benign IT patch verification by services.exe).",
            "EV-C and EV-D both originated from winword.exe and referenced C:\\Users\\Public."
        ),
        corroboratedFacts = listOf(
            "Replaying the 4-event dataset confirms ParentImage + Image filtering eliminates EV-A and EV-B while catching EV-C and EV-D."
        ),
        inferences = listOf(
            "Expanding the parent list to other Office/document processes will prevent trivial parent-substitution evasion."
        ),
        unknowns = listOf(
            "Whether additional benign engineering scripts ever invoke pwsh_sim.exe from non-Office parents in other departments."
        ),
        badgeId = "badge_fp_hunter"
    )
}
