# 07 — Paket Vulkan driver dan target GPU

| Paket | Library utama | Min API | GPU target menurut metadata |
|---|---|---:|---|
| PanVK Shadow 26.3.1-s4 | libvulkan_panfrost.so | 29 | Mali / mali_kbase; deskripsi menyebut penyesuaian Android swapchain MediaTek |
| Turnip 26.3.0-R5 | libvulkan_freedreno.so | 28 | Adreno / Freedreno |
| Turnip Gen8 V36 | libvulkan_freedreno.so | 28 | Adreno / Gen8 |
| RADV Xclipse 27.0.0-devel | vulkan.radeon.so | 34 | Samsung Xclipse |

## Interpretasi Mali/MediaTek

Metadata membuat PanVK kandidat driver alternatif untuk Mali mali_kbase. Ini bukan bukti kompatibilitas untuk setiap Mali. Kernel driver, userspace gralloc, sync fences, Android release, Vulkan extensions, ABI dan swapchain harus cocok.

Turnip/RADV bukan pilihan Mali hanya karena berada dalam APK; paketnya disebut untuk keluarga GPU lain. UI aplikasi memberi arahan kembali ke system driver bila game gagal dibuka, crash atau rendering rusak.

## Pemilihan driver

Hook loader menunjukkan custom driver dimuat memakai linker namespace dengan fallback ke default driver. Belum diketahui apakah pemilihan otomatis berdasarkan ro.hardware/GPU atau pilihan UI pengguna. Perlu runtime trace.
