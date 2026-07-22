# Roadmap — Progress Feature

> Dipisah dari `PROJECT_BRIEF.md` Section 7 ("Roadmap Kasar"), digabung dengan urutan implementasi di `CLAUDE.md`. Dokumen ini yang di-update tiap ada progress — brief asli gak lagi jadi tempat tracking status.

## Status Saat Ini

Fase 1 langkah 1–6 sudah diimplementasi penuh (Room schema + DAO, repository, Dashboard, Catat Pesanan manual + WA, parsing WA fuzzy-match, Finance screen). Export xlsx dan cetak struk thermal (sebelumnya bagian langkah 6 & 7) dipindah keluar dari scope wajib Fase 1/v1.0 — export xlsx dianggap fitur agak advance (nunggu riset library), sama-sama jadi pengembangan lanjutan di Fase 2 (lihat di bawah). Dengan ini, checklist Fase 1/v1.0 sudah gak ada blocker tersisa.

Di luar urutan langkah di atas: fitur **Pengaturan** (Profil Toko, Master Menu, Tentang — lihat backlog di bawah) sudah diimplementasi.

**Testing manual end-to-end di device fisik (Samsung S21):** seluruh menu utama (Dashboard, Pesanan, Catat Pesanan, Keuangan, Pengaturan) sudah dites langsung dan berfungsi normal — termasuk popup detail pesanan, alur ubah status s/d selesai, alur batalkan, semua filter, form manual & data dari Master Menu, rincian penjualan per hari, serta CRUD Profil Toko & Master Menu (filter, tambah, edit, ubah status). Satu catatan: hasil fuzzy-match parsing WA masih perlu ditingkatkan akurasinya (lihat `PARSING_ENGINE.md`). `MigrationTest` instrumented buat `MIGRATION_2_3` juga tervalidasi di device yang sama.

## Fase 1 (MVP)

Urutan implementasi yang disarankan (dari `CLAUDE.md`) — checklist progress:

- [x] 1. Setup Room schema (`DATA_MODEL.md`) + DAO + test migration dasar
- [x] 2. Repository layer (CRUD dasar dulu, belum ada logic parsing)
- [x] 3. Dashboard screen (paling sering dites manual, kasih feedback cepat kalau data model kurang pas)
- [x] 4. Form order (create/edit), belum parsing WA — basis dipakai buat 3 skenario sekaligus: review/edit hasil parsing WA, entry manual tanpa teks WA, dan entry order walk-in (channel `Langsung`, skip status Diantar). Validasi flow end-to-end dulu sebelum lanjut ke parsing otomatis. Lihat `UI_FLOW.md` Section 2 & `PRODUCT_RULES.md` Section 1.
- [x] 5. Parsing WA fuzzy-match (baru diimplementasi setelah flow order manual solid) — lihat `PARSING_ENGINE.md`. Sudah jalan, tapi akurasi fuzzy-match masih perlu improvement (temuan testing manual di device fisik).
- [x] 6. Finance screen (selesai). Export xlsx **dipindah keluar dari scope wajib v1.0** (dianggap fitur agak advance) — jadi item pengembangan lanjutan di Fase 2, lihat di bawah.

~~7. Cetak struk thermal~~ — **dipindah keluar dari scope wajib v1.0**, jadi item pengembangan lanjutan di Fase 2 (bareng dark/light tampilan & backup-restore, lihat di bawah).

### Backlog — belum ada tiket eksplisit

