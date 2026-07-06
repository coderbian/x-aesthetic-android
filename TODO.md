# X-Aesthetic Android TODO Roadmap

This file is the root progress checklist for the native Android rewrite of X-Aesthetic.

Legend:

- `[ ]` not started
- `[~]` partially done / in progress
- `[x]` done
- `[-]` not applicable or skipped

Design references are expected under:

```text
docs/design_reference/
```

Primary visual references:

```text
samsung_camera_native_reference/screen_quick_bar.png
samsung_camera_native_reference/screen_function_tray.png
camera_viewfinder_settings_refined/screen.png
advanced_camera_settings_popup/screen.png
composition_selection_popup/screen.png
ai_diagnostic_feedback_overlay/screen.png
photo_details_with_options_menu/screen.png
target_style_library/screen.png
updated_skill_radar_dashboard/screen.png
```

Samsung references: interaction/layout inspiration only — see `samsung_camera_native_reference/NOTES.md`.

Stitch references: settings/composition popup structure (secondary to §9.1 in `docs/DESIGN.md`).

**Behavior spec:** `docs/CAMERA_BEHAVIOR.md` — authoritative for tap/long-press, pickers, tray, state, and wiring order.

---

## Priority order

**Complete Camera View first** (Phase 4 → 5 → 6): UI shell, behavior wiring, and capability-aware CameraX integration must finish before Gallery, Progress/Dashboard, and other non-camera screens (Phase 10+).

---

## Phase 0 — Repo Foundation & Migration Baseline

Goal: keep the new native Android repo buildable, documented, and organized before adding major features.

- [x] Create native Android Studio project with Kotlin and Jetpack Compose.
- [x] Rename namespace/package to `com.xaesthetic.app`.
- [x] Create layered package structure: `core`, `domain`, `data`, `service`, `presentation`.
- [x] Add migration docs:
  - [x] `docs/MIGRATION_PLAN.md`
  - [x] `docs/ANDROID_ARCHITECTURE.md`
  - [x] `docs/DEVELOPMENT_WORKFLOW.md`
- [x] Add lightweight analysis abstractions:
  - [x] `AestheticRule`
  - [x] `PhotoAnalysisInput`
  - [x] `RuleFeedback`
- [x] Add helper scripts:
  - [x] `scripts/check.sh`
  - [x] `scripts/test.sh`
  - [x] `scripts/format.sh`
- [x] Verify baseline build and tests with `./gradlew assembleDebug` and `./gradlew test`.

Notes:

- Full plugin runtime is deferred.
- Local AI models are not part of the current MVP.
- Rule-based analysis is undecided and should not be implemented unless approved.

---

## Phase 1 — CameraX Minimal Flow & State Hardening

Goal: make the basic native camera flow stable before styling or AI work.

- [x] Add CameraX dependencies and camera permission.
- [x] Implement minimal camera permission flow.
- [x] Implement back-camera live preview.
- [x] Capture image to app-specific temporary file.
- [x] Navigate to a simple review screen after capture.
- [x] Display the captured image on review screen.
- [x] Add `CameraViewModel` or equivalent state holder for camera/review state.
- [x] Preserve captured image state across rotation/config changes.
- [x] Add basic camera error states: permission denied, camera unavailable, capture failed.
- [x] Keep CameraX binding and capture logic outside Composables.
- [~] Verify on a real Android device.

Acceptance checks:

- [~] App opens camera reliably.
- [~] Capture button saves one image without freezing UI.
- [~] Review screen still shows the captured photo after rotation.
- [x] `./gradlew assembleDebug` passes.
- [x] `./gradlew test` passes.

Notes:

- `CameraViewModel` owns camera permission, readiness, capture, and error state.
- `AppViewModel` persists `capturedPhotoPath` via `SavedStateHandle` for review navigation.
- Camera bind/capture logic stays in `CameraCaptureController`.
- Device-level acceptance still needs manual verification on a physical Android phone.

