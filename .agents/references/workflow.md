# Delivery workflow

Read the affected code before editing. For a feature, refactor, non-trivial fix,
or UI work, first check `TODO.md` and state a short file-level plan.

Implement the smallest complete change, then use the narrowest relevant
verification. Run `./gradlew assembleDebug` for non-trivial Android changes when
possible; use `./gradlew test`, `./gradlew lint`, or project scripts when they
directly cover the changed behavior.

Update documentation only when its stated behavior changes:

- UI and visual decisions: `docs/DESIGN.md`
- Camera interactions and capabilities: `docs/CAMERA_BEHAVIOR.md`
- API payloads and analysis contracts: `docs/API_CONTRACT.md`
- Implemented package boundaries: `docs/ANDROID_ARCHITECTURE.md`

Finish with changed files, verification, remaining issues, and any updated TODO
item. Do not silently add, remove, reorder, or rename roadmap phases.
