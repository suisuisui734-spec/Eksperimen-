# 02 — Struktur APK dan komponen Android

## Manifest

| Field | Nilai |
|---|---|
| Package | com.naruto.storm4evo |
| Version code | 21 |
| Version name | vBETA 1.0 |
| minSdkVersion | 29 (Android 10) |
| targetSdkVersion | 35 |
| compileSdkVersion | 35 |
| Category | Game |
| largeHeap | true |
| hardwareAccelerated | true |
| extractNativeLibs | true |
| allowBackup | false |
| profileable shell | true |

## Izin

- INTERNET
- MANAGE_EXTERNAL_STORAGE
- READ_EXTERNAL_STORAGE (max API 29)
- WRITE_EXTERNAL_STORAGE (max API 29)
- REQUEST_INSTALL_PACKAGES
- VIBRATE

Deklarasi bukan bukti izin telah diberikan atau digunakan. MANAGE_EXTERNAL_STORAGE merupakan izin akses file luas.

## Fitur

- Vulkan feature level 0x00401000 diminta sebagai required.
- Touchscreen, gamepad, Bluetooth dan USB host bersifat optional.

## Activity utama

| Activity | Interpretasi berdasarkan manifest/DEX | Konfigurasi |
|---|---|---|
| LauncherActivity | menu/launcher | exported, MAIN/LAUNCHER |
| NarutoActivity | game/native host | process :game, exported |
| DataDownloadActivity | impor/download data | exported, deep link s4evodados://ok |
| DataMediaFireActivity | alur download eksternal | non-exported |
| NetworkSettingsActivity | pengaturan jaringan | non-exported |
| ControlsIntroActivity | pengenalan kontrol | exported |
| ControllerMapActivity | pemetaan kontrol | non-exported |
| LogProvider | ContentProvider log internal | non-exported, authority com.naruto.storm4evo.logs |

StageLabActivity, CoreTestActivity, PalcoActivity, SceneLabActivity dan ControlsLabActivity juga tercantum sebagai komponen eksperimen/developer-facing. Beberapa disabled melalui resource reference; status efektifnya tidak ditafsirkan hanya dari raw value.

## String DEX

String/class descriptor menunjukkan menu impor folder game PC, mod ZIP/folder, pengaturan driver Vulkan, kontrol layar, statistik FPS/frame time, save import, bahasa, resolusi dan tampilan. Bukti string tidak membuktikan semua menu telah diuji.
