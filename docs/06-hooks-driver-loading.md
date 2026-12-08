# 06 — Hook loader, file redirection dan allocator

## Hook entry points

libhook_impl.so mengekspor hook_android_dlopen_ext, hook_android_load_sphal_library, hook_fopen, hook_gsl_memory_alloc_pure_64, hook_gsl_memory_free_pure dan init_hook_param. Modul pendamping mengimpor fungsi tersebut.

## Loader dan custom driver

Disassembly/strings hook_android_dlopen_ext menunjukkan:
- logging nama library yang dimuat dan pemeriksaan path/name;
- pembuatan Android linker namespace melalui android_create_namespace;
- linkernsbypass_namespace_dlopen dan dlsym;
- strings “loading custom driver”, “loading default driver”, status penerapan libgsl_alloc_hook dan libfile_redirect_hook;
- jalur fallback jika load/penerapan gagal.

hook_android_load_sphal_library mencoba beberapa nama/path dan meneruskan proses ke hook_android_dlopen_ext. Jadi ada intervensi Android dynamic linker, bukan sekadar paket driver ZIP.

## File redirection

hook_fopen menguji prefix path dengan strncmp. Sebagian path langsung diteruskan ke fopen; jalur lain menyusun path baru dari prefix global + input path, log old -> new, lalu memanggil fopen. Prefix/normalisasi aktual perlu dipadankan dengan init_hook_param dan call sites sebelum dipakai ulang.

## GSL allocator hook

hook_gsl_memory_alloc_pure_64 memeriksa metadata alokasi dan bisa meneruskan ke fallback callback. hook_gsl_memory_free_pure memeriksa marker internal dan memiliki cabang membuka /dev/kgsl-3d0 serta ioctl. Binary juga menyebut libgsl.so.

Ini indikasi jalur GSL/KGSL Qualcomm. Paket PanVK Mali di APK tidak membuktikan allocator cocok dengan Mali/MediaTek. Adaptasi wajib memisahkan jalur generic dari KGSL dan memvalidasi ABI/call sites.

## Risiko porting

- Linker namespace bergantung pada versi Android, SELinux dan namespace tersedia.
- Salah namespace/symbol pada loader bisa membuat library gagal dimuat/crash.
- Redirection path tanpa validasi dapat membuka berkas yang salah.
- Allocator/device ioctl bukan abstraksi universal antar vendor GPU.
