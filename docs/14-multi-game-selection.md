# Multi-game selection

The Android app now exposes two separate game profiles:

| Profile | Executable candidates | Graphics target | Expected PE |
|---|---|---|---|
| Naruto Shippuden: Ultimate Ninja Storm 4 (PC) | `NSUNS4.exe`, `NSUNS4e.exe` | Direct3D 11 target; verify against the supplied executable | PE32+ x86-64 expected |
| Naruto Shippuden: Ultimate Ninja Storm Revolution | `NSUNSR.exe` | Direct3D 9 | PE32 x86 |

The selected profile controls which executable names and companion-file indicators the folder scanner checks. It does not combine the games' executable formats or graphics stacks.

## Current implementation boundary

- Implemented: game selection, Storage Access Framework folder selection, bounded recursive file scan, executable-name detection, and PE header inspection.
- Not implemented: Windows runtime, CPU translation, Direct3D translation, Vulkan integration, audio/input bridges, Steamworks compatibility, or game launch.
- Companion DLL checks are informational only. Missing a listed DLL does not by itself prove the game installation is incomplete; some dependencies may be supplied by Windows/runtime components.
- Storm 4 executable names are candidates based on the project inventory and must be verified against the user's actual PC game folder.
- The Revolution profile retains its distinct x86/PE32 + Direct3D 9 target. Do not reuse the Storm 4 profile's graphics/runtime assumptions.

## Validation

The folder scan is bounded to 20,000 entries and 12 directory levels. PE inspection reads only the initial 4 KiB and is not a full executable integrity check. A detected executable is not a launch-readiness signal.
