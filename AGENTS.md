# X-Aesthetic agent guide

X-Aesthetic is a native Android camera app built with Kotlin, Jetpack Compose,
CameraX, ViewModel + StateFlow, and Coroutines.

## Non-negotiables

- Preserve smooth preview and capture. Never block the main thread or camera
  callbacks with image or AI work.
- Keep business logic out of Composables. Respect the current package boundaries
  and patterns in code.
- Avoid `!!`, global mutable state, unrelated rewrites, and unjustified
  dependency or Gradle-version changes.
- Do not add local AI, ONNX, Gemma, rule-based analysis, or a plugin runtime
  unless explicitly approved.

## Working agreement

1. Read the affected code first. For non-trivial work, state a brief file-level
   plan and map it to `TODO.md` when applicable.
2. Make the smallest complete change and match local conventions.
3. Update `TODO.md` and product documentation only when their stated behavior
   changes. Do not silently restructure roadmap phases.
4. Run the smallest relevant check; use `./gradlew assembleDebug` for
   non-trivial Android changes when possible. Report files changed, verification,
   and any remaining issue.

## Sources of truth

- Current implementation: relevant Kotlin source files.
- Task scope and progress: `TODO.md`.
- UI and visual decisions: `docs/DESIGN.md`.
- Camera interactions and capabilities: `docs/CAMERA_BEHAVIOR.md`.
- API payloads and analysis contracts: `docs/API_CONTRACT.md`.
- Architecture map: `.agents/references/architecture.md`.
- Delivery workflow: `.agents/references/workflow.md`.

## Reusable workflows

Use a matching skill only when its workflow applies:

- `.agents/skills/build-camera-screen/SKILL.md`
- `.agents/skills/clone-ui-from-screenshots/SKILL.md`
- `.agents/skills/debug-android-issue/SKILL.md`