---

## Phase 2 — Design Reference Setup & Design System

Goal: make screenshots usable by coding agents and establish reusable Compose styling.

- [x] Copy or extract Stitch prototype into `docs/design_reference/`.
- [x] Keep both `screen.png` and `code.html` for each screen folder.
- [-] Add short `NOTES.md` for each major screen explaining purpose, behavior, and simplifications.
- [x] Create Compose theme tokens for:
  - [x] primary ocean blue (+ success green semantic)
  - [x] background/surface colors
  - [x] card surfaces
  - [x] warning/success states
  - [x] rounded shapes
  - [x] spacing constants
- [x] Create reusable UI primitives:
  - [x] `XCard`
  - [x] `XIconButton`
  - [x] `XBottomBar`
  - [x] `XScoreBadge`
  - [x] `XMetricBar`
  - [x] `XChip`
- [x] Ensure design primitives are reusable across camera, review, gallery, style library, and dashboard.

Acceptance checks:

- [x] UI primitives compile and can be previewed.
- [x] Design names and colors are documented.
- [x] No screen-specific hardcoding in shared primitives.

---

## Phase 3 — Camera UI Shell from Screenshots

Goal: recreate the main camera experience without advanced AI logic.

Primary references:

- `camera_viewfinder_settings_refined/screen.png`
- `advanced_camera_settings_popup/screen.png`
- `composition_selection_popup/screen.png`

Tasks:

- [x] Build camera screen layout shell around the existing CameraX preview.
- [x] Add top controls:
  - [x] close/back button
  - [x] flash button placeholder
  - [x] settings dropdown button
- [x] Add bottom controls:
  - [x] gallery shortcut placeholder
  - [x] capture button
  - [x] camera switch placeholder
  - [x] mode selector: amateur/pro placeholder
  - [x] zoom selector placeholder: `0.5`, `1x`, `2`, `5`
- [x] Add viewfinder overlays:
  - [x] 3x3 grid
  - [x] horizon guide placeholder
  - [x] selected composition guide placeholder
- [x] Add camera settings panel:
  - [x] aspect ratio selector: `3:4`, `1:1`, `Full`
  - [x] composition row
  - [x] guide toggles: horizon, composition guide, AI coach
  - [x] advanced settings row
- [x] Add advanced settings popup:
  - [x] timer row
  - [x] HDR row
  - [x] theme row
  - [x] flash row
  - [x] resolution row
  - [x] location row
- [x] Add composition selection popup:
  - [x] Rule of Thirds
  - [x] Golden Ratio
  - [x] Golden Triangle
  - [x] L Shape
  - [x] Diagonal
  - [x] Centered
  - [x] Leading Lines
- [x] Keep all advanced actions as UI-only placeholders until camera behavior is explicitly requested.

Acceptance checks:

- [x] Camera preview still works behind overlays.
- [x] Settings panels open/close smoothly.
- [x] Capture flow still works.
- [x] UI resembles the provided camera screenshots at layout level.
- [x] `./gradlew assembleDebug` passes.

Notes:

- v1 shell from Stitch `design_reference` screenshots (close button, settings panel, zoom `0.5–5`, Thường/Chuyên nghiệp modes).
- Superseded in **layout target** by Phase 4 native quick-bar pattern (`docs/DESIGN.md` §9.1, `docs/CAMERA_BEHAVIOR.md`).
- Quick-bar implementation started in former Phase 3.5; remaining camera work continues in Phase 4–6.

---

## Phase 4 — Camera UI Completion (Native Quick Bar Pattern)

Goal: finish the camera screen layout (all regions, pickers, tray) per `docs/DESIGN.md` §9.1 and `docs/CAMERA_BEHAVIOR.md` before building Gallery, Progress, or other non-camera screens.

Primary references:

