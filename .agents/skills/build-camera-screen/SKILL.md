---
name: build-camera-screen
description: Implement or modify a CameraX screen with lifecycle-safe camera logic and a separated Compose UI.
---

# Build Camera Screen

Use for implementing or modifying a CameraX screen.

## Read first

- `AGENTS.md`
- `.agents/references/architecture.md`
- `.agents/references/workflow.md`
- `docs/CAMERA_BEHAVIOR.md`
- Existing camera and navigation files

## Workflow

1. Inspect the current project structure and existing Screen/ViewModel pattern.
2. Propose a short file-level plan.
3. Implement the smallest complete vertical slice.
4. Keep CameraX logic outside large Composables; handle permission and error
   states.
5. Run `./gradlew assembleDebug` when possible.

Use the existing project layout rather than creating a parallel feature tree:

```text
presentation/camera/  # screen, ViewModel, UI state/events, components
service/camera/       # CameraX binding, capture, capabilities, manual controls
domain/               # camera models and contracts when shared across layers
```

## Completion checklist

- Preview displays and lifecycle is respected.
- Permission flow works.
- No heavy work runs on the main thread.
- Build passes, or the failure is reported with its cause.
