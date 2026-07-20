# Roadmap — Progress Feature

> Dipisah dari `PROJECT_BRIEF.md` Section 7 ("Roadmap Kasar"), digabung dengan urutan implementasi di `CLAUDE.md`. Dokumen ini yang di-update tiap ada progress — brief asli gak lagi jadi tempat tracking status.

## Status Saat Ini

Project baru di tahap **planning & docs** — repo cuma berisi skeleton default Android Studio (Compose project template) + satu commit awal. Belum ada implementasi schema Room, repository, atau screen apa pun.

## Fase 1 (MVP)

Urutan implementasi yang disarankan (dari `CLAUDE.md`) — checklist progress:

- [ ] 1. Setup Room schema (`DATA_MODEL.md`) + DAO + test migration dasar
- [ ] 2. Repository layer (CRUD dasar dulu, belum ada logic parsing)
- [ ] 3. Dashboard screen (paling sering dites manual, kasih feedback cepat kalau data model kurang pas)
- [ ] 4. Form order (create/edit), belum parsing WA — basis dipakai buat 3 skenario sekaligus: review/edit hasil parsing WA, entry manual tanpa teks WA, dan entry order walk-in (channel `Langsung`, skip status Diantar). Validasi flow end-to-end dulu sebelum lanjut ke parsing otomatis. Lihat `UI_FLOW.md` Section 2 & `PRODUCT_RULES.md` Section 1.
- [ ] 5. Parsing WA fuzzy-match (baru diimplementasi setelah flow order manual solid) — lihat `PARSING_ENGINE.md`
- [ ] 6. Finance screen + export xlsx
- [ ] 7. Cetak struk thermal (paling terakhir, butuh device fisik buat test Bluetooth)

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
