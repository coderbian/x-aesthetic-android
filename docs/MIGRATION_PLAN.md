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
- Domain concepts like `CapturedPhoto`, `CaptureMetadata`, and `PhotoEvaluation`
- The post-capture review model with structured feedback
- App-private local storage for saved photos and analysis results
- A shared feedback format that future local rules and remote analysis can both use
- A layered architecture that keeps UI, domain, data, and processing concerns separate

## Defer

- Local AI models and inference pipelines
- ONNX, Gemma, llama.cpp, or similar on-device stacks
- Full plugin runtime and registry management
- Production rule-based evaluator
- Realtime AI coaching overlays on preview frames (UI toggle may exist before backend)
- Full CameraX wiring for flash, ratio, zoom, timer, and PROFESSIONAL manual controls until capability probe + Camera2Interop layer exists (Phase 6)
- Raw Camera2 `CameraDevice` session (MVP uses CameraX + Camera2Interop only)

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
→ lens selector: 1x / 2 / 3 (capability-aware in Phase 6)
→ capture → review (Ocean Minimalism)
```

Samsung native camera screenshots (`docs/design_reference/samsung_camera_native_reference/`) inform interaction layout, not feature parity or branding.

The preferred Android MVP path is:

```text
photo capture
→ lightweight preprocessing
→ external API analysis
→ normalized feedback mapping
→ local save
→ review and progress UI
```

This keeps the first deliverable simple and supports fast iteration on analysis quality without committing to a local model stack.

## Shared Feedback Contract

This repo introduces a small shared abstraction:

- `PhotoAnalysisInput`
- `RuleFeedback`
- `AestheticRule`

Purpose:

- future local heuristics can return a consistent format
- remote API responses can be mapped into the same shape
- style-specific guidance can reuse the same output contract

This is not a plugin framework. It is only a compatibility layer for future analysis sources.

## Recommended Migration Order

1. Scaffold architecture, docs, and minimal contracts
2. Replace the template app shell with an Android-specific baseline shell
3. Add CameraX capture flow (Phase 1 — done)
4. Revise camera UI to native quick-bar pattern (Phase 4 — done)
5. Wire camera behavior state (Phase 5 — in progress)
6. **Camera capability probe + CameraX wiring + PROFESSIONAL mode via Camera2Interop** (Phase 6)
7. Add post-capture API analysis integration
8. Add local persistence and review/gallery/dashboard screens
9. Revisit rule-based fallback if product needs it

### Phase 6 milestone — CameraX + Camera2Interop

Deliverables:

- `CameraCapabilitiesRepository` — ISO range, exposure time range, AE/AWB/AF support flags
- `ManualCameraControl` — apply manual exposure through Camera2Interop
- Pro control panel UI + `ProCameraSettings` in ViewModel
- Unsupported controls disabled/hidden with short device message
- `CaptureMetadata` stores Pro values on capture in PROFESSIONAL mode

Out of scope for this milestone:

- Local AI, ONNX, Gemma
- VIDEO, Motion Photo, color/filter mixing
- Raw Camera2 session (unless explicitly approved later)

## Future Extensions

Possible future extensions, not part of this phase:

- full plugin-oriented guidance system
- local rule packs
- style packs and coaching presets
- optional local AI fallback for offline feedback
- raw Camera2 fallback for edge-case devices
- RAW/DNG capture and live histogram in PROFESSIONAL mode
