---
name: clone-ui-from-screenshots
description: Implement a Compose camera UI from approved screenshot references while preserving the X-Aesthetic design system.
---

# Clone UI From Screenshots

Use when implementing camera UI from reference screenshots.

## Read first

- `AGENTS.md`
- `.agents/references/compose-ui.md`
- `.agents/references/ocean-design.md`
- `docs/DESIGN.md`, existing theme files, and the provided screenshots

## Workflow

1. Inspect screenshots and identify: preview, top controls, bottom controls,
   shutter, mode selector, gallery thumbnail, and camera switch.
2. Implement the layout skeleton first.
3. Extract reusable components, then tune spacing, size, and visual polish.
4. Add previews for reusable components when useful.

Suggested components:

```text
CameraScreen
CameraPreviewLayer
CameraTopBar
CameraBottomControls
CameraModeSelector
ShutterButton
GalleryThumbnailButton
SwitchCameraButton
```

Use `Box` for overlays and keep preview separate from controls. Avoid
hardcoding every dimension and do not introduce unrelated camera logic while
cloning UI.
