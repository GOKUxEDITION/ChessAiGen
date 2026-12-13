# ChessAiGen Development Work Log

**Date:** 2026-12-13  
**Repository:** https://github.com/GOKUxEDITION/ChessAiGen  
**Working branch:** `sprint-0/source-preservation-hotfix`  
**Pull request:** https://github.com/GOKUxEDITION/ChessAiGen/pull/2  
**Application ID:** `com.chess.aigen`

## Repository baseline

The `main` branch already contains the Android application source tree: Gradle project files, Kotlin Compose launcher, legacy Java chess engine and Activities, XML layouts, drawable resources, launcher assets, and the original `SM_CHESS_original_untouched.zip` provenance archive. The original source archive remains tracked and unchanged.

## Sprint 0 work committed on the working branch

- Added `ChessBoard.copyForSearch()` to create an isolated board-state snapshot with independent undo history.
- Changed AI move search and hint search to use snapshots instead of the live UI board.
- Added stale-result guards so callbacks from a replaced/restarted board are discarded.
- Reused a preallocated capture-ring Paint object in the board renderer.
- Removed the custom `PartCrashHandler` implementation that repeatedly intercepted `Looper.loop()`; retained the standard uncaught-exception logger.
- Added legacy Java Perft and search-snapshot characterization tests.
- Added root ignore rules for generated output, archives, and signing secrets.
- Added Sprint 0 changelog and SHA-256 manifests for the changed files and full source snapshot.
- Added `.github/workflows/android-ci.yml`. CI provisions JDK 17, Android SDK 35 and Gradle 8.6, generates the missing wrapper JAR in the runner workspace, then runs unit tests and builds a debug APK. JUnit XML reports and APK are uploaded as build artifacts.

## Verification evidence

| Check | Result |
|---|---|
| Direct Java compilation of legacy `ChessBoard` + `ChessMove` and validation harness | PASS |
| Initial-position Perft depth 1 | 20 / 20 — PASS |
| Initial-position Perft depth 2 | 400 / 400 — PASS |
| Initial-position Perft depth 3 | 8,902 / 8,902 — PASS |
| Initial-position Perft depth 4 | 197,281 / 197,281 — PASS |
| Initial-position Perft depth 5 | 4,865,609 / 4,865,609 — PASS |
| Search snapshot isolation harness | PASS |
| GitHub Actions run `49111154091` | **SUCCESS** |
| `:app:testDebugUnitTest` on GitHub Actions | **SUCCESS** |
| `:app:assembleDebug` on GitHub Actions | **SUCCESS** |
| Debug APK artifact | Uploaded; 12,827,996-byte APK inside artifact ZIP |
| Physical Android device test | NOT PERFORMED |

The Perft values above are tests of the preserved Java engine. The passing Gradle unit-test task does not prove Kotlin-engine parity. The CI run used `clean testDebugUnitTest assembleDebug`; it did not run the requested filtered Kotlin engine suite because those Kotlin test classes are not yet implemented in this branch.

## Sprint 1 / Sprint 2 gate

The Kotlin bitboard engine and the three requested Kotlin JUnit suites (`KotlinEnginePerftTest`, `KotlinEngineFideDrawTest`, `KotlinLegacyParityTest`) are not present in this Sprint 0 change set. Sprint 1 must be implemented and all three suites must pass before Sprint 2 begins. No Kotlin parity or Sprint 1 completion is claimed here.

## GitHub publication status

- Working branch pushed: `sprint-0/source-preservation-hotfix`.
- Pull request #2 created against `main`.
- PR remains OPEN and UNMERGED for review.
- The original `main` branch has not been force-pushed or overwritten.
- No release tag was published.
