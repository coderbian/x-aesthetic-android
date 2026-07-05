# X-Aesthetic Android

Native Android rebuild of X-Aesthetic using Kotlin and Jetpack Compose.

This repository is the new home for the app. The goal is to ship a fast Android MVP first, then grow into richer camera and analysis features over time.

## Current Scope

- Kotlin + Jetpack Compose app foundation
- Single-module Android Studio project
- Migration-oriented package structure
- Post-capture analysis architecture prepared for external API integration
- Lightweight shared feedback contracts for future rule-based and remote analysis

## Not In Scope Yet

- CameraX implementation
- Local AI models, ONNX, Gemma, or on-device LLMs
- Full plugin runtime (`PluginManager`, `PluginRegistry`)
- Production rule engine

These remain future extensions and are documented as such in `docs/`.

## Project Layout

```text
app/src/main/java/com/example/xaesthetic/
├── core/               # Shared analysis DTOs and rule contracts
├── data/local/         # Local photo storage contracts
├── data/remote/        # Remote analysis contracts
├── domain/             # Domain models and repository contracts
├── presentation/       # App shell and future ViewModels/UI state
└── service/            # Image and analysis coordination services
```

## Build

```bash
./gradlew assembleDebug
./gradlew test
```

Helper scripts:

```bash
bash scripts/check.sh
bash scripts/test.sh
bash scripts/format.sh
```

## Migration Docs

- `docs/MIGRATION_PLAN.md`
- `docs/ANDROID_ARCHITECTURE.md`
- `docs/DEVELOPMENT_WORKFLOW.md`

## MVP Direction

The planned first usable flow is:

```text
Capture photo
→ preprocess image
→ send for external analysis
→ map feedback into shared domain format
→ save results locally
→ show review, gallery, and progress screens
```

Rule-based analysis may be added later if it helps offline fallback or fast feedback, but it is not the primary implementation target for this phase.
