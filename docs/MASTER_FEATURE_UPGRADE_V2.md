# ChessAiGen — Master Feature Upgrade V2
Status: Product and engineering specification. This document does not claim that listed features are implemented.
Identity: ChessAiGen | applicationId: com.chess.aigen | Kotlin-first Android | preserve original SM CHESS source and behavior.

## Product direction
ChessAiGen is an offline-capable chess game, personal coach, analysis workbench and optional competitive platform. Core chess rules must remain deterministic and authoritative. AI suggestions never execute a move without the player's confirmation. Online results and ratings must be server-validated.

## Existing baseline to preserve
- Original SM CHESS Java engine, Activities, XML layouts, drawables, launcher assets and untouched source archive.
- Existing Kotlin/Compose launcher and compatibility bridge.
- Player vs AI and local two-player entry points.
- Existing difficulty, undo, restart, hint/best-move entry points where present.
- Existing project identity and application ID.
Do not delete the Java engine until Kotlin parity tests pass. Keep migration and product feature work in separate commits.

## Feature catalogue

### A. Core play and rules integrity
1. Player vs AI with calibrated difficulty tiers: Beginner, Casual, Club, Advanced, Expert and Engine.
2. Local two-player pass-and-play, board flip, player names and optional hidden move list between turns.
3. Complete time controls: Bullet, Blitz, Rapid, Classical, custom base time and increment/delay.
4. Legal move highlighting, check indicator, last-move highlight, attacked-square overlay and king-in-check warning.
5. Full promotion chooser (Q/R/B/N), castling, en passant and correct pinned-piece handling.
6. Draw adjudication: stalemate, threefold repetition claim, fivefold repetition automatic draw, 50-move claim, 75-move automatic draw and insufficient material.
7. Resign, offer/accept draw, abort rules, rematch and result confirmation.
8. Board orientation, coordinates, move confirmation, premove (online only), and configurable legal-move hints.
9. Takeback/undo in local play; AI takeback policy and online takeback requests must be explicit and fair.
10. Save/resume with crash-safe checkpoints and recovery after process death.

### B. Chess notation, records and replay
11. SAN move notation with check/checkmate suffixes and disambiguation.
12. FEN import/export with strict validation and variant metadata.
13. PGN import/export including tags, comments, NAG annotations and variations.
14. Move tree with branching analysis variations, bookmarks and annotated critical moments.
15. Replay controls: first, previous, next, last, autoplay and adjustable speed.
16. Search/filter game archive by date, opponent, result, opening, time control and rating.
17. Share PGN/FEN through Android Sharesheet; never upload private games without user action.

### C. AI opponent and analysis lab
18. Difficulty tuning by search budget, depth, randomness and evaluation profile; avoid misleading fixed-ELO claims.
19. Search cancellation, coroutine/lifecycle ownership, time budgets and stale-result protection.
20. Best-move and candidate-move suggestions with explainable principal variation.
21. Blunder, mistake, inaccuracy and missed-win classification using documented evaluation thresholds.
22. Position evaluation, centipawn graph, mate alerts and threat detection.
23. Opening recognition and opening explorer backed by a licensed/local dataset or a clearly disclosed online source.
24. Endgame tablebase integration only where licensing, storage and offline footprint are acceptable.
25. Analysis depth presets, multi-PV, engine configuration and reproducible analysis settings.
26. AI explanations in Hindi, English and Hinglish: explain ideas, not just labels.
27. Post-game review: turning points, tactical misses, opening accuracy and improvement plan.
28. Hint ladder: strategic clue → candidate square/piece → best move; player chooses reveal level.
29. Engine-vs-engine sandbox and position editor for study, not ranked play.
30. Optional Stockfish integration only after license compliance, binary provenance, ABI coverage, performance and attribution review. Do not copy proprietary engines.

### D. Learning and daily practice
31. Daily puzzle with streak, difficulty, solution explanation and offline cached puzzle packs.
32. Tactics trainer: fork, pin, skewer, discovered attack, double check, deflection, decoy and mating patterns.
33. Adaptive puzzle queue based on accuracy, time-to-solve and recurring mistakes.
34. Interactive lessons: rules, checkmates, opening principles, tactics, strategy and endgames.
35. Guided board arrows/highlights with step validation and retry feedback.
36. Beginner practice missions and progressive unlocks; no paywall on essential rules education.
37. Opening repertoire builder with repertoire trees, spaced repetition and personal notes.
38. Endgame drills: king+pawn, opposition, rook endings and basic mating techniques.
39. Coach dashboard: learning time, puzzle accuracy, recurring weaknesses and next recommended lesson.
40. Daily/weekly challenges with clear reset time zone and anti-clock manipulation for online leaderboards.

