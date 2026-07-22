# Architecture map

The current Kotlin source is authoritative. Use this map to find the owning
area; update it only when the implemented package boundaries change.

| Area | Responsibility |
| --- | --- |
| `presentation/` | Compose screens, navigation, ViewModels, and UI state |
| `service/camera/` | CameraX binding, capture, capabilities, and manual controls |
| `service/image/` | Image preparation and thumbnails outside the UI thread |
| `service/analysis/` | Preview-hint and post-capture analysis coordination |
| `domain/` | App models and repository contracts |
| `data/local/` | Room, files, DataStore, and repository implementations |
| `data/remote/` | Gemini/API data sources, DTOs, and mappers |
| `core/` | Shared analysis contracts and utilities |

For complete implemented details, see `docs/ANDROID_ARCHITECTURE.md` and then
the relevant source files.