- `samsung_camera_native_reference/screen_quick_bar.png`
- `samsung_camera_native_reference/screen_function_tray.png`
- `docs/DESIGN.md` §9.1
- `docs/CAMERA_BEHAVIOR.md`

### Layout shell (done / in progress)

- [x] Top quick bar: Flash / Horizon / Grid / AI Coach
- [x] Bottom capture layout (gallery thumbnail / shutter / switch)
- [x] Mode carousel: AUTO + PROFESSIONAL
- [x] Remove/replace v1 always-visible settings panel as primary shooting UX
- [x] Keep capture flow working after UI revision
- [x] Explicitly exclude VIDEO mode (documented)
- [x] Explicitly exclude Motion Photo (documented)
- [x] Explicitly exclude color/filter mixing (documented)

### Remaining UI (blocking Phase 5+)

- [x] Expandable function tray in shared lens row (`CameraLensFunctionRow`): 2×2 toggle, expand R→L overlay, Close
- [x] Lens selector pill: `1x` / `2` / `3` (zoom `0.5–5` pill removed)
- [x] Ratio Picker UI (selector bar overlays lens/function row)
- [x] Grid Selector UI (long press top bar Grid; tray Grid; settings grid type)
- [x] Timer Picker UI (from tray Timer)
- [-] AI Guide Settings modal skipped; tray AI uses direct toggle synced with top bar
- [x] Camera Settings popup UI (Horizon only)
- [x] Grid overlay variants: all `CompositionGuide` types + Off (Rule of Thirds, Center, Golden Ratio, Diagonal, etc.)
- [x] Horizon overlay placeholder (toggle from Settings)
- [x] AI Coach active state via synced top bar + function tray icon color only
- [x] Gallery thumbnail UI (placeholder + last-capture preview)
- [x] Countdown overlay UI (timer active)
- [ ] Pro control panel UI shell (ISO / shutter / WB / EV / focus) — Phase 6; visible when PROFESSIONAL selected
- [ ] Future NIGHT + PORTRAIT photo modes

Acceptance checks:

- [x] Camera preview still works behind overlays.
- [x] All camera regions present at layout level.
- [x] Capture flow still works.
- [x] UI matches `docs/DESIGN.md` §9.1 and `docs/CAMERA_BEHAVIOR.md` layout.
- [x] `./gradlew assembleDebug` passes.
- [x] `./gradlew test` passes.

Notes:

- Phase 3 Stitch composition/advanced popups remain in codebase as legacy; not required on primary viewfinder surface.
- Do not show controls as fully supported until Phase 6 capability wiring exists.
- PROFESSIONAL mode carousel is UI-only until Phase 6 Pro panel + Camera2Interop.

---

## Phase 5 — Camera Behavior Wiring

Goal: wire all camera UI interactions to `CameraViewModel` state per `docs/CAMERA_BEHAVIOR.md` §3–11, §13. State-only placeholders are OK until Phase 6 CameraX integration. **PROFESSIONAL mode** adds Pro control state and panel behavior in Phase 6 (not placeholder-only).

Reference wiring order (`CAMERA_BEHAVIOR.md` §13):

1. Central `CameraUiState` / events
2. Top bar: Flash, Horizon, Grid, AI Coach
3. Popup/picker state: Ratio, Grid, Timer
4. Tray expand/collapse
5. Grid overlay render by composition guide
6. Lens selector state
7. Timer countdown
8. Capture + timer integration
9. Gallery thumbnail → last capture / review
10. Mode carousel state (AUTO / PROFESSIONAL)
11. Camera Settings + Horizon
12. PROFESSIONAL Pro panel state/events (Phase 6)

Tasks:

