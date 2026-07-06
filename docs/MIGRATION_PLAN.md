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
- Full CameraX wiring for flash, ratio, zoom, timer until capability probe exists (Phase 9)

## MVP camera direction

Photo capture only — no VIDEO, Motion Photo, or in-camera color/filter mixing.

```text
AUTO / PROFESSIONAL modes
→ quick bar: Flash, ratio, grid, AI Coach
→ lens selector: 1x / 2 / 3 (capability-aware later)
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
3. Add CameraX capture flow
4. Revise camera UI to native quick-bar pattern (Phase 3.5)
5. Add post-capture API analysis integration
6. Add local persistence and review/gallery/dashboard screens
7. Wire capability-aware camera features (Phase 9)
8. Revisit rule-based fallback if product needs it

## Future Extensions

Possible future extensions, not part of this phase:

- full plugin-oriented guidance system
- local rule packs
- style packs and coaching presets
- optional local AI fallback for offline feedback
