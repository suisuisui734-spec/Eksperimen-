# Storm Revolution compatibility assessment

## Scope

This is a clean-room compatibility assessment based on the user-supplied `NSUNSR.exe` and the separately supplied Storm 4 Evolution APK. It does not copy proprietary game data, executable files, libraries, drivers, DEX files, or APK contents into this repository.

## Verified executable facts

Input: `NSUNSR.exe`

- SHA-256: `ae295397cad753f433bbe84448fa3343c74e7e23d06b1364c2c945c170a6241c`
- File format: PE32, Windows GUI
- COFF machine: `0x014c` (IMAGE_FILE_MACHINE_I386)
- Optional-header magic: `0x010b` (PE32)
- Image base: `0x00400000`
- Entry point RVA: `0x0075e056`
- SizeOfImage: `0x00e8f000`
- Six sections were reported by the initial inspection.

Direct import table inspection with GNU objdump reported these DLL dependencies:

`d3d9.dll`, `WS2_32.dll`, `nuSound2_win.dll`, `steam_api.dll`, `KERNEL32.dll`, `USER32.dll`, `ole32.dll`, `OLEAUT32.dll`, `MSVCP100.dll`, `MSVCR100.dll`, `WINMM.dll`, `d3dx9_43.dll`, `DINPUT8.dll`, and `XINPUT1_3.dll`.

The exact import symbols and delay-load behavior still need a complete automated report. This list is the normal import directory observed by objdump, not proof that every dependency is present beside the EXE.

## Important correction to the proposed port architecture

The Evolution APK contains ARM64 native libraries and a D3D11/DXGI-oriented DXVK pairing. That does not make it an executable compatibility runtime for this Revolution PE32 program.

Storm Revolution needs a 32-bit x86 Windows compatibility environment, including the Win32 API surface and 32-bit dependencies. Its executable imports Direct3D 9, not D3D11. A native Android ARM64 process cannot directly load an i386 PE executable or i386 Windows DLLs.

DXVK's normal Windows compatibility path can translate D3D9 to Vulkan inside a suitable Windows compatibility environment. DXVK Native is a different developer-oriented porting approach and is not a drop-in way to execute an unchanged Windows EXE. See upstream references in the root README.

## Proposed modular integration

1. Android application shell and Storage Access Framework folder picker.
2. Read-only game-folder verifier (this repository implements this diagnostic layer).
3. A separately selected, legally obtained x86 Windows compatibility runtime. No runtime is bundled yet.
4. D3D9 translation backend compatible with that runtime, with Vulkan capability checks.
5. Audio compatibility for the imported nuSound2 API; no implementation is claimed yet.
6. DirectInput/XInput compatibility and Android touch/gamepad mapping.
7. Logging, crash diagnostics, frame-time telemetry, and device capability reporting.

## Not implemented / blockers

- No x86 execution or binary translation runtime is included.
- No Win32 implementation is included.
- No D3D9-to-Vulkan runtime is included in this repository.
- No nuSound2 replacement or audio bridge is included.
- No Steamworks implementation is included.
- No proprietary game files are redistributed.
- No APK has been built or tested on a device.

The Android app added here is a diagnostic shell that validates a selected folder and PE header. It does not launch the game. This avoids presenting a nonfunctional launcher as a working port.