- [~] Expand `CameraUiState` toward behavior spec (`compositionGuide`, timer, picker flags, `selectedZoom`, etc.)
- [~] Top bar Flash: cycle Off → Auto → On (UI state; CameraX in Phase 6)
- [x] Ratio selector is tray-only; selecting ratio reopens function tray
- [x] Top bar Grid: tap Off ↔ Rule of Thirds; long press opens selector
- [x] Top bar AI Coach: toggle on/off; synced with tray icon state
- [x] Grid long press + tray Grid → Grid Selector
- [x] Tray expand/collapse; Close; viewfinder tap dismiss
- [x] Tray items: Settings, Flash, Timer, Ratio, Grid, AI Guide (per §7), with synced Flash/AI/grid icon states
- [x] Popup mutual exclusion when multiple pickers open (§11)
- [~] Timer picker + countdown + cancel; capture uses timer (UI wired; full capture-after-countdown polish in Phase 6)
- [x] Camera Settings popup wiring (Horizon only)
- [x] Lens selector: select `1x` / `2` / `3` (UI state)
- [x] Capture closes tray/pickers; mode change closes tray/pickers
- [x] Gallery thumbnail tap → review last capture (until Gallery exists)
- [x] Mode carousel: AUTO / PROFESSIONAL state (selection only; Pro panel in Phase 6)
- [ ] `ProCameraSettings` state + events for ISO / shutter / WB / EV / focus
- [ ] AUTO ↔ PROFESSIONAL transition behavior (reset vs preserve Pro values per spec)
- [ ] Persist mode/ratio/grid/timer in `CaptureMetadata` where applicable
- [ ] Persist Pro settings in `CaptureMetadata` on capture (Phase 6)

Acceptance checks:

- [~] Every control updates shared state; top bar and tray stay in sync.
- [x] Pickers open/close per behavior spec; no overlapping picker chaos.
- [~] Timer countdown blocks capture correctly; cancel works.
- [x] Capture flow still works after wiring.
- [x] `./gradlew test` passes for ViewModel behavior tests.
- [x] PROFESSIONAL mode exposes Pro panel state (controls may be disabled until Phase 6 service wiring).

---

## Phase 6 — Camera Capability, CameraX & PROFESSIONAL Mode

Goal: connect camera UI state to real device capabilities and CameraX. Implement **PROFESSIONAL mode** with manual exposure controls via **Camera2Interop** — not raw Camera2 API in MVP. Hide or disable unsupported controls; no false "supported" UX.

**Camera stack decision (locked):**

- **CameraX** remains the primary stack (`Preview`, `ImageCapture`, lifecycle bind).
- **Camera2Interop** (`camera-camera2`) exposes manual ISO, shutter speed, WB, EV, and focus where the device supports them.
- **Raw Camera2 API** is a future fallback only if CameraX + Camera2Interop cannot meet a specific device requirement (not MVP).

Cross-reference Phase 4 (UI) and Phase 5 (behavior state).

### General capability & CameraX wiring

- [x] Implement `CameraCapabilitiesRepository` (or `CameraCapabilityProbe`) — lenses, flash, ratio, timer, zoom support
- [x] Hide or disable unsupported lens/zoom options (`1x` / `2` / `3`; future ultra-wide / tele)
- [x] Wire flash mode to CameraX when supported
- [~] Wire aspect ratio to capture/preview when supported (CameraX target ratio wired; physical 1:1 crop remains future)
- [x] Wire timer to capture when supported
- [x] Wire lens/zoom selection to CameraX when supported
- [x] Front/back camera switch with capability recompute (flash, zoom, Pro support)
- [x] Tap-to-focus + focus ring when feasible
- [x] Horizon overlay with sensor when feasible (placeholder until then)
- [ ] Location metadata only after privacy decision
- [x] Do not add hardware-heavy features unless tested on real device

### Camera capability detection (PROFESSIONAL prerequisites)

