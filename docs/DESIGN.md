# X-Aesthetic Design System

## 1. Design Direction

X-Aesthetic uses a hybrid visual system:

1. **Camera Native Dark UI**
  - Used for camera viewfinder and camera-related overlays.
  - Always dark, regardless of app Light/Dark Mode.
  - Optimized for focus, visibility, and minimal distraction while shooting.
2. **Ocean Minimalism**
  - Used for non-camera screens:
    - Photo review
    - AI diagnostic feedback
    - Gallery
    - Photo details
    - Target style library
    - Dashboard
    - Learning/progress screens
  - Supports both Light Mode and Dark Mode.
  - Calm, modern, precise, and educational.
  - Uses blue/ocean-inspired colors instead of green/organic tones.

The app should feel like:

> A native camera app when shooting, and a calm ocean-inspired AI photography coach when reviewing and learning.

---



## 2. Scope



### Camera Native Dark UI

Applies to:

- Camera viewfinder
- Capture controls
- Camera settings popup
- Composition selection popup
- Real-time guidance overlay
- AI diagnostic overlay shown directly on camera preview

Camera UI should remain dark even when the app is in Light Mode.

Reason:

- Camera preview is visually unpredictable.
- Dark controls reduce distraction.
- Most native camera apps use dark overlays.
- Light UI over camera preview can reduce readability.

---



### Ocean Minimalism UI

Applies to:

- Photo review screen
- Photo details screen
- Gallery
- Target style library
- Dashboard
- Skill radar
- Learning feedback
- Saved photo analysis
- Settings outside the camera viewfinder

These screens should respond to Light/Dark Mode.

---



## 3. Core Principles



### 3.1 Calm like water, clear like glass

The app teaches users photography. UI should feel supportive, spacious, and focused.

Use:

- Soft blue surfaces
- Clear visual hierarchy
- Large whitespace
- Rounded cards
- Gentle contrast
- Minimal borders
- Calm accent colors

Avoid:

- Heavy gradients everywhere
- Neon blue overuse
- Dense controls
- Too many competing CTAs
- Long AI explanations on first view

---



### 3.2 Camera first, coaching second

On camera screens, the image preview is the main content.

UI should:

- Stay visually quiet
- Use translucent dark surfaces
- Show only essential controls
- Reveal advanced settings progressively
- Avoid long text during shooting

---



### 3.3 Explainable but not noisy

AI feedback should be understandable, but short.

Default view:

- Show score
- Show 1–2 most important issues
- Show one primary recommendation

Expanded view:

- Show detailed explanation
- Show metric breakdown
- Show before/after or crop suggestions if available

---



### 3.4 Learning-oriented

The app should not only rate photos. It should help the user improve.

Use language like:

- “Try moving the subject slightly left.”
- “The background is a bit distracting.”
- “This photo has strong symmetry.”
- “You are improving in composition.”

Avoid overly judgmental language like:

- “Bad photo”
- “Wrong composition”
- “Poor result”

---



## 4. Theme Structure

The app should define three design layers:

```text
CameraDarkTheme
OceanLightTheme
OceanDarkTheme
```



### Usage


| Area                  | Theme                                |
| --------------------- | ------------------------------------ |
| Camera viewfinder     | `CameraDarkTheme`                    |
| Camera settings popup | `CameraDarkTheme`                    |
| Composition popup     | `CameraDarkTheme`                    |
| Real-time overlay     | `CameraDarkTheme`                    |
| Review screen         | `OceanLightTheme` / `OceanDarkTheme` |
| Gallery               | `OceanLightTheme` / `OceanDarkTheme` |
| Photo details         | `OceanLightTheme` / `OceanDarkTheme` |
| Style library         | `OceanLightTheme` / `OceanDarkTheme` |
| Dashboard             | `OceanLightTheme` / `OceanDarkTheme` |


---



## 5. Color Tokens



## 5.1 Camera Native Dark UI

Camera UI should not change between Light Mode and Dark Mode.


