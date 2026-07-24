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

**Locked decisions:**

| Topic | Decision |
|-------|----------|
| Camera stack | CameraX + Camera2Interop; raw Camera2 not MVP |
| Storage | `cacheDir` capture → `filesDir/photos/` + thumbnails; Room for structured data |
| Room tables | `photos`, `capture_metadata`, `photo_evaluations`, `analysis_jobs` |
| AI (client) | Two pipelines: Preview Hint (ephemeral) + Post-capture Analysis (Room) |
| AI (server) | Android app calls Gemini directly through real remote data sources; first-party backend still pending in **Phase 12** |
| Out of MVP | Local AI/ONNX/Gemma, VIDEO, Motion Photo, plugin runtime |

---

## Current focus

1. **Phase 12** — Harden the live Gemini integration and add a production backend boundary.
2. **Phase 10** — Finish gallery/data polish (empty state, target style, share).
3. **Phase 13** — Release readiness, tests, demo script.

Camera, storage, client-side analysis plumbing, review/gallery/dashboard UI shells are largely **done**.

---

## Phase 0 — Repo Foundation `[x]`

Goal: buildable Kotlin/Compose project with layered packages and docs.

- [x] Android Studio project, `com.xaesthetic.app`, packages `core` / `domain` / `data` / `service` / `presentation`
- [x] Architecture and delivery guidance; `scripts/check.sh`, `test.sh`, `format.sh`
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

- [x] Quick bar (Flash / Horizon / Grid / Capture Style / AI Coach), bottom controls, mode carousel (AUTO / PROFESSIONAL)
- [x] Function tray, lens pill, ratio/grid/timer pickers, countdown overlay, gallery thumbnail
- [x] Composition grid variants, horizon overlay, settings popup, Pro control panel shell
- [x] Preview works behind overlays; capture flow intact
- [-] VIDEO, Motion Photo, free-form color/filter mixing (documented out of scope; curated capture styles are implemented)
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

Goal: client pipeline from review → preprocess → remote → Room. **Uses Gemini in the production factory; fake provider remains for tests.**

- [x] Contract: request DTO, response DTO, mapper → `photo_evaluations`, error model (`docs/API_CONTRACT.md`)
- [x] `ImagePreprocessor`, `PostCaptureAnalysisCoordinator`, `AnalysisQueueManager`
- [x] States: idle / preprocessing / analyzing / success / error / retry
- [x] Wired in `AppViewModel`; results on review, gallery, details, dashboard
- [x] `RemotePostCaptureAnalysisDataSourceImpl` (Gemini) active in `AppViewModel.Factory`; fake remains for tests
- [x] Real Gemini API call — **Phase 12**

---

## Phase 8A — Preview AI Hint (Client) `[x]`

Goal: on-demand viewfinder hints; **never persisted** to Room.

- [x] `PreviewHintCoordinator`, preprocessor, repository, ephemeral UI state
- [x] AI Coach toggle/dismiss; overlay with loading / success / error
- [x] In PROFESSIONAL, Preview Hint cards reserve the Pro panel slot so its actions remain unobscured
- [x] `PreviewSnapshotCapturer` + background snapshot
- [x] Advice includes a recommended composition guide for the current frame
- [x] PROFESSIONAL response includes ISO / shutter / WB / EV suggestions with Apply All / Reject
- [x] PROFESSIONAL prompt uses auto-first, minimal-intervention guidance; ISO + shutter stay paired and EV remains an auto-exposure adjustment
- [x] Preview advice and professional-setting rationale are oriented to the selected capture style without using camera settings to fake preset color
- [x] Apply All capability-checks values, switches suggested controls to manual, and applies the recommended guide
- [x] `RemotePreviewHintDataSourceImpl` (Gemini) active in `CameraViewModel.Factory`; fake remains for tests
- [x] Real Gemini API call — **Phase 12**

---

## Phase 9 — Review & Photo Details UI `[x]`

Goal: post-capture feedback screens.

- [x] Review: full-screen photo, score, AI advice, metric bars, retake / analyze / save actions
- [x] Photo details: pager, metadata sheet, favorite heart, delete with confirm, analysis retry
- [x] Progressive loading (spinners); works with Room + fake analysis data
- [x] Inline details expand on review overlay (metadata via bottom sheet on details only)
- [x] `mainSuggestion` on details screen; skeleton loading for scores
- [x] Share intent; favorite from details menu

