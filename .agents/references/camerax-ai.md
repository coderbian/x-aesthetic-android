# CameraX and image-analysis guidance

This project is camera-performance sensitive. Use CameraX for `Preview`,
`ImageCapture`, and `ImageAnalysis`; add `VideoCapture` only when needed.

## Camera rules

- Keep preview smooth and bind/unbind use cases with the lifecycle.
- Never block camera callbacks; always close `ImageProxy` after analysis.
- Avoid unnecessary `Bitmap` conversions and release camera resources.
- Clearly handle camera permission denial.

Prefer a separation such as:

- `CameraScreen`: UI
- `CameraViewModel`: state and events
- `CameraController`: CameraX binding and capture logic
- `ImageAnalyzer`: frame analysis
- `PhotoProcessor`: photo post-processing

Do not concentrate all camera logic in a Composable.

## AI and image processing

- Hide image/AI behavior behind an interface; use a fake implementation until
  the real model is ready.
- Run heavy work on background dispatchers and return structured results to the
  ViewModel.
- Do not call model code directly from Composables.

```kotlin
interface ImageGuidanceAnalyzer {
    suspend fun analyze(input: ImageAnalysisInput): ImageGuidanceResult
}

data class ImageGuidanceResult(
    val message: String,
    val confidence: Float? = null,
    val suggestions: List<String> = emptyList()
)
```