| Token                      | Suggested Value             | Usage                          |
| -------------------------- | --------------------------- | ------------------------------ |
| `cameraBackground`         | `#05070A`                   | Fullscreen fallback background |
| `cameraSurface`            | `#101418`                   | Solid dark popup surface       |
| `cameraSurfaceTranslucent` | `rgba(16, 20, 24, 0.84)`    | Floating controls, panels      |
| `cameraSurfaceSoft`        | `rgba(255, 255, 255, 0.08)` | Secondary buttons              |
| `cameraTextPrimary`        | `#FFFFFF`                   | Main camera text               |
| `cameraTextSecondary`      | `rgba(255, 255, 255, 0.68)` | Labels, inactive text          |
| `cameraTextDisabled`       | `rgba(255, 255, 255, 0.38)` | Disabled controls              |
| `cameraActive`             | `#FFD54A`                   | Active camera controls         |
| `cameraPrimary`            | `#4DA3FF`                   | AI/coaching accent             |
| `cameraInfo`               | `#72C7FF`                   | Informational guidance         |
| `cameraWarning`            | `#FFB74D`                   | Warnings                       |
| `cameraDanger`             | `#FF6B6B`                   | Critical issues                |
| `cameraSuccess`            | `#6EE7B7`                   | Good alignment / success       |
| `cameraDivider`            | `rgba(255, 255, 255, 0.12)` | Thin separators                |


Notes:

- Yellow should be used for **camera active controls**.
- Ocean blue should be used for **AI guidance / coaching / selected states**.
- Red/orange should be used sparingly.
- Green can appear only as a success signal, not as the main brand color.

---



## 5.2 Ocean Light Theme


| Token             | Suggested Value | Usage                         |
| ----------------- | --------------- | ----------------------------- |
| `background`      | `#F4F9FD`       | App background                |
| `surface`         | `#FFFFFF`       | Cards, sheets                 |
| `surfaceSoft`     | `#EAF4FC`       | Secondary surfaces            |
| `surfaceElevated` | `#FFFFFF`       | Elevated cards                |
| `textPrimary`     | `#102033`       | Main text                     |
| `textSecondary`   | `#52687D`       | Secondary text                |
| `textMuted`       | `#8295A8`       | Captions                      |
| `primary`         | `#1E6FE8`       | Primary actions               |
| `primarySoft`     | `#DDEBFF`       | Soft selected state           |
| `primaryMuted`    | `#8CBDF7`       | Subtle accent                 |
| `secondary`       | `#0E9CCF`       | Secondary ocean accent        |
| `aqua`            | `#2BBFD9`       | Charts, highlights, freshness |
| `warning`         | `#B87920`       | Needs attention               |
| `danger`          | `#C94A4A`       | Error / serious issue         |
| `success`         | `#2D9B72`       | Improvement / success         |
| `border`          | `#D8E6F2`       | Subtle outline                |
| `divider`         | `#E5EEF6`       | Separators                    |


Light mode should feel airy, clear, and slightly cool.

Avoid using too many saturated blues at once. Prefer a mostly white/ice-blue base with blue accents.

---

## 5.3 Ocean Dark Theme


| Token             | Suggested Value | Usage                         |
| ----------------- | --------------- | ----------------------------- |
| `background`      | `#08111D`       | App background                |
| `surface`         | `#101C2A`       | Cards, sheets                 |
| `surfaceSoft`     | `#16263A`       | Secondary surfaces            |
| `surfaceElevated` | `#1B3047`       | Elevated cards                |
| `textPrimary`     | `#F2F8FF`       | Main text                     |
| `textSecondary`   | `#B8CBE0`       | Secondary text                |
| `textMuted`       | `#7F95AA`       | Captions                      |
| `primary`         | `#72B7FF`       | Primary actions               |
| `primarySoft`     | `#123A5F`       | Soft selected state           |
| `primaryMuted`    | `#3F7FB8`       | Subtle accent                 |
| `secondary`       | `#45D0F0`       | Secondary ocean accent        |
| `aqua`            | `#5BE0E6`       | Charts, highlights, freshness |
| `warning`         | `#E2A94F`       | Needs attention               |
| `danger`          | `#FF7777`       | Error / serious issue         |
| `success`         | `#6EE7B7`       | Improvement / success         |
| `border`          | `#24384D`       | Subtle outline                |
| `divider`         | `#1F3042`       | Separators                    |


Dark mode should feel deep, quiet, and ocean-like without becoming too black or too neon.

---



## 5.4 Semantic Color Usage


