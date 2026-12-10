# ChessAiGen feature and migration status

## Preserved and connected now
- Original chess board, legal-move engine, AI, move class and board view source retained.
- Original mode/difficulty/game activities and XML layouts retained.
- Kotlin Compose home screen added as the new launcher.
- Compose home screen opens the original Player vs AI difficulty flow and local two-player flow.
- Display name changed to ChessAiGen.
- applicationId changed to com.chess.aigen.

## Not yet implemented (do not advertise as available)
- Full Kotlin port of ChessBoard / ChessAI / ChessMove.
- Online matchmaking and realtime multiplayer.
- Firebase Auth, Firestore schema, security rules and server-authoritative move validation.
- Chess clock with increment modes.
- Persistent game history, PGN/FEN import-export.
- ELO rating and leaderboard.
- Puzzle engine and daily challenges.
- Full Hindi/English localization and new theme controls.

## Next engineering sequence
1. Add regression tests against the preserved Java engine for legal moves, check, checkmate, stalemate, castling, en passant, promotion, undo and AI turn handling.
2. Port `ChessMove` and `ChessBoard` to Kotlin with parity tests; keep Java implementation until parity passes.
3. Port AI and verify search cancellation / UI-thread safety.
4. Replace legacy Activities and custom View with Compose screens while comparing behavior.
5. Add local persistence and PGN/FEN.
6. Add online backend only after Firebase project configuration and security rules are supplied.
7. Build and test release APK on real Android devices.

## Acceptance gate
A migration item is complete only when its Kotlin implementation passes parity tests and the old feature still works. A feature is not complete because a button or roadmap card exists.
