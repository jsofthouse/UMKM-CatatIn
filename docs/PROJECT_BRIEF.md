# Project Brief: Aplikasi Pencatat Pesanan & Keuangan UMKM F&B
*(Nama aplikasi: belum ditentukan)*
 
## 1. Ringkasan Konsep
Aplikasi Android native untuk pelaku UMKM F&B (warung, resto kecil, katering rumahan) yang menerima pesanan lewat WhatsApp dan mengantar sendiri. Aplikasi mencatat pesanan masuk/keluar, status pengantaran, dan keuangan harian — semuanya berjalan **100% lokal di device**, tanpa akun, tanpa server, dan bisa dipakai **full offline**.
 
**Filosofi proyek: CSR / social-good, bukan profit-first.** Tujuannya UMKM benar-benar terbantu — gak perlu bolak-balik buka WA satu-satu buat rekap. Cukup buka satu layar dashboard, langsung kelihatan menu apa yang laku hari ini, berapa pemasukan, dan berapa omzet.
 
## 2. Masalah yang Diselesaikan
- Pesanan masuk lewat chat WA dicatat manual di buku/kepala → rawan salah catat dan lupa
- Sulit tahu omzet harian & siapa saja pelanggan tanpa rekap manual
- Status antar (siapa sudah dikirim, siapa belum) gampang campur aduk saat ramai
- Banyak aplikasi kasir yang ada mengharuskan akun cloud & internet aktif, padahal tidak semua UMKM nyaman soal itu (privasi data usaha, atau lokasi dengan koneksi kurang stabil)
## 3. Target Pengguna
- Pemilik usaha F&B skala kecil–menengah yang menerima order via WA dan mengantar sendiri (bukan lewat platform ojol/marketplace)
- Peduli privasi data usaha — tidak ingin data transaksi tersimpan di server pihak lain
- Beroperasi di area dengan koneksi internet yang tidak selalu stabil
**Go-to-market awal:** UMKM lokal di lingkungan perumahan sendiri — disebar lewat grup komunitas UMKM setempat sebagai titik masuk pertama, baru berkembang ke publik yang lebih luas setelah tervalidasi.
 
## 4. Fitur Inti (MVP)
 
### a) Dashboard Ringkasan Harian (Fitur Andalan)
- Satu layar, buka sekali langsung terlihat: omzet hari ini, jumlah pesanan, item yang paling laku — tanpa perlu scroll ulang chat WA
### b) Pencatatan Pesanan
- Input manual, atau paste teks chat WA → di-parse **secara lokal** (fuzzy-match ke katalog menu milik toko sendiri) menjadi satu PO terstruktur (item, qty, catatan)
- Pilih kontak/pelanggan dari daftar pelanggan yang sudah ada di aplikasi
- Status pesanan: **Baru → Diproses → Diantar → Selesai** (ditandai manual saat kurir kembali ke tempat usaha) / **Dibatalkan**
### c) Pencatatan Keuangan
- Income harian
- Breakdown berdasarkan pelanggan (siapa saja yang pesan)
- Grafik (harian/mingguan/bulanan)
- Export ke spreadsheet (xlsx)
### d) Cetak Struk Thermal (Gratis)
- Opsional buat UMKM yang tetap mau kasih struk fisik ke konsumen — dirilis gratis sejak awal, bukan fitur berbayar
### e) Prinsip Teknis Utama
- **Stack: Kotlin + Jetpack Compose** (native Android — lihat Section 9 untuk detail keputusan)
- Semua data tersimpan lokal di device — tanpa login/akun wajib, tanpa server
- Bisa dipakai sepenuhnya offline, tanpa koneksi internet
- Parsing WA tidak memanggil API pihak ketiga apa pun
## 5. Diferensiasi vs Kompetitor
 
| Aspek | Aplikasi ini | Recapp | POS UMKM (UMKM Store) |
|---|---|---|---|
| Model penyimpanan data | Lokal di device, tanpa akun | Cloud, sesi WA terhubung ke server mereka | Cloud, wajib login akun |
| Butuh internet aktif? | Tidak | Ya | Ya |
| Input order dari WA | Manual paste + parsing lokal | Bot AI otomatis balas & catat | Tidak ada — dicatat manual di app |
| Model bisnis | Gratis + donasi, fitur lanjutan berbayar | Freemium berjenjang (Rp0–149rb/bln) | Gratis, akun wajib |
 
## 6. Model Bisnis

Prinsip pemisah: gratis = semua yang dibutuhkan buat jalanin usaha sehari-hari. Berbayar = yang dibutuhkan saat usaha berkembang atau butuh insight lebih dalam.

> Detail lengkap (apa aja yang gratis vs premium, jalur donasi/CSR) dipindah ke **`PRODUCT_RULES.md`** Section 2 — biar aturan bisnis gampang dicari tanpa baca ulang brief penuh.

## 7. Roadmap

> Dipindah ke **`ROADMAP.md`** — dokumen itu yang di-update tiap ada progress implementasi, brief ini gak lagi jadi tempat tracking status.

## 8. Dibahas Terpisah (belum masuk brief ini)
- Algoritma fuzzy-matching (detail teknis) — placeholder-nya ada di `PARSING_ENGINE.md`
- Alur layar per fitur (user flow) — placeholder-nya ada di `UI_FLOW.md`
- Target persona & scope MVP final yang lebih spesifik
- Nama & branding aplikasi
## 9. Keputusan Teknis: Tech Stack
**Keputusan: Kotlin + Jetpack Compose (native Android, bukan cross-platform).**
 
Pertimbangan utama:
- Aplikasi Android-only (sesuai Section 4e), jadi tidak perlu overhead cross-platform (Flutter/React Native) yang bawa rendering engine atau JS bridge sendiri
- **Lightweight jadi prioritas utama** — device UMKM target sangat beragam, termasuk kemungkinan device low-end/lama. Compose berjalan native di atas Android runtime tanpa bridge, sehingga lebih ringan dibanding Flutter/RN
- Akses **Bluetooth untuk printer thermal** jauh lebih simpel via native API (ESC/POS langsung) dibanding harus lewat platform channel/native module di Flutter/RN
- Parsing WA lokal (fuzzy-matching) cukup diimplementasi manual di Kotlin, tanpa perlu library berat
- Room direkomendasikan sebagai local database (ringan, standar Android)
- Catatan untuk fase implementasi: hindari library export xlsx yang berat (mis. Apache POI) — cari alternatif lebih ringan mengingat prioritas performa di device low-end
## 10. Referensi Riset Kompetitor
- Recapp — https://recapp.id/
- POS UMKM (Google Play) — https://play.google.com/store/apps/details?id=com.akunquumkm.pos_umkm