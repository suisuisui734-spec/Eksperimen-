# Runtime engine decision — Naruto Storm Revolution

## Decision status

**Decision: architecture selected for a prototype; runtime integration is not yet complete.**

The supplied `NSUNSR.exe` is PE32/i386 (machine `0x014c`, optional-header magic `0x010b`). The observed imports include Direct3D 9 (`d3d9.dll`, `d3dx9_43.dll`), Win32 APIs, `nuSound2_win.dll`, Steamworks, DirectInput, and XInput. This is not a D3D11 target.

## Candidate execution path

1. Android ARM64 application shell.
2. Box64 ARM64 host binary translator.
3. x86_64 Wine built with WoW64 support, to provide the 32-bit Windows execution environment.
4. D3D9 compatibility path (evaluate DXVK's D3D9 component against the selected Wine build and Android Vulkan driver).
5. Win32, audio, input, and Steamworks compatibility supplied by real, ABI-compatible runtime components.

Box86 is not the default choice for this target: upstream documentation says it requires a 32-bit host userspace and 32-bit libraries, and is not usable on a 64-bit-only environment. Box32 is also not selected because upstream describes it as experimental. The Box64 + Wine WoW64 route is a candidate, not a proven game-compatible stack; upstream Box64 documentation explicitly notes that this mode remains experimental.

## GPU policy

The target device is MediaTek/Mali. Do not bundle Adreno Turnip drivers or assume Mesa PanVK/RADV are interchangeable with the vendor Mali Vulkan implementation. The prototype must query the actual Android Vulkan device, API version, extensions, and required features at runtime. If required capabilities are absent, report a clear unsupported status rather than silently selecting another backend.

## Runtime component boundaries

| Component | Required ABI / role | Current repository status |
|---|---|---|
| Box64 | Android ARM64 native binary translator | Not integrated |
| Wine WoW64 | ARM64-hosted x86/x64 Windows compatibility | Not integrated |
| D3D9 translation | D3D9-to-Vulkan or tested alternative | Not integrated |
| Win32 API | Windows API implementation | Not integrated |
| Audio | Compatible `nuSound2_win` behavior / WinMM | Not integrated |
| Input | DirectInput/XInput mapping | Not integrated |
| Steamworks | Genuine compatible Steam API behavior | Not integrated |
| Android shell | SAF and diagnostics | Present; diagnostic only |

No proprietary Storm 4 Evolution libraries, drivers, executable, or game assets are copied into this repository.

## Acceptance gates before enabling Launch

- Verify the device is ARM64 and determine whether its Android userspace and Vulkan driver expose the required interfaces.
- Build Box64 for Android ARM64 from a pinned upstream revision and record its license and build options.
- Build or obtain a legally distributable Wine WoW64 runtime; verify its ARM64 host binaries and 32-bit Windows support.
- Run a minimal x86 Windows PE32 test program before attempting the game.
- Verify D3D9 device creation and rendering on the actual Mali driver.
- Verify audio and input APIs individually.
- Only then enable game launch. A folder scan or PE header check is not a runtime test.

## References

- Box64 Wine guide: https://github.com/ptitSeb/box64/blob/main/docs/WINE.md
- Box64 project and platform notes: https://github.com/ptitSeb/box64
- Box86 host ABI requirements: https://github.com/ptitSeb/box86/blob/master/docs/README.md
- DXVK: https://github.com/doitsujin/dxvk

## Consequence

The current Android APK remains a diagnostics build. The manifest in `runtime/runtime-manifest.json` records the selected candidate and prevents the project from reporting an unintegrated engine as ready. This is deliberate: an APK that opens is not proof that the Windows game can run.
