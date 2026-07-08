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
│   ├── local         Room database, file I/O, DataStore preferences
│   └── remote        remote analysis contracts and implementations
├── domain            entities, repository contracts, camera capability & Pro settings models
├── presentation
│   ├── camera        camera screen, ViewModel, UI state
│   ├── gallery       gallery and photo detail screens
│   ├── dashboard     progress dashboard
│   ├── review        post-capture review
│   └── design        theme tokens and shared UI primitives
└── service
    ├── analysis      post-capture orchestration
    ├── camera        CameraX binding, capture, capability probe, manual controls (Camera2Interop)
    └── image         image preprocessing and thumbnail generation
```

## Storage Architecture (MVP — locked)

X-Aesthetic uses a **three-layer local storage model**: temporary capture files, app-private media files, and structured Room data.

### File storage

| Stage | Path | When |
|-------|------|------|
| Capture (temporary) | `cacheDir/capture_{uuid}.jpg` | Immediately after shutter |
| Full image (saved) | `filesDir/photos/{photoId}.jpg` | User taps Save on review |
| Thumbnail (saved) | `filesDir/photos/thumbnails/{photoId}.jpg` | Generated on Save |

Rules:

- `photoId` is a stable UUID assigned at Save time.
- Retake or abandon before Save deletes the cache file only — no Room write.
- Delete photo removes full image, thumbnail, and all related Room rows.
- **MediaStore / export to device gallery** is future work, not MVP.

### Room Database (MVP tables)

No separate feedback table. AI comments and scores live in `photo_evaluations`.

#### `photos`

| Column | Notes |
|--------|-------|
| `id` | Primary key (UUID) |
| `filePath` | `filesDir/photos/{photoId}.jpg` |
| `thumbnailPath` | `filesDir/photos/thumbnails/{photoId}.jpg` |
| `createdAt` | Save timestamp |
| `favorite` | Boolean |
| `targetStyle` | Optional style context for analysis |
| `source` | e.g. `camera`, `import` (future) |

#### `capture_metadata`

One row per photo (FK `photoId`).

| Column | Notes |
|--------|-------|
| `photoId` | FK → `photos.id` |
| `mode` | AUTO / PROFESSIONAL |
| `ratio` | Aspect ratio at capture |
| `gridMode` | Composition guide / grid type |
| `timer` | Timer seconds |
| `lensZoom` | Selected lens (`1x`, `2`, `3`) |
| `flashMode` | Flash state |
| `iso`, `shutterSpeedNs`, `whiteBalance`, `ev`, `focusMode`, `focusDistance` | Pro fields when applicable |
| `deviceModel` | Optional device identifier |

#### `photo_evaluations`

One or more rows per photo over time; MVP typically one row per save/analysis.

| Column | Notes |
|--------|-------|
| `id` | Primary key |
| `photoId` | FK → `photos.id` |
| `overallScore` | Overall aesthetic score |
| `lightingScore`, `compositionScore`, `subjectScore`, `backgroundScore` | Factor scores |
| `shortComment` | One-sentence AI summary |
| `detailedComment` | 3–4 sentence detailed feedback |
| `mainSuggestion` | Primary actionable suggestion (optional) |
| `analysisStatus` | idle / preprocessing / analyzing / success / error |
| `createdAt` | When evaluation was produced |
| `provider` | Optional: `fake`, `backend`, `gemini`, etc. |

**Not in MVP schema:** `colorScore`, `contrastScore`, `apiVersion`, `rawSummary`, separate feedback/comment tables.

### DataStore (user preferences)

Small, key-value preferences only — not photo or evaluation data:

- theme (light/dark)
- default camera mode (AUTO / PROFESSIONAL)
- default aspect ratio
- AI Coach default on/off

### Progress / dashboard

Dashboard metrics are **computed at read time** from `photo_evaluations` history joined with `photos`. There is no separate progress or streak table in MVP.

- Overall and factor scores = aggregates over `photo_evaluations`
- Trends = latest evaluation vs prior baseline average
- Recent photos = latest `photos` with their evaluations

## Responsibility Split

### `presentation`

- Compose entry points
- `UiState`, `UiEvent`, and `ViewModel` classes per screen
- no heavy image or analysis logic
- no device capability queries inside Composables
- no direct Room or file I/O — use repository interfaces

**Camera UI state:** `CameraViewModel` models at least:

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
- repository contracts (`PhotoRepository`, `PhotoAnalysisRepository`, preference contracts)
- camera domain types, e.g.:
  - `ProCameraSettings` — user-selected manual values
  - `CameraCapabilities` — per-device supported controls and ranges (ISO, exposure time, AE/AWB/AF)
  - `CaptureMetadata` — maps to `capture_metadata` Room entity at save time
- no Android UI dependencies
- no direct `android.hardware.camera2` imports

### `data/local`

- **Room** — `photos`, `capture_metadata`, `photo_evaluations` entities, DAOs, database
- **File I/O** — copy cache → internal storage, thumbnail generation, delete on photo remove
- **DataStore** — user preferences
- Repository implementations that compose DAO + file access
- **No JSON file persistence** and **no mock seed in production flow** (see `docs/DEVELOPMENT_WORKFLOW.md`)

Legacy note: `LocalPhotoStoreImpl` (JSON + mock seed) is scaffold only and will be replaced by Room-backed repository.

### `data/remote`

- external API analysis boundary
- request/response DTOs and mapping to `photo_evaluations` domain/entity shape
- `FakeRemotePhotoAnalysisDataSource` for debug and previews

### `service/image`

- post-capture image preparation (resize/compress for API upload)
- thumbnail generation on Save

### `service/camera`

**Stack strategy:**

| Layer | Role |
|---|---|
| **CameraX** | Primary API: `ProcessCameraProvider`, `Preview`, `ImageCapture`, lifecycle bind |
| **Camera2Interop** | Manual PROFESSIONAL controls via `Camera2CameraControl` + `CaptureRequestOptions` |
| **Raw Camera2** | Future fallback only — not MVP |

Responsibilities:

- `CameraCaptureController` — CameraX preview bind and photo capture to `cacheDir`
- `CameraCapabilitiesRepository` — query `CameraCharacteristics`; expose `CameraCapabilities` to ViewModel
- `ManualCameraControl` — apply ISO, shutter speed, WB, EV, focus through Camera2Interop when supported
- capability results and manual control **must not** be invoked from Composables or ViewModel directly — ViewModel calls service interfaces only

```text
CameraViewModel
    → CameraCaptureController (bind, capture → cacheDir)
    → CameraCapabilitiesRepository (probe on bind / camera switch)
    → ManualCameraControl (apply ProCameraSettings when mode == Professional)
