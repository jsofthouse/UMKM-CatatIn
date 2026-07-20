# UI Flow — User Flow

> **Status: Draf disepakati (bukan wireframe visual).** Flow di bawah udah didiskusikan & disetujui sebagai basis implementasi Fase 1, tapi belum ada mockup visual — detail styling/layout tetap fleksibel saat implementasi selama alur & state di bawah ini dipenuhi. Update file ini kalau ada perubahan alur.

## 1. Peta Layar

```
Dashboard (home)
 ├── Order List
 │     ├── Order Detail (lihat/edit item, ubah status, cetak struk)
 │     └── Order Baru
 │           ├── via Paste WA → Review Draft Parsing → Edit → Simpan   (channel = WA_CHAT, prioritas MVP)
 │           └── via Form Manual (pilih menu, qty, channel WA_CHAT/LANGSUNG)
 ├── Finance
 │     ├── Grafik (harian/mingguan/bulanan)
 │     ├── Breakdown per Pelanggan
 │     └── Export xlsx
 └── (opsional per order) Cetak Struk Thermal
```

Catatan: form "Order Baru via Manual" dan "Review Draft Parsing" pakai komponen UI yang sama (form create/edit order) — bukan dua screen terpisah. Ini basis buat tiga skenario: (1) review/edit hasil parsing WA, (2) entry order tanpa teks WA, (3) entry order walk-in (channel `Langsung`). Prioritas implementasi tetap WA-first (lihat `ROADMAP.md`).

## 2. Detail per Flow

### Dashboard
Tiga kartu utama: omzet hari ini, jumlah pesanan hari ini, item paling laku. Plus shortcut tombol "Order Baru". Tap kartu omzet → ke Finance. Tap kartu jumlah pesanan → ke Order List.

### Order Baru — via Paste WA (channel `WA_CHAT`)
Textarea buat paste manual teks chat WA (share-intent langsung dari app WA ditunda, bukan MVP). Setelah di-parse lokal, masuk ke layar Review Draft: item yang match ke katalog menu ditandai hijau, item yang gak match/ambigu ditandai kuning dan user pilih manual dari katalog. User bisa edit qty/hapus/tambah item sebelum simpan. Teks WA asli tetap disimpan (`rawWaText`) buat audit kalau parsing salah.

### Order Baru — via Form Manual
Form: pilih customer (search dari daftar existing, atau tambah baru inline) → pilih channel (`WA_CHAT` tanpa teks / `Langsung`) → pilih menu dari grid/list dengan qty stepper → tambah/hapus item → catatan opsional → simpan, status awal `Baru`.

### Ubah Status Pesanan
Tombol aksi di Order Detail (bukan swipe di list, biar gak ke-tap gak sengaja saat scroll). Transisi maju (`Diproses` → `Diantar` → `Selesai`) tanpa dialog konfirmasi, biar cepat dipakai pas lagi ramai. Transisi ke `Dibatalkan` wajib dialog konfirmasi (destruktif, ngaruh ke omzet). Untuk channel `Langsung`, tombol "Diantar" gak ditampilkan — urutan jadi `Baru → Diproses → Selesai` (lihat `PRODUCT_RULES.md` Section 1).

### Finance
Filter chip: Hari ini / Minggu ini / Bulan ini / Custom range. Grafik di atas, breakdown per pelanggan di bawah. Tap bar grafik → drill-down ke list transaksi tanggal/periode itu. Tombol export xlsx di app bar.

### Cetak Struk Thermal
Trigger manual — tombol di Order Detail (bukan otomatis begitu status jadi `Selesai`, biar tetap opsional sesuai `PROJECT_BRIEF.md`). First-time pairing pakai dialog pilih device Bluetooth standar Android (system picker), disimpan sebagai printer default buat next print.

### Empty & Error States
- Belum ada menu sama sekali → Dashboard & Order Baru arahin ke CTA "Tambah menu dulu" sebelum bisa bikin order (soft-block, bukan hard-block — user tetap bisa lihat dashboard kosong).
- Parsing WA gagal total (gak ada satu item pun match) → fallback ke form manual kosong, teks asli tetap ke-preserve di field catatan biar gak hilang.
- Order List kosong → ilustrasi/teks ringan + CTA "Order Baru".

### Onboarding Pertama Kali
Tanpa wizard/setup form berjenjang (selaras prinsip Simplicity over Completeness). Dashboard kosong langsung tampil dengan CTA jelas "Tambah menu pertama" sebagai satu-satunya langkah wajib sebelum order pertama bisa dibuat.

## 3. Referensi

- Daftar fitur & deskripsi fungsional: `PROJECT_BRIEF.md` Section 4
- Struktur screen per feature module: `ARCHITECTURE.md` Section 2
- Aturan status pesanan & channel order: `PRODUCT_RULES.md` Section 1
