# 01 — Cakupan dan integritas sumber

## Sampel

- Berkas: Naruto-Storm-4-Evolution-verBETA-1.0-full-apkvision.apk
- Versi manifest/DEX: vBETA 1.0
- Ukuran: 99,528,279 bytes (94.92 MiB)
- SHA-256: 497e2b3b8834542c532679187ac4e441fc7e2ae6caa54d6acac78c1404f581d9
- Entri ZIP: 54
- Total ukuran uncompressed entri ZIP: 239,071,391 bytes

## Metode

1. Baca struktur ZIP dan hash setiap entri tanpa menjalankan APK.
2. Parse Android Binary XML untuk manifest, komponen, izin dan fitur.
3. Periksa string dan class descriptor classes.dex; ini bukan dekompilasi Java/Kotlin penuh.
4. Periksa ELF headers, dynamic dependencies, symbol tables, build ID, strings dan ukuran native libraries.
5. Disassemble fungsi ARM64 terpilih dengan LLVM objdump untuk memvalidasi startup, threading dan hook.
6. Ringkas manifest eksternal game.

## Batas

Ini static analysis. APK tidak dipasang atau dijalankan. Tidak ada pengukuran FPS, frame time, suhu, RAM puncak, GPU occupancy, konsumsi energi atau kompatibilitas perangkat fisik. Tidak ada klaim bahwa setiap cabang simbol aktif pada setiap sesi. Cara recompiler belum dibuktikan hanya dari binary.

## Artefak repository

Repository publik menyimpan dokumentasi, metadata, hash, inventaris dan skrip audit. APK, classes.dex, libstorm4*.so, DXVK binaries, driver ZIP, save file, executable PC, CPK, texture, audio, video dan konten game proprietary tidak disalin. Hash memungkinkan verifikasi sampel tanpa mendistribusikan ulang kontennya.
