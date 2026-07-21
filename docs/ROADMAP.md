# Roadmap — Progress Feature

> Dipisah dari `PROJECT_BRIEF.md` Section 7 ("Roadmap Kasar"), digabung dengan urutan implementasi di `CLAUDE.md`. Dokumen ini yang di-update tiap ada progress — brief asli gak lagi jadi tempat tracking status.

## Status Saat Ini

Fase 1 langkah 1–6 sudah diimplementasi (Room schema + DAO, repository, Dashboard, Catat Pesanan manual + WA, parsing WA fuzzy-match, Finance) — dibangun sekaligus dari spec desain `UMKM CatatIn.dc.html` (claude.ai/design). Export xlsx (bagian dari langkah 6) dan cetak struk thermal (langkah 7) belum ada — keduanya di luar cakupan file desain tersebut, jadi belum diimplementasi.

Di luar urutan langkah 1–7 di atas: fitur **Pengaturan** (Profil Toko, Master Menu, Tentang — lihat backlog di bawah) sudah diimplementasi & dites di device fisik (Samsung S21), termasuk `MigrationTest` instrumented buat `MIGRATION_2_3`.

## Fase 1 (MVP)

Urutan implementasi yang disarankan (dari `CLAUDE.md`) — checklist progress:

- [x] 1. Setup Room schema (`DATA_MODEL.md`) + DAO + test migration dasar
- [x] 2. Repository layer (CRUD dasar dulu, belum ada logic parsing)
- [x] 3. Dashboard screen (paling sering dites manual, kasih feedback cepat kalau data model kurang pas)
- [x] 4. Form order (create/edit), belum parsing WA — basis dipakai buat 3 skenario sekaligus: review/edit hasil parsing WA, entry manual tanpa teks WA, dan entry order walk-in (channel `Langsung`, skip status Diantar). Validasi flow end-to-end dulu sebelum lanjut ke parsing otomatis. Lihat `UI_FLOW.md` Section 2 & `PRODUCT_RULES.md` Section 1.
- [x] 5. Parsing WA fuzzy-match (baru diimplementasi setelah flow order manual solid) — lihat `PARSING_ENGINE.md`
- [ ] 6. Finance screen (selesai) + export xlsx (belum — nunggu riset library, lihat `ARCHITECTURE.md` Section 12)
- [ ] 7. Cetak struk thermal (paling terakhir, butuh device fisik buat test Bluetooth)

### Backlog — belum ada tiket eksplisit

- [x] **Setting nama toko.** Selesai — fitur **Pengaturan → Profil Toko** diimplementasi (nama, alamat, no HP, catatan struk). Dibangun pakai Room (`StoreEntity`, bukan DataStore seperti draf awal catatan ini — biar konsisten dengan pola data layer lain di project) + migration eksplisit. Dashboard sekarang baca nama toko dari `StoreRepository`, gak hardcoded lagi. Detail schema di `DATA_MODEL.md`, changelog di `CHANGELOG.md`.
- [x] **Master Menu.** Selesai — fitur **Pengaturan → Master Menu** diimplementasi lengkap: schema `MenuItemEntity` revisi + `MenuCategoryEntity`/`MenuItemAliasEntity`/`IgnoreWordEntity` baru (`MIGRATION_2_3`), `MenuRepository` CRUD penuh, pipeline parsing WA lengkap (alias + fuzzy trigram/token-set + confidence score, lihat `PARSING_ENGINE.md`), Unknown Item Learning, 4 sub-halaman UI (Daftar Menu, Tambah/Edit Menu, Kelola Kategori, Ignore Words). Unit test (parsing engine + `ParseWaOrderUseCaseTest`) hijau, build & lint bersih, `MigrationTest` instrumented tervalidasi di device fisik (Samsung S21) via `connectedAndroidTest`. Detail schema di `DATA_MODEL.md`, changelog di `CHANGELOG.md`.

Cakupan fitur Fase 1 (dari brief): dashboard ringkasan harian, pencatatan pesanan manual + parsing WA lokal dasar, status pesanan, pencatatan keuangan dasar, export xlsx, cetak struk thermal.

## Fase 2

- [ ] Grafik/analitik lebih lengkap
- [ ] Backup & restore manual (export/import file)

## Fase 3 (Premium)

Lihat `PRODUCT_RULES.md` Section 2 untuk daftar lengkap fitur premium (multi-outlet, manajemen karyawan, cloud backup otomatis, smart parsing AI cloud, HPP/margin, estimasi pajak, analitik lanjutan, custom branding struk/invoice).

**Catatan:** fitur-fitur ini eksplisit **jangan dikerjakan dulu** kecuali diminta eksplisit — di luar scope Fase 1 (lihat `CLAUDE.md` "Yang TIDAK Perlu Dikerjakan Dulu").

## Referensi

- Detail fitur & business rules: `PRODUCT_RULES.md`
- Detail teknis arsitektur: `ARCHITECTURE.md`
- Riwayat perubahan aktual: `CHANGELOG.md`
