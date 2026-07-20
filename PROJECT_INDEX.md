# Project Index — Daftar Dokumen

Daftar isi semua file markdown di project ini. Kalau bingung mau baca dari mana, mulai dari `README.md` (gambaran umum) atau `docs/PROJECT_BRIEF.md` (detail produk).

## Root

| File | Isi | Status |
|---|---|---|
| [`README.md`](./README.md) | Gambaran project, tech stack, entry point dokumentasi | Aktif |
| [`CLAUDE.md`](./CLAUDE.md) | Instruksi kerja buat AI coding agent (aturan keras, konvensi kode, urutan implementasi) | Aktif |
| [`PROJECT_INDEX.md`](./PROJECT_INDEX.md) | File ini — daftar isi semua dokumen | Aktif |

## `docs/`

| File | Isi | Status |
|---|---|---|
| [`docs/PROJECT_BRIEF.md`](./docs/PROJECT_BRIEF.md) | Ringkasan konsep, masalah yang diselesaikan, target user, fitur MVP, diferensiasi kompetitor, keputusan tech stack | Aktif |
| [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md) | Struktur modul, pola MVVM, DI, Room, navigation, export xlsx, thermal printing, data flow | Aktif |
| [`docs/DATA_MODEL.md`](./docs/DATA_MODEL.md) | Schema Room lengkap (`MenuItem`, `Customer`, `Order`, `OrderItem`), query penting, strategi migration | Aktif |
| [`docs/PRODUCT_RULES.md`](./docs/PRODUCT_RULES.md) | Business rules — alur status pesanan, model bisnis gratis vs premium | Aktif |
| [`docs/CODING_STYLE.md`](./docs/CODING_STYLE.md) | Gaya coding detail — General, Architecture, Kotlin, UI, Database, dll | Aktif (1 open item: design system Material 3) |
| [`docs/UI_FLOW.md`](./docs/UI_FLOW.md) | User flow per layar | **Placeholder** — belum pernah dibahas detail |
| [`docs/PARSING_ENGINE.md`](./docs/PARSING_ENGINE.md) | Aturan & algoritma parsing teks WA → order terstruktur | **Placeholder** — constraint sudah ada, algoritma belum |
| [`docs/ROADMAP.md`](./docs/ROADMAP.md) | Progress implementasi per fase (Fase 1/2/3) | Aktif |
| [`docs/CHANGELOG.md`](./docs/CHANGELOG.md) | Riwayat perubahan project | Aktif |
| [`docs/ai-context.md`](./docs/ai-context.md) | Ringkasan padat seluruh project dalam 1 file, buat AI/LLM lain yang butuh konteks cepat | Aktif |

## Alur Baca yang Disarankan

1. `README.md` → gambaran cepat
2. `docs/PROJECT_BRIEF.md` → kenapa project ini ada, buat siapa
3. `docs/PRODUCT_RULES.md` → aturan bisnis (status pesanan, gratis vs premium)
4. `docs/ARCHITECTURE.md` + `docs/DATA_MODEL.md` → gimana dibangun
4b. `docs/CODING_STYLE.md` → gaya coding detail sebelum mulai nulis kode
5. `docs/ROADMAP.md` → progress sekarang & urutan kerja
6. `docs/UI_FLOW.md` & `docs/PARSING_ENGINE.md` → masih placeholder, isi kalau sudah dibahas
7. `CLAUDE.md` → panduan kerja AI agent tiap sesi
