# Godot 4 Native Android Build Prompt: WAE: Signal Zero

Use this prompt with a coding assistant or developer working in the Godot 4 editor. The deliverable is a native Android game project, not a native Android game.

---

You are a senior Godot 4 game developer, GDScript engineer, Android game UX designer, and motion-graphics designer. Build a polished, Android-first cybersecurity learning game called **WAE: Signal Zero**.

The app must feel like an original secure-messenger application where a fictional character named **WAE** sends the player cybersecurity investigation missions through themed channels. The player is the only other character. There must be exactly two characters in the narrative: WAE and the player. The player chooses a callsign. Do not add other speaking characters, NPCs, bots, or chat participants.

The goal is to teach cybersecurity, digital forensics, SOC analysis, and Purple Team reasoning through safe, realistic simulations. It is a game, not a real messaging service and not a penetration-testing tool.

## 1. Non-negotiable product requirements

- Build a native Android game using Godot 4.x stable and GDScript. Export an installable APK for testing and an Android App Bundle (AAB) for Google Play release.
- Use Godot Control nodes, Containers, Themes, and touch-friendly layouts. Support portrait orientation and common Android aspect ratios, including narrow 360 px-equivalent screens.
- Use bundled fictional mission data only for this first version. The game must be fully playable offline.
- No backend, login, external API, analytics, or paid service.
- Persist player settings and progress locally.
- The game must run on ordinary non-rooted Android devices. Do not require root access, ADB access for players, or a desktop companion app.
- All evidence, users, domains, IPs, logs, hashes, and organizations must be fictional/synthetic.
- Do not scan networks, connect to targets, execute commands, run exploits, execute malware, or collect device data.
- Do not create an actual user-to-user messaging feature.
- Do not imitate the exact branding or UI of Messenger, WhatsApp, Telegram, Signal, or other products. Create an original messenger-inspired design.
- WAE is the only non-player speaking character.
- Give WAE a polished, believable social-media-inspired profile page.
- Give the player a fully editable personal profile and avatar customizer.
- Do not depend on external image URLs. Create WAE's avatar and visual effects from local textures, vector-like shapes, Godot drawing, shaders, and bundled assets.
- Make the app usable with touch input and no physical keyboard.
- Provide clear “SIMULATED EVIDENCE” labels wherever evidence is displayed.

## 2. Product concept

The player opens a mysterious secure messenger. WAE sends a signal and invites them into a sequence of investigation channels. Each channel contains missions, messages, evidence attachments, interactive questions, hints, and debriefs.

The core loop is:
1. WAE sends a mission briefing.
2. Player opens synthetic evidence.
3. Player inspects and correlates artifacts.
4. Player answers questions or reconstructs a timeline.
5. WAE provides hints if requested.
6. Player submits a finding.
7. WAE gives an evidence-based debrief.
8. Player earns XP and progress.

The educational focus is evidence reasoning:
- Observed fact
- Corroborated fact
- Inference
- Unknown / insufficient evidence

Teach players not to trust one log or timestamp blindly. Missions should reward corroboration and careful uncertainty handling.

## 3. Visual direction

Create a premium, polished dark interface with a subtle cyber-forensics atmosphere.

Suggested palette:
- Background: #080D18
- Main surfaces: #111B2B
- Elevated surfaces: #17243A
- Signal cyan: #39D5E5
- Violet: #9B7BFF
- Success: #42C98A
- Warning: #F2B84B
- Error: #F16B78
- Primary text: #EAF0F8
- Secondary text: #9BAAC0

Design language:
- Modern messenger layout.
- Rounded message bubbles and evidence cards.
- Restrained cyan/violet glow.
- Thin borders and subtle depth.
- A custom WAE avatar with a digital signal motif.
- Monospaced font for logs, hashes, IPs, and code.
- Clean sans-serif for normal chat and navigation.
- Strong contrast and comfortable mobile text sizes.
- Small glitch effect only when a new signal arrives or a channel unlocks.
- Never distort evidence text with effects.
- Add a “Reduce motion” setting and respect it throughout the app.
- Avoid excessive neon, clutter, skulls, weapons, hooded hacker stock imagery, or generic cyber clichés.

