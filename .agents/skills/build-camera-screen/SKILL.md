---
name: build-camera-screen
description: Implement or modify a CameraX screen with lifecycle-safe camera logic and a separated Compose UI.
---

# Build Camera Screen

Use for implementing or modifying a CameraX screen.

## Read first

- `AGENTS.md`
- `.agents/references/android-project.md`
- `.agents/references/compose-ui.md`
- `.agents/references/camerax-ai.md`
- Existing camera and navigation files

## Workflow

1. Inspect the current project structure and existing Screen/ViewModel pattern.
2. Propose a short file-level plan.
3. Implement the smallest complete vertical slice.
4. Keep CameraX logic outside large Composables; handle permission and error
   states.
5. Run `./gradlew assembleDebug` when possible.

Suggested structure, adapted to the existing project:

```text
feature/camera/
  CameraScreen.kt
  CameraViewModel.kt
  CameraUiState.kt
  CameraController.kt
  CameraPermissionState.kt
```

## Completion checklist

- Preview displays and lifecycle is respected.
- Permission flow works.
- No heavy work runs on the main thread.
- Build passes, or the failure is reported with its cause.