---

## Phase 10 — Gallery & Target Style `[x]`

Goal: browse saved photos from Room + files; optional style context for analysis.

- [x] Bottom nav: Camera / Thư viện / Tiến bộ
- [x] Gallery grid (date groups), filters, search placeholder, Samsung-style multi-select + action bar
- [x] Room-backed photo list, thumbnails, favorites, delete (with confirm), empty handling
- [x] Export one or more selected photos to the device gallery through MediaStore, with persistent downloaded indicators
- [x] Photo details from gallery; evaluation states (pending / analyzing / error / success)
- [x] Viewfinder capture-style selector: None (default), Natural, Vivid, Warm, Film, Vintage, Black & White; top-bar quick toggle and synchronized tray selector
- [x] Selected style color effect is rendered directly on the live preview without rebinding CameraX
- [x] Selected style is applied to the captured JPEG off the main thread and persisted as `targetStyle`
- [x] Preview Hint and post-capture evaluation receive style intent; intentional preset traits are not treated as defects

---

## Phase 11 — Progress Dashboard `[x]`

Goal: metrics computed from `photo_evaluations` history only.

- [x] Layout: radar placeholder, overall score, factor cards, challenge card, recent photos, trends
- [x] `RoomDashboardProgressRepository`; no hardcoded scores when history exists
- [x] Empty state guides user to camera

---

## Phase 12 — Backend & Real AI API Integration `[~]`

Goal: move from the current direct-to-Gemini Android integration toward a production backend boundary and harden the live AI path.

App today: both production ViewModel factories use real Gemini-backed remote data sources. Fake providers remain in tests/dev helpers. The first-party backend, environment switching, observability, and production network policy are still pending.

### Infrastructure

- [ ] Backend service (or BaaS) for Preview Hint + Post-capture Analysis endpoints
- [~] Base URL / environment config (dev vs prod); API key uses gitignored `.env`, but Gemini URL is hardcoded and there is no dev/prod switch
- [x] Auth for current provider: Gemini API key via `.env` / `BuildConfig`, with an in-app override
- [~] Timeouts, retry policy, rate limits; structured error responses — OkHttp timeouts and post-capture retry queue exist; rate limits and structured HTTP errors remain

### Android wiring

- [~] Implement `RemotePostCaptureAnalysisDataSource` (HTTP) — real Gemini implementation is active; release/debug provider toggle remains
- [x] Implement `RemotePreviewHintDataSource` (HTTP) — real Gemini implementation is active in `CameraViewModel`
- [x] OkHttp client (`GeminiClient`) in `data/remote` for both AI pipelines
- [~] DI/factory switch: production factories use real providers and tests inject fakes; explicit offline/dev provider switch remains
- [~] Network error UX: clear Preview/Review/Gallery errors and retry paths exist; offline banner and typed network fallback remain

### Contract & quality

- [x] Align live Gemini schemas/mappers with `docs/API_CONTRACT.md`; post-capture scores normalize to 0–1
- [ ] Integration tests against mock server or staging
- [ ] Logging/analytics for analysis latency and failure rates (no PII in logs)
- [~] Document backend setup in `README.md` — current Gemini `.env` setup is documented; backend environments are not

### Acceptance

- [x] Preview Hint returns real model text on device (not fake strings)
- [x] Post-capture analysis maps Gemini scores/comments and persists them to Room
- [x] App remains usable when Gemini is unavailable: clear error states, explicit retry, and queued post-capture retry

---

## Backlog — Optional / Not MVP

Do not implement unless explicitly approved.

- [ ] Plugin runtime, rule-based offline evaluator, saliency/heatmap overlay
- [ ] Local AI (ONNX, TFLite, Gemma), realtime frame streaming analysis
- [ ] Cloud sync, user accounts, social features beyond share intent
- [ ] RAW/DNG, histogram, NIGHT/PORTRAIT modes
- [-] VIDEO, Motion Photo, free-form color/filter mixing, Samsung UI cloning

---

## Phase history (abbreviated)

- **Phase 3.5** merged into Phases 4–6 (native quick-bar camera).
- **2026 — PROFESSIONAL:** CameraX + Camera2Interop; capability-gated manual controls.
- **2026 — Storage:** cache capture → internal files + Room; progress from evaluation history.
- **2026 — Client AI:** both production pipelines call Gemini directly; Phase 12 now focuses on backend separation and production hardening.
