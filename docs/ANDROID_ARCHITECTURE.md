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
├── presentation      app shell, screen state, future ViewModels
└── service
    ├── analysis      post-capture orchestration
    └── image         image preprocessing
```

## Responsibility Split

### `presentation`

- Compose entry points
- future `UiState`, `UiEvent`, and `ViewModel` classes
- no heavy image or analysis logic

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

### `service/analysis`

- coordination between preprocessing, remote analysis, local save, and future rules

### `core/analysis`

- shared input and feedback contracts
- lightweight rule abstraction
- no plugin manager

## Planned Flow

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

## Analysis Contract Strategy

The app is designed around a normalized feedback format:

- `PhotoAnalysisInput` represents the material being analyzed
- `RuleFeedback` represents guidance in a reusable structure
- `PhotoEvaluation` represents the overall stored result

This allows different future sources to converge on one output model:

- remote API-based evaluation
- rule-based evaluation
- style-specific coaching layers

## Deferred Systems

The following are intentionally not implemented in this phase:

- CameraX use cases and binding
- realtime frame analysis
- local AI inference
- plugin runtime management
- advanced persistence stack beyond simple local storage boundaries