- [x] Query `CameraCharacteristics` per active camera (back/front, lens)
- [x] Query ISO / sensitivity range (`SENSOR_INFO_SENSITIVITY_RANGE`)
- [x] Query shutter speed / exposure time range (`SENSOR_INFO_EXPOSURE_TIME_RANGE`)
- [x] Query AE modes (`CONTROL_AE_AVAILABLE_MODES`) — detect manual exposure support
- [x] Query AWB modes (`CONTROL_AWB_AVAILABLE_MODES`) and manual WB if available
- [x] Query focus modes / manual focus support (`CONTROL_AF_AVAILABLE_MODES`, min focus distance)
- [x] Expose `CameraCapabilities` domain model to ViewModel (supported flags + ranges)
- [x] Recompute capabilities after camera switch or lens change

### PROFESSIONAL mode — domain & service layer

- [x] Define `ProCameraSettings` domain model (ISO, shutter speed, WB, EV, focus distance / AF mode)
- [x] Define `CameraCapabilities` with per-control `supported` + min/max/step where applicable
- [x] Implement `ManualCameraControl` in `service/camera/` using `Camera2CameraControl` + `CaptureRequestOptions`
- [x] Apply manual exposure: `CONTROL_AE_MODE_OFF`, `SENSOR_SENSITIVITY`, `SENSOR_EXPOSURE_TIME`
- [x] Apply WB when supported (`CONTROL_AWB_MODE` or manual color correction)
- [x] Apply EV compensation when AE is not fully manual
- [x] Apply tap-to-focus / manual focus when supported
- [x] Disable or hide control in UI when capability flag is false; optional short “not supported on this device” hint
- [x] Keep all Camera2Interop calls in `service/camera/` — **not** in Composables or ViewModel

### PROFESSIONAL mode — UI & ViewModel

- [x] Pro control panel UI when `cameraMode == Professional` (ISO, shutter, WB, EV, focus)
- [x] Panel uses capability flags to show enabled/disabled/hidden controls
- [x] `CameraViewModel` holds `ProCameraSettings` + applies changes via service callbacks
- [x] AUTO mode: hide Pro panel; use CameraX auto exposure (restore auto AE/AWB on switch)
- [x] PROFESSIONAL mode: show Pro panel; manual values drive `ManualCameraControl`
- [x] Grid icon sync remains independent of mode (top bar + tray)
- [x] Extend `CaptureMetadata` with Pro fields (ISO, shutter ns, WB mode, EV, focus) on capture
- [x] Unit tests for Pro state transitions and capability-gated UI flags

### Future (not MVP)

- [ ] RAW / DNG capture
- [ ] Histogram overlay
- [ ] Raw Camera2 session fallback (only if Camera2Interop insufficient)
- [ ] NIGHT / PORTRAIT photo modes

Acceptance checks:

- [~] Every camera feature degrades safely on unsupported devices (code-gated; physical device matrix still needed).
- [x] PROFESSIONAL controls reflect real device capability; unsupported controls are disabled or hidden.
- [x] Switching AUTO ↔ PROFESSIONAL does not crash or leave camera in inconsistent AE state.
- [x] Captured `CaptureMetadata` includes Pro settings when PROFESSIONAL mode was active.
- [~] Camera preview remains smooth (build verified; physical device verification still needed).
- [~] Capture remains reliable (unit/build verified; physical device verification still needed).
- [ ] Manual verification on a physical Android device.

Notes:

- Phase 1 CameraX minimal flow stays complete (`[x]`); this phase extends `CameraCaptureController` rather than replacing CameraX.
- Do not add local AI, ONNX, Gemma, VIDEO, Motion Photo, or color/filter mixing.

---

## Phase 7 — Persistent Photo Storage & Review Foundation

Goal: move from temporary capture display to app-owned photo records that later support analysis, gallery, and dashboard.

- [ ] Replace cache-only capture flow with app-specific internal photo storage.
- [ ] Define stable photo identifiers.
- [ ] Store basic metadata:
  - [ ] id
  - [ ] file path or URI
  - [ ] created timestamp
  - [ ] capture mode (AUTO / PROFESSIONAL)
  - [ ] selected composition guide
  - [ ] aspect ratio
  - [ ] Pro settings when applicable (ISO, shutter, WB, EV, focus)