The UI should feel like a real, carefully designed product, not a generic admin dashboard.

## 3A. Premium mission animation and glitch direction (mandatory)

Every mission must have its own recognizable, premium-quality animation identity. This is a core product requirement, not optional decoration. Use Godot-native systems and keep all effects local and fictional.

Godot implementation:
- `AnimationPlayer` for authored mission intros, evidence reveals, channel transitions, and debrief sequences.
- `Tween` for smooth card entrances, signal pulses, focus transitions, progress indicators, and subtle UI movement.
- `GPUParticles2D` or `CPUParticles2D` for sparse data motes, packet sparks, and signal bursts. Keep particle counts low for Android.
- Lightweight `ShaderMaterial` effects for scanlines, subtle chromatic separation, signal noise, and brief distortion. Always provide a fallback without shaders.
- `AudioStreamPlayer` for short, optional, bundled sound cues such as signal lock, evidence reveal, and mission completion.

Create a distinct visual signature for each starter mission:
1. The Clock That Lied: digits drift out of sync, a clock-offset waveform flickers into view, then the evidence timeline resolves into a stable sequence.
2. The Quiet Beacon: synthetic packet pulses travel along a stylized network route; repeated intervals illuminate on a rhythm timeline. This is a visual simulation only, not a live network connection.
3. Parent Process: process-tree nodes appear parent-first, child branches connect with animated lines, and the selected node expands into a readable detail panel.
4. The Convenient Log: log rows stream into alignment; conflicting timestamps receive a short amber highlight; corroborating sources connect with thin animated lines.
5. Detection With a Blind Spot: synthetic event tiles pass through a detection gate; matched events flow to one lane and missed/false-positive events to another.

Premium polish requirements:
- Mission opening: 1-2 second signal acquisition sequence, then immediate access to the briefing. Include skip/fast-forward.
- Evidence reveal: scan sweep, subtle edge glow, and clear `SIMULATED EVIDENCE` marker.
- Investigation: selected evidence receives a cyan focus frame; contradictions use amber; corroborated relationships use teal. Animate correlation lines only when relevant.
- Mission completion: clean transition into debrief, concise XP count-up, and badge reveal if earned. No loot-box, casino, or slot-machine effects.
- Use layered depth and restrained parallax sparingly. The messenger UI should feel tactile and premium, not noisy.

Critical readability and accessibility rules:
- Never distort or glitch the evidence text itself while it is being read. Effects may frame or transition around evidence, but logs, code, packet summaries, timestamps, and choices must remain stable and legible.
- Do not use rapid strobing, intense camera shake, or high-frequency flashing. Keep effects comfortable and non-disorienting.
- Add a reduced-motion setting that disables shake, particles, parallax, scan sweeps, and animated distortion, replacing them with fades or static highlights.
- Let players skip nonessential sequences. Never gate mission content behind an animation.
- Use efficient 2D effects; avoid unnecessary 3D scenes and expensive full-screen shaders. Profile on mid-range Android hardware.

## 4. App screens

Implement these screens and connect them with working navigation:

### A. Boot / Signal screen
- Full-screen dark background.
- WAE wordmark.
- Small signal animation or scanline.
- Text: “Establishing secure channel…”
- Brief transition to onboarding or inbox.
- Include a skip option.
- Do not keep the user waiting with a long fake loading screen.

### B. Onboarding
- Introduce WAE in a short message.
- Explain that this is a simulated training environment.
- Let the player enter a callsign.
- Let the player choose from a few simple avatar colors/icons.
- Save the callsign locally.
- CTA: “Enter the channels”.

### C. Inbox / Channels
Create a messenger-style inbox with:
- Header showing WAE identity and player level.
- A compact XP/progress indicator.
- Search or filter field if it fits cleanly.
- Channel rows with original icons, channel name, latest preview, progress, and unread indicator.
- Channel cards should have subtle hover/tap feedback.
- A clear “Continue investigation” card for the next mission.

