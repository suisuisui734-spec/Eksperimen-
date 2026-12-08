# 03 — Arsitektur native dan startup

## Diagram

Android Java/Kotlin front end
  -> LauncherActivity / DataDownloadActivity / settings
  -> NarutoActivity (process :game)
  -> JNI_OnLoad / native bridge
  -> SDL_main
      -> Android external-storage path
      -> ANativeWindow width/height
      -> dxvk_android_set_display / dxvk_android_set_window
      -> worker thread / native game entry
      -> storm4_run(game path, log path, flags)
          -> signal + pipe setup
          -> environment/config parsing
          -> file + mmap operations
          -> worker/job system
          -> D3D11 -> DXVK -> Vulkan -> Android GPU driver

Ini ringkasan hubungan yang terlihat pada symbols, dependencies dan instruksi terpilih; bukan call graph lengkap.

## JNI_OnLoad

Disassembly memperlihatkan pola JNI: GetEnv dari JavaVM, FindClass, lalu RegisterNatives. Jalur sukses mengembalikan JNI 1.6 (0x00010006). Ada jalur log error. Table native registration yang tampak berisi kelompok berukuran 39, 2, 3, 9 dan 8 methods. Nama kelas/metode lengkap masih perlu dipadankan ke metadata DEX.

## SDL_main

Instruksi menunjukkan:
- SDL_GetAndroidExternalStoragePath untuk path storage eksternal Android.
- Membentuk dan menyimpan path berbasis std::string.
- ANativeWindow_getWidth dan ANativeWindow_getHeight.
- dxvk_android_set_display dan dxvk_android_set_window.
- pthread_attr_init, penetapan stack size, pthread_create.
- Beberapa environment variables dibentuk dengan setenv.

Rendering terikat langsung ke Android native window dan DXVK; bukan desktop Linux window manager.

## storm4_run

Fungsi menerima dua pointer string dan satu flag boolean. Instruksi terpilih:
- mallopt untuk menyesuaikan perilaku allocator; option/value belum ditafsirkan tanpa definisi Bionic yang cocok.
- fopen untuk log path jika tersedia.
- signal handlers untuk nomor 11, 7, 4, 8; pipe2; sinyal 12 juga terhubung ke handler.
- getenv untuk environment/config, termasuk jalur thread.
- fopen/fseek/ftell/fread dan operasi mmap.
- pthread_create, pthread_setname_np dan pencatatan TID.

Interpretasi paling kuat: bootstrap/runtime host yang menyiapkan proses native, bukan satu fungsi gameplay. Format konfigurasi dan seluruh mapping belum dipulihkan.
