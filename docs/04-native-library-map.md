# 04 — Native library map dan dependencies

Semua 11 library dalam lib/arm64-v8a/ yang diperiksa adalah ELF64 AArch64 shared object (ET_DYN). Data lengkap: inventory/native_libraries.csv.

| Library | Ukuran bytes | Peran berdasar bukti |
|---|---:|---|
| libstorm4.so | 92,737,328 | engine/runtime utama; DXVK D3D11/DXGI, Vulkan, Android multimedia dan SDL/native bridge |
| libstorm4_v80.so | 92,751,056 | varian engine; pasangan DXVK v8d11/v8gi |
| libdxvk_d3d11.so | 3,282,456 | D3D11 backend; depend ke DXGI |
| libdxvk_dxgi.so | 9,125,448 | DXGI side; Vulkan/Android |
| libdxvk_v8d11.so | 3,298,064 | varian D3D11 |
| libdxvk_v8gi.so | 9,128,568 | varian DXGI |
| libhook_impl.so | 272,568 | implementasi hook loader, file dan GSL allocator |
| libmain_hook.so | 4,416 | adapter hook Android loader |
| libfile_redirect_hook.so | 4,216 | modul pemakai hook_fopen |
| libgsl_alloc_hook.so | 4,512 | modul pemakai hook alokasi/free GSL |
| libstub.so | 473,168 | JNI stub/bridge; tugas lengkap belum dipetakan |

## Dependency utama

- libstorm4.so -> libdxvk_d3d11.so, libdxvk_dxgi.so, libvulkan.so, libandroid.so, libmediandk.so, libjnigraphics.so, libOpenSLES.so, libaaudio.so, libGLESv2.so, libEGL.so, liblog.so, libdl.so, libc/libm.
- libstorm4_v80.so -> libdxvk_v8d11.so dan libdxvk_v8gi.so, plus dependency Android/Vulkan serupa.
- libdxvk_d3d11.so -> libdxvk_dxgi.so.
- libdxvk_v8d11.so -> libdxvk_v8gi.so.
- Hook modules -> libhook_impl.so sesuai import yang dianalisis.

## Perbandingan engine

Kedua libstorm4 memiliki ukuran/hash berbeda dan jumlah/permutasi simbol utama yang sebanding. Dependency DXVK juga berbeda namanya. Sufiks v80 belum terbukti berarti target ARMv8.0, Cortex-A76, atau optimasi CPU tertentu. Perlu membandingkan section .text, compiler flags, relocations dan pengujian perangkat.

## Yang tidak ditemukan

Tidak ditemukan source C/C++, proyek recompiler, CMake/Gradle native source, atau source DXVK. Binary dan symbols bukan source asli.
