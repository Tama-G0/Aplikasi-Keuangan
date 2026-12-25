<img src="docs/tampilan/0-logo.png" width="96" align="right" alt="Logo Catat Uang">

# Catat Uang

Aplikasi Android untuk mencatat pemasukan dan pengeluaran, dengan fitur **scan struk**:
foto struk Indomaret/Alfamart (atau toko lain), lalu daftar barang, harga, dan total
tercatat otomatis.

## Tampilan
| Beranda | Mode gelap | Tambah pengeluaran |
|---|---|---|
| ![Beranda](docs/tampilan/1-beranda.png) | ![Mode gelap](docs/tampilan/1b-beranda-gelap.png) | ![Tambah pengeluaran](docs/tampilan/2-tambah-pengeluaran.png) |

| Transfer antar dompet | Hasil scan struk | Dompet |
|---|---|---|
| ![Transfer](docs/tampilan/3-transfer.png) | ![Hasil scan](docs/tampilan/4-hasil-scan.png) | ![Dompet](docs/tampilan/5-dompet.png) |

## Fitur
- Catat **pemasukan** (Gaji, Bonus, Usaha, ...) dan **pengeluaran** (Makanan, Belanja Harian, ...)
- **Beberapa dompet**: Tunai, Bank (Mandiri, BRI, BCA, BNI, BSI, ...), E-wallet (GoPay, OVO, DANA, ShopeePay, ...)
  dengan warna dan saldo awal masing-masing. Setiap transaksi memilih dompet yang dipakai
- **Transfer antar dompet**, misalnya tarik tunai dari BRI atau isi saldo GoPay dari Mandiri
- Ringkasan saldo semua dompet, pemasukan dan pengeluaran bulan ini, grafik per kategori
- Tema **Terang / Gelap / Ikuti sistem** (tombol di pojok kanan atas Beranda)
- **Scan struk** dari kamera atau galeri:
  - OCR berjalan di HP (Google ML Kit), **offline**, gratis, foto tidak dikirim ke mana pun
  - Membaca nama toko, tanggal, tiap barang (qty, harga, subtotal), diskon, dan total
  - Hasil bisa dicek dan diedit sebelum disimpan; ada peringatan bila jumlah barang ≠ total struk
- Riwayat transaksi; ketuk untuk lihat rincian barang dari struk atau menghapus
- Data tersimpan lokal di HP (database Room)

## Cara mendapatkan APK

### [⬇️ Unduh CatatUang.apk](https://github.com/Tama-G0/Aplikasi-Keuangan/releases/latest/download/CatatUang.apk)

Klik link di atas dari HP Android, buka file yang terunduh, lalu install
(izinkan "install dari sumber tidak dikenal" bila diminta).

**Opsi A — Android Studio (di komputer)**
1. Install [Android Studio](https://developer.android.com/studio).
2. *File → Open* → pilih folder repository ini.
3. Tunggu proses Gradle sync selesai, sambungkan HP (USB debugging aktif) lalu klik ▶ Run.
   Atau *Build → Build APK(s)*, file ada di `app/build/outputs/apk/debug/app-debug.apk`.

**Opsi B — GitHub Actions (tanpa install apa pun)**
1. Workflow `Build APK` jalan otomatis. Buka tab *Actions* → run terakhir → unduh artefak `CatatUang-apk`.
2. Pindahkan `CatatUang.apk` ke HP dan install (izinkan "install dari sumber tidak dikenal").

## Struktur kode
| File | Isi |
|---|---|
| `ocr/ReceiptParser.kt` | Logika membaca teks struk → barang + total (ada unit test) |
| `ocr/OcrLineBuilder.kt` | Menjalankan ML Kit dan menyusun teks per baris |
| `data/` | Database Room: transaksi dan item struk |
| `ui/` | Layar Beranda, Tambah Transaksi, Scan Struk (Jetpack Compose) |

## Menambah toko / format struk lain
Tambahkan nama toko di `KNOWN_MERCHANTS` dan kata kunci baris total/pembayaran di
`FOOTER_KEYWORDS` pada `ReceiptParser.kt`, lalu tambahkan contoh struk di
`app/src/test/.../ReceiptParserTest.kt`.