Create these initial channels:
1. `#signal-intake` — investigation fundamentals
2. `#packet-trail` — network forensics
3. `#endpoint-echo` — endpoint forensics
4. `#web-breach` — web security concepts
5. `#threat-map` — threat intelligence and ATT&CK
6. `#detection-lab` — detection engineering
7. `#incident-room` — complete Purple Team investigations

At least the first three channels should be available in the MVP. Other channels may show as locked with an explanation of the prerequisite, but do not make the UI look unfinished.

### D. Channel conversation
- A top bar with back navigation, channel name, mission progress, and a small WAE status indicator.
- Left-side message bubbles from WAE.
- Right-side message bubbles from the player.
- WAE avatar beside relevant message groups.
- Mission cards embedded in the conversation.
- Evidence attachment cards with artifact type, filename/title, size label (fictional), and “Open evidence”.
- Interactive answer cards embedded in the chat.
- Hint button with progressive hints.
- Bottom composer area that changes according to the current task. Do not build a fake free-text chat box that sends messages nowhere.
- For player answers, show a clear submitted answer bubble and then WAE's response.
- Add a compact mission progress indicator.

### E. Evidence viewer
Create a full-screen or modal evidence viewer optimized for mobile.
Support these artifact types:
- Synthetic event log
- Synthetic process tree
- Synthetic DNS records
- Synthetic HTTP request summary
- Synthetic firewall/network connection summary
- Synthetic file metadata
- Synthetic timeline

Requirements:
- Always show “SIMULATED EVIDENCE”.
- Use monospaced text for raw records.
- Include artifact title, source, and a short explanation.
- Make content scrollable.
- Include copy disabled by default or a clearly safe copy button that only copies fictional sample text.
- Do not open or execute attached files.
- Include close/back navigation.

### F. Mission debrief
Show:
- Mission complete or needs review.
- XP earned.
- Correct reasoning.
- Evidence clues the player found or missed.
- What is observed, corroborated, inferred, and unknown.
- Why the correct answer is supported.
- Why common alternatives are weaker.
- “Review evidence” and “Next mission” actions.
Do not use shaming language. If the player is wrong, teach the reasoning.

### G. WAE social-style profile
Create a polished profile page for WAE that feels like a real social-media profile inside this fictional app:
- Wide cover/banner with custom signal-glitch artwork.
- Large overlapping WAE avatar.
- Display name: `WAE`.
- Handle: `@wae.signal`.
- An in-world role label: `SYSTEM GUIDE`.
- Bio: concise, mysterious, technically credible, and welcoming.
- Status message such as “Monitoring the signal. Waiting for your next investigation.”
- Pinned introduction post written by WAE.
- Activity feed with WAE-authored mission announcements, forensic tips, and channel updates.
- Tabs such as Overview, Activity, and Channels.
- Show truthful product stats such as available channels and authored missions. Do not invent followers, likes, or popularity metrics.
- A “Message WAE” button must open the existing WAE conversation/inbox.
- WAE's profile is read-only.
- No other speaking character or social account may appear.

### H. Player social-style profile and avatar editor
Make the player's profile feel equally polished and personal:
- Cover/banner with selectable color/theme.
- Avatar overlaps the cover banner.
- Display name/callsign.
- Editable unique local handle, for example `@nahiyan.ops`.
- Editable short bio with character counter and sensible maximum length.
- Optional gender presentation selector with `Male`, `Female`, and `Prefer not to display`. This is cosmetic only and must not change missions, dialogue, scoring, access, or difficulty.
- Avatar customizer with selectable illustrated portrait presets, hair options, clothing colors, background colors, and simple accessories. Keep choices respectful and non-stereotyped.
- Profile accent color.
- Preview changes before saving.
- Save and Cancel actions.
- Reset avatar action that does not reset mission progress.
- Tabs such as Overview, Activity, and Achievements.
- Activity feed shows the player's own completed missions and milestones, not posts from other users.
- Display XP, level, badges, completed missions, and skill progress.
- All profile data is stored locally in the MVP.
- Tapping the player's avatar/name in chat opens this profile.
- Editing the profile updates the inbox, chat header, message bubbles, and profile page immediately.
- Provide a default avatar so customization is optional.

