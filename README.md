# Naruto Storm 4 Evolution — Reverse Engineering Audit

**Target:** APK `vBETA 1.0` (static audit only)  
**Input SHA-256:** `497e2b3b8834542c532679187ac4e441fc7e2ae6caa54d6acac78c1404f581d9`  
**APK size:** 99,528,279 bytes  
**Status:** metadata, ELF structures, selected ARM64 entry points, Android manifest and DEX strings inspected. No runtime testing.

Repository ini menyimpan hasil analisis yang dapat direproduksi: inventaris APK, metadata ELF, peta simbol penting, ringkasan manifest data game, dan dokumen alur aplikasi. File APK, executable game, library proprietary, DEX, save game, driver binary, dan arsip game **tidak disalin** ke repository publik.

## Navigasi

- [Cakupan, identitas, dan batas audit](docs/01-scope-and-integrity.md)
- [Struktur APK dan komponen Android](docs/02-apk-structure-android.md)
- [Arsitektur native dan alur startup](docs/03-native-architecture-startup.md)
- [Analisis library dan dependensi](docs/04-native-library-map.md)
- [Threading, frame pacing, dan job system](docs/05-threading-performance-clues.md)
- [Hook loader, file redirection, dan allocator](docs/06-hooks-driver-loading.md)
- [Driver Vulkan dan dukungan GPU](docs/07-vulkan-drivers.md)
- [Game payload eksternal dan format data](docs/08-game-payload.md)
- [Batas bukti dan pekerjaan lanjutan](docs/09-open-questions.md)
- [Layout repository](docs/repository-layout.md)
- [Observasi fungsi ARM64](evidence/selected-function-observations.md)

## Inventaris mesin

- [apk_entries.csv](inventory/apk_entries.csv): seluruh 54 entri APK dengan ukuran dan SHA-256.
- [native_libraries.csv](inventory/native_libraries.csv): 11 ELF native libraries, ukuran, hash, ABI, build ID dan dependencies.
- [native_symbols.csv](inventory/native_symbols.csv): entry point dan hook penting yang terdeteksi.
- [game_payload_summary.csv](inventory/game_payload_summary.csv): agregat manifest game, tanpa menyebarkan daftar file game satu per satu.
- [storm_revolution_pe.json](inventory/storm_revolution_pe.json): metadata PE32 dan daftar import normal executable Revolution.

## Reproduksi

Skrip `scripts/audit_apk.py` hanya menggunakan standard library Python untuk membuat inventory APK dan menghitung hash. Analisis ELF lebih lanjut memakai `readelf`, `nm`, `strings`, dan `llvm-objdump` dari Android/LLVM toolchain.


## Naruto Storm Revolution compatibility work

A separate clean-room compatibility assessment and Android diagnostic project now lives in:

- [Storm Revolution compatibility assessment](docs/10-storm-revolution-compatibility.md)
- [Backend design and integration contracts](docs/11-backend-design.md)
- [Build and validation instructions](docs/12-build-and-validation.md)
- [Runtime engine decision (Box64 + Wine WoW64 candidate)](docs/13-runtime-engine-decision.md)
- [Runtime manifest](runtime/runtime-manifest.json)
- [Runtime manifest validator](tools/validate_runtime_manifest.py)
- [Android diagnostic app](android-app/)
- [PE32/PE32+ audit tool](tools/audit_pe.py)
- [PE audit tests](tests/test_audit_pe.py)

The supplied `NSUNSR.exe` is PE32/i386 and imports D3D9, nuSound2, Steamworks, DirectInput, XInput, Win32, and Visual C++ 2010 runtime DLLs. The diagnostic app only inspects a user-selected game folder; it does not execute the game. No proprietary binaries or game assets are committed.


## Multi-game selection

The Android diagnostic app now includes separate **Storm 4 (PC)** and **Storm Revolution** folder-selection profiles. See [docs/14-multi-game-selection.md](docs/14-multi-game-selection.md). This is a folder/executable diagnostic feature; it does not yet launch either game.