### E. Rating, profile and competition
41. Separate ratings for Bullet, Blitz, Rapid, Classical and puzzles.
42. Glicko-2 or another documented rating model; show provisional status and confidence, not a fake fixed ELO.
43. Player statistics: W/D/L, streaks, accuracy trend, average move time, openings and color split.
44. Achievement system with transparent unlock conditions.
45. Friend list, profile privacy, block/report and safe display-name controls.
46. Private challenges with invite code and configurable time control.
47. Public matchmaking with rating bands, queue cancellation and rematch.
48. Seasonal leaderboards with server-side rating updates and anti-abuse checks.
49. Tournament rooms: Swiss/arena formats only after pairing, standings, tie-break and disconnect rules are specified.
50. Fair-play review: suspicious pattern signals, appeal path and human review before punitive action. Never claim that a heuristic proves cheating.

### F. Online multiplayer and social
51. Authenticated accounts, guest-to-account migration and secure account recovery.
52. Lobby presence, invite links/codes, reconnect and abandoned-game cleanup.
53. Server-authoritative move validation; client-supplied FEN, clock, result and rating are untrusted.
54. Monotonic ply/version, idempotency keys and transactional move writes to reject stale or duplicate moves.
55. Server clock authority, disconnect grace periods and timeout adjudication.
56. Resign, draw, takeback request, rematch and dispute state machines.
57. Optional chat/emotes with mute, block, report and rate limits; default safe controls.
58. Spectator mode with delayed broadcast option and privacy settings.
59. Network diagnostics and clear offline/connecting/reconnecting states.
60. No online entry point is enabled until authentication, server validation, security rules and abuse tests pass.

### G. Personalization, accessibility and device experience
61. Board themes: classic wood, tournament green, slate, midnight and high-contrast.
62. Piece sets with readable silhouettes and color-blind-safe options.
63. Board coordinates, legal-move dots, destination markers and captured-piece trays.
64. Move sounds, capture/check/checkmate sounds and independent volume controls.
65. Haptics toggle and intensity setting; respect system vibration settings.
66. Hindi and English complete localization; Hinglish coaching as an optional content style.
67. Dynamic type, TalkBack semantics, keyboard/switch navigation and minimum touch targets.
68. Portrait/landscape, tablets, foldables and resizable-window layouts.
69. Left-handed controls, board scale and one-handed interaction settings.
70. Reduced motion, contrast, color-blind patterns and no-color-only status indicators.

### H. Data, reliability and privacy
71. Local-first game database with schema migrations and transactional save.
72. Encrypted account/session secrets using Android Keystore; never store tokens in plain preferences.
73. Optional cloud backup with explicit consent, export and delete-account flow.
74. Sync queue with idempotent writes, retry/backoff, conflict handling and visible sync status.
75. Data portability: export games, profile statistics and learning progress.
76. Privacy dashboard: data collected, purpose, retention and account deletion.
77. Opt-in crash diagnostics; redact tokens, emails, chat and board-private data from logs.
78. Offline mode must remain usable without Firebase, Cloudflare or network access.
79. Storage management for puzzle packs, engine assets and replay data.
80. Graceful recovery from low memory, process death, storage full and interrupted writes.

### I. Product quality and platform features
81. First-run onboarding that teaches board controls and offers skip.
82. Guest mode with local profile; account creation only when cloud features are requested.
83. Home dashboard with Continue Game, Play, Learn, Puzzles, Analysis and Archive.
84. Settings search, reset-to-default and per-feature toggles.
85. Help center, rules glossary, version notes and accessible error explanations.
86. Optional reminders with user-controlled schedule and notification permission requested contextually.
87. Deep links to public puzzles and challenge invites with safe validation.
88. App shortcuts for New Game, Daily Puzzle and Continue.
89. Crash-free session, startup, frame-time and battery metrics with privacy-safe opt-in telemetry.
90. Release channel support: internal, beta and production with migration-safe database upgrades.