- [ ] Implement `LocalPhotoStore` for save/read/delete basics.
- [ ] Decide whether MVP uses JSON metadata, DataStore, or Room.
- [ ] Update review screen to load photo from stored record instead of only in-memory state.
- [ ] Add safe deletion for failed/abandoned temporary files.

Acceptance checks:

- [ ] Captured photo survives app navigation.
- [ ] Photo metadata can be read after app restart if supported by chosen storage.
- [ ] Capture/review flow remains responsive.

---

## Phase 8 — Post-Capture API Analysis Pipeline

Goal: implement the main MVP analysis path using an external API, not local models.

- [ ] Define API-oriented analysis contract:
  - [ ] request input model
  - [ ] response DTO
  - [ ] domain mapping to `PhotoEvaluation`
  - [ ] error model
- [ ] Implement image preprocessing before upload:
  - [ ] resize/downscale
  - [ ] compress
  - [ ] preserve enough quality for analysis
  - [ ] avoid sending full-resolution image unless required
- [ ] Implement `RemotePhotoAnalysisDataSource`.
- [ ] Implement `PhotoAnalysisRepository`.
- [ ] Implement `PostCaptureAnalysisCoordinator`.
- [ ] Support analysis states:
  - [ ] idle
  - [ ] preprocessing
  - [ ] uploading/analyzing
  - [ ] success
  - [ ] error
  - [ ] retrying
- [ ] Map API feedback into shared `RuleFeedback` format where possible.
- [ ] Keep local AI, ONNX, Gemma, and full rule engine out of this phase.
- [ ] Decide later whether a small offline fallback is needed.

Acceptance checks:

- [ ] Review screen can trigger analysis for a captured photo.
- [ ] UI does not freeze while preprocessing/uploading.
- [ ] Network/API errors show recoverable UI.
- [ ] Analysis result maps cleanly to `PhotoEvaluation`.

---

## Phase 9 — Diagnostic Review UI & Explainable Feedback

Goal: make post-capture results understandable and visually close to the prototype.

Primary references:

- `ai_diagnostic_feedback_overlay/screen.png`
- `photo_details_with_options_menu/screen.png`

Tasks:

- [ ] Build review UI with large photo preview.
- [ ] Add score card with overall score.
- [ ] Add details expand/collapse control.
- [ ] Add AI advice block.
- [ ] Add metric bars:
  - [ ] lighting
  - [ ] composition
  - [ ] subject
  - [ ] background
- [ ] Add retake action.
- [ ] Add save-to-library action.
- [ ] Add details screen layout for saved photo.
- [ ] Add photo options menu placeholder:
  - [ ] share
  - [ ] delete
  - [ ] favorite or select
- [ ] Show loading/skeleton state while deep analysis is running.
- [ ] Prefer progressive UX: show available info first, then update when analysis completes.

Acceptance checks:

- [ ] Result UI works with mock data.
- [ ] Result UI works with real API response when available.
- [ ] User can retake or save photo.
- [ ] UI resembles review/detail screenshots at layout level.

---

## Phase 10 — Gallery & Target Style Library

Goal: let users browse saved photos and select target style context for analysis/coaching.

**Deferred until Phase 4–6 (Camera View) is complete.**

Primary reference:

- `target_style_library/screen.png`

Tasks:

- [ ] Implement bottom navigation shell with main destinations:
  - [ ] Camera
  - [ ] Gallery / Library
  - [ ] Progress / Dashboard
- [ ] Implement gallery/library screen groups:
  - [ ] Today
  - [ ] Yesterday
  - [ ] Month sections
- [ ] Show photo thumbnails with score badges.
- [ ] Add chips/filters:
  - [ ] All
  - [ ] Favorites
  - [ ] Portrait
  - [ ] Custom tags later
