# X-Aesthetic Android TODO Roadmap

Root progress checklist for the native Android app (`com.xaesthetic.app`).

Legend:

- `[ ]` not started
- `[~]` partially done / in progress
- `[x]` done
- `[-]` not applicable or skipped

**Key docs:**

- `docs/DESIGN.md` — Ocean Minimalism + Camera Dark UI tokens
- `docs/CAMERA_BEHAVIOR.md` — camera interaction spec
- `docs/ANDROID_ARCHITECTURE.md` — layers, storage, analysis flow
- `docs/API_CONTRACT.md` — Preview Hint vs Post-capture Analysis DTOs
- `docs/MIGRATION_PLAN.md`, `docs/DEVELOPMENT_WORKFLOW.md`

**Locked decisions:**

| Topic | Decision |
|-------|----------|
| Camera stack | CameraX + Camera2Interop; raw Camera2 not MVP |
| Storage | `cacheDir` capture → `filesDir/photos/` + thumbnails; Room for structured data |
| Room tables | `photos`, `capture_metadata`, `photo_evaluations`, `analysis_jobs` |
| AI (client) | Two pipelines: Preview Hint (ephemeral) + Post-capture Analysis (Room) |
| AI (server) | **Not connected yet** — app uses `FakeRemote*` data sources; see **Phase 12** |
| Out of MVP | Local AI/ONNX/Gemma, VIDEO, Motion Photo, MediaStore export, plugin runtime |

---

## Current focus

1. **Phase 12** — Backend & real AI API integration (no production backend today).
2. **Phase 10** — Finish gallery/data polish (empty state, target style, share).
3. **Phase 13** — Release readiness, tests, demo script.

Camera, storage, client-side analysis plumbing, review/gallery/dashboard UI shells are largely **done**.

---

## Phase 0 — Repo Foundation `[x]`

Goal: buildable Kotlin/Compose project with layered packages and docs.

- [x] Android Studio project, `com.xaesthetic.app`, packages `core` / `domain` / `data` / `service` / `presentation`
- [x] Migration + architecture + workflow docs; `scripts/check.sh`, `test.sh`, `format.sh`
- [x] Analysis abstractions: `AestheticRule`, `PostCaptureAnalysisRequest`, `RuleFeedback`
- [x] Baseline `./gradlew assembleDebug` and `./gradlew test`

---

## Phase 1 — CameraX Minimal Flow `[x]`

Goal: stable capture → review without styling or AI.

- [x] Camera permission, back-camera preview, capture to cache, review navigation
- [x] `CameraViewModel` + `AppViewModel` state; rotation-safe capture path
- [x] Error states: permission denied, camera unavailable, capture failed
- [x] `CameraCaptureController` outside Composables
- [x] Device verification (manual)

---

## Phase 2 — Design System `[x]`

Goal: reusable Compose theme and primitives.

- [x] Ocean + Camera Dark tokens (`docs/DESIGN.md`)
- [x] Primitives: `XCard`, `XIconButton`, `XBottomBar`, `XScoreBadge`, `XMetricBar`, `XChip`
- [x] Shared across camera, review, gallery, dashboard

---

## Phase 3–4 — Camera UI `[x]`

Goal: full camera screen per `DESIGN.md` §9.1 and `CAMERA_BEHAVIOR.md`.

- [x] Quick bar (Flash / Horizon / Grid / AI Coach), bottom controls, mode carousel (AUTO / PROFESSIONAL)
- [x] Function tray, lens pill, ratio/grid/timer pickers, countdown overlay, gallery thumbnail
- [x] Composition grid variants, horizon overlay, settings popup, Pro control panel shell
- [x] Preview works behind overlays; capture flow intact
- [-] VIDEO, Motion Photo, color/filter mixing (documented out of scope)
- [ ] Future: NIGHT / PORTRAIT photo modes

---

## Phase 5–6 — Camera Behavior & Capabilities `[x]`

