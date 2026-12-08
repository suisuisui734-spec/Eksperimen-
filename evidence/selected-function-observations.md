# Selected ARM64 function observations

Disassembler: LLVM llvm-objdump 17.0.1 (AArch64 backend). Analisis dibatasi pada rentang fungsi yang dipetakan dari ELF symbol table. Raw assembly tidak dipublikasikan; repository menyimpan interpretasi, bukan potongan kode biner proprietary.

| Library | Function | Symbol size | Observasi |
|---|---|---:|---|
| libstorm4.so | JNI_OnLoad | 640 B | GetEnv/FindClass/RegisterNatives; mengembalikan JNI 1.6 pada jalur sukses; logging error. |
| libstorm4.so | SDL_main | 5,380 B | Storage Android, environment variables, ANativeWindow size, DXVK display/window setters, thread creation. |
| libstorm4.so | storm4_run | 5,208 B | allocator call, fopen log, signal/pipe, getenv/config, file read/mmap, pthread setup. |
| libstorm4.so | storm4_part_threads | 120 B | STORM4_PART_THREADS, default 4, clamp 1..8. |
| libstorm4.so | storm4_espera_render | 452 B | ARM virtual counter, atomic checks, WFE/YIELD, time accumulation dan logging. |
| libstorm4.so | storm4_lote_jobs | 4,636 B | queue/buffer operations, thread checks dan clock_gettime; konsisten dengan batch/job queue. |
| libstorm4.so | storm4_fim_quadro_dxvk | 252 B | conditional function pointer resolution memakai dlsym. |
| libstorm4.so | storm4_render_aqui | 72 B | callback dispatch melalui global pointer dan per-thread TID initialization. |
| libhook_impl.so | hook_android_dlopen_ext | 1,084 B | namespace creation, linker-bypass open, dlsym, custom/default driver log, hook apply/fallback. |
| libhook_impl.so | hook_android_load_sphal_library | 212 B | mencoba candidate path dan meneruskan ke hook_android_dlopen_ext. |
| libhook_impl.so | hook_fopen | 628 B | prefix path checks, pass-through atau path redirect. |
| libhook_impl.so | hook_gsl_memory_alloc_pure_64 | 124 B | alokasi metadata check dan fallback callback. |
| libhook_impl.so | hook_gsl_memory_free_pure | 324 B | marker check; cabang KGSL /dev/kgsl-3d0 + ioctl; fallback. |

Observed paths are not proof every branch executes in normal game session.