| Meaning          | Preferred Color Family                |
| ---------------- | ------------------------------------- |
| Primary action   | Ocean blue                            |
| Selected state   | Soft blue background + blue text/icon |
| AI guidance      | Blue / aqua                           |
| Information      | Light blue                            |
| Improvement      | Aqua or green-success                 |
| Warning          | Amber                                 |
| Serious issue    | Red                                   |
| Neutral metadata | Muted blue-gray                       |


Do not use green as the main brand color. Green is reserved for success states only.

---



## 6. Typography

Use a clean Android-native sans-serif.

Recommended:

- Default: Android system font / Roboto
- Optional later: Inter or Google Sans if the project adds custom fonts



### Type Scale


| Role          | Size    | Weight   | Usage                              |
| ------------- | ------- | -------- | ---------------------------------- |
| Display       | 28–32sp | SemiBold | Dashboard hero score, large titles |
| Title         | 22–24sp | SemiBold | Screen titles                      |
| Section title | 18–20sp | SemiBold | Card sections                      |
| Body          | 15–16sp | Regular  | Main content                       |
| Body strong   | 15–16sp | Medium   | Important values                   |
| Caption       | 12–13sp | Regular  | Metadata, hints                    |
| Camera label  | 11–13sp | Medium   | Camera controls                    |


Camera UI should use shorter labels and smaller text than review/dashboard screens.

---



## 7. Shape and Spacing



### Corner Radius


| Component              | Radius           |
| ---------------------- | ---------------- |
| Small button           | 12dp             |
| Pills / chips          | 999dp            |
| Cards                  | 20–24dp          |
| Bottom sheets          | 28dp top corners |
| Camera floating panels | 20–24dp          |
| Image thumbnails       | 16–20dp          |




### Spacing

Use an 8dp spacing system.


| Token     | Value |
| --------- | ----- |
| `spaceXs` | 4dp   |
| `spaceSm` | 8dp   |
| `spaceMd` | 16dp  |
| `spaceLg` | 24dp  |
| `spaceXl` | 32dp  |


---



## 8. Elevation and Surfaces

Ocean Minimalism should avoid heavy shadows.

Prefer:

- Soft tonal contrast
- Subtle borders
- Slightly layered surfaces
- Rounded cards
- Minimal shadows



### Light Mode

Cards can use:

- White background
- Ice-blue app background
- Very subtle blue-gray border
- Soft shadow only when needed



### Dark Mode

Cards should use:

- Deep navy background
- Slightly lighter blue-navy surfaces
- Subtle border
- Minimal shadow



### Camera UI

Use translucency instead of traditional card elevation.

Example:

```text
Camera popup = dark translucent panel + blur if available
```

---



## 9. Component Guidelines

### Camera reference disclaimer

Samsung native camera screenshots under `docs/design_reference/samsung_camera_native_reference/` are **layout and interaction references only**.

Do:

- Borrow interaction patterns: quick bar density, lens pill, function tray, bottom capture row, mode carousel
- Adapt into X-Aesthetic as an **AI Photography Coach** using Camera Native Dark UI + Ocean accents

Do not:

- Copy Samsung branding, exact icons, labels, or unsupported features
- Add Motion Photo, VIDEO mode, color/filter mixing, or resolution badges in the top quick bar unless explicitly approved

Stitch prototype screenshots (`camera_viewfinder_settings_refined/`, etc.) remain secondary references for settings/composition popups. The **target end-state viewfinder layout** follows §9.1 below.



## 9.1 Camera Viewfinder

**Behavior spec:** `docs/CAMERA_BEHAVIOR.md` — detailed tap/long-press, picker/tray placement, state model, MVP vs future, and wiring order. This section defines visual/interaction targets; the behavior doc is authoritative for wiring.

Camera viewfinder should feel native and focused.

Required qualities:

- Fullscreen preview
- Dark overlay controls
- Large capture button
- Minimal text
- Clear active states
- Fast feedback

Avoid:

- Large white cards
- Full ocean light surfaces
- Long AI explanations
- Dashboard-style widgets
- Always-visible settings panel as the primary shooting UX (use quick bar + function tray instead)

Camera UI remains **dark regardless of app Light/Dark Mode**. Non-camera screens use Ocean Minimalism (§2).

Token usage in camera chrome:

- Active/selected controls (zoom, mode, ratio): `cameraActive`
- AI Coach and coaching accents: `cameraPrimary`
- Success alignment states: `cameraSuccess`



### 9.1.1 Top quick bar

