# X-Aesthetic agent guide

This is a native Android camera app. Build with Kotlin, Jetpack Compose,
CameraX, ViewModel + StateFlow, and Coroutines.

## Goals and non-negotiables

Prioritize smooth preview/capture, maintainable Kotlin, a UI faithful to the
provided references, and background image/AI processing.

- Keep business logic out of Composables.
- Keep camera, image, and AI work off the main thread and never block camera
  callbacks.
- Avoid `!!`, global mutable state, unrelated rewrites, and unapproved
  dependency or Gradle-version changes.
- Prefer small, reviewable changes. Do not add local AI, ONNX, Gemma,
  rule-based analysis, or a plugin runtime unless the user explicitly approves.

## Workflow

1. Read the relevant source and the reference listed below before editing.
2. For features, refactors, non-trivial fixes, or UI work, read `TODO.md`, map
   the request to its phase/item, and state a short file-level plan. Propose a
   new TODO item before expanding scope.
3. Match local conventions and implement the smallest complete change.
4. Update `TODO.md` (`[x]` or `[~]`) and the relevant project document only
   when the implementation changes the documented behavior. Do not silently
   restructure TODO phases.
5. Run the smallest relevant check; run `./gradlew assembleDebug` for
   non-trivial changes when possible. Report changed files, verification, and
   any remaining issue.

Question-only and review-only requests do not require documentation updates.

## Read the right reference

| When working on | Read |
| --- | --- |
| Kotlin, layers, state, coroutines, dependencies | `.agents/references/android-project.md` |
| Compose screens or reusable UI | `.agents/references/compose-ui.md` |
| CameraX, frame analysis, image or AI work | `.agents/references/camerax-ai.md` |
| Visual design, screenshots, camera controls | `.agents/references/ocean-design.md` and `docs/DESIGN.md` |
| Task scope, TODO, or documentation updates | `.agents/references/roadmap.md` |
| General delivery and quality gates | `.agents/references/workflow.md` |

## Reusable workflows

Use the matching skill when its task applies:

- `.agents/skills/build-camera-screen/SKILL.md`
- `.agents/skills/clone-ui-from-screenshots/SKILL.md`
- `.agents/skills/debug-android-issue/SKILL.md`

The files under `.agents/` are the project-local source of truth for detailed
agent guidance. Tool-specific settings must not replace or duplicate them.
