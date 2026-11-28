package com.example.data

import com.example.model.*

internal object MissionContentPart1 {

    val missionClockThatLied = MissionData(
        id = "mission_01_clock",
        channelId = "signal-intake",
        title = "The Clock That Lied",
        topic = "Timestamp reliability & corroboration",
        estimatedMinutes = 6,
        animationType = MissionAnimationType.CLOCK_OFFSET,
        waeIntroSignal = "Signal detected from WKST-04. Something about the timeline doesn't add up.",
        briefing = "An endpoint event record on WKST-04 shows a suspicious archive utility running at 10:42:18 local time. However, perimeter telemetry suggests the workstation's system clock may have been altered. Inspect the simulated evidence and establish what actually happened—and what remains unproven.",
        objectives = listOf(
            "Identify which records rely on WKST-04's local system clock.",
            "Corroborate sequence using independent perimeter sources.",
            "Reconstruct the most defensible timeline.",
            "Separate observed fact, inference, and unknown."
        ),
        evidence = listOf(
            EvidenceArtifact(
                id = "ev_01_endpoint",
                title = "evt-wkst04.log",
                artifactType = "Endpoint Event Log",
                sourceLabel = "WKST-04 Local Security Log",
                sizeLabel = "1.8 KB · SIMULATED",
                analystNote = "Recorded by the workstation OS using its own local system clock.",
                lines = listOf(
                    EvidenceLine("e1", "10:40:05", "EVT-4616", "System time changed by local session user=m.chen (old=10:55:04Z new=10:40:05Z)", LineSeverity.WARNING),
                    EvidenceLine("e2", "10:42:18", "EVT-4688", "Process created: C:\\Tools\\arcpack.exe --quiet stage.dat", LineSeverity.HIGHLIGHT),
                    EvidenceLine("e3", "10:43:02", "EVT-4663", "File handle opened: C:\\Projects\\q3_budget_draft.csv", LineSeverity.NORMAL)
                )
            ),
            EvidenceArtifact(
                id = "ev_01_filemeta",
                title = "fs-meta-wkst04.txt",
                artifactType = "File Metadata",
                sourceLabel = "WKST-04 NTFS \$STANDARD_INFO",
                sizeLabel = "0.9 KB · SIMULATED",
                analystNote = "\$STANDARD_INFO timestamps inherit the host clock and can be modified.",
                lines = listOf(
                    EvidenceLine("f1", "10:42:21", "CREATED", "C:\\Staging\\stage.dat (size=482190 bytes)", LineSeverity.HIGHLIGHT),
                    EvidenceLine("f2", "10:42:22", "MODIFIED", "C:\\Staging\\stage.dat (sha256=9f8e...sim01)", LineSeverity.NORMAL),
                    EvidenceLine("f3", "10:40:01", "ACCESSED", "C:\\Tools\\arcpack.exe (host_tz=UTC+00)", LineSeverity.WARNING)
                )
            ),
            EvidenceArtifact(
                id = "ev_01_dns",
                title = "dns-gw01.log",
                artifactType = "DNS Resolver Log",
                sourceLabel = "Core Resolver dns-gw01.corp.example (NTP synced)",
                sizeLabel = "1.4 KB · SIMULATED",
                analystNote = "Independent infrastructure log synced to stratum-1 NTP.",
                lines = listOf(
                    EvidenceLine("d1", "10:54:40Z", "QUERY", "src=192.0.2.44 qname=updates.portal.example type=A rcode=NOERROR", LineSeverity.NORMAL),
                    EvidenceLine("d2", "10:57:20Z", "QUERY", "src=192.0.2.44 qname=drop-relay.syncnode.test type=A rcode=NOERROR", LineSeverity.CORROBORATED),
                    EvidenceLine("d3", "10:57:21Z", "RESP", "qname=drop-relay.syncnode.test answer=198.51.100.77 ttl=60", LineSeverity.CORROBORATED)
                )
            ),
            EvidenceArtifact(
                id = "ev_01_fw",
                title = "fw-edge02.log",
                artifactType = "Firewall Connection Record",
                sourceLabel = "Perimeter Firewall fw-edge02 (NTP synced)",
                sizeLabel = "1.2 KB · SIMULATED",
                analystNote = "Perimeter egress telemetry synced independently of endpoints.",
                lines = listOf(
                    EvidenceLine("w1", "10:57:22Z", "ALLOW", "src=192.0.2.44 dst=198.51.100.77 dport=443 proto=TCP bytes_out=491200", LineSeverity.CORROBORATED),
                    EvidenceLine("w2", "10:57:29Z", "CLOSE", "src=192.0.2.44 dst=198.51.100.77 duration=7s reason=FIN", LineSeverity.NORMAL)
                )
            ),
            EvidenceArtifact(
                id = "ev_01_note",
                title = "tz-offset-note.txt",
                artifactType = "Clock Drift Note",
                sourceLabel = "SOC Shift Handover",
                sizeLabel = "0.5 KB · SIMULATED",
                analystNote = "Context recorded by infrastructure monitoring.",
                lines = listOf(
                    EvidenceLine("n1", "11:02:00Z", "NOTE", "NTP monitor flagged WKST-04 (192.0.2.44) drifting -15m00s behind UTC at 10:55Z.", LineSeverity.HIGHLIGHT),
                    EvidenceLine("n2", "11:02:05Z", "CAVEAT", "Whether clock shift was intentional tampering or manual troubleshooting is unverified.", LineSeverity.WARNING)
                )
            )
        ),
        steps = listOf(
            MissionStep.SingleChoice(
                id = "m1_s1",
                waePrompt = "Start with the timestamps. Notice the mismatch between 10:42 on the workstation and 10:57Z at the perimeter. Which artifact timestamp depends directly on WKST-04's local clock?",
                instruction = "Select the source whose timestamps are controlled by the endpoint's local clock.",
                options = listOf(
                    "dns-gw01.log (Core DNS Resolver)",
                    "fw-edge02.log (Perimeter Firewall)",
                    "evt-wkst04.log & fs-meta-wkst04.txt (Workstation logs)",
                    "tz-offset-note.txt (NTP monitor alert)"
                ),
                correctIndex = 2,
                hints = listOf(
                    "Check the source labels in the Evidence Viewer: which logs were written on WKST-04 itself?",
                    "Network devices like dns-gw01 and fw-edge02 run their own NTP-synced clocks; evt-wkst04.log and NTFS metadata inherit WKST-04's clock."
                ),
                explanation = "Both evt-wkst04.log and NTFS \$STANDARD_INFO file timestamps rely on WKST-04's local system clock, which EVT-4616 shows shifted backward by 15 minutes at 10:55:04Z.",
                alternativeNote = "The DNS resolver, perimeter firewall, and NTP monitor use independent infrastructure clocks.",
                rubricCategory = RubricCategory.EVIDENCE_SELECTION,
                xpWeight = 20
            ),
            MissionStep.MultiSelect(
                id = "m1_s2",
                waePrompt = "Good. Never anchor an incident timeline to one editable host clock. Which TWO independent sources corroborate when outbound activity actually occurred?",
                instruction = "Select all independent infrastructure sources that corroborate the 10:57Z transfer.",
                options = listOf(
                    "dns-gw01.log (NTP-synced DNS resolution at 10:57:20Z)",
                    "fs-meta-wkst04.txt (Local file timestamps at 10:42:21)",
                    "fw-edge02.log (NTP-synced egress connection at 10:57:22Z)",
                    "evt-wkst04.log (Local process creation at 10:42:18)"
                ),
                correctIndices = setOf(0, 2),
                hints = listOf(
                    "Look for two separate infrastructure logs that share the same UTC clock and reference drop-relay.syncnode.test / 198.51.100.77.",
                    "Select dns-gw01.log and fw-edge02.log—they are external to WKST-04 and agree within two seconds."
                ),
                explanation = "dns-gw01.log recorded the query for drop-relay.syncnode.test -> 198.51.100.77 at 10:57:20Z, and fw-edge02.log recorded the ~491 KB connection to 198.51.100.77 two seconds later.",
                rubricCategory = RubricCategory.CORE_FINDING,
                xpWeight = 30
            ),
            MissionStep.TimelineOrder(
                id = "m1_s3",
                waePrompt = "Now account for the -15 minute offset (local 10:42:18 corresponds to ~10:57:18Z). Reconstruct the most defensible chronological sequence.",
                instruction = "Arrange the 4 events from earliest to latest in true UTC order.",
                items = listOf(
                    TimelineEventItem("t_arc", "arcpack.exe creates stage.dat (local 10:42:18)", "Adjusted by +15m offset"),
                    TimelineEventItem("t_fw", "fw-edge02 allows 491 KB egress to 198.51.100.77 (10:57:22Z)", "NTP synced"),
                    TimelineEventItem("t_clk", "WKST-04 local clock changed from 10:55:04Z to 10:40:05Z", "EVT-4616"),
                    TimelineEventItem("t_dns", "dns-gw01 resolves drop-relay.syncnode.test (10:57:20Z)", "NTP synced")
                ),
                correctOrderIds = listOf("t_clk", "t_arc", "t_dns", "t_fw"),
                hints = listOf(
                    "First find the clock-change event itself (10:55:04Z). Then add +15m to the local 10:42:18 process event.",
                    "10:55:04Z (clock change) -> ~10:57:18Z (arcpack) -> 10:57:20Z (DNS query) -> 10:57:22Z (Firewall egress)."
                ),
                explanation = "Once corrected for the 15-minute backward shift, the clock change (10:55:04Z) precedes staging (~10:57:18Z), which immediately precedes the DNS lookup (10:57:20Z) and 491 KB transfer (10:57:22Z).",
                rubricCategory = RubricCategory.TIMELINE_ACCURACY,
                xpWeight = 25
            ),
            MissionStep.Classification(
                id = "m1_s4",
                waePrompt = "Final check before debrief. Precision matters: never state an inference as a proven fact. Classify each statement below.",
                instruction = "Label each statement as FACT, INFERENCE, or UNKNOWN.",
                statements = listOf(
                    ClassificationStatement(
                        id = "c1",
                        statement = "WKST-04 resolved drop-relay.syncnode.test and sent ~491 KB to 198.51.100.77 at 10:57Z.",
                        expected = EpistemicLabel.FACT,
                        rationale = "Directly corroborated by two independent NTP-synced logs (DNS + Firewall)."
                    ),
                    ClassificationStatement(
                        id = "c2",
                        statement = "The 491 KB egress likely contained the 482 KB stage.dat archive created seconds earlier.",
                        expected = EpistemicLabel.INFERENCE,
                        rationale = "Size and timing align strongly, but without packet payload or TLS inspection it remains a high-confidence inference."
                    ),
                    ClassificationStatement(
                        id = "c3",
                        statement = "User m.chen intentionally shifted the clock to evade detection rather than testing a script.",
                        expected = EpistemicLabel.UNKNOWN,
                        rationale = "Logs record who/what occurred, not human intent or whether the session was hijacked."
                    )
                ),
                hints = listOf(
                    "Ask: Is this directly recorded in reliable logs (Fact), reasoned from timing/size (Inference), or about intent/unlogged state (Unknown)?",
                    "DNS+Firewall = Fact; stage.dat inside encrypted egress = Inference; human intent behind EVT-4616 = Unknown."
                ),
                explanation = "Distinguishing direct observation from timing/size inference and unlogged human intent keeps incident reports defensible.",
                rubricCategory = RubricCategory.UNCERTAINTY_HANDLING,
                xpWeight = 25
            )
        ),
        coreLesson = "A single endpoint timestamp is never sufficient to anchor a timeline—corroborate against independent NTP-synced telemetry and state uncertainty explicitly.",
        observedFacts = listOf(
            "EVT-4616 shows WKST-04 system time jumped from 10:55:04Z to 10:40:05Z.",
            "dns-gw01.log and fw-edge02.log independently record resolution and a 491,200-byte connection to 198.51.100.77 at 10:57:20Z–10:57:22Z."
        ),
        corroboratedFacts = listOf(
            "After applying the +15m offset, arcpack.exe execution (~10:57:18Z) aligns immediately before DNS and firewall egress."
        ),
        inferences = listOf(
            "The 491 KB TLS connection likely carried stage.dat (482 KB), given matching size and 4-second sequence."
        ),
        unknowns = listOf(
            "Whether m.chen acted deliberately, negligently, or via compromised credentials—and the exact contents inside the encrypted stream."
        ),
        badgeId = "badge_first_signal"
    )