## Architecture requirements
- Android: Kotlin, Jetpack Compose, MVVM/Clean Architecture, repository boundary, coroutines/Flow, manual dependency injection unless a deliberate approved change is made.
- Chess domain: pure Kotlin module with immutable position/state boundaries where practical; no Android dependencies in rules/search core.
- Engine migration: keep Java compatibility implementation until perft, rule-edge, AI and replay parity tests pass. Do not run two engines as competing sources of truth.
- Persistence: Room with explicit migrations; FEN/PGN are interchange formats, not substitutes for normalized game records.
- AI: background dispatcher, bounded search, cancellation, deterministic test seeds and benchmark fixtures.
- Online: Firebase Auth/Firestore may provide identity and storage, but legal move validation, clocks, ratings and results require trusted server authority (e.g. Cloud Functions/Workers + Durable Objects) and restrictive rules.
- Cloudflare is optional infrastructure, not a hard dependency for offline play. No Worker/DO is considered deployed until provisioned and tested.
- Security: least privilege, server-side authorization, anti-replay/idempotency, input validation, rate limits, privacy-safe logs and abuse reporting.
- Monetization, if added later, must not alter chess rules, rating integrity or essential accessibility.

## Recommended delivery phases and exit gates
### Phase 01 — Baseline and preservation
Inventory source files, hash original archive, document package/namespace mismatch, build toolchain, dependency licenses and current test coverage. No feature claims without evidence.
Exit: clean source inventory, repeatable build environment and preservation checks.

### Phase 02 — Rules correctness (highest priority)
Kotlin ChessMove/Position/ChessBoard port; special moves; draw rules; SAN/FEN/PGN; perft and regression tests.
Exit: Kotlin-vs-legacy parity and known perft positions pass; no original behavior lost.

### Phase 03 — Game experience
Clock, move list, undo/redo, save/resume, replay, themes, sound/haptics and Hindi/English.
Exit: process-death recovery, clock edge tests, accessibility and localization checks pass.

### Phase 04 — AI and learning
Difficulty calibration, search cancellation, analysis, puzzles, lessons and adaptive training.
Exit: benchmarked budgets, reproducible analysis, content validation and no UI-thread search.

### Phase 05 — Profiles and statistics
Local profile, match archive, rating model, statistics and achievements.
Exit: rating calculations tested; provisional rating and data deletion semantics defined.

### Phase 06 — Online multiplayer
Auth, lobbies, authoritative move service, server clocks, reconnect, moderation and anti-abuse.
Exit: adversarial tests for forged moves, stale writes, duplicate requests, clock tampering, disconnects and account access pass.

### Phase 07 — Release hardening
Accessibility, performance, privacy, backup/restore, dependency/license audit, signed release, device matrix and staged rollout.
Exit: debug/release build, unit/instrumentation/UI tests, static analysis and real-device QA evidence recorded.

## Non-negotiable acceptance tests
- Perft reference positions and legal-move regression for every special rule.
- Castling rights, en passant expiry, all promotion choices, pinned pieces, discovered check and king safety.
- Threefold/fivefold repetition, 50/75 move rules and insufficient material.
- SAN disambiguation, FEN round-trip, PGN round-trip and malformed-input rejection.
- Clock increment, flag fall, pause/resume, backgrounding and process death.
- Undo/redo across captures, promotion, castling and en passant.
- AI cancellation, time-budget enforcement, no stale callbacks and no main-thread search.
- Local save recovery, migration rollback and storage-full handling.
- Online forged FEN/result, wrong-turn move, duplicate ply, stale version, replay attack and simultaneous move race.
- Accessibility, TalkBack, font scaling, localization, tablet/foldable and low-end device checks.

## Known risks / decisions still required
- The legacy engine is Java; full Kotlin migration is not complete until parity is proven.
- Namespace/applicationId history must be reconciled without breaking installed app upgrades or Firebase registration.
- AI strength claims require benchmark evidence; do not label difficulty tiers with an ELO number without calibration.
- Online multiplayer cannot be safely launched with client-only Firestore rules.
- Puzzle/opening datasets and engine binaries require license and provenance review.
- Ratings, tournaments, chat and moderation add operational costs and abuse obligations.
- This specification is an additive roadmap; it does not mean any feature above has been implemented or tested.
