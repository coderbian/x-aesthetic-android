# Development Workflow

Keep changes small, buildable, and aligned with the Android migration scope.

## Default Workflow

1. Read the relevant files before editing
2. Stay within the requested scope
3. Prefer simple Kotlin classes and interfaces
4. Keep business logic out of Composables
5. Keep image or analysis work off the main thread
6. Verify with build and tests after substantive changes

## Commands

```bash
./gradlew assembleDebug
./gradlew test
```

Optional helpers:

```bash
bash scripts/check.sh
bash scripts/test.sh
bash scripts/format.sh
```

## Scope Guardrails

- Do not port Flutter code directly
- Do not add local AI, ONNX, Gemma, or similar stacks in this phase
- Do not introduce a full plugin manager yet
- Do not change Gradle or dependency versions without a clear need
- Do not add VIDEO mode, Motion Photo, or camera color/filter mixing unless explicitly approved
- Do not use mock seed data in production save/load paths
- If mock or sample data is needed, restrict it to debug builds, Compose previews, or fake repository implementations (`FakePhotoRepository`, `FakeRemotePostCaptureAnalysisDataSource`, `FakeRemotePreviewHintDataSource`)

## Storage Guardrails

- Capture writes to `cacheDir` only until the user taps Save
- Save copies to `filesDir/photos/{photoId}.jpg` and generates `filesDir/photos/thumbnails/{photoId}.jpg`
- Structured photo/metadata/evaluation data lives in Room (`photos`, `capture_metadata`, `photo_evaluations`)
- Small user preferences use DataStore — not Room, not JSON files
- Dashboard progress is computed from `photo_evaluations` history — no hardcoded scores or separate progress table
- MediaStore export is future work, not MVP

## Camera UI workflow

When working on camera viewfinder UI:

1. Read `docs/DESIGN.md` §9.1 (authoritative layout spec)
2. Read `docs/design_reference/samsung_camera_native_reference/NOTES.md` for interaction reference
3. Map work to `TODO.md` Phase 3.5 (UI shell) or Phase 9 (CameraX/capability wiring)
4. Keep camera UI dark (`CameraDarkTheme`); non-camera screens use Ocean Light/Dark

## Architecture Guardrails

- `presentation` owns UI entry points and future screen state
- `domain` owns app models and contracts
- `data` owns local and remote implementation details
- `service` owns orchestration and processing
- `core` owns shared analysis DTOs and lightweight reusable contracts

## When Adding New Features

- add or extend a domain contract first
- place implementation in `data` or `service`
- expose structured results back to `presentation`
- keep long-term extension points simple until real requirements appear

## Migration Intent

This repo is not trying to recreate the full legacy architecture immediately. The first priority is a clean Android baseline that can absorb camera, analysis, and UI work incrementally.
