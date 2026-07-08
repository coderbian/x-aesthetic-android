# API Contract — AI Pipelines

X-Aesthetic exposes **two separate AI pipelines**. Each has its own request/response DTOs, remote data source, and domain mapping. They must not share persistence or response shapes.

## Pipeline comparison

| | Preview AI Hint | Post-capture Analysis |
|---|---|---|
| **Trigger** | Tap AI Coach on viewfinder | Analyze Now / Save & Analyze Later |
| **Persistence** | None (ephemeral UI) | Room `photo_evaluations` |
| **Output** | 2–3 coaching sentences | Scores + comments |
| **Remote interface** | `RemotePreviewHintDataSource` | `RemotePostCaptureAnalysisDataSource` |
| **Fake impl** | `FakeRemotePreviewHintDataSource` | `FakeRemotePostCaptureAnalysisDataSource` |

## Preview AI Hint

### Request — `PreviewHintRequestDto`

| Field | Type | Notes |
|-------|------|-------|
| `lowResImage` | String | Local path or future multipart/base64 payload |
| `mode` | String? | AUTO / PROFESSIONAL |
| `ratio` | String? | Aspect ratio |
| `gridMode` | String? | Composition guide |
| `lensZoom` | String? | |
| `flashMode` | String? | |
| `iso` | Int? | |
| `shutterSpeedNs` | Long? | |
| `whiteBalance` | String? | |
| `ev` | Float? | |
| `focusMode` | String? | |
| `focusDistance` | Float? | |
| `targetStyle` | String? | Optional |
| `instruction` | String | Constant: return 2–3 short sentences, **no scores** |

Domain model after preprocessing: `PreviewHintRequest`  
Mapper: `PreviewHintRequestMapper.toDto()`

### Response — `PreviewHintResponseDto`

| Field | Type | Notes |
|-------|------|-------|
| `message` | String | 2–3 actionable sentences |
| `category` | String? | e.g. exposure, composition |
| `confidence` | Float? | Optional model confidence |

Domain mapping: `PreviewHintMapper.toDomain()` → `PreviewHintResult`  
**Not** written to Room.

## Post-capture Analysis

### Request — `PostCaptureAnalysisRequestDto`

| Field | Type | Notes |
|-------|------|-------|
| `photoId` | String | Links to Room `photos.id` |
| `image` | String | Preprocessed capture (local path in MVP) |
| `captureMetadata` | `CaptureMetadata` | Full capture metadata snapshot |
| `targetStyle` | String? | Optional |
| `instruction` | String | Constant: return scores + comments |

Domain model: `PostCaptureAnalysisRequest`  
Mapper: `PostCaptureAnalysisRequestMapper.toDto()`

### Response — `PostCaptureAnalysisResponseDto`

| Field | Type | Notes |
|-------|------|-------|
| `lightingScore` | Float | 0–1 factor |
| `compositionScore` | Float | 0–1 factor |
| `subjectScore` | Float | 0–1 factor |
| `backgroundScore` | Float | 0–1 factor |
| `shortComment` | String | One-sentence summary |
| `detailedComment` | String | 3–4 sentence feedback |
| `mainSuggestion` | String? | Primary actionable tip |
| `provider` | String? | e.g. `fake`, `backend` |

`overallScore` is **not** returned by the API. The app computes it as the arithmetic mean of the four factor scores, stored as 0–100 in `PhotoEvaluation.overallScore` (display ÷ 10 ≈ score out of 10).

Domain mapping: `PostCaptureAnalysisMapper.toDomain()` → `PhotoEvaluation`  
Persisted to Room `photo_evaluations`.

## Instruction constants

Defined in `AnalysisApiInstructions`:

- `PREVIEW_HINT` — score-free coaching text only
- `POST_CAPTURE_ANALYSIS` — full evaluation payload

When wiring a real backend, send these as system prompts or API `instruction` fields so the model behavior stays consistent.

## Layer flow

```
Preview:
  PreviewHintSnapshot → PreviewHintPreprocessor → PreviewHintRequest
    → PreviewHintRequestDto → RemotePreviewHintDataSource
    → PreviewHintResponseDto → PreviewHintResult (UI only)

Post-capture:
  CapturedPhoto → ImagePreprocessor → PostCaptureAnalysisRequest
    → PostCaptureAnalysisRequestDto → RemotePostCaptureAnalysisDataSource
    → PostCaptureAnalysisResponseDto → PhotoEvaluation → Room
```

## Swapping fake → real backend

1. Implement `RemotePreviewHintDataSource` and/or `RemotePostCaptureAnalysisDataSource` with HTTP client.
2. Keep DTO shapes stable; map multipart uploads inside the remote layer.
3. Inject real implementations in `AppViewModel.Factory` / `CameraViewModel.Factory` instead of fake classes.
4. Do not change coordinators or Room schema when switching providers.
