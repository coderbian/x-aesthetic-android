# Migration Plan

This document defines what carries over from the Flutter app and what is intentionally deferred in the native Android rebuild.

## Migration Goal

Rebuild X-Aesthetic as a native Android app with:

- Kotlin
- Jetpack Compose
- clean layered structure
- fast post-capture result flow
- external API-based photo analysis

The goal of this phase is scaffolding, not feature parity.

## Carry Over

- The overall product direction: camera-first learning app
- Domain concepts like `CapturedPhoto`, `CaptureMetadata`, and evaluation results
- The post-capture review model with structured scores and AI comments
- App-private local storage for saved photos and analysis results
- A layered architecture that keeps UI, domain, data, and processing concerns separate

## Defer

- Local AI models and inference pipelines
- ONNX, Gemma, llama.cpp, or similar on-device stacks
- Full plugin runtime and registry management
- Production rule-based evaluator
- Realtime AI coaching overlays on preview frames (UI toggle may exist before backend)
- MediaStore export / saving to the device public photo library (MVP uses app-private `filesDir` only)
- Separate Room feedback/comment tables (MVP folds comments into `photo_evaluations`)
- Raw Camera2 `CameraDevice` session (MVP uses CameraX + Camera2Interop only)

## MVP Storage Strategy (locked)

```text
Capture (immediate)  → cacheDir/capture_{uuid}.jpg
Save (user confirms) → filesDir/photos/{photoId}.jpg
Thumbnail            → filesDir/photos/thumbnails/{photoId}.jpg
Structured data      → Room: photos, capture_metadata, photo_evaluations
User preferences     → DataStore (theme, defaults)
Progress / dashboard → computed from photo_evaluations history (no progress table)
```

### Room tables (MVP)

| Table | Purpose |
|-------|---------|
| `photos` | id, filePath, thumbnailPath, createdAt, favorite, targetStyle, source |
| `capture_metadata` | mode, ratio, grid, timer, lens, flash, Pro fields, deviceModel |
| `photo_evaluations` | scores, shortComment, detailedComment, mainSuggestion, analysisStatus, provider |

**Not in MVP:** `colorScore`, `contrastScore`, `apiVersion`, `rawSummary`, separate feedback table.

### AI comment fields

| Field | Content |
|-------|---------|
| `shortComment` | One-sentence summary |
| `detailedComment` | 3–4 sentence detailed feedback |
| `mainSuggestion` | Primary actionable coaching tip (optional) |

### Legacy scaffold to replace

`LocalPhotoStoreImpl` currently persists to JSON (`photos.json`) and seeds mock photos on first load. This is **temporary UI scaffold only**. Production flow must use Room + internal file storage. Mock data belongs in debug/preview/fake repository implementations only.

## MVP camera direction

Photo capture only — no VIDEO, Motion Photo, or in-camera color/filter mixing.

**Camera stack (locked for MVP):**

```text
CameraX (Preview + ImageCapture + lifecycle)
    └── Camera2Interop for PROFESSIONAL manual controls (ISO, shutter, WB, EV, focus)
    └── CameraCapabilitiesRepository probes device support before enabling UI
```

Raw Camera2 API is deferred unless CameraX + Camera2Interop cannot satisfy a specific device requirement.

```text
AUTO / PROFESSIONAL modes
→ AUTO: CameraX auto AE/AWB; Pro panel hidden
→ PROFESSIONAL: Pro panel (ISO, shutter, WB, EV, focus) — capability-gated
→ quick bar: Flash, Horizon, grid, AI Coach
→ lens selector: 1x / 2 / 3 (capability-aware)
→ capture → cacheDir → review (Ocean Minimalism)
→ save → internal storage + Room → analysis → gallery / dashboard
```

Samsung native camera screenshots (`docs/design_reference/samsung_camera_native_reference/`) inform interaction layout, not feature parity or branding.

The preferred Android MVP path is:

```text
photo capture (cacheDir)
→ review
→ save (filesDir + Room)
→ lightweight preprocessing
→ external API analysis
→ persist photo_evaluations
→ gallery and progress UI (read from Room)
```

This keeps the first deliverable simple and supports fast iteration on analysis quality without committing to a local model stack.

## Shared Analysis Contracts

`core/analysis` provides lightweight contracts for future extensibility:

- `PostCaptureAnalysisRequest` — material sent to remote post-capture analysis
- `RuleFeedback` / `AestheticRule` — future local rule packs

MVP persistence uses `photo_evaluations` in Room, not a normalized `RuleFeedback` table. API DTOs map directly to evaluation entity fields.

## Recommended Migration Order

1. Scaffold architecture, docs, and minimal contracts — **done**
2. Replace the template app shell with an Android-specific baseline shell — **done**
3. Add CameraX capture flow (Phase 1) — **done**
4. Revise camera UI to native quick-bar pattern (Phase 4) — **done**
5. Wire camera behavior state (Phase 5) — **done**
6. Camera capability probe + CameraX wiring + PROFESSIONAL mode via Camera2Interop (Phase 6) — **done**
7. **Room + internal storage pipeline** — copy on Save, thumbnails, replace JSON scaffold (Phase 7)
8. **Post-capture API analysis** — persist to `photo_evaluations` (Phase 8)
9. Wire gallery/review/dashboard to Room (Phase 9–11)
10. Release readiness, tests, docs (Phase 12)
11. Revisit rule-based fallback if product needs it

### Phase 7 milestone — Room + internal storage

Deliverables:

- Room entities/DAOs: `photos`, `capture_metadata`, `photo_evaluations`
- Save copies `cacheDir` → `filesDir/photos/{photoId}.jpg` + thumbnail
- Remove JSON `photos.json` and production mock seed
- DataStore for user preferences when needed

Out of scope:

- MediaStore export
- Separate feedback table
- Cloud sync

### Phase 8 milestone — API analysis

Deliverables:

- `RemotePostCaptureAnalysisDataSource` + fake impl for debug
- `PostCaptureAnalysisCoordinator` writes `photo_evaluations`
- Analysis status flow in ViewModel (preprocessing → analyzing → success/error)
- Map API response to `shortComment`, `detailedComment`, `mainSuggestion`, factor scores

Out of scope for this milestone:

- Local AI, ONNX, Gemma
- `colorScore`, `contrastScore`, `apiVersion`, `rawSummary` fields

## Future Extensions

Possible future extensions, not part of this phase:

- full plugin-oriented guidance system
- local rule packs with `RuleFeedback` persistence
- style packs and coaching presets
- optional local AI fallback for offline feedback
- MediaStore export to device gallery
- raw Camera2 fallback for edge-case devices
- RAW/DNG capture and live histogram in PROFESSIONAL mode
