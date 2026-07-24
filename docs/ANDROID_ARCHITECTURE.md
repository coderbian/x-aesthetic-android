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
│   └── remote        remote analysis + preview hint contracts and implementations
├── domain            entities, repository contracts, camera capability & Pro settings models
├── presentation
│   ├── camera        camera screen, ViewModel, UI state
│   ├── gallery       gallery and photo detail screens
│   ├── dashboard     progress dashboard
│   ├── review        post-capture review
│   └── design        theme tokens and shared UI primitives
└── service
    ├── analysis      preview hint + post-capture orchestration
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
- Permanently deleting an app photo removes its private full image, thumbnail,
  and related Room rows; an exported MediaStore copy remains independent.
- Export copies the selected app-private image to `Pictures/X-Aesthetic` through MediaStore.
- A successful export marks the Room photo as downloaded; repeated export requests skip that photo.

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
| `isDownloaded` | Whether the photo has been exported successfully to the device gallery |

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

### Device gallery export

`DeviceGalleryExporter` owns MediaStore writes and performs file I/O on
`Dispatchers.IO`. `AppViewModel` exports selected photos sequentially, marks
each successful item through `LocalPhotoStore`, and reports aggregate success,
already-downloaded, and failure counts to the UI.

- Android 10+ uses `RELATIVE_PATH` and `IS_PENDING`; no storage permission is required.
- Android 8–9 requests `WRITE_EXTERNAL_STORAGE` before starting the export.
- The downloaded indicator records a successful export by this app. It does not
  monitor later deletion of the exported copy outside X-Aesthetic.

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
- **File I/O** — copy cache → internal storage, thumbnail generation, MediaStore export, delete on photo remove
- **DataStore** — user preferences
- Repository implementations that compose DAO + file access
- **No JSON file persistence** and **no mock seed in production flow**

Legacy note: `LocalPhotoStoreImpl` (JSON + mock seed) is scaffold only and will be replaced by Room-backed repository.

### `data/remote`

- external API analysis boundary
- request/response DTOs and mapping to `photo_evaluations` domain/entity shape
- `FakeRemotePostCaptureAnalysisDataSource` for debug and previews

### `service/image`

- post-capture image preparation (resize/compress for API upload)
- shared capture-style color matrix for GPU live preview and captured-JPEG processing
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

Two distinct orchestration paths — **do not merge** preview hints with post-capture evaluation persistence.

| Coordinator | Pipeline | Persists to Room |
|-------------|----------|------------------|
| `PreviewHintCoordinator` | Preview AI Hint (viewfinder) | **No** |
| `PostCaptureAnalysisCoordinator` | Post-capture Analysis (Review) | **Yes** → `photo_evaluations` |

#### PreviewHintPipeline (Phase 8A — planned)

```text
CameraViewModel (tap AI Coach)
    → grab low-res preview snapshot
    → PreviewHintPreprocessor (resize/compress)
    → RemotePreviewHintDataSource
    → ephemeral hint text → viewfinder overlay
    → clear on leave camera
```

- **Input:** low-res frame + live metadata snapshot (`mode`, `ratio`, `gridMode`, `lensZoom`, `flashMode`, Pro fields when set, optional `targetStyle`).
- **Output:** At most 2 concise hint sentences plus a separate composition guide — **no scores**, no factor metrics.
- **Persistence:** none; temp snapshot files deleted after request; no `photos` / `photo_evaluations` writes.

#### PostCaptureAnalysisPipeline (Phase 8 — implemented)

- coordination: preprocessing → remote analysis → persist `photo_evaluations` via repository
- `PostCaptureAnalysisCoordinator` orchestrates analyze-on-review; Room save happens on **Save photo**, not on hint

### `core/analysis`

- separate API contracts: `PreviewHintRequestDto` / `PreviewHintResponseDto` vs `PostCaptureAnalysisRequestDto` / `PostCaptureAnalysisResponseDto` (see `docs/API_CONTRACT.md`)
- lightweight rule abstraction (`AestheticRule`, `RuleFeedback`) for future local rules — **not** persisted as separate MVP tables
- no plugin manager

## Planned Flow

### Preview AI Hint (viewfinder — on demand)

```mermaid
flowchart TD
    tapAi[Tap AI Coach on viewfinder] --> snapshot[Low-res preview snapshot]
    snapshot --> meta[Live CaptureMetadata snapshot]
    meta --> preHint[PreviewHintPreprocessor]
    preHint --> remoteHint[RemotePreviewHintDataSource]
    remoteHint --> overlay[Viewfinder hint overlay up to 2 sentences plus guide]
    overlay --> leave[User leaves camera]
    leave --> clear[Clear hint state - no Room write]
```

### Capture → Save → Analyze (post-capture)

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
    preprocessor --> remote[RemotePostCaptureAnalysisDataSource]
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

X-Aesthetic has **two AI contracts**. Only post-capture analysis uses the `photo_evaluations` persistence shape.

### Preview AI Hint (ephemeral)

| Aspect | Contract |
|--------|----------|
| Trigger | User taps AI Coach on viewfinder |
| Image | Low-res preview snapshot / frame |
| Metadata | Same fields as post-capture where available: `mode`, `ratio`, `gridMode`, `lensZoom`, `flashMode`, Pro fields, optional `targetStyle` |
| Response | Hint text — **at most 2 sentences** — plus a separate composition guide, Vietnamese or app locale |
| Scores | **None** |
| Persistence | **None** — cleared when leaving camera; no Room tables |

### Post-capture Analysis (persisted)

Remote API responses map into the `photo_evaluations` Room entity:

- factor scores (`lightingScore`, `compositionScore`, `subjectScore`, `backgroundScore`)
- `shortComment` — one sentence for review cards and gallery badges
- `detailedComment` — expanded feedback for photo details
- `mainSuggestion` — primary coaching action
- `provider` — traceability (`fake`, `backend`, `gemini`)

`core/analysis` contracts (`PostCaptureAnalysisRequest`, `RuleFeedback`, `AestheticRule`) remain available for future local rule packs but are not the MVP persistence shape.

## Implemented (baseline)

- CameraX preview and photo capture (Phase 1) — `CameraCaptureController` writes to `cacheDir`
- Camera UI shell and native quick-bar layout (Phase 4)
- Camera behavior wiring for quick bar, tray, pickers, mode carousel (Phase 5)
- Camera capability probe, Camera2Interop Pro mode, manual controls (Phase 6)
- Compose design system tokens (Phase 2)
- Gallery, review, dashboard UI shells with bottom navigation
- Room database + internal photo storage (Phase 7)
- Post-capture fake/API analysis pipeline → `photo_evaluations` (Phase 8)
- Dashboard metrics computed from `photo_evaluations` history (Phase 11)
- Preview AI Hint pipeline — **planned (Phase 8A)**, not yet implemented

## Deferred Systems

The following are intentionally not implemented yet:

- **Preview AI Hint** backend wiring on viewfinder (Phase 8A — contract documented, implementation pending)
- local AI inference
- plugin runtime management
- separate feedback/comment tables in Room
- raw Camera2 `CameraDevice` session (fallback only if Camera2Interop is insufficient)
- continuous realtime frame analysis / streaming coaching (preview hints are **on-demand per tap**, not live stream)
