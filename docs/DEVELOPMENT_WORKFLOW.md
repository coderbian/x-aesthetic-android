# Development Workflow

Keep changes small, buildable, and aligned with the Android migration scope.

## Default Workflow

1. Read the relevant files before editing
2. Stay within the requested scope
3. Prefer simple Kotlin classes and interfaces
4. Keep business logic out of Composables
5. Keep image or analysis work off the main thread
6. Verify with build and tests after substantive changes

## Commands

```bash
./gradlew assembleDebug
./gradlew test
```

Optional helpers:

```bash
bash scripts/check.sh
bash scripts/test.sh
bash scripts/format.sh
```

## Scope Guardrails

- Do not port Flutter code directly
- Do not add CameraX until the migration scaffold is stable
- Do not add local AI, ONNX, Gemma, or similar stacks in this phase
- Do not introduce a full plugin manager yet
- Do not change Gradle or dependency versions without a clear need

## Architecture Guardrails

- `presentation` owns UI entry points and future screen state
- `domain` owns app models and contracts
- `data` owns local and remote implementation details
- `service` owns orchestration and processing
- `core` owns shared analysis DTOs and lightweight reusable contracts

## When Adding New Features

- add or extend a domain contract first
- place implementation in `data` or `service`
- expose structured results back to `presentation`
- keep long-term extension points simple until real requirements appear

## Migration Intent

This repo is not trying to recreate the full legacy architecture immediately. The first priority is a clean Android baseline that can absorb camera, analysis, and UI work incrementally.