Primary quick actions overlaid on the viewfinder (left-to-right or balanced layout):

| Control | Behavior |
| ------- | -------- |
| **Flash** | Cycle Off → Auto → On → Off; disabled when flash unavailable (e.g. front camera) |
| **Horizon** | Quick toggle for horizon/level guidance on the viewfinder |
| **Grid** | **Tap** toggles Off ↔ Rule of Thirds; **long press** opens Grid Selector (`Off`, Rule of Thirds, Center, Golden Ratio, Diagonal) |
| **AI Coach** | **Tap** toggles coaching on/off; tray **AI Guide** opens intensity/settings (MVP: Off / On) |

Do **not** include in the top quick bar:

- Motion Photo
- Color mixing / filter / magic-wand controls
- Resolution badge (e.g. `12M`) — resolution belongs in function tray or deeper settings if needed



### 9.1.2 Lens selector & function tray row

Implemented as a **single shared row** (`CameraLensFunctionRow.kt`): lens pill and function tray occupy the same vertical slot above bottom capture controls.

Default visible lens/zoom options:

```text
1x   2   3
```

**Collapsed state:**

- Lens pill centered in the row
- Compact **2×2 grid** function button aligned to the right
- Selected zoom uses `cameraActive` highlight

**Expanded state (Samsung-style):**

- Lens pill hidden
- Function tray pill **overlays the row**, expanding **right → left**
- Icon-only items: Settings, Flash, Timer, Ratio label, Grid, AI Guide, Close (`X` on the right)
- Tray uses `cameraSurfaceSoft` / translucent pill styling

**Capability-aware behavior (planned):**

- Query device camera/lens/zoom capabilities via service layer (not in Composables)
- Show only meaningful options for the device
- Ultra-wide (`0.5`, `0.6`) or telephoto (`5`, `10`) appear when hardware supports them
- Hide unsupported options or fall back to digital zoom gracefully
- MVP may use digital zoom when optical lenses are unavailable



### 9.1.2.1 PROFESSIONAL pro control bar

When `cameraMode == Professional`, the Samsung-style pro bar (`CameraProControlPanel.kt`) sits in a **fixed bottom-chrome slot** directly above the lens selector row — not anchored to the preview frame bottom edge.

**Collapsed:** centered pill `( ISO | S | EV | AF | WB )` with translucent dark background.

**Expanded:** full-width segmented bar + ruler band below it; lens selector row remains visible underneath on the black chrome area.

**Placement rules:**

- Pro bar is **not** placed under the top quick bar
- Pro bar is **not** tied to the viewfinder frame bottom (avoids jitter from live readout / ratio changes)
- Lens pill (`1x | 2 | 3`) stays in `CameraLensFunctionRow` and is always visible unless the function tray is expanded or a ratio/timer inline picker is open
- Tap viewfinder (preview area) collapses expanded bar back to pill



### 9.1.3 Function tray items (expanded)

Tray items duplicate some top quick bar controls for discoverability:

- Settings
- Flash
- Timer
- Ratio (shows current label, e.g. `3:4`)
- Grid
- AI Guide
- Close

Top bar = fastest everyday actions; function tray = broader access.

When a bar-style selector opens from the tray (e.g. Ratio, Timer), hide the tray and lens pill temporarily, show the selector **in the same row above that chrome layer**, and reopen the tray after a selection is made. Tapping the viewfinder closes the selector/tray and restores the lens pill.

---

**Note:** §9.1.2 describes collapsed/expanded tray behavior. Former §9.1.3 "Expandable function tray" is merged into §9.1.2.

### 9.1.4 Viewfinder overlays

**Aspect ratio framing (MVP):** Preview is clipped to a computed frame (`CameraViewfinderHost.kt`). Letterbox areas outside the frame use solid black. Tall ratios (e.g. 9:16) may extend under bottom chrome; controls remain overlaid. Grid, horizon, and tap targets are scoped to the frame bounds. Pro controls are docked in bottom chrome above the lens row.

Supported guidance overlays:

- **Grid guides** — `Off`, Rule of Thirds (3×3), Center, Golden Ratio, Diagonal; controlled from top bar (tap/long press), function tray, or Camera Settings
- **Horizon indicator** — toggled from **Camera Settings** (function tray → Settings); sensor-backed in future; placeholder OK until Phase 6
- **AI Coach** — no viewfinder text pill in MVP; active state shown via top bar icon color (`cameraPrimary`) only
- **Focus ring** — on tap-to-focus (future / Phase 6 when CameraX supports it)
- **Countdown** — large centered number during timer countdown

