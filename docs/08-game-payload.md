# 08 — Game payload eksternal dan data layout

APK memuat manifest eksternal assets/arquivos_jogo.txt yang berisi daftar file yang diharapkan pada folder game. Manifest merangkum 1,050 file dengan total 17,911,500,287 bytes (~17.91 GB desimal). Payload penuh tidak berada di APK.

## Jenis file utama

- CPK: 15 file, 17,807,861,163 bytes.
- EXE: 4 file, 53,497,344 bytes.
- GFX: 874 file, 26,242,419 bytes.
- XFBIN: 10 file, 18,096,140 bytes.
- Lihat inventory/game_payload_summary.csv untuk semua ekstensi/agregat.

## Alur impor dari DEX strings

- Memilih folder Storm 4 PC dengan NSUNS4.exe dan folder data.
- Alternatif: mengimpor paket Lite/Full bersama paket Evolution.
- Evolution disebut memakai data Storm 4 ditambah file mod.
- Struktur mod yang disebut: data, data_win32, data_evo atau dlc.
- Teks UI menyatakan file impor diterima tanpa validasi isi menyeluruh.
- NSUNS4e.exe harus berasal dari Evolution 1.11b.
- Save terpisah bernama STORM4E.S; UI menyebut opsi memulai dari save Storm 4.

## Implikasi

1. APK kecil tidak berarti ukuran pemasangan total kecil; manifest menyebut ~17.9 GB data eksternal.
2. Integritas file impor penting karena string UI mengindikasikan validasi isi tidak menyeluruh.
3. NSUNS4e.exe merupakan syarat versi mod khusus.
4. Manifest berisi path/ukuran, bukan hash konten game sehingga tidak memverifikasi keaslian/korupsi.

Daftar nama file game secara lengkap tidak dipublikasikan; hanya agregat kategori/ukuran.