    val missionQuietBeacon = MissionData(
        id = "mission_02_beacon",
        channelId = "packet-trail",
        title = "The Quiet Beacon",
        topic = "Repeated outbound connections & C2 skepticism",
        estimatedMinutes = 6,
        animationType = MissionAnimationType.BEACON_PULSE,
        waeIntroSignal = "Sensor sweep on 192.0.2.88 picked up a steady pulse every 300 seconds.",
        briefing = "A workstation in engineering (dev-12.corp.example, 192.0.2.88) has been making repeated outbound HTTPS connections to 203.0.113.50. Some analysts immediately labeled it a C2 beacon. Examine the simulated connection, DNS, and TLS metadata before jumping to conclusions.",
        objectives = listOf(
            "Measure interval regularity across synthetic flow records.",
            "Compare DNS, port, SNI, and asset context.",
            "Judge whether evidence proves C2, benign, or inconclusive.",
            "Specify what telemetry is required to resolve ambiguity."
        ),
        evidence = listOf(
            EvidenceArtifact(
                id = "ev_02_netflow",
                title = "netflow-dev12.log",
                artifactType = "Connection Summary",
                sourceLabel = "Core NetFlow Collector (SIMULATED)",
                sizeLabel = "1.6 KB · SIMULATED",
                analystNote = "Uses RFC 5737 documentation IPs only.",
                lines = listOf(
                    EvidenceLine("nf1", "02:00:04Z", "FLOW", "192.0.2.88 -> 203.0.113.50:443 TCP out=612B in=1420B dur=0.4s", LineSeverity.HIGHLIGHT),
                    EvidenceLine("nf2", "02:05:05Z", "FLOW", "192.0.2.88 -> 203.0.113.50:443 TCP out=610B in=1418B dur=0.4s", LineSeverity.HIGHLIGHT),
                    EvidenceLine("nf3", "02:10:03Z", "FLOW", "192.0.2.88 -> 203.0.113.50:443 TCP out=614B in=1420B dur=0.4s", LineSeverity.HIGHLIGHT),
                    EvidenceLine("nf4", "02:15:04Z", "FLOW", "192.0.2.88 -> 203.0.113.50:443 TCP out=612B in=1422B dur=0.4s", LineSeverity.HIGHLIGHT)
                )
            ),
            EvidenceArtifact(
                id = "ev_02_dns",
                title = "dns-beacon.log",
                artifactType = "DNS Resolver Log",
                sourceLabel = "dns-gw01.corp.example",
                sizeLabel = "1.1 KB · SIMULATED",
                analystNote = "Look carefully at the queried domain and TTL.",
                lines = listOf(
                    EvidenceLine("dn1", "01:59:59Z", "DNS", "src=192.0.2.88 qname=telemetry-check.buildkit.example type=A ans=203.0.113.50 ttl=300", LineSeverity.CORROBORATED),
                    EvidenceLine("dn2", "02:05:01Z", "DNS", "src=192.0.2.88 qname=telemetry-check.buildkit.example type=A ans=203.0.113.50 ttl=300", LineSeverity.CORROBORATED),
                    EvidenceLine("dn3", "02:10:00Z", "DNS", "src=192.0.2.88 qname=telemetry-check.buildkit.example type=A ans=203.0.113.50 ttl=300", LineSeverity.NORMAL)
                )
            ),
            EvidenceArtifact(
                id = "ev_02_asset",
                title = "asset-dev-12.txt",
                artifactType = "Asset & Process Context",
                sourceLabel = "CMDB Inventory (SIMULATED)",
                sizeLabel = "0.7 KB · SIMULATED",
                analystNote = "Host baseline notes—but does not list which PID opened the socket.",
                lines = listOf(
                    EvidenceLine("as1", "INFO", "HOST", "hostname=dev-12.corp.example ip=192.0.2.88 role=CI-Build-Agent", LineSeverity.NORMAL),
                    EvidenceLine("as2", "INFO", "SOFTWARE", "Installed: BuildKit Runner v4.2 (default health-poll interval: 300s)", LineSeverity.WARNING),
                    EvidenceLine("as3", "GAP", "TELEMETRY", "Endpoint socket-to-PID mapping offline during 02:00Z–02:20Z window.", LineSeverity.WARNING)
                )
            ),
            EvidenceArtifact(
                id = "ev_02_tls",
                title = "tls-meta.txt",
                artifactType = "TLS Handshake Summary",
                sourceLabel = "Passive Sensor (SIMULATED)",
                sizeLabel = "0.8 KB · SIMULATED",
                analystNote = "Metadata captured from ClientHello and ServerHello.",
                lines = listOf(
                    EvidenceLine("tl1", "02:00:04Z", "SNI", "telemetry-check.buildkit.example | ALPN=h2 | JA4=t13d1516h2_sim", LineSeverity.CORROBORATED),
                    EvidenceLine("tl2", "02:00:04Z", "CERT", "issuer=Example Trusted CA | subject=*.buildkit.example | valid=true", LineSeverity.NORMAL)
                )
            )
        ),
        steps = listOf(
            MissionStep.SingleChoice(
                id = "m2_s1",
                waePrompt = "Look at netflow-dev12.log first. What timing and volume pattern stands out across those four flows?",
                instruction = "Identify the observed traffic cadence.",
                options = listOf(
                    "Irregular large file uploads every 12 minutes",
                    "Regular ~300-second (5-minute) intervals with consistent ~612B out / ~1420B in sizes",
                    "Continuous streaming over port 22",
                    "Randomized ports every 30 seconds"
                ),
                correctIndex = 1,
                hints = listOf(
                    "Compare the timestamps 02:00:04Z, 02:05:05Z, 02:10:03Z, and 02:15:04Z.",
                    "Every flow occurs ~5 minutes (300s) apart on port 443 with near-identical byte counts."
                ),
                explanation = "The flows repeat every ~300 seconds (+/- 1s) to 203.0.113.50:443 with nearly identical byte counts—a classic periodic polling signature.",
                alternativeNote = "The connections are brief (0.4s) on TCP/443, not continuous SSH or randomized ports.",
                rubricCategory = RubricCategory.EVIDENCE_SELECTION,
                xpWeight = 20
            ),
            MissionStep.MultiSelect(
                id = "m2_s2",
                waePrompt = "Periodicity alone trips up junior analysts. Which contextual clues in DNS, TLS, and CMDB argue for caution before calling this malicious C2?",
                instruction = "Select all observations that show plausible benign context.",
                options = listOf(
                    "The host is a CI-Build-Agent running BuildKit Runner with a documented 300s health poll",
                    "The TLS SNI and valid certificate match telemetry-check.buildkit.example",
                    "The destination used port 443 instead of port 80",
                    "DNS resolves cleanly to 203.0.113.50 matching the TLS SNI"
                ),
                correctIndices = setOf(0, 1, 3),
                hints = listOf(
                    "Port 443 alone is common to both benign services and malicious C2, so ignore port 443 as a benign proof.",
                    "Check asset-dev-12.txt, tls-meta.txt, and dns-beacon.log for legitimate software/certificate alignment."
                ),
                explanation = "BuildKit Runner's 300s health check, valid *.buildkit.example certificate, and consistent DNS/SNI all align with a benign updater or health poll—whereas using port 443 proves nothing by itself.",
                rubricCategory = RubricCategory.CORE_FINDING,
                xpWeight = 30
            ),
            MissionStep.SingleChoice(
                id = "m2_s3",
                waePrompt = "Remember: socket-to-PID mapping on dev-12 was offline during this window. How should you classify this pattern right now?",
                instruction = "Choose the most accurate investigative assessment.",
                options = listOf(
                    "Confirmed C2 beacon — isolate host immediately",
                    "Confirmed benign — close ticket permanently",
                    "Inconclusive — periodic pattern matches expected BuildKit polling, but endpoint PID attribution is missing",
                    "DNS tunneling attack — block all port 53 traffic"
                ),
                correctIndex = 2,
                hints = listOf(
                    "Can you prove BuildKit Runner (and not an injected process mimicking it) opened those sockets without endpoint PID logs?",
                    "Periodicity + valid domain make it plausible benign software, yet missing PID telemetry leaves it inconclusive."
                ),
                explanation = "Periodicity is a clue, not proof of C2—and a matching CMDB entry without process-to-socket attribution is not final proof of safety either. Marking it inconclusive avoids false alarms and blind trust.",
                alternativeNote = "Declaring confirmed C2 ignores strong benign context; declaring confirmed benign ignores the telemetry blind spot.",
                rubricCategory = RubricCategory.TIMELINE_ACCURACY,
                xpWeight = 25
            ),
            MissionStep.MultiSelect(
                id = "m2_s4",
                waePrompt = "What targeted follow-up evidence would let us resolve whether this beacon is legitimate BuildKit polling or masquerading traffic?",
                instruction = "Select the best next investigative artifacts to collect.",
                options = listOf(
                    "Endpoint network-connection telemetry linking PID/image path to dst 203.0.113.50:443",
                    "Authenticated proxy or host HTTP log showing the URI/User-Agent inside TLS",
                    "Rebooting the core DNS resolver",
                    "Verify whether buildkit.example is an approved vendor domain in change management"
                ),
                correctIndices = setOf(0, 1, 3),
                hints = listOf(
                    "You need process attribution on dev-12, application-layer context, and vendor verification.",
                    "Rebooting DNS destroys cache state and yields zero investigative evidence."
                ),
                explanation = "PID-to-socket attribution, TLS-decrypted proxy/application logs, and vendor domain verification directly close the gap without disrupting production.",
                rubricCategory = RubricCategory.UNCERTAINTY_HANDLING,
                xpWeight = 25
            )
        ),
        coreLesson = "Repetitive network intervals are an investigative clue, not standalone proof of Command & Control. Always pair flow periodicity with process attribution and domain context.",
        observedFacts = listOf(
            "dev-12 (192.0.2.88) connected to 203.0.113.50:443 every ~300 seconds with ~612B out / ~1420B in.",
            "TLS SNI and valid certificate match telemetry-check.buildkit.example."
        ),
        corroboratedFacts = listOf(
            "DNS resolution and TLS SNI both point consistently to telemetry-check.buildkit.example (203.0.113.50)."
        ),
        inferences = listOf(
            "The cadence strongly resembles BuildKit Runner's documented 300s health-check behavior."
        ),
        unknowns = listOf(
            "Which exact local process (PID/binary) initiated the connections during the 02:00Z–02:20Z endpoint telemetry gap."
        ),
        badgeId = "badge_corroborator"
    )

