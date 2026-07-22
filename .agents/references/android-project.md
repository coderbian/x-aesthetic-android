# Android project conventions

Use modern Kotlin and AndroidX practices. Keep the architecture simple; do not
over-engineer early or allow files to become large, mixed-responsibility units.

## Layer boundaries

- `ui`: Compose screens and components.
- `presentation`: ViewModels, `UiState`, and `UiEvent`.
- `domain`: use cases and app-level interfaces.
- `core`: shared utilities, permissions, and design constants.
- `service`: camera, image, and analysis coordination.
- `data`: repositories, storage, and APIs.

## Kotlin and state

- Prefer `val`, clear names, small functions, and immutable UI state.
- Use `StateFlow` for screen state and sealed UI events when they make intent
  clearer.
- Avoid `!!`, global mutable state, and business logic in UI functions.

## Coroutines and dependencies

- Use `viewModelScope` from ViewModels.
- Use `Dispatchers.IO` for file or storage work and `Dispatchers.Default` for
  CPU-heavy image or AI work.
- Never block the main thread.
- Prefer official AndroidX libraries. Add a dependency or change a Gradle/plugin
  version only with a clear, task-scoped reason.
