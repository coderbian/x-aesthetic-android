# X-Aesthetic Android

Native Android rebuild of X-Aesthetic using Kotlin, Jetpack Compose, and CameraX.

This repository is the new home for the app. The goal is to ship a fast Android MVP first, then grow into richer camera UI, external analysis, and progress tracking.

## Current Scope

- Kotlin + Jetpack Compose app foundation
- Package namespace `com.xaesthetic.app`
- Layered package structure for migration and future features
- Minimal CameraX flow:
  - runtime camera permission
  - back-camera preview
  - capture to app cache file
  - review screen with retake
- ViewModel-based state for camera and review navigation
- Rotation-safe review state via `SavedStateHandle`
- Post-capture analysis architecture prepared for external API integration
- Lightweight shared feedback contracts for future rule-based and remote analysis
- Design references under `docs/design_reference/`

## Not In Scope Yet

- Screenshot-based polished camera UI
- External API analysis pipeline
- Persistent photo library / gallery
- Dashboard and progress screens
- Local AI models, ONNX, Gemma, or on-device LLMs
- Full plugin runtime (`PluginManager`, `PluginRegistry`)
- Production rule engine

These remain future extensions and are documented in `docs/` and `TODO.md`.

## Project Layout

```text
app/src/main/java/com/xaesthetic/app/
├── core/               # Shared analysis DTOs and rule contracts
├── data/local/         # Local photo storage contracts
├── data/remote/        # Remote analysis contracts
├── domain/             # Domain models and repository contracts
├── presentation/       # App shell, camera/review screens, ViewModels
├── service/camera/     # CameraX binding and capture controller
└── service/            # Image and analysis coordination services
```

## Current User Flow

```text
Open app
→ request camera permission
→ show CameraX preview
→ capture photo to app cache
→ navigate to review screen
→ retake or return to camera
```

## Setup

Copy `.env.example` to `.env` and set your Gemini API key:

```bash
cp .env.example .env
# edit GEMINI_API_KEY in .env
```

`.env` is gitignored; the key is injected at build time via `BuildConfig`.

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

## Docs

- `docs/MIGRATION_PLAN.md`
- `docs/ANDROID_ARCHITECTURE.md`
- `docs/DEVELOPMENT_WORKFLOW.md`
- `TODO.md`

## MVP Direction

The planned next usable flow is:

```text
Capture photo
→ preprocess image
→ send for external analysis
→ map feedback into shared domain format
→ save results locally
→ show review, gallery, and progress screens
```

Rule-based analysis may be added later if it helps offline fallback or fast feedback, but it is not the primary implementation target for this phase.
