# Sprint 0 — Repo Hygiene & Critical Hotfixes

## Applied in this repository branch
- Kept the original SM CHESS source archive at `original/SM_CHESS_original_untouched.zip` as byte-for-byte provenance; it is not used as an active build input.
- Added root `.gitignore` entries for ZIPs, APK/AAB outputs, Gradle/Android build outputs, local configuration and signing secrets.
- Added `ChessBoard.copyForSearch()` which copies all position and castling/en-passant state into an isolated board with its own empty undo history.
- AI move search and hint search now run against the detached snapshot; results are applied only if the original UI board is still the active board.
- Reused a preallocated capture-highlight Paint instead of allocating one inside `onDraw()`.
- Removed `PartCrashHandler` and its custom `Looper.loop()` interception. The standard uncaught-exception logger remains.
- Added JUnit characterization tests for initial-position Perft(1–5) and search snapshot isolation. Direct legacy-engine Perft(1–5) execution with `javac`/`java` passed in the local validation harness.
- Added GitHub Actions CI. The runner installs JDK 17, Android SDK 35 and Gradle 8.6, generates the absent wrapper JAR in its temporary workspace, then runs `clean testDebugUnitTest assembleDebug`.

## Verification completed
- GitHub Actions run `49111154091`: **SUCCESS**.
- `:app:testDebugUnitTest`: **SUCCESS**.
- `:app:assembleDebug`: **SUCCESS**.
- Debug APK artifact uploaded: `ChessAiGen-debug-apk` (12,827,996-byte APK; artifact archive retained by GitHub for 14 days).
- JUnit XML report artifact is configured for subsequent CI runs.
- Local full source manifest and Sprint 0 manifest both pass `sha256sum -c`.

## Not yet done / not claimed
- Raw AI `Thread` lifecycle has not yet been migrated to cancellable lifecycle-bound execution.
- Kotlin bitboard engine, FIDE draw rules, quiescence search, PSTs and Kotlin parity tests are not implemented by this Sprint 0 change set.
- R8 has not been enabled; keep rules and release smoke tests must be audited first.
- `gradle-wrapper.jar` is not committed to the repository. CI generates it in the ephemeral runner workspace; a local clone still needs a trusted wrapper JAR or a local Gradle installation to regenerate it.
- Physical Android device installation and gameplay testing have not been performed.

## Required next verification
1. Run the debug APK on a physical Android device and test AI move, hint, restart during search, repeated games, undo, and local two-player mode.
2. Implement Sprint 1 Kotlin engine and the three specified JUnit suites.
3. Run `./gradlew testDebugUnitTest --tests "com.chess.aigen.engine.*"` and confirm all three Kotlin test classes pass 100% before Sprint 2.