Goal: wire UI state to CameraX; PROFESSIONAL manual controls where supported.

- [x] `CameraUiState` / events; top bar ↔ tray sync; picker mutual exclusion
- [x] Flash, zoom, timer, grid, ratio, mode carousel, tap-to-focus, horizon sensor
- [x] `CameraCapabilitiesRepository`, capability-gated UI, front/back switch
- [x] `ManualCameraControl` (ISO, shutter, WB, EV, focus) via Camera2Interop
- [x] `CaptureMetadata` includes Pro fields; hardware settings re-applied after retake/rebind
- [x] AI Coach toggle + dismiss; preview hint overlay
- [ ] Location metadata (pending privacy decision)

---

## Phase 7 — Photo Storage & Review Foundation `[x]`

Goal: app-owned photos in internal storage + Room.

```text
Capture  → cacheDir/capture_{uuid}.jpg
Save     → filesDir/photos/{photoId}.jpg + thumbnails/
Data     → Room (photos, capture_metadata, photo_evaluations)
Prefs    → DataStore (not yet)
```

- [x] File storage: persist, thumbnail, delete (files + Room), abandoned cache cleanup
- [x] Room entities/DAOs; `RoomLocalPhotoStore`; JSON mock seed removed from production path
- [x] Review: Retake / Analyze Now / Save & Analyze Later; analysis job queue + resume
- [x] Retake discards cache only; save writes Room + internal files
- [ ] DataStore for theme, default mode/ratio, AI Coach default

---

## Phase 8 — Post-Capture Analysis (Client) `[x]`

Goal: client pipeline from review → preprocess → remote → Room. **Uses fake provider in production build today.**

- [x] Contract: request DTO, response DTO, mapper → `photo_evaluations`, error model (`docs/API_CONTRACT.md`)
- [x] `ImagePreprocessor`, `PostCaptureAnalysisCoordinator`, `AnalysisQueueManager`
- [x] States: idle / preprocessing / analyzing / success / error / retry
- [x] Wired in `AppViewModel`; results on review, gallery, details, dashboard
- [x] `FakeRemotePostCaptureAnalysisDataSource` active in `AppViewModel.Factory`
- [ ] Real backend call — **Phase 12**

---

## Phase 8A — Preview AI Hint (Client) `[x]`

Goal: on-demand viewfinder hints; **never persisted** to Room.

- [x] `PreviewHintCoordinator`, preprocessor, repository, ephemeral UI state
- [x] AI Coach toggle/dismiss; overlay with loading / success / error
- [x] `PreviewSnapshotCapturer` + background snapshot
- [x] `FakeRemotePreviewHintDataSource` active in `CameraViewModel.Factory`
- [ ] Real backend call — **Phase 12**

---

## Phase 9 — Review & Photo Details UI `[~]`

Goal: post-capture feedback screens (implemented; minor gaps remain).

- [x] Review: full-screen photo, score, AI advice, metric bars, retake / analyze / save actions
- [x] Photo details: pager, metadata sheet, favorite heart, delete with confirm, analysis retry
- [x] Progressive loading (spinners); works with Room + fake analysis data
- [~] Inline details expand on review overlay (metadata via bottom sheet on details only)
- [~] `mainSuggestion` on details screen; skeleton loading for scores
- [~] Share intent; favorite from details menu

---

## Phase 10 — Gallery & Target Style `[~]`

Goal: browse saved photos from Room + files; optional style context for analysis.

### Done

- [x] Bottom nav: Camera / Thư viện / Tiến bộ
- [x] Gallery grid (date groups), filters, search placeholder, Samsung-style multi-select + action bar
- [x] Room-backed photo list, thumbnails, favorites, delete (with confirm), empty handling
- [x] Photo details from gallery; evaluation states (pending / analyzing / error / success)

### Remaining

