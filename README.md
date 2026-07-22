# X-Aesthetic Android

Native Android rebuild of X-Aesthetic using Kotlin, Jetpack Compose, and CameraX.

This repository contains the Android app and its implemented camera, photo
analysis, gallery, and progress-tracking flows.

## Implemented Scope

- Kotlin + Jetpack Compose app foundation
- Package namespace `com.xaesthetic.app`
- Layered app architecture with Room-backed local storage
- CameraX flow with:
  - runtime camera permission
  - preview, capture, camera controls, and PRO controls where supported
  - review, retake, gallery, and dashboard navigation
- Gemini-backed preview hints and post-capture analysis boundaries
- ViewModel-based UI state and rotation-safe saved state

## Explicitly Out of Scope

- Local AI models, ONNX, Gemma, or on-device LLMs
- Full plugin runtime (`PluginManager`, `PluginRegistry`)
- Production rule engine

These remain explicitly out of scope unless added to `TODO.md`.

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
→ capture and review photo
→ analyze or save it
→ browse results in gallery and dashboard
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

- `docs/ANDROID_ARCHITECTURE.md`
- `docs/CAMERA_BEHAVIOR.md`
- `docs/DESIGN.md`
- `docs/API_CONTRACT.md`
- `TODO.md`
