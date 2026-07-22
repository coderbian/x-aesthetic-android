# Ocean design system

`docs/DESIGN.md` is the source of truth for visual style. Read it before every
UI task, identify the screen family, then use screenshot references.

## Screen families

1. **Camera Native Dark UI**: viewfinder, camera controls, settings and
   composition popups, and real-time overlays. Always dark; never follows app
   Light/Dark Mode.
2. **Ocean Minimalism**: review, gallery, dashboard, photo details, target
   styles, and learning screens. Supports Light and Dark Mode; uses blue, navy,
   cyan, aqua, and ice-blue as brand tones.

Green is reserved for success. Yellow/orange are for warnings or active camera
controls. Keep camera controls dark and readable above preview; do not place
large white cards directly over it. Do not reintroduce Organic Minimalism tokens
or use green as the brand color without explicit approval.

## Screenshot use

- Use `screen.png` as the primary layout and hierarchy reference.
- Use `code.html` only for secondary text, hierarchy, and approximate spacing;
  never translate HTML directly into Compose.
- If a reference conflicts with the Ocean system, follow `docs/DESIGN.md`.
- `docs/design_reference/samsung_camera_native_reference/` is for interaction
  patterns only, not pixel-perfect cloning. For camera viewfinder work, follow
  `docs/DESIGN.md` section 9.1: AUTO / PROFESSIONAL MVP only, unless more modes
  are explicitly approved.

## Compose implementation

Centralize reusable tokens and components. Preferred token location:

```text
presentation/design/
  XAestheticTheme.kt
  XAestheticColors.kt
  XAestheticTypography.kt
  XAestheticShapes.kt
  CameraTheme.kt
  OceanTheme.kt
```

Avoid hardcoded colors in feature screens unless they are justified and
screen-specific. Update `docs/DESIGN.md` if token, theme, or screenshot
interpretation changes.
