# Repository layout

```text
.
├── README.md
├── docs/
│   ├── 01-scope-and-integrity.md
│   ├── 02-apk-structure-android.md
│   ├── 03-native-architecture-startup.md
│   ├── 04-native-library-map.md
│   ├── 05-threading-performance-clues.md
│   ├── 06-hooks-driver-loading.md
│   ├── 07-vulkan-drivers.md
│   ├── 08-game-payload.md
│   ├── 09-open-questions.md
│   └── repository-layout.md
├── evidence/
│   └── selected-function-observations.md
├── inventory/
│   ├── apk_entries.csv
│   ├── native_libraries.csv
│   ├── native_symbols.csv
│   └── game_payload_summary.csv
└── scripts/
    └── audit_apk.py
```

No raw APK, proprietary native binaries, DEX, saves, game assets, driver ZIP or CPK files are stored here.
