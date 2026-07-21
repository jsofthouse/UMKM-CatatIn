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

### Pengaturan (Fase 1 — sudah diimplementasi & dites di device fisik)

**Akses:** icon gear di `TopAppBar`, tampil di 4 layar tab utama (Dashboard/Pesanan/Catat/Keuangan) — bukan bagian dari Bottom Navigation. Masuk ke Pengaturan otomatis sembunyiin bottom nav & TopAppBar berubah jadi tombol back + judul layar.

**Struktur menu:**

```
Pengaturan
 ├── Profil Toko
 ├── Master Menu       (baru — lihat detail di bawah)
 ├── Printer Thermal   (Coming Soon)
 ├── Tampilan          (Coming Soon)
 ├── Backup & Restore  (Coming Soon)
 └── Tentang
```

**Profil Toko** — form nama toko, alamat, no HP, catatan struk. Tersimpan ke Room (`StoreEntity`, single-row table), langsung dipakai Dashboard (sapaan "Halo, [nama toko]") dan nanti struk cetak. Default kalau tabel masih kosong: nama "Warung Ibu Sari", alamat & no HP kosong, catatan struk "Terima kasih telah berbelanja.". Detail schema di `DATA_MODEL.md`.

**Master Menu** — pengaturan katalog menu toko sendiri (`MenuItem`, `MenuCategory`, `MenuItemAlias`). Ditaruh di Pengaturan (bukan bottom nav) karena frekuensi akses rendah — dipakai saat setup awal, lalu sesekali saat toggle status menu (`Hidden`/`OutOfStock`) atau ubah harga, bukan aktivitas harian. Beda sifat dari Catat (transaksional, bottom nav) — ini data master/referensi yang jadi basis matching parsing WA (lihat `PARSING_ENGINE.md`).

Sub-halaman:
- **Daftar Menu** — list semua `MenuItem` (grouped by kategori, urut `sortOrder`), search bar, filter status (Semua/Aktif/Hidden/Habis/Arsip), badge status per item, FAB "Tambah Menu".
- **Tambah/Edit Menu** — form nama, harga, kategori (dropdown + tambah kategori inline), status (`Active`/`Hidden`/`OutOfStock`/`Archived`), urutan tampil. Bagian alias di halaman yang sama atau expand section: list alias existing (tandai mana yang `isAutoLearned` vs manual), tambah/hapus alias manual.
- **Kelola Kategori** — CRUD `MenuCategory`, reorder (drag atau tombol naik/turun) buat `sortOrder`.
- **Ignore Words** (opsional, bisa expand section di halaman sama atau sub-halaman terpisah) — list kata yang diabaikan parser, seed default (kak, bang, mba, dong, dll) + tambah/hapus custom oleh user.

Non-hard-delete: hapus menu dari UI = ubah status jadi `Archived` (soft-delete, Aturan Keras #4), bukan hilang dari DB — tetap muncul di histori order lama lewat snapshot `OrderItemEntity`.

Titik sambung ke fitur lain: item dengan status `Active` yang muncul di grid pemilihan menu saat Order Baru (Form Manual) dan jadi kandidat matching di parsing WA; `Hidden`/`OutOfStock`/`Archived` dikecualikan dari kedua alur itu.

**Printer Thermal / Tampilan / Backup & Restore** — placeholder "Segera Hadir" pakai satu composable yang sama (`ComingSoonScreen`), belum ada fungsi apa pun. Sesuai scope Fase 1 (`CLAUDE.md` "Yang TIDAK Perlu Dikerjakan Dulu").

**Tentang** — satu halaman, isi:

Tentang UMKM CatatIn (nama app dibaca dinamis dari resource, ikut kalau nama final berubah)

UMKM CatatIn dikembangkan secara independen oleh JSoftHouse, studio pengembangan perangkat lunak asal Indonesia yang fokus bikin aplikasi sederhana, ringan, dan bermanfaat untuk kebutuhan sehari-hari.

Aplikasi ini lahir dari keinginan membantu pelaku UMKM mengelola pesanan dan keuangan tanpa harus bergantung pada internet, server, atau biaya langganan. Karena itu, seluruh fitur utama UMKM CatatIn akan tetap dapat digunakan secara gratis.

☕ Belikan Developer Secangkir Kopi — ajakan donasi + [Tombol] ☕ Traktir Developer di Saweria.

Kotak kredit developer:
Terima kasih telah menggunakan UMKM CatatIn.
Dikembangkan dengan ❤️ oleh
JSoftHouse - Janoko Lintang Pratama (gennosukenokoga)

Kotak Kebijakan Privasi — ringkasan singkat (data lokal di device) + [Tombol] Lihat Privacy Policy (placeholder, belum ada konten/link).

**Catatan implementasi:**
- Nama app dibaca dari `R.string.app_name` ("UMKM CatatIn"), bukan hardcoded — otomatis ikut kalau nama final berubah nanti (lihat `PROJECT_BRIEF.md`, status nama masih belum 100% final).
- Nama studio "JSoftHouse" & developer "Janoko Lintang Pratama" sudah dikonfirmasi, bukan placeholder.
- Tombol donasi **sudah aktif** (bukan lagi placeholder) — buka `https://saweria.co/gennosukenokoga` via `LocalUriHandler` (browser/app eksternal, bukan in-app webview) — selaras prinsip No Vendor Lock-in & simplicity.
- Tombol Privacy Policy masih placeholder (toast "Segera hadir") — belum ada konten kebijakan privasi tertulis maupun link.
- Ini murni dukungan sukarela, bukan bagian dari model premium — jangan campur dengan flow Google Play Billing di `PRODUCT_RULES.md`.

## 3. Referensi

- Daftar fitur & deskripsi fungsional: `PROJECT_BRIEF.md` Section 4
- Struktur screen per feature module: `ARCHITECTURE.md` Section 2
- Aturan status pesanan & channel order: `PRODUCT_RULES.md` Section 1