Do not add likes, follower counts, public comments, friend requests, public profile discovery, or user-to-user messaging in the MVP.

### I. Settings
Include working controls for:
- Sound on/off.
- Reduced motion on/off.
- Text size (normal/large).
- Reset progress with confirmation.
- About and safety explanation.
- Show that progress is stored locally in this MVP.

## 5. Game mechanics

Implement a deterministic mission engine. Do not rely on an AI API to grade answers.

XP model per mission:
- Core finding: 40 XP
- Evidence selection: 20 XP
- Timeline/order task: 20 XP
- Uncertainty handling: 10 XP
- Optional challenge: 10 XP

Hints can reduce optional bonus XP, but never prevent completion.

Levels:
1. Signal Listener
2. Evidence Scout
3. Packet Analyst
4. Endpoint Investigator
5. Threat Hunter
6. Detection Engineer
7. Purple Operator

Badges:
- First Signal
- Corroborator
- Timeline Builder
- Skeptic
- False-Positive Hunter
- Evidence First

Use Godot's `user://` storage for local persistence so progress survives app restarts. Use `ConfigFile` for small settings and versioned JSON or Resources for profile/progress data. Include robust save/load error handling and a safe reset function.

## 6. Initial missions: implement at least five

Create realistic, internally consistent, fully synthetic missions. Include actual evidence content, answer choices, hints, correct answer keys, and explanations. Avoid placeholder lorem ipsum.

### Mission 1: The Clock That Lied
Channel: `#signal-intake`
Topic: timestamp reliability and corroboration.

Scenario: An endpoint record shows a suspicious process at 10:42, but the endpoint's local clock may have been changed.

Evidence attachments:
- Synthetic endpoint event record.
- Synthetic file metadata record.
- Synthetic DNS resolver log.
- Synthetic firewall connection record.
- A note that explains an uncertain clock offset.

Tasks:
1. Identify which timestamp depends on the endpoint's local clock.
2. Select an independent source that supports or contradicts the sequence.
3. Arrange events into the most defensible timeline.
4. Label a conclusion as fact, inference, or unknown.

Correct lesson: one endpoint timestamp alone is not enough to establish a reliable timeline.

### Mission 2: The Quiet Beacon
Channel: `#packet-trail`
Topic: repeated outbound network connections.

Evidence:
- Synthetic connection summary.
- Synthetic DNS records.
- Fictional host and destination information.

Use only documentation/test IP ranges such as 192.0.2.0/24, 198.51.100.0/24, or 203.0.113.0/24. Use `.test` or `.example` domains.

Tasks:
1. Identify repeated connections.
2. Compare destination, port, interval, and DNS context.
3. Decide whether the pattern is suspicious, benign, or inconclusive.
4. Identify additional evidence needed before claiming command-and-control.

Correct lesson: periodicity is a clue, not proof of C2.

### Mission 3: Parent Process
Channel: `#endpoint-echo`
Topic: process ancestry.

Evidence:
- Synthetic process tree.
- Synthetic Windows event-like records.
- Fictional process command lines that are inert text only.

Tasks:
1. Identify an unusual parent-child relationship.
2. Reconstruct execution order.
3. State what the records do not prove.
4. Recommend additional telemetry.

Correct lesson: process ancestry gives context that a command-line string alone cannot.

### Mission 4: The Convenient Log
Channel: `#incident-room`
Topic: log tampering and cross-source validation.

Evidence:
- Synthetic application log.
- Synthetic proxy summary.
- Synthetic file-system journal extract.
- A known time-offset uncertainty note.

Tasks:
1. Identify contradictions.
2. Rank evidence sources by relevance and independence.
3. Reconstruct a confidence-rated timeline.
4. Write or select a finding that avoids overclaiming.

Correct lesson: corroboration across independent sources is stronger than blindly trusting one log.

### Mission 5: Detection With a Blind Spot
Channel: `#detection-lab`
Topic: detection logic and false positives.

Evidence:
- Synthetic process events with both benign and suspicious examples.

