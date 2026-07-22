# API Contract — AI Pipelines

X-Aesthetic exposes **two separate AI pipelines**. Each has its own request/response DTOs, remote data source, and domain mapping. They must not share persistence or response shapes.

## Pipeline comparison

| | Preview AI Hint | Post-capture Analysis |
|---|---|---|
| **Trigger** | Tap AI Coach on viewfinder | Analyze Now / Save & Analyze Later |
| **Persistence** | None (ephemeral UI) | Room `photo_evaluations` |
| **Output** | Advice + composition guide + optional Pro settings | Scores + comments |
| **Remote interface** | `RemotePreviewHintDataSource` | `RemotePostCaptureAnalysisDataSource` |
| **Implementations** | `RemotePreviewHintDataSourceImpl`, fake for tests | `FakeRemotePostCaptureAnalysisDataSource` |

## Preview AI Hint

### Request — `PreviewHintRequestDto`

| Field | Type | Current Gemini transport |
|-------|------|--------------------------|
| `lowResImage` | String | Local path only; client reads it and sends JPEG Base64, never the path |
| `mode` | String? | Embedded in prompt: AUTO / PROFESSIONAL |
| `ratio` | String? | Embedded in prompt |
| `gridMode` | String? | Embedded in prompt |
| `lensZoom` | String? | Embedded in prompt |
| `flashMode` | String? | Embedded in prompt as current flash context |
| `iso` | Int? | Embedded in prompt |
| `shutterSpeedNs` | Long? | Embedded in prompt after conversion to milliseconds |
| `whiteBalance` | String? | Embedded in prompt as the current WB mode |
| `ev` | Float? | Embedded in prompt |
| `focusMode` | String? | Carried internally for camera metadata; not embedded in the current prompt |
| `focusDistance` | Float? | Carried internally for camera metadata; not embedded in the current prompt |
| `targetStyle` | String? | Carried internally; not embedded in the current prompt |
| `instruction` | String | Appended to prompt: advice + composition; structured settings only in PROFESSIONAL; **no scores** |

`PreviewHintRequestDto` is a remote-layer input model, not a JSON body sent
wholesale. The current Gemini HTTP body contains two content parts: the generated
text prompt and `inlineData` (`image/jpeg`, Base64), plus a structured response
schema under `generationConfig`.

Domain model after preprocessing: `PreviewHintRequest`  
Mapper: `PreviewHintRequestMapper.toDto()`

### Response — `PreviewHintResponseDto`

| Field | Type | Notes |
|-------|------|-------|
| `message` | String | 2–3 actionable sentences |
| `category` | String? | e.g. exposure, composition |
| `confidence` | Float? | Optional model confidence |
| `recommendedCompositionGuide` | String? | One supported guide: `RULE_OF_THIRDS`, `DIAGONAL`, `TRIANGLE`, `L_SHAPE`, `RADIAL`, `CIRCLE`, `CENTERED` |
| `professionalSettings` | `PreviewProfessionalSettingsDto`? | Present only for a PROFESSIONAL request |

`PreviewProfessionalSettingsDto` contains nullable `iso`, `exposureTimeNs`,
`whiteBalanceMode`, `whiteBalanceTemperatureKelvin`, and `exposureCompensation`.
Focus mode and focus distance are intentionally not part of the AI recommendation.
The recommendation follows an auto-first policy: when the current exposure and
color are already balanced, `professionalSettings` is omitted. Otherwise the
model normally recommends only one adjustment group:
EV while retaining auto exposure, a paired ISO + shutter manual exposure, or WB.
EV is not combined with manual ISO/shutter, and WB remains Auto unless the frame
shows a clear cast under stable lighting.
The app validates each value against the
active `CameraCapabilities` before applying it. Unsupported values are skipped;
numeric values outside the hardware range are clamped.

`Apply All` is enabled only while the camera remains in PROFESSIONAL mode. It
applies supported recommendations as manual controls and also enables the
recommended composition guide. `Reject` clears the ephemeral result.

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

- `PREVIEW_HINT` — score-free coaching, composition guide, and optional PROFESSIONAL settings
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
