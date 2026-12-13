# Sprint 0 — Repo Hygiene & Critical Hotfixes

## Applied in this repository branch
- Kept the original SM CHESS source archive at `original/SM_CHESS_original_untouched.zip` as byte-for-byte provenance; it is not used as an active build input.
- Added root `.gitignore` entries for ZIPs, APK/AAB outputs, Gradle/Android build outputs, local configuration and signing secrets.
- Added `ChessBoard.copyForSearch()` which copies all position and castling/en-passant state into an isolated board with its own empty undo history.
- AI move search and hint search now run against the detached snapshot; results are applied only if the original UI board is still the active board.
- Reused a preallocated capture-highlight Paint instead of allocating one inside `onDraw()`.
- Removed `PartCrashHandler` and its custom `Looper.loop()` interception. The standard uncaught-exception logger remains.
- Added JUnit characterization tests for initial-position Perft(1–5) and search snapshot isolation. Direct legacy-engine Perft(1–5) execution with `javac`/`java` passed in the local validation harness.

## Not yet done / not claimed
- Raw AI `Thread` lifecycle has not yet been migrated to cancellable lifecycle-bound execution.
- Kotlin bitboard engine, FIDE draw rules, quiescence search, PSTs and Kotlin parity tests are not implemented by this Sprint 0 commit.
- R8 has not been enabled; keep rules and release smoke tests must be audited first.
- The repository's Gradle wrapper JAR is absent. The wrapper scripts and properties exist, but `./gradlew` cannot start until a valid wrapper JAR is restored.
- No Android SDK/device is available in this execution environment; Gradle sync, APK build and physical phone installation are not verified.

## Required verification
1. Restore/generate the wrapper JAR using a trusted Gradle distribution and verify `./gradlew --version`.
2. Run `./gradlew clean testDebugUnitTest assembleDebug`.
3. Install the debug APK on a physical Android device and test AI move, hint, restart during search, repeated games, undo, and local two-player mode.
4. Do not proceed to Kotlin-engine replacement until these tests pass.