- [x] **Setting nama toko.** Selesai — fitur **Pengaturan → Profil Toko** diimplementasi (nama, alamat, no HP, catatan struk). Dibangun pakai Room (`StoreEntity`, bukan DataStore seperti draf awal catatan ini — biar konsisten dengan pola data layer lain di project) + migration eksplisit. Dashboard sekarang baca nama toko dari `StoreRepository`, gak hardcoded lagi. Detail schema di `DATA_MODEL.md`, changelog di `CHANGELOG.md`.
- [x] **Master Menu.** Selesai — fitur **Pengaturan → Master Menu** diimplementasi lengkap: schema `MenuItemEntity` revisi + `MenuCategoryEntity`/`MenuItemAliasEntity`/`IgnoreWordEntity` baru (`MIGRATION_2_3`), `MenuRepository` CRUD penuh, pipeline parsing WA lengkap (alias + fuzzy trigram/token-set + confidence score, lihat `PARSING_ENGINE.md`), Unknown Item Learning, 4 sub-halaman UI (Daftar Menu, Tambah/Edit Menu, Kelola Kategori, Ignore Words). Unit test (parsing engine + `ParseWaOrderUseCaseTest`) hijau, build & lint bersih, `MigrationTest` instrumented tervalidasi di device fisik (Samsung S21) via `connectedAndroidTest`. Detail schema di `DATA_MODEL.md`, changelog di `CHANGELOG.md`.
- [ ] **Restrukturisasi `CHANGELOG.md` per versi + tanggal.** Idem dari sesi security review (2026-07-22). Saat ini semua entry numpuk di satu section `[Unreleased]` sejak initial commit, padahal beberapa versi (`0.9.0`, `0.9.1`) udah di-bump di `build.gradle.kts` tanpa entry-nya dipindah ke section versi sendiri. Usul: pisah jadi `## [x.y.z] - YYYY-MM-DD` per rilis (ikut format asli Keep a Changelog), `[Unreleased]` cuma buat kerjaan yang belum di-bump. Perlu diskusi: gimana nentuin tanggal buat entry-entry lama yang belum tercatat tanggalnya (kandidat: telusuri `git log`/`git blame` per commit yang nambahin baris itu). Dibahas di sesi/chat lain, belum dieksekusi.
- [ ] **Enable minify/shrink (`optimization.enable`) di `buildTypes.release`.** Temuan sesi security review persiapan beta release (2026-07-22) — saat ini `false`, APK release gak di-obfuscate/di-shrink. Risiko rendah buat beta (app gak nyimpen secret/API key lokal), tapi jadi lapisan tambahan susah reverse-engineer sebelum submit Play Store. Belum dieksekusi, nunggu keputusan timing (kemungkinan proguard rules perlu diaudit dulu biar gak salah strip class yang dipakai reflection — Room/Hilt/Compose).
- [ ] **Password keystore release disimpan di password manager terpisah.** Temuan sesi security review persiapan beta release (2026-07-22) — `key.properties` (gitignored) nyimpen password plaintext di disk lokal, itu normal buat dev workflow tapi backup password-nya sendiri (store password & key password) perlu disimpan juga di tempat lain (mis. password manager) biar gak cuma ada di satu titik. Kalau hilang keduanya, gak bisa update app buat user yang udah install. Belum dieksekusi (tergantung `keytool` generate keystore di mesin lokal, belum dijalanin).

Cakupan fitur Fase 1/v1.0 (direvisi dari brief): dashboard ringkasan harian, pencatatan pesanan manual + parsing WA lokal dasar, status pesanan, pencatatan keuangan dasar. Export xlsx dan cetak struk thermal dikeluarkan dari cakupan wajib v1.0 — keduanya pindah ke Fase 2 di bawah.

## Fase 2

Pengembangan lanjutan setelah v1.0 rilis (menu "Segera Hadir" di Pengaturan sudah disiapkan buat ketiganya):

- [ ] **Export xlsx** (laporan keuangan) — dipindah dari Fase 1, dianggap fitur agak advance, butuh riset library ringan dulu.
- [ ] **Cetak struk thermal** (Printer Thermal) — dipindah dari Fase 1, bukan lagi syarat wajib v1.0.
- [ ] **Ubah tampilan Dark/Light** (Tampilan)
- [ ] **Backup & restore manual** (export/import file)
- [ ] Grafik/analitik lebih lengkap

## Fase 3 (Premium)

Lihat `PRODUCT_RULES.md` Section 2 untuk daftar lengkap fitur premium (multi-outlet, manajemen karyawan, cloud backup otomatis, smart parsing AI cloud, HPP/margin, estimasi pajak, analitik lanjutan, custom branding struk/invoice).

**Catatan:** fitur-fitur ini eksplisit **jangan dikerjakan dulu** kecuali diminta eksplisit — di luar scope Fase 1 (lihat `CLAUDE.md` "Yang TIDAK Perlu Dikerjakan Dulu").

## Referensi

- Detail fitur & business rules: `PRODUCT_RULES.md`
- Detail teknis arsitektur: `ARCHITECTURE.md`
- Riwayat perubahan aktual: `CHANGELOG.md`
