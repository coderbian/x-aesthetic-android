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
├── domain            entities and repository contracts
├── presentation
│   ├── camera        camera screen, ViewModel, UI state (Phase 3+)
│   └── design        theme tokens and shared UI primitives
└── service
    ├── analysis      post-capture orchestration
    ├── camera        CameraX binding, capture, future capability probe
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
- selected lens/zoom option
- function tray expanded/collapsed (shared row with lens selector — `CameraLensFunctionRow.kt`)
- sheet/modal visibility (settings, composition picker)

UI renders available options from state; capability flags come from the service layer.

### `domain`

- pure app models
- repository contracts
- no Android UI dependencies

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

- CameraX preview bind and photo capture (`CameraCaptureController`)
- future `CameraCapabilityProbe` — lenses, flash, ratio, timer, zoom support
- capability results exposed to `CameraViewModel`; not queried from Composables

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
    probe[CameraCapabilityProbe] --> vm[CameraViewModel]
    controller[CameraCaptureController] --> vm
    vm --> ui[CameraScreen composables]
```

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

- CameraX preview and photo capture (Phase 1)
- Camera UI shell v1 (Phase 3) — revision tracked in Phase 3.5
- Compose design system tokens (Phase 2)

## Deferred Systems

The following are intentionally not implemented yet:

- realtime frame analysis / live AI coaching on preview
- local AI inference
- plugin runtime management
- advanced persistence stack beyond simple local storage boundaries
- `CameraCapabilityProbe` and full CameraX wiring for flash/ratio/zoom/timer (Phase 9)
