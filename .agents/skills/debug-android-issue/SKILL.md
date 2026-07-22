---
name: debug-android-issue
description: Diagnose and safely fix Android build, runtime, CameraX, or Compose issues with the smallest verified change.
---

# Debug Android Issue

Use for build errors, crashes, CameraX issues, and Compose bugs.

## Workflow

1. Read the complete error and identify the first meaningful failure.
2. Locate the affected code and inspect nearby lines and call sites.
3. Form a root-cause hypothesis, then make the smallest safe fix.
4. Re-run the relevant command and report the cause, change, and result.

Useful checks:

```bash
./gradlew assembleDebug
./gradlew test
./gradlew lint
```

Do not randomly change Gradle versions, suppress errors without understanding
them, use `!!` to bypass nullability, catch and ignore exceptions, or rewrite
unrelated code.

For a failed camera preview, inspect permission, lifecycle owner, `PreviewView`
binding, `CameraProvider`, use-case binding, and executor/threading.
