# 09 — Batas bukti dan pekerjaan lanjutan

## Terverifikasi statis

- Sampel APK BETA 1.0 dan hash.
- Manifest Android: package, version, SDK, izin, fitur dan komponen.
- 11 native library adalah ELF64 AArch64 ET_DYN.
- Pairing dependency engine dengan dua pasangan DXVK.
- JNI/SDL entry points serta Android window-to-DXVK bridge.
- Loader hook, file redirection hook dan GSL allocator hook ada.
- Beberapa perilaku startup/thread berdasarkan disassembly.
- Payload game eksternal sekitar 17.91 GB menurut manifest file path/size.

## Belum terverifikasi

- Metode recompiler: static recompilation, source-assisted, dynamic translation atau hybrid. Klaim “recompiled from PC” berasal dari dokumentasi dalam APK.
- Arti _v80, target ISA, compiler flags dan performa relatif dua engine.
- Call graph penuh, semua fungsi engine, seluruh aturan redirect dan urutan hook.
- Driver Vulkan aktif pada tiap perangkat.
- Kompatibilitas PanVK untuk model GPU/firmware spesifik.
- FPS, frame-time p95/p99, stall, scheduling CPU, GPU occupancy, RAM, thermal dan energi.
- Ketersediaan backend online. DEX memuat strings/endpoint online, tetapi server/protokol belum diuji.

## Pekerjaan berikut

1. Gunakan JADX untuk mapear System.loadLibrary, JNI signatures, Activity lifecycle, pilihan driver dan lokasi payload.
2. Buka libstorm4 dan _v80 dalam Ghidra; bandingkan function similarity dan instruction diff.
3. Lacak init_hook_param -> hook activation -> android_dlopen_ext dan seluruh aturan redirection.
4. Telusuri storm4_run ke mmap/file table dan native game entrypoint.
5. Runtime test legal/terkontrol: logcat, Vulkan loader logs, driver/device info, thread count, frame-time capture dan crash symbols.
6. Bandingkan dua engine pada hardware/resolusi/preset sama dengan benchmark berulang.

## Catatan

Nama simbol bukan bukti fitur aktif. Driver dalam APK bukan bukti driver sedang digunakan. Permission deklaratif bukan bukti sudah granted. Static analysis bukan pengujian performa.
