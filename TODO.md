# X-Aesthetic Android TODO Roadmap

This file is the root progress checklist for the native Android rewrite of X-Aesthetic.

Legend:

- `[ ]` not started
- `[~]` partially done / in progress
- `[x]` done

Design references are expected under:

```text
docs/design_reference/
```

Primary visual references:

```text
advanced_camera_settings_popup/screen.png
ai_diagnostic_feedback_overlay/screen.png
camera_viewfinder_settings_refined/screen.png
composition_selection_popup/screen.png
photo_details_with_options_menu/screen.png
target_style_library/screen.png
updated_skill_radar_dashboard/screen.png
organic_minimalism/DESIGN.md
```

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
- [ ] Add short `NOTES.md` for each major screen explaining purpose, behavior, and simplifications.
- [ ] Convert `organic_minimalism/DESIGN.md` into Android-friendly `docs/DESIGN_SYSTEM.md`.
- [ ] Create Compose theme tokens for:
  - [ ] primary green
  - [ ] background/surface colors
  - [ ] card surfaces
  - [ ] warning/success states
  - [ ] rounded shapes
  - [ ] spacing constants
- [ ] Create reusable UI primitives:
  - [ ] `XCard`
  - [ ] `XIconButton`
  - [ ] `XBottomBar`
  - [ ] `XScoreBadge`
  - [ ] `XMetricBar`
  - [ ] `XChip`
- [ ] Ensure design primitives are reusable across camera, review, gallery, style library, and dashboard.

Acceptance checks:

- [ ] UI primitives compile and can be previewed.
- [ ] Design names and colors are documented.
- [ ] No screen-specific hardcoding in shared primitives.

---

## Phase 3 — Camera UI Shell from Screenshots

Goal: recreate the main camera experience without advanced AI logic.

Primary references:

- `camera_viewfinder_settings_refined/screen.png`
- `advanced_camera_settings_popup/screen.png`
- `composition_selection_popup/screen.png`

Tasks:

- [ ] Build camera screen layout shell around the existing CameraX preview.
- [ ] Add top controls:
  - [ ] close/back button
  - [ ] flash button placeholder
  - [ ] settings dropdown button
- [ ] Add bottom controls:
  - [ ] gallery shortcut placeholder
  - [ ] capture button
  - [ ] camera switch placeholder
  - [ ] mode selector: amateur/pro placeholder
  - [ ] zoom selector placeholder: `0.5`, `1x`, `2`, `5`
- [ ] Add viewfinder overlays:
  - [ ] 3x3 grid
  - [ ] horizon guide placeholder
  - [ ] selected composition guide placeholder
- [ ] Add camera settings panel:
  - [ ] aspect ratio selector: `3:4`, `1:1`, `Full`
  - [ ] composition row
  - [ ] guide toggles: horizon, composition guide, AI coach
  - [ ] advanced settings row
- [ ] Add advanced settings popup:
  - [ ] timer row
  - [ ] HDR row
  - [ ] theme row
  - [ ] flash row
  - [ ] resolution row
  - [ ] location row
- [ ] Add composition selection popup:
  - [ ] Rule of Thirds
  - [ ] Golden Ratio
  - [ ] Golden Triangle
  - [ ] L Shape
  - [ ] Diagonal
  - [ ] Centered
  - [ ] Leading Lines
- [ ] Keep all advanced actions as UI-only placeholders until camera behavior is explicitly requested.

Acceptance checks:

- [ ] Camera preview still works behind overlays.
- [ ] Settings panels open/close smoothly.
- [ ] Capture flow still works.
- [ ] UI resembles the provided camera screenshots at layout level.
- [ ] `./gradlew assembleDebug` passes.

---

## Phase 4 — Persistent Photo Storage & Review Foundation

Goal: move from temporary capture display to app-owned photo records that later support analysis, gallery, and dashboard.

- [ ] Replace cache-only capture flow with app-specific internal photo storage.
- [ ] Define stable photo identifiers.
- [ ] Store basic metadata:
  - [ ] id
  - [ ] file path or URI
  - [ ] created timestamp
  - [ ] capture mode
  - [ ] selected composition guide
  - [ ] aspect ratio
- [ ] Implement `LocalPhotoStore` for save/read/delete basics.
- [ ] Decide whether MVP uses JSON metadata, DataStore, or Room.
- [ ] Update review screen to load photo from stored record instead of only in-memory state.
- [ ] Add safe deletion for failed/abandoned temporary files.

Acceptance checks:

- [ ] Captured photo survives app navigation.
- [ ] Photo metadata can be read after app restart if supported by chosen storage.
- [ ] Capture/review flow remains responsive.

---

## Phase 5 — Post-Capture API Analysis Pipeline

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

## Phase 6 — Diagnostic Review UI & Explainable Feedback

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

## Phase 7 — Gallery & Target Style Library

Goal: let users browse saved photos and select target style context for analysis/coaching.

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

## Phase 8 — Progress Dashboard & Learning Loop

Goal: show skill progress based on saved analysis history.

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

## Phase 9 — Camera Feature Expansion

Goal: selectively add camera features after the base camera and UI are stable.

- [ ] Add front/back camera switch.
- [ ] Add flash mode behavior.
- [ ] Add aspect ratio behavior.
- [ ] Add tap-to-focus if feasible.
- [ ] Add zoom behavior if feasible.
- [ ] Add location metadata only after privacy decision.
- [ ] Add Pro mode controls only if required:
  - [ ] EV
  - [ ] ISO placeholder or real support
  - [ ] WB placeholder or real support
  - [ ] focus placeholder or real support
- [ ] Do not add hardware-heavy features unless tested on real device.

Acceptance checks:

- [ ] Every camera feature degrades safely on unsupported devices.
- [ ] Camera preview remains smooth.
- [ ] Capture remains reliable.

---

## Phase 10 — Performance, Reliability & Release Readiness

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