```

**Rules:**

- Composables render `CameraUiState` + capability flags; they do not call Camera2 APIs.
- When a control is unsupported, UI disables or hides it based on `CameraCapabilities`.
- Switching AUTO ↔ PROFESSIONAL is coordinated in ViewModel + service (restore auto AE/AWB in AUTO).

### `service/analysis`

- coordination: preprocessing → remote analysis → persist `photo_evaluations` via repository
- `PostCaptureAnalysisCoordinator` orchestrates the save + analyze pipeline

### `core/analysis`

- shared input contracts (`PhotoAnalysisInput`) for API requests
- lightweight rule abstraction (`AestheticRule`, `RuleFeedback`) for future local rules — **not** persisted as separate MVP tables
- no plugin manager

## Planned Flow

### Capture → Save → Analyze

```mermaid
flowchart TD
    capture[CameraCapture] --> cacheFile["cacheDir/capture_uuid.jpg"]
    cacheFile --> review[ReviewScreen]
    review -->|Retake| discard[Delete cache file]
    review -->|Save| copyFile["filesDir/photos/photoId.jpg"]
    copyFile --> thumb["filesDir/photos/thumbnails/photoId.jpg"]
    copyFile --> roomPhotos[Room: photos + capture_metadata]
    roomPhotos --> coordinator[PostCaptureAnalysisCoordinator]
    coordinator --> preprocessor[ImagePreprocessor]
    preprocessor --> remote[RemotePhotoAnalysisDataSource]
    remote --> roomEval[Room: photo_evaluations]
    roomEval --> gallery[Gallery / Dashboard]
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

Remote API responses map into the `photo_evaluations` Room entity:

- factor scores (`lightingScore`, `compositionScore`, `subjectScore`, `backgroundScore`)
- `shortComment` — one sentence for review cards and gallery badges
- `detailedComment` — expanded feedback for photo details
- `mainSuggestion` — primary coaching action
- `provider` — traceability (`fake`, `backend`, `gemini`)

`core/analysis` contracts (`PhotoAnalysisInput`, `RuleFeedback`) remain available for future local rule packs but are not the MVP persistence shape.

## Implemented (baseline)

- CameraX preview and photo capture (Phase 1) — `CameraCaptureController` writes to `cacheDir`
- Camera UI shell and native quick-bar layout (Phase 4)
- Camera behavior wiring for quick bar, tray, pickers, mode carousel (Phase 5)
- Camera capability probe, Camera2Interop Pro mode, manual controls (Phase 6)
- Compose design system tokens (Phase 2)
- Gallery, review, dashboard UI shells with bottom navigation (scaffold — **pending Room wiring**)
- `LocalPhotoStoreImpl` JSON scaffold with mock seed (**to be replaced**)

## Deferred Systems

The following are intentionally not implemented yet:

- realtime frame analysis / live AI coaching on preview (backend)
- local AI inference
- plugin runtime management
- Room database and internal storage pipeline (Phase 7 — planned, not yet implemented)
- MediaStore export to device photo library
- separate feedback/comment tables in Room
- raw Camera2 `CameraDevice` session (fallback only if Camera2Interop is insufficient)
