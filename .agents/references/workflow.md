# Delivery workflow and quality gates

Before editing, read relevant source and references, then make a concise
file-level plan for a large change. Match surrounding style and keep diffs
minimal.

During implementation:

- Use Kotlin, Compose, CameraX, and Coroutines idiomatically.
- Respect the layer boundaries in `android-project.md`.
- Keep image and analysis work outside the main thread.
- Do not introduce local AI, ONNX, Gemma, rule-based analysis, or a plugin
  runtime without explicit approval.

Prefer the smallest relevant checks. For non-trivial changes, run:

```bash
./gradlew assembleDebug
./gradlew test
```

Prefer `scripts/check.sh` when it exists. Do not commit secrets, generated
build artifacts, or local-machine files unless explicitly requested.

In the final handoff, state changed files, verification run, remaining issues,
and any updated TODO or design documentation.
