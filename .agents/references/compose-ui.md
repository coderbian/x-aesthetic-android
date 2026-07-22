# Jetpack Compose UI guidance

Use unidirectional data flow: the ViewModel owns screen state, UI receives
state, and UI sends events upward. Composables should be mostly stateless.

```kotlin
data class CameraUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface CameraUiEvent {
    data object CaptureClicked : CameraUiEvent
    data object SwitchCameraClicked : CameraUiEvent
}
```

- Keep Composables small and extract reusable components.
- Do not place business logic or expensive recomposition work in Composables.
- Use `remember` only for local UI state and `rememberSaveable` when the state
  must survive configuration changes.
- Add previews for important reusable components when useful.

For camera screens, use `Box` to layer controls above the preview. Keep the
preview, top controls, bottom controls, and mode selector separate. Build the
layout structure before visual polish; keep CameraX binding out of large UI
components.
