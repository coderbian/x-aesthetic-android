# Samsung Native Camera — Interaction Reference

Purpose: layout and interaction inspiration for X-Aesthetic camera viewfinder revision (Phase 3.5).

**This is not a pixel-perfect clone target.** Adapt patterns into X-Aesthetic Camera Native Dark UI with AI Photography Coach positioning.

## Files

| File | Shows |
| ---- | ----- |
| `screen_quick_bar.png` | Top quick icons, lens pill (`1x` selected), function button, horizon level, bottom capture row, mode carousel |
| `screen_function_tray.png` | Expanded function tray: Settings, Flash, Timer, Ratio, Grid, etc. |

## What to borrow

- Top quick bar density and icon placement over preview
- Lens selector pill **centered**; compact **2×2 grid** function button on the right
- Expanded function tray **overlays the lens row**, expands **right → left**, hides lens pill while open
- Rule-of-thirds grid + central horizon level indicator
- Bottom row: gallery thumbnail, large capture button, switch camera
- Text-based mode carousel below capture controls

## What to ignore (Samsung-specific / out of scope)

- Motion Photo toggle
- `12M` resolution badge in top bar
- Magic wand / color filter / scene optimization controls
- VIDEO and BAN ĐÊM / CHÂN DUNG Samsung mode names (X-Aesthetic uses AUTO / PROFESSIONAL for MVP)
- Samsung branding, exact icons, and Vietnamese labels unless product chooses localization later
- Pixel-perfect spacing or Samsung One UI styling

## X-Aesthetic mapping

| Samsung pattern | X-Aesthetic target |
| --------------- | ------------------ |
| Top icons (flash, timer, etc.) | Top quick bar: **Flash / 3:4 / Grid / AI Coach** |
| Lens pill `.6 1x 2 3` | Default **`1x / 2 / 3`**; capability-aware options later |
| Function grid button | Expandable tray in same row (`CameraLensFunctionRow`): overlays lens, expands R→L |
| Mode carousel | **AUTO / PROFESSIONAL** (MVP); future NIGHT / PORTRAIT |
| Horizon circle | Horizon guidance overlay (sensor-backed later) |
| Coaching / AI | **AI Coach** toggle — `cameraPrimary` (ocean blue) accent |

See `docs/DESIGN.md` §9.1 for the authoritative spec.