- [ ] Add selection mode placeholder.
- [ ] Add search placeholder.
- [ ] Add user/avatar placeholder if needed.
- [ ] Add target style selection concept:
  - [ ] style cards
  - [ ] selected style state
  - [ ] pass selected style into analysis request when supported
- [ ] Keep style system simple until API contract needs it.

Acceptance checks:

- [ ] Saved photos appear in gallery.
- [ ] Tapping a photo opens detail/review screen.
- [ ] Empty gallery state is handled.
- [ ] Basic bottom navigation works.

---

## Phase 11 — Progress Dashboard & Learning Loop

Goal: show skill progress based on saved analysis history.

**Deferred until Phase 4–6 (Camera View) is complete.**

Primary reference:

- `updated_skill_radar_dashboard/screen.png`

Tasks:

- [ ] Build dashboard screen layout.
- [ ] Add skill radar placeholder or simple custom chart.
- [ ] Add overall score card.
- [ ] Add skill cards:
  - [ ] lighting
  - [ ] composition
  - [ ] subject
  - [ ] background
- [ ] Add daily/weekly challenge card.
- [ ] Add recent photos strip.
- [ ] Compute dashboard metrics from stored `PhotoEvaluation` history.
- [ ] Handle empty state when not enough analyzed photos exist.
- [ ] Keep chart implementation simple and maintainable.

Acceptance checks:

- [ ] Dashboard works with mock data.
- [ ] Dashboard works with saved analysis history.
- [ ] Empty state guides user back to camera.

---

## Phase 12 — Performance, Reliability & Release Readiness

Goal: make the app stable enough for demo and report.

- [ ] Add performance guardrails for post-capture analysis:
  - [ ] downscaled analysis image
  - [ ] background coroutine/queue
  - [ ] no UI-thread blocking
  - [ ] one deep analysis job at a time if needed
- [ ] Add retry/cancel for API analysis.
- [ ] Add offline/error states.
- [ ] Add basic unit tests for:
  - [ ] image preprocessing
  - [ ] DTO/domain mapping
  - [ ] local photo storage metadata
  - [ ] dashboard metric calculation
- [ ] Add basic UI previews for major screens.
- [ ] Update README with setup/run instructions.
- [ ] Update architecture docs after major flow changes.
- [ ] Run final quality gates:
  - [ ] `./gradlew assembleDebug`
  - [ ] `./gradlew test`
  - [ ] `bash scripts/check.sh`
- [ ] Prepare demo script:
  - [ ] open camera
  - [ ] capture photo
  - [ ] show review
  - [ ] run analysis
  - [ ] save to library
  - [ ] view dashboard

---

## Backlog — Optional / Not MVP

Do not implement these unless explicitly approved.

- [ ] Full microkernel plugin runtime with `PluginManager` and `PluginRegistry`.
- [ ] Rule-based offline evaluator.
- [ ] Real-time AI coaching on preview frames.
- [ ] Local AI models with ONNX/TFLite/Gemma.
- [ ] Saliency map / heatmap overlay.
- [ ] Advanced XAI drawing directly on image.
- [ ] Cloud sync or user accounts.
- [ ] Social sharing features beyond basic Android share intent.
- [-] VIDEO mode (photo-only app).
- [-] Motion Photo.
- [-] Color/filter mixing / magic-wand filters in camera.
- [-] Samsung UI cloning or unsupported Samsung camera features.

---

## Phase history note

Former **Phase 3.5** (camera UI revision) and **Phase 9** (camera feature expansion) were merged into **Phase 4** (UI completion), **Phase 5** (behavior wiring), and **Phase 6** (CameraX/capability + PROFESSIONAL mode) when reordering priorities.

**PROFESSIONAL mode decision (2026):** CameraX remains the primary stack; manual controls ship via Camera2Interop + capability detection in Phase 6. Raw Camera2 is not MVP.