    val missionParentProcess = MissionData(
        id = "mission_03_parent",
        channelId = "endpoint-echo",
        title = "Parent Process",
        topic = "Process ancestry & execution context",
        estimatedMinutes = 7,
        animationType = MissionAnimationType.PROCESS_TREE,
        waeIntroSignal = "Endpoint telemetry from FIN-09 captured an unexpected process lineage.",
        briefing = "A script interpreter ran on finance workstation FIN-09 with benign-looking switches, but its parent-child process tree tells a sharper story. Inspect the synthetic process tree and event records to map execution order and identify what telemetry is missing.",
        objectives = listOf(
            "Spot the anomalous parent-child process pair.",
            "Reconstruct the execution chain.",
            "Distinguish what event records prove versus what they omit.",
            "Recommend telemetry to close visibility gaps."
        ),
        evidence = listOf(
            EvidenceArtifact(
                id = "ev_03_tree",
                title = "proc-tree-fin09.txt",
                artifactType = "Process Tree",
                sourceLabel = "EDR Process Snapshot (SIMULATED)",
                sizeLabel = "1.3 KB · SIMULATED",
                analystNote = "Parent-child hierarchy captured on FIN-09.",
                lines = listOf(
                    EvidenceLine("pt1", "09:11:02Z", "PID 1420", "explorer.exe (user=FIN-09\\a.ortiz)", LineSeverity.NORMAL),
                    EvidenceLine("pt2", "09:12:14Z", "PID 4812", "└─ winword.exe --open Q4_Invoice_Review.docx [SIMULATED]", LineSeverity.HIGHLIGHT),
                    EvidenceLine("pt3", "09:12:49Z", "PID 5104", "   └─ pwsh_sim.exe -NoLogo -File C:\\Users\\Public\\check_env.ps1 [INERT]", LineSeverity.WARNING),
                    EvidenceLine("pt4", "09:12:52Z", "PID 5390", "      └─ whoami.exe /all [INERT]", LineSeverity.CORROBORATED)
                )
            ),
            EvidenceArtifact(
                id = "ev_03_events",
                title = "sec-4688-fin09.txt",
                artifactType = "Event Records",
                sourceLabel = "Host Security Log (SIMULATED)",
                sizeLabel = "1.7 KB · SIMULATED",
                analystNote = "Process creation events (4688) only; script block logging is disabled.",
                lines = listOf(
                    EvidenceLine("ev1", "09:12:14Z", "EVT-4688", "New=winword.exe PID=4812 Parent=explorer.exe(1420)", LineSeverity.NORMAL),
                    EvidenceLine("ev2", "09:12:49Z", "EVT-4688", "New=pwsh_sim.exe PID=5104 Parent=winword.exe(4812)", LineSeverity.WARNING),
                    EvidenceLine("ev3", "09:12:52Z", "EVT-4688", "New=whoami.exe PID=5390 Parent=pwsh_sim.exe(5104)", LineSeverity.HIGHLIGHT)
                )
            ),
            EvidenceArtifact(
                id = "ev_03_cmdline",
                title = "cmdline-audit.txt",
                artifactType = "Command-Line Audit",
                sourceLabel = "CLI Capture (SIMULATED)",
                sizeLabel = "0.9 KB · SIMULATED",
                analystNote = "Arguments only—file content of check_env.ps1 was purged before collection.",
                lines = listOf(
                    EvidenceLine("cl1", "09:12:49Z", "CMD", "pwsh_sim.exe -NoLogo -File C:\\Users\\Public\\check_env.ps1", LineSeverity.WARNING),
                    EvidenceLine("cl2", "09:13:01Z", "NOTE", "File C:\\Users\\Public\\check_env.ps1 not present on disk at triage time.", LineSeverity.HIGHLIGHT)
                )
            ),
            EvidenceArtifact(
                id = "ev_03_scope",
                title = "telemetry-scope.txt",
                artifactType = "Telemetry Gap Note",
                sourceLabel = "FIN-09 Policy Config",
                sizeLabel = "0.6 KB · SIMULATED",
                analystNote = "Important collection boundaries.",
                lines = listOf(
                    EvidenceLine("sc1", "POLICY", "LOGGING", "ScriptBlockLogging=Disabled | ModuleLogging=Disabled | DNS_Client_Log=Enabled", LineSeverity.WARNING),
                    EvidenceLine("sc2", "POLICY", "HASH", "SHA-256 process hashing was not enabled on EVT-4688.", LineSeverity.NORMAL)
                )
            )
        ),
        steps = listOf(
            MissionStep.SingleChoice(
                id = "m3_s1",
                waePrompt = "Command-line strings can look mundane on their own. Looking at the process tree on FIN-09, which parent-child relationship is most anomalous?",
                instruction = "Select the unusual parent-child spawn.",
                options = listOf(
                    "explorer.exe spawning winword.exe",
                    "winword.exe spawning pwsh_sim.exe",
                    "explorer.exe running under user a.ortiz",
                    "The OS launching explorer.exe at logon"
                ),
                correctIndex = 1,
                hints = listOf(
                    "Office word processors normally open documents—do they normally spawn command shells?",
                    "winword.exe (PID 4812) spawning pwsh_sim.exe (PID 5104) is a classic suspicious Office child-process pattern."
                ),
                explanation = "Users routinely launch Word from explorer.exe, but a word processor spawning a PowerShell-like shell (pwsh_sim.exe) pointing to C:\\Users\\Public\\ strongly warrants investigation.",
                alternativeNote = "explorer.exe -> winword.exe is standard interactive document launch behavior.",
                rubricCategory = RubricCategory.CORE_FINDING,
                xpWeight = 35
            ),
            MissionStep.TimelineOrder(
                id = "m3_s2",
                waePrompt = "Map the exact execution sequence recorded across the tree and EVT-4688.",
                instruction = "Order the process ancestry from root parent to final child.",
                items = listOf(
                    TimelineEventItem("p_who", "whoami.exe /all (PID 5390)", "09:12:52Z"),
                    TimelineEventItem("p_word", "winword.exe opens Q4_Invoice_Review.docx (PID 4812)", "09:12:14Z"),
                    TimelineEventItem("p_exp", "explorer.exe interactive shell (PID 1420)", "09:11:02Z"),
                    TimelineEventItem("p_pwsh", "pwsh_sim.exe runs check_env.ps1 (PID 5104)", "09:12:49Z")
                ),
                correctOrderIds = listOf("p_exp", "p_word", "p_pwsh", "p_who"),
                hints = listOf(
                    "Follow the timestamps and Parent PID pointers from 09:11:02Z to 09:12:52Z.",
                    "explorer.exe (1420) -> winword.exe (4812) -> pwsh_sim.exe (5104) -> whoami.exe (5390)."
                ),
                explanation = "Execution flows cleanly down four generations: explorer.exe -> winword.exe -> pwsh_sim.exe -> whoami.exe over 38 seconds.",
                rubricCategory = RubricCategory.TIMELINE_ACCURACY,
                xpWeight = 25
            ),
            MissionStep.Classification(
                id = "m3_s3",
                waePrompt = "Carefully evaluate what these logs actually prove versus what remains unverified.",
                instruction = "Classify each statement as FACT, INFERENCE, or UNKNOWN.",
                statements = listOf(
                    ClassificationStatement(
                        id = "p3_c1",
                        statement = "winword.exe (PID 4812) spawned pwsh_sim.exe (PID 5104) at 09:12:49Z.",
                        expected = EpistemicLabel.FACT,
                        rationale = "Directly recorded in both the EDR snapshot and EVT-4688."
                    ),
                    ClassificationStatement(
                        id = "p3_c2",
                        statement = "Q4_Invoice_Review.docx likely contained an embedded macro or automated trigger.",
                        expected = EpistemicLabel.INFERENCE,
                        rationale = "Spawning a shell 35 seconds after opening a document strongly suggests a document-borne trigger, though the file itself hasn't been statically inspected."
                    ),
                    ClassificationStatement(
                        id = "p3_c3",
                        statement = "check_env.ps1 exfiltrated finance spreadsheets to an external server.",
                        expected = EpistemicLabel.UNKNOWN,
                        rationale = "ScriptBlockLogging was disabled, the script is missing from disk, and no network telemetry shows exfiltration."
                    )
                ),
                hints = listOf(
                    "Check telemetry-scope.txt: can we see inside check_env.ps1?",
                    "Process spawn = Fact; macro inside docx = Inference; what check_env.ps1 actually did = Unknown."
                ),
                explanation = "Knowing that check_env.ps1 ran does NOT tell you every action it performed when Script Block Logging is disabled and the script was removed.",
                rubricCategory = RubricCategory.UNCERTAINTY_HANDLING,
                xpWeight = 20
            ),
            MissionStep.MultiSelect(
                id = "m3_s4",
                waePrompt = "To eliminate these blind spots on FIN-09 going forward, which telemetry improvements should you recommend?",
                instruction = "Select all high-value telemetry upgrades.",
                options = listOf(
                    "Enable PowerShell Script Block Logging to capture script contents in memory",
                    "Enable process image cryptographic hashing (e.g., SHA-256) on process creation",
                    "Disable explorer.exe across all workstations",
                    "Collect the Q4_Invoice_Review.docx artifact for safe static inspection"
                ),
                correctIndices = setOf(0, 1, 3),
                hints = listOf(
                    "Which options address the missing script body, missing binary hashes, and uninspected document?",
                    "Disabling explorer.exe would break the Windows desktop shell completely."
                ),
                explanation = "Script Block Logging captures executed code even if the file is deleted, process hashing verifies binary integrity, and inspecting the source document confirms the trigger mechanism.",
                rubricCategory = RubricCategory.EVIDENCE_SELECTION,
                xpWeight = 20
            )
        ),
        coreLesson = "Process ancestry exposes suspicious execution chains even when individual command lines look routine—and missing script logging limits what you can claim.",
        observedFacts = listOf(
            "winword.exe (PID 4812) spawned pwsh_sim.exe (PID 5104), which then spawned whoami.exe (PID 5390).",
            "C:\\Users\\Public\\check_env.ps1 was absent from disk at triage."
        ),
        corroboratedFacts = listOf(
            "Both EDR tree and EVT-4688 agree on exact PIDs, parent links, and UTC timestamps."
        ),
        inferences = listOf(
            "Q4_Invoice_Review.docx likely triggered the shell spawn via macro or embedded action."
        ),
        unknowns = listOf(
            "Full contents and side effects of check_env.ps1 due to disabled Script Block Logging."
        ),
        badgeId = "badge_timeline_builder"
    )
}
