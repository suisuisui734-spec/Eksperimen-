# Build and validation

## Current deliverable

The Android project under `android-app/` is a folder-verification APK shell. It is not a game launcher and does not contain the x86 runtime or proprietary game components.

## Build requirements

- Android Studio with JDK 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- Android SDK Platform 35
- Minimum Android API 26

Open the `android-app/` directory in Android Studio and build the debug variant. To generate a reproducible wrapper locally, run `gradle wrapper --gradle-version 8.9` from inside `android-app/`, then commit the generated `gradlew`, `gradlew.bat`, and `gradle/wrapper/` files.

## Python executable audit

Run:

```bash
python3 tools/audit_pe.py /path/to/NSUNSR.exe --json build/nsunsr-pe-report.json
python3 -m unittest discover -s tests -v
```

The script uses only Python's standard library. It validates PE headers and parses the normal import directory with bounds checks.

## Validation status

- Static PE inspection: performed on the supplied executable.
- Python parser unit tests: added; run in CI.
- Android compilation: not yet run in this environment.
- Android device tests: not run.
- Game boot test: not possible until a compatible x86 Windows runtime and all required legal game files are available.

## Release gate

Do not publish a game-capable APK until all required subsystems are implemented, the runtime's licenses are reviewed, and device testing confirms startup, rendering, audio, input, save/load, lifecycle pause/resume, and stability.