Tasks:
1. Select fields required for a detection.
2. Assemble a simple conceptual detection condition.
3. Test it against benign and suspicious records.
4. Identify one false-positive risk.

Correct lesson: a detection is a hypothesis that must be validated against representative data.

## 7. Mission question types

Implement at least:
- Single-choice question.
- Multi-select question.
- Order/timeline question.
- Fact/inference/unknown classification.

Each question must have:
- Clear instructions.
- A submit action.
- Correct/incorrect feedback.
- Explanation.
- Optional progressive hints.
- Keyboard and screen-reader accessible controls where practical.

For short written answers, use a simple optional text field and a transparent keyword/rubric check, or defer free-text grading. Never pretend that a simplistic keyword check understands a full forensic report.

## 8. Data architecture

Separate mission data from scenes and presentation. Use typed GDScript classes and/or custom Resources (`.tres`) for player profiles, missions, evidence artifacts, mission steps, and progression.

Suggested GDScript architecture:

```gdscript
# EvidenceArtifact.gd
class_name EvidenceArtifact
extends Resource

@export var evidence_id: String
@export var title: String
@export var artifact_type: String
@export var source_label: String
@export var simulated: bool = true
@export_multiline var content: String
@export_multiline var analyst_note: String
```

```gdscript
# MissionData.gd
class_name MissionData
extends Resource

@export var mission_id: String
@export var channel_id: String
@export var title: String
@export_multiline var briefing: String
@export var objectives: Array[String] = []
@export var evidence: Array[EvidenceArtifact] = []
@export var steps: Array[Resource] = []
@export_multiline var debrief: String
@export var xp_reward: int = 0
```

```gdscript
# PlayerProfile.gd
class_name PlayerProfile
extends Resource

@export var display_name: String = "Signal"
@export var handle: String = "@signal"
@export_multiline var bio: String = ""
@export_enum("Male", "Female", "Prefer not to display")
var gender_presentation: String = "Prefer not to display"
@export var avatar_preset: String = "default"
@export var avatar_background: String = "signal_cyan"
@export var accent_color: Color = Color("#39D5E5")
```

Recommended scene structure (adapt as needed):

```text
res://
  project.godot
  scenes/
    boot/Boot.tscn
    onboarding/Onboarding.tscn
    inbox/Inbox.tscn
    channel/Channel.tscn
    mission/MissionFlow.tscn
    evidence/EvidenceViewer.tscn
    profile/WAEProfile.tscn
    profile/PlayerProfile.tscn
    profile/AvatarEditor.tscn
    debrief/Debrief.tscn
    settings/Settings.tscn
  scripts/
    data/
    mission/
    progression/
    storage/
    animation/
  resources/
    missions/
    evidence/
    themes/
  assets/
    fonts/
    textures/
    audio/
    shaders/
```

## 9. Safety and evidence rules

This is a simulation game. It must not perform real-world cyber operations.

- No real scanning, exploitation, credential attacks, phishing, persistence, or exfiltration.
- No malware execution or downloads.
- No real C2 infrastructure.
- No collection of personal data or device files.
- No real credentials, API keys, tokens, or personal identifiers in examples.
- Use fictional organizations and synthetic records.
- Use documentation/test IP ranges and `.test` / `.example` domains.
- Label every artifact as simulated.
- Commands, if ever shown, must be inert examples or explicitly confined to a mock environment.
- Never include a button that executes an attack or connects to a target.
- Teach the distinction between observation, corroboration, inference, and unknown.
- Include “insufficient evidence” as a valid conclusion when appropriate.

## 10. Functional quality requirements

Do not build a static mockup. Make the core experience functional:
- Navigation between all screens.
- Onboarding and callsign saved.
- Channel selection.
- Mission start and progress.
- Evidence viewer opens and closes.
- Question submission and deterministic grading.
- Progressive hints.
- XP calculation.
- Mission completion and debrief.
- Badge and level updates.
- Progress persists after reload.
- Settings work.
- Player can edit and save display name, handle, bio, gender presentation, avatar, accent color, and cover theme.
- Player profile changes immediately appear in chat bubbles, inbox, and headers.
- WAE profile opens and displays its authored activity feed.
- WAE profile is read-only and its Message WAE action opens the existing conversation.
- Reset avatar does not erase mission progress.
- Reset progress works with confirmation.
- Responsive layout.
- No dead buttons.
- No fake composer that implies real messaging.
- No console errors.
- Include empty states and locked-channel explanations.

