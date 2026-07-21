# AI Context — Ringkasan Project buat AI Lain

> File ini dibuat khusus biar AI/LLM lain (ChatGPT, Gemini, dsb) yang gak baca seluruh `docs/` bisa langsung dapat konteks penuh dalam satu file. Isinya ringkasan padat dari semua dokumen lain — kalau butuh detail lengkap, ikuti pointer di tiap section ke file aslinya. Update file ini kalau ada keputusan besar yang berubah di dokumen sumber.

## 1. Apa Project Ini

Aplikasi Android native (Kotlin + Jetpack Compose) buat UMKM F&B (warung, resto kecil, katering rumahan) yang terima pesanan lewat WhatsApp dan antar sendiri (bukan lewat platform ojol/marketplace). Mencatat pesanan masuk/keluar, status pengantaran, dan keuangan harian.

**Karakteristik non-negotiable:** 100% lokal di device, tanpa akun, tanpa server, full offline untuk semua fitur gratis. Filosofi project CSR/social-good — bukan profit-first; model bisnis freemium tapi fitur inti sehari-hari gratis selamanya.

Target user: pemilik UMKM F&B kecil-menengah yang peduli privasi data usaha dan/atau beroperasi di area koneksi internet gak stabil. Go-to-market awal: UMKM lokal via komunitas RT/RW/koperasi.

Sumber lengkap: `PROJECT_BRIEF.md`

## 2. Tech Stack & Constraint Teknis

| Aspek | Keputusan |
|---|---|
| Platform | Android native (Kotlin + Jetpack Compose), bukan cross-platform |
| Arsitektur | MVVM, package-by-feature, single `:app` module (bukan multi-module) |
| DI | Hilt |
| Database | Room (lokal, no cloud) |
| Navigation | Navigation Compose, `sealed class Screen` (4 tab Bottom Navigation) + `sealed class SettingsRoute` terpisah (Pengaturan & sub-halamannya) |
| Async | Coroutines + StateFlow |
| Export laporan | xlsx via library ringan (bukan Apache POI — terlalu berat) |
| Cetak struk | Bluetooth Classic (`BluetoothSocket`), ESC/POS byte array langsung, bukan library besar |
| Target device | Low-end — APK size & memory footprint jadi prioritas eksplisit |
| Minimum SDK | API 24 (Android 7.0) |

Sumber lengkap: `ARCHITECTURE.md`

Gaya coding detail (naming, error handling, dependency, dll) ada di `CODING_STYLE.md` — dibaca kalau lagi generate/review kode, bukan cuma diskusi arsitektur.

## 3. Core Principles

Prinsip inti di balik semua keputusan teknis & produk — Aturan Keras di Section 4 adalah penerapan konkretnya.

- **Offline First** — fitur gratis jalan penuh tanpa internet, offline-by-default.
- **Simplicity over Completeness** — solusi paling simpel yang cukup, bukan paling lengkap/scalable buat skenario yang belum tentu terjadi.
- **Fast on Low-end Devices** — APK size & memory footprint prioritas eksplisit, hindari dependency berat.
- **No Vendor Lock-in** — tanpa akun wajib, tanpa server proprietary, data user gak disandera platform manapun.
- **Backward Compatible** — data lama & device lama gak boleh berhenti berfungsi (migration Room eksplisit, Minimum SDK cukup luas).

Sumber lengkap: `../CLAUDE.md`

## 4. Aturan Keras — WAJIB Dipatuhi Kalau Generate Kode

1. **Tidak ada network call untuk fitur gratis.** Parsing WA, dashboard, pencatatan pesanan/keuangan harus jalan tanpa internet sama sekali. Pengecualian satu-satunya: fitur premium opt-in eksplisit "Smart parsing AI cloud".
2. **Jangan tambah dependency berat tanpa alasan kuat.** Cek API Android standar / library ringan dulu.
3. **Jangan pakai `fallbackToDestructiveMigration()` di Room.** Setiap schema change wajib `Migration` object eksplisit — data usaha user gak boleh hilang.
4. **Jangan hard-delete data yang direferensikan histori** (mis. `MenuItem` yang pernah dipakai order lama) — pakai soft-delete (`isActive`) atau `RESTRICT` di foreign key.
5. **Snapshot data penting saat transaksi terjadi** (nama menu & harga di `OrderItem`) — jangan bergantung ke data master yang bisa berubah belakangan.
6. **Uang selalu `Long` (Rupiah), bukan `Double`** — hindari floating point error.

Sumber lengkap: `CLAUDE.md`

## 5. Data Model (ringkas)

```
Customer ──1──N── Order ──1──N── OrderItem ──N──1── MenuItem
```

- **`MenuItemEntity`** — `id, name, price (Long), isActive, createdAt`. Katalog milik toko sendiri, basis fuzzy-match parsing WA.
- **`CustomerEntity`** — `id, name, phoneNumber?, address?, createdAt`.
- **`OrderEntity`** — `id, customerId?, channel (enum), status (enum), orderDate, rawWaText?, note?, totalAmount (Long), createdAt, updatedAt`. `channel`: `WA_CHAT | LANGSUNG` (walk-in). `status`: `BARU | DIPROSES | DIANTAR | SELESAI | DIBATALKAN` — untuk channel `LANGSUNG`, status `DIANTAR` dilewati. FK ke customer `SET_NULL` on delete (histori order gak boleh hilang meski customer dihapus).
- **`OrderItemEntity`** — `id, orderId, menuItemId, menuNameSnapshot, priceSnapshot, qty, itemNote?`. FK ke order `CASCADE`, FK ke menu `RESTRICT` (cegah hapus menu yang masih dipakai histori). Nama & harga di-snapshot saat order dibuat, bukan referensi live ke `MenuItem`.
- **`StoreEntity`** — single-row table (`id` selalu `1`), `name, address, phone, receiptFooter`. Profil toko, diisi lewat Pengaturan → Profil Toko. Ditambah lewat `MIGRATION_1_2` (`version 1 → 2`) — migration eksplisit pertama di project ini.

