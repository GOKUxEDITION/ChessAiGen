# ChessAiGen Android Project

## Confirmed identity
- Display name: ChessAiGen
- Application ID: com.chess.aigen
- Application ID is `com.chess.aigen`. Legacy Java namespace remains `com.sm.games` for source compatibility; the new Kotlin launcher package is `com.chess.aigen`.

## What this delivery actually contains
- Exact untouched copy of the uploaded `SM CHESS.zip` at `original/SM_CHESS_original_untouched.zip`.
- Active Android project with the original Java engine, Activities, XML layouts, drawables, launcher assets and other source resources retained.
- New Kotlin + Jetpack Compose launcher dashboard.
- Existing AI and local two-player game entry points are connected from the new launcher.
- New app label and application ID.
- Modernized Gradle Android/Kotlin/Compose configuration.

## Important scope truth
This is a preservation-first Kotlin/Compose migration foundation, **not yet a complete Java-to-Kotlin engine migration or production release**. The original chess engine remains Java to avoid silently replacing or damaging its rules implementation. Online multiplayer, cloud authentication, clock, PGN/FEN persistence, ratings, and puzzles are roadmap items, not working features in this build. Firebase credentials and backend security rules are not supplied.

## Build
1. Open this folder in a current Android Studio.
2. Use JDK 17.
3. Let Android Studio sync Gradle 8.6 and download dependencies.
4. Build `app` / `assembleDebug`.
5. Install the debug APK and test both Play vs AI and Local 2 Player.

The uploaded source archive did not contain a complete Gradle wrapper distribution (wrapper JAR), and this environment has no Android SDK/Gradle installation. Therefore APK compilation and runtime testing have not been verified here.

## Preservation policy
The original ZIP is kept byte-for-byte. Generated build outputs and machine-specific `local.properties` are excluded only from the active working tree; they remain present inside the untouched original archive.