## 11. Suggested project structure

```text
src/
  app/
    App.tsx
    routes.tsx
  components/
    WaeAvatar.tsx
    ChatBubble.tsx
    ChannelRow.tsx
    EvidenceCard.tsx
    EvidenceViewer.tsx
    MissionCard.tsx
    QuestionCard.tsx
    ProgressBar.tsx
    GlitchText.tsx
  data/
    channels.ts
    missions/
      clock-that-lied.ts
      quiet-beacon.ts
      parent-process.ts
      convenient-log.ts
      detection-blind-spot.ts
    evidence.ts
  features/
    onboarding/
    inbox/
    mission/
    profile/
    settings/
  hooks/
  lib/
    storage.ts
    scoring.ts
    missionEngine.ts
  styles/
  types/
```

Adjust the structure as needed, but keep code maintainable and strongly typed.

## 12. Build sequence

Work in this order:
1. Create the Godot 4 project, Android portrait display settings, theme, and design tokens.
2. Build the boot sequence and onboarding as reusable scenes.
3. Implement inbox, channel list, and messenger-style conversation using Control nodes and Containers.
4. Implement the evidence viewer and touch-friendly evidence interactions.
5. Build the typed GDScript mission engine and deterministic question grading.
6. Add the five complete synthetic mission datasets.
7. Implement hints, scoring, XP, levels, badges, and debrief.
8. Implement WAE's read-only social-style profile and the player's editable profile/avatar customizer.
9. Add local save/load under `user://`, settings, reduced motion, and offline mission access.
10. Add premium mission-specific animation sequences using AnimationPlayer, Tween, particles, and lightweight shaders.
11. Configure Android export templates, package ID, app icon, splash screen, permissions, and APK/AAB export.
12. Test on a real mid-range Android device for touch, safe areas, performance, storage, and lifecycle behavior.

If the environment cannot finish everything in one pass, prioritize a working end-to-end vertical slice:
- onboarding
- inbox
- one complete mission
- evidence viewer
- answer feedback
- debrief
- persisted progress

Then add the remaining missions.

## 13. Final acceptance test

Before declaring the build complete, test this exact flow:
1. Open the app.
2. Complete onboarding with a callsign.
3. Enter the inbox.
4. Open `#signal-intake`.
5. Start “The Clock That Lied”.
6. Open at least two evidence artifacts.
7. Answer all mission questions.
8. Use a hint.
9. Complete the mission.
10. Read the debrief.
11. Verify XP and badge update.
12. Refresh the page.
13. Verify progress remains.
14. Open settings and enable reduced motion.
15. Confirm the interface remains usable.
16. Open WAE's avatar and inspect the WAE profile.
17. Open the player's profile and edit name, handle, bio, gender presentation, and avatar.
18. Save changes and verify they appear in chat and inbox.
19. Reset the avatar and confirm mission progress is unchanged.

Also verify:
- Only WAE and the player appear as speaking characters.
- WAE has a social-style read-only profile with WAE-authored activity.
- The player can customize their own profile; gender presentation is optional and cosmetic.
- There are no fake follower counts, likes, public comments, or user-to-user social features.
- All evidence is synthetic and labeled.
- No real network or device operation occurs.
- The app remains usable on an Android phone.

## 14. What to deliver

Generate the actual working application, not just a design description.

Provide:
- Complete source code.
- A clear project structure.
- All five initial missions with real synthetic evidence and answer explanations.
- Responsive styling.
- Local persistence.
- Setup/run instructions.
- A short list of any features that remain incomplete.

Start by creating the app and implementing the complete first mission end-to-end. Make sensible design decisions without asking unnecessary questions. Do not replace functional requirements with placeholder buttons or static screenshots.

---

**End of prompt.**
