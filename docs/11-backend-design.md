# Backend design and integration contracts

## Process and ABI boundary

The target EXE is PE32/i386. Android devices and the Evolution native engine inspected here use ARM64. These are different executable ABIs. The Android app must not call `dlopen()` on the PE file or attempt to load x86 Windows DLLs as Android shared objects.

A working design needs a 32-bit x86 Windows compatibility runtime capable of running on the target ARM64 Android device, or a legitimate recompilation path with access to suitable source code. The current repository implements neither.

## Subsystems

| Subsystem | Required contract | Current state |
|---|---|---|
| Folder access | SAF URI, scoped read access, no hard-coded storage path | Diagnostic app |
| PE inspection | Validate MZ, PE signature, machine, optional header | Python + Android Kotlin |
| Win32 | Kernel32, User32, COM/OLE and other imported APIs | Not implemented |
| D3D9 | D3D9 device, resources, shaders, presentation | Not implemented |
| Vulkan | Query device/extensions/features before backend selection | Capability design only |
| Audio | Map nuSound2 calls to an Android-compatible audio backend | Not implemented |
| Input | Map DirectInput/XInput semantics to Android/gamepad events | Not implemented |
| Steamworks | Respect Steam API requirements; no fake success shim | Not implemented |
| Diagnostics | Explicit failure reasons and logs | Initial folder verifier |

## Graphics decision

The EXE imports `d3d9.dll` and `d3dx9_43.dll`. A D3D11-only layer is insufficient. The expected compatibility route is D3D9 inside the chosen Windows runtime, with a compatible D3D9 translation layer (for example DXVK's D3D9 component) when the runtime and device support it.

Do not confuse DXVK Native with the ordinary Windows DLL-based DXVK route. DXVK Native is intended for developers porting renderers to a native platform and requires an explicit window-system integration backend. It does not provide Win32 emulation.

## Audio and input

The EXE imports `nuSound2_win.dll`, `WINMM.dll`, `DINPUT8.dll`, and `XINPUT1_3.dll`. The symbols and calling conventions must be audited before implementing adapters. A placeholder DLL exporting guessed functions would be unsafe and likely crash. Prefer a real compatible runtime component or a documented adapter with exact ABI tests.

## Android app lifecycle

- The Activity requests a user-selected folder through Android's Storage Access Framework.
- The app keeps access only to the granted tree URI.
- The verifier scans names and reads only the executable header.
- The diagnostic result explicitly states that verification is not game execution.
- A future native runtime must own its process/thread lifecycle and surface lifecycle independently from the UI.

## Failure policy

Fail closed when architecture, imports, runtime, or Vulkan requirements are unsupported. Never silently substitute a D3D11 backend for D3D9, never claim audio/input are ready when they are not, and never report a successful launch before the runtime confirms process startup.