Composition selection popup (§9.3) is **secondary** to the grid selector for MVP shooting UX.

Overlays must stay readable over bright and dark preview scenes. Use thin white/aqua lines at ~35–55% opacity for grids; coaching accents use `cameraPrimary`. Overlays are non-interactive (no click-through on preview).



### 9.1.5 Bottom capture layout (stable)

Keep the familiar native-camera row:

```text
[ Gallery thumbnail ]   ( Capture )   [ Switch camera ]
```

- Gallery thumbnail on the left (last capture preview placeholder until gallery exists)
- Large white-ring capture button centered
- Switch camera on the right

This layout should remain stable across UI revisions.



### 9.1.6 Mode carousel

Photo modes only. The app captures **photos**, not video.

**MVP modes:**

- **AUTO**
- **PROFESSIONAL**

**Future modes (planned):**

- NIGHT
- PORTRAIT

**Excluded:**

- VIDEO
- Motion Photo

All photo modes may use AI guidance. Selected mode uses `cameraActive` with a small indicator dot.

Mode labels may be localized in UI; docs use English names above.

---



## 9.2 Camera Settings Popup

Use `CameraDarkTheme`.

Reached primarily via **Settings** in the expandable function tray (§9.1.3). A large always-visible settings panel is **not** the target primary shooting UX.

Style:

- Floating dark translucent panel
- Rounded corners
- Grouped settings
- Large touch targets
- Active setting highlighted with `cameraActive`
- AI-related toggles can use `cameraPrimary`

Behavior:

- Tap outside to dismiss
- Keep panel compact
- Do not cover the whole preview unless necessary

MVP settings (via tray → Settings):

- Horizon on/off

Future: resolution, save original, capability info, professional controls.

---



## 9.3 Composition Selection Popup

Use `CameraDarkTheme`.

Style:

- Dark bottom sheet or floating panel
- Visual options with icons or thumbnails
- Short labels:
  - Rule of Thirds
  - Center
  - Symmetry
  - Leading Lines
  - Golden Ratio

Only one primary selection should be highlighted.

---



## 9.4 Photo Review Screen

Use Ocean Light/Dark Theme.

The review screen should show:

1. Captured photo
2. Overall score
3. Key feedback
4. Metric breakdown
5. Suggested action

Default state should be simple:

```text
Score
Top 2 issues
Primary suggestion
```

Detailed state can show:

```text
Composition
Lighting
Subject
Background
Color
Contrast
```

Visual style:

- Large photo preview with rounded corners
- Soft blue cards
- Blue/aqua score indicators
- Clear CTA for saving, retaking, or improving

---



## 9.5 AI Diagnostic Feedback

AI feedback should be structured as cards.

Recommended hierarchy:

```text
Overall result
↓
Main issue
↓
Why it happens
↓
How to improve
```

Example:

```text
Main issue:
Background is distracting.

Why:
The bright object behind the subject draws attention away.

Try:
Move slightly to the left or crop the right side.
```

Use severity colors carefully:


| Severity      | Color          |
| ------------- | -------------- |
| Good          | Success / Aqua |
| Suggestion    | Primary blue   |
| Warning       | Warning amber  |
| Serious issue | Danger red     |


---



## 9.6 Gallery

Use Ocean Light/Dark Theme.

Style:

- Clean grid
- Rounded thumbnails
- Minimal metadata
- Soft selected states
- Avoid visual clutter

Gallery items may show:

- Photo thumbnail
- Date
- Score
- Small improvement badge

Use blue score chips or aqua badges instead of green badges.

---



## 9.7 Photo Details

Use Ocean Light/Dark Theme.

The photo detail screen should feel like a learning page, not just an image viewer.

Recommended sections:

- Photo
- Score summary
- Feedback cards
- Metadata
- Options menu
- Retake / improve action

Use ocean-blue cards for AI insight sections and neutral blue-gray surfaces for metadata.

---



## 9.8 Target Style Library

Use Ocean Light/Dark Theme.

Style cards should include:

- Preview image or illustration
- Style name
- Short description
- Tags
- Selected state

Examples:

- Minimal
- Cinematic
- Cool Tone
- Warm Portrait
- Street
- Architecture
- Food
- Film Look

