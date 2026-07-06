# Android Architecture

This project uses a simple layered Kotlin structure designed for gradual migration from the older Flutter codebase.

## Principles

- Keep UI code separate from business and processing logic
- Prefer small interfaces over early heavy frameworks
- Keep image and analysis work off the main thread
- Preserve shared domain concepts without porting Flutter implementation details

## Package Layout

```text
com.xaesthetic.app
├── core
│   └── analysis      shared feedback DTOs and rule contracts
├── data
│   ├── local         local storage contracts and implementations
│   └── remote        remote analysis contracts and implementations
├── domain            entities, repository contracts, camera capability & Pro settings models
├── presentation
│   ├── camera        camera screen, ViewModel, UI state (Phase 3+)
│   └── design        theme tokens and shared UI primitives
└── service
    ├── analysis      post-capture orchestration
    ├── camera        CameraX binding, capture, capability probe, manual controls (Camera2Interop)
    └── image         image preprocessing
```

## Responsibility Split

### `presentation`

- Compose entry points
- `UiState`, `UiEvent`, and `ViewModel` classes per screen
- no heavy image or analysis logic
- no device capability queries inside Composables

**Camera UI state (Phase 3.5+ target):** `CameraViewModel` should model at least:

- selected aspect ratio
- grid enabled
- horizon guide enabled
- AI Coach enabled
- selected mode (AUTO / PROFESSIONAL)
- `ProCameraSettings` when mode is PROFESSIONAL (ISO, shutter, WB, EV, focus — capability-gated)
- `CameraCapabilities` flags/ranges exposed from service layer (read-only in UI)
- selected lens/zoom option
- function tray expanded/collapsed (shared row with lens selector — `CameraLensFunctionRow.kt`)
- sheet/modal visibility (settings, composition picker)

UI renders available options from state; capability flags come from the service layer.

### `domain`

- pure app models
- repository contracts
- camera domain types, e.g.:
  - `ProCameraSettings` — user-selected manual values
  - `CameraCapabilities` — per-device supported controls and ranges (ISO, exposure time, AE/AWB/AF)
  - `CaptureMetadata` extensions for Pro fields at capture time
- no Android UI dependencies
- no direct `android.hardware.camera2` imports

### `data/local`

- local photo persistence boundary
- app-private file storage implementations later

### `data/remote`

- external API analysis boundary
- request/response mapping later

### `service/image`

- post-capture image preparation
- resize/crop/normalize logic later

### `service/camera`

**Stack strategy:**

| Layer | Role |
|---|---|
| **CameraX** | Primary API: `ProcessCameraProvider`, `Preview`, `ImageCapture`, lifecycle bind |
| **Camera2Interop** | Manual PROFESSIONAL controls via `Camera2CameraControl` + `CaptureRequestOptions` |
| **Raw Camera2** | Future fallback only — not MVP |

Responsibilities:

- `CameraCaptureController` — CameraX preview bind and photo capture
- `CameraCapabilitiesRepository` — query `CameraCharacteristics`; expose `CameraCapabilities` to ViewModel
- `ManualCameraControl` — apply ISO, shutter speed, WB, EV, focus through Camera2Interop when supported
- capability results and manual control **must not** be invoked from Composables or ViewModel directly — ViewModel calls service interfaces only

```text
CameraViewModel
    → CameraCaptureController (bind, capture)
    → CameraCapabilitiesRepository (probe on bind / camera switch)
    → ManualCameraControl (apply ProCameraSettings when mode == Professional)
```

**Rules:**

- Composables render `CameraUiState` + capability flags; they do not call Camera2 APIs.
- When a control is unsupported, UI disables or hides it based on `CameraCapabilities`.
- Switching AUTO ↔ PROFESSIONAL is coordinated in ViewModel + service (restore auto AE/AWB in AUTO).

### `service/analysis`

- coordination between preprocessing, remote analysis, local save, and future rules

### `core/analysis`

- shared input and feedback contracts
- lightweight rule abstraction
- no plugin manager

## Planned Flow

### Post-capture analysis

```mermaid
flowchart TD
    userCapture[UserCapture] --> capturedPhoto[CapturedPhoto]
    capturedPhoto --> imagePreprocessor[ImagePreprocessor]
    imagePreprocessor --> analysisCoordinator[PostCaptureAnalysisCoordinator]
    analysisCoordinator --> remoteDataSource[RemotePhotoAnalysisDataSource]
    analysisCoordinator --> localStore[LocalPhotoStore]
    remoteDataSource --> photoEvaluation[PhotoEvaluation]
    localStore --> savedPhoto[SavedPhoto]
```

### Camera UI and capabilities

```mermaid
flowchart LR
    caps[CameraCapabilitiesRepository] --> vm[CameraViewModel]
    manual[ManualCameraControl] --> controller[CameraCaptureController]
    controller --> vm
    vm --> ui[CameraScreen composables]
    manual --> caps
```

`ManualCameraControl` uses Camera2Interop on the bound CameraX `Camera` instance; it does not replace the CameraX lifecycle graph.

## Analysis Contract Strategy

The app is designed around a normalized feedback format:

- `PhotoAnalysisInput` represents the material being analyzed
- `RuleFeedback` represents guidance in a reusable structure
- `PhotoEvaluation` represents the overall stored result

This allows different future sources to converge on one output model:

- remote API-based evaluation
- rule-based evaluation
- style-specific coaching layers

## Implemented (baseline)

- CameraX preview and photo capture (Phase 1) — `CameraCaptureController` with `Preview` + `ImageCapture`
- Camera UI shell v1 (Phase 3); native quick-bar layout (Phase 4)
- Camera behavior wiring for quick bar, tray, pickers, mode carousel (Phase 5 — partial)
- Compose design system tokens (Phase 2)

## Deferred Systems

The following are intentionally not implemented yet:

- realtime frame analysis / live AI coaching on preview
- local AI inference
- plugin runtime management
- advanced persistence stack beyond simple local storage boundaries
- `CameraCapabilitiesRepository`, `ManualCameraControl`, and full CameraX wiring for flash/ratio/zoom/timer/Pro (Phase 6)
- raw Camera2 `CameraDevice` session (fallback only if Camera2Interop is insufficient)
