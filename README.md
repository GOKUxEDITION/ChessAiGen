# ChessAiGen

ChessAiGen is an Android chess application project.

## Project status

This repository is the source-of-truth location for the ChessAiGen codebase. The initial commit intentionally establishes repository documentation only; it does not claim that the Android application is implemented or build-verified.

## Confirmed project direction

- Application name: ChessAiGen
- Android package: `com.chess.aigen`
- Primary language: Kotlin
- Runtime modes: offline/local and online
- Legacy source: preserve the original SM CHESS project and its functionality during migration.

## Engineering principles

1. Preserve original source and record provenance before migration.
2. Make changes in focused branches and review them before merging.
3. Do not commit signing keys, credentials, private tokens, or local machine configuration.
4. Keep offline chess play independent from network availability.
5. Validate move legality and match results on the server for online multiplayer.
6. Run automated tests and Android build checks before calling a change complete.
7. Document unverified requirements instead of presenting them as implemented.

## Repository structure

The application source and detailed architecture will be added in reviewed, incremental commits after the original SM CHESS source has been inspected and safely imported.

## Verification status

- Repository bootstrap: documentation only.
- Android build: not yet verified.
- Tests: not yet run.
- Online backend: not deployed.