Selected state:

- Soft blue background
- Blue border
- Primary blue check icon

---



## 9.9 Dashboard

Use Ocean Light/Dark Theme.

Dashboard should emphasize progress.

Recommended sections:

- Weekly score
- Skill radar
- Most improved skill
- Skill needing practice
- Recent photos
- Suggested practice challenge

Dashboard should feel encouraging.

Use language like:

```text
You improved in composition this week.
Practice lighting next.
```

Visual style:

- Blue/aqua charts
- Calm navy text
- Soft cards
- Progress badges with ocean accents

---



## 10. Light / Dark Mode Behavior



### Camera Screens

Camera screens ignore app Light/Dark Mode.

```text
CameraScreen always uses CameraDarkTheme.
```



### Non-camera Screens

Non-camera screens follow system or user-selected theme.

```text
ReviewScreen uses OceanLightTheme or OceanDarkTheme.
GalleryScreen uses OceanLightTheme or OceanDarkTheme.
DashboardScreen uses OceanLightTheme or OceanDarkTheme.
```



### Transition Between Camera and Review

When moving from camera to review:

- Camera: dark immersive UI
- Review: app theme UI

The transition should feel intentional.

Suggested behavior:

```text
Capture photo
↓
Brief dark loading/processing state
↓
Review screen appears in current app theme
```

---



## 11. Screenshot Reference Rules

When implementing screens from `docs/design_reference/`:

1. Use `screen.png` as the primary visual reference.
2. Use `code.html` only for:
  - Text labels
  - Layout hierarchy
  - Approximate spacing
  - Color hints
3. Do not translate HTML directly into Compose.
4. Compose implementation should be native, reusable, and maintainable.
5. Match structure and interaction before pixel-perfect styling.

**Samsung native camera references** (`samsung_camera_native_reference/`):

- Use for interaction and layout patterns on the viewfinder (quick bar, lens pill, function tray, bottom capture row, mode carousel)
- Adapt to X-Aesthetic tokens and AI coach positioning — do not clone Samsung UI
- See `NOTES.md` in that folder for included/excluded features

If a screenshot uses green/organic tones, adapt it to Ocean Minimalism using this file as the source of truth.

---



## 12. Implementation Notes for Jetpack Compose

**Implemented in code:** `app/src/main/java/com/xaesthetic/app/presentation/design/` — tokens, `XAestheticTheme`, `CameraDarkTheme`, and shared components under `presentation/design/components/`.

Recommended structure:

```text
presentation/design/
  XAestheticTheme.kt
  XAestheticColors.kt
  XAestheticTypography.kt
  XAestheticShapes.kt
  CameraTheme.kt
  OceanTheme.kt
```

Suggested theme API:

```kotlin
@Composable
fun XAestheticTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
)

@Composable
fun CameraDarkTheme(
    content: @Composable () -> Unit
)
```

Usage:

```kotlin
CameraDarkTheme {
    CameraScreen(...)
}
```

```kotlin
XAestheticTheme(darkTheme = isSystemInDarkTheme()) {
    ReviewScreen(...)
}
```

Do not force camera UI to follow system dark mode.

---



## 13. Accessibility

All screens should support:

- Large touch targets, at least 48dp
- Sufficient contrast in both Light and Dark Mode
- Content descriptions for important icons
- Avoid relying only on color to communicate feedback
- Clear text hierarchy

Camera overlays should remain visible over both bright and dark scenes.

Blue UI states should be paired with text/icons so color-blind users can still understand the meaning.

---



## 14. Motion and Interaction

Use motion lightly.

Recommended:

- Smooth bottom sheet expand/collapse
- Gentle card appearance
- Short loading transitions
- Subtle progress animation

Avoid:

- Slow transitions in camera
- Excessive animations while shooting
- Animated AI feedback that distracts from preview

Camera interactions must feel instant.

---



## 15. Design Summary

X-Aesthetic should use:

```text
Camera Native Dark UI
for shooting

Ocean Minimalism Light/Dark UI
for reviewing, learning, gallery, and dashboard
```

The camera experience should feel professional and native.

The learning experience should feel calm, clear, and supportive.

The AI should behave like a photography coach, not a noisy judge.

The main brand feeling is:

```text
Clear, calm, blue, focused, intelligent, and educational.
```