- [ ] Target style library UI + persist `photos.targetStyle`
- [ ] Pass `targetStyle` into analysis request when backend supports it
- [ ] Share selected photos (Android share intent)
- [ ] Camera gallery thumbnail: prefer last **saved** Room photo (currently last capture path)
- [ ] Verify empty gallery on fresh install (no debug seed)

---

## Phase 11 — Progress Dashboard `[x]`

Goal: metrics computed from `photo_evaluations` history only.

- [x] Layout: radar placeholder, overall score, factor cards, challenge card, recent photos, trends
- [x] `RoomDashboardProgressRepository`; no hardcoded scores when history exists
- [x] Empty state guides user to camera

---

## Phase 12 — Backend & Real AI API Integration `[ ]`

Goal: replace fake analysis providers with a real backend. **This is the main missing piece for production AI.**

App today: `FakeRemotePostCaptureAnalysisDataSource` and `FakeRemotePreviewHintDataSource` are wired in ViewModel factories. Contracts exist in `docs/API_CONTRACT.md` but no live server is called.

### Infrastructure

- [ ] Backend service (or BaaS) for Preview Hint + Post-capture Analysis endpoints
- [ ] Base URL / environment config (dev vs prod); no secrets in repo
- [ ] Auth if required (API key, JWT, etc.)
- [ ] Timeouts, retry policy, rate limits; structured error responses

### Android wiring

- [ ] Implement `RemotePostCaptureAnalysisDataSource` (HTTP) — replace fake in release/debug toggle
- [ ] Implement `RemotePreviewHintDataSource` (HTTP) — replace fake in `CameraViewModel`
- [ ] OkHttp/Retrofit (or Ktor) client module in `data/remote`
- [ ] DI/factory switch: fake for tests & offline dev, real when `BuildConfig` / user setting enables API
- [ ] Network error UX: offline banner, retry, graceful fallback message (no silent fake in prod)

### Contract & quality

- [ ] Align live API with `docs/API_CONTRACT.md` (request/response fields, score scale 0–1)
- [ ] Integration tests against mock server or staging
- [ ] Logging/analytics for analysis latency and failure rates (no PII in logs)
- [ ] Document backend setup in `README.md`

### Acceptance

- [ ] Preview Hint returns real model text on device (not fake strings)
- [ ] Post-capture analysis persists real scores/comments to Room
- [ ] App usable when backend is down (clear error, retry; optional offline queue later)

---

## Phase 13 — Performance, Reliability & Release `[ ]`

Goal: demo-ready stability.

- [x] Core unit tests: mappers, Room DAO, coordinators, ViewModels, camera state
- [x] Architecture docs updated for Room + internal storage (2026)
- [ ] Android instrumented tests: file storage copy, image preprocessing
- [ ] UI previews for major screens
- [ ] README: setup, run, backend config (after Phase 12)
- [ ] Final gates: `./gradlew assembleDebug`, `./gradlew test`, `scripts/check.sh`
- [ ] Demo script: capture → review → analyze → save → gallery → dashboard

---

## Backlog — Optional / Not MVP

Do not implement unless explicitly approved.

- [ ] Plugin runtime, rule-based offline evaluator, saliency/heatmap overlay
- [ ] Local AI (ONNX, TFLite, Gemma), realtime frame streaming analysis
- [ ] Cloud sync, user accounts, social features beyond share intent
- [ ] MediaStore export to device photo library
- [ ] RAW/DNG, histogram, NIGHT/PORTRAIT modes
- [-] VIDEO, Motion Photo, color/filter mixing, Samsung UI cloning

---

## Phase history (abbreviated)

- **Phase 3.5** merged into Phases 4–6 (native quick-bar camera).
- **2026 — PROFESSIONAL:** CameraX + Camera2Interop; capability-gated manual controls.
- **2026 — Storage:** cache capture → internal files + Room; progress from evaluation history.
- **2026 — Client AI:** full client pipelines with **fake** remote providers; real API = Phase 12.