Kolom yang sengaja belum diimplementasi tapi dicadangkan (Fase 2/3, jangan lupa saat desain schema): `OrderEntity.outletId`, `OrderEntity.createdByStaffId`, `MenuItemEntity.costPrice`.

Sumber lengkap: `DATA_MODEL.md`

## 6. Business Rules (ringkas)

**Alur status pesanan:** `Baru → Diproses → Diantar → Selesai` (transisi manual oleh user), atau `Dibatalkan` dari status manapun sebelum Selesai. Order `Dibatalkan` tidak dihitung ke omzet. Untuk channel `Langsung` (walk-in), status `Diantar` dilewati — alur jadi `Baru → Diproses → Selesai`.

**Gratis selamanya:** dashboard harian, pencatatan pesanan manual + parsing WA lokal, pencatatan keuangan dasar (income, breakdown pelanggan, grafik, export xlsx), cetak struk thermal.

**Premium (Google Play Billing, opsional):** multi-outlet, manajemen karyawan, cloud backup otomatis, smart parsing AI cloud, kalkulasi HPP/margin, estimasi pajak UMKM otomatis, analitik lanjutan, custom branding struk/invoice.

Sumber lengkap: `PRODUCT_RULES.md`

## 7. Status Implementasi Saat Ini

**Fase 1 langkah 1–5 sudah diimplementasi** (branch `feature/ui-implementation`, "part 1"): Room schema + DAO + repository (`MenuItem`/`Customer`/`Order`/`OrderItem`) dengan seed data demo "Warung Ibu Sari", 4 layar (Dashboard, Pesanan, Catat Pesanan, Keuangan) + bottom sheet detail pesanan dengan alur ubah status, parsing WA fuzzy-match lokal (`ParseWaOrderUseCase`), Navigation Compose + Hilt DI, dan design system Material 3 (fixed brand palette, Poppins + Inter) — lihat Section 8 soal keputusan ini.

Langkah 6 (Finance screen) sudah, tapi export xlsx-nya belum — masih nunggu riset library. Langkah 7 (cetak struk thermal) belum dikerjakan. Keduanya rencana "part 2".

Di luar urutan langkah 1–7: fitur **Pengaturan** (Profil Toko + Tentang, plus placeholder Printer Thermal/Tampilan/Backup & Restore) sudah diimplementasi & dites di device fisik (Samsung S21). Nama toko hardcoded di Dashboard sudah diganti jadi dinamis dari `StoreRepository`.

Urutan implementasi yang disarankan: (1) Room schema + DAO, (2) repository CRUD dasar, (3) dashboard screen, (4) order input manual, (5) parsing WA fuzzy-match, (6) finance screen + export xlsx, (7) cetak struk thermal.

Sumber lengkap: `ROADMAP.md`, `CHANGELOG.md`

## 8. Gap yang Belum Diputuskan (jangan asumsikan, tanya/flag dulu)

- Library export xlsx final belum dipilih (tunda ke saat implementasi Fase 1 step 6 sisanya / "part 2").

**Udah diputuskan (jangan tanya ulang):**
- Encrypted database (SQLCipher) — **skip untuk MVP**, pakai Room polos. Alasan & trade-off di `ARCHITECTURE.md` Section 12.
- User flow per layar — draf disepakati di `UI_FLOW.md` (belum ada mockup visual, tapi alur & state udah jadi acuan implementasi).
- Channel order `WA_CHAT` vs `LANGSUNG` (walk-in) — lihat Section 5 & 6 di atas, detail di `PRODUCT_RULES.md` Section 1.
- **Algoritma fuzzy-matching parsing WA** — sudah diimplementasi (`ParseWaOrderUseCase`, Fase 1 part 1). Lihat `PARSING_ENGINE.md`.
- **Design system UI: Material 3** — sudah final, fixed brand palette (Poppins + Inter) + `LocalExtendedColors`. Lihat `CODING_STYLE.md`.

## 9. Yang Eksplisit di Luar Scope Sekarang

Jangan implementasi kecuali diminta eksplisit: multi-outlet, manajemen karyawan/role, cloud backup otomatis, smart parsing AI cloud, kalkulasi HPP/margin, estimasi pajak otomatis, custom branding struk/invoice PDF. Semua ini Fase 2/3.

## 10. Peta Dokumen Sumber

| Topik | File |
|---|---|
| Produk & kompetitor | `PROJECT_BRIEF.md` |
| Arsitektur teknis | `ARCHITECTURE.md` |
| Schema database | `DATA_MODEL.md` |
| Business rules | `PRODUCT_RULES.md` |
| Gaya coding detail | `CODING_STYLE.md` |
| User flow (placeholder) | `UI_FLOW.md` |
| Parsing WA (placeholder) | `PARSING_ENGINE.md` |
| Progress & roadmap | `ROADMAP.md` |
| Riwayat perubahan | `CHANGELOG.md` |
| Instruksi AI coding agent (Claude Code) | `../CLAUDE.md` |
| Daftar isi semua dokumen | `../PROJECT_INDEX.md` |
