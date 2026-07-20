# CLAUDE.md

Panduan ini otomatis dibaca Claude Code tiap sesi kerja di project ini. Taruh file ini di root repo.

## Ringkasan Project

Aplikasi Android native pencatat pesanan & keuangan buat UMKM F&B. Filosofi: CSR/social-good, bukan profit-first. 100% lokal di device, tanpa akun, tanpa server, full offline. Detail produk lengkap ada di `docs/PROJECT_BRIEF.md`, detail teknis di `docs/ARCHITECTURE.md` dan `docs/DATA_MODEL.md`.

## Core Principles

Prinsip inti yang mendasari semua keputusan teknis & produk di project ini. Aturan Keras di bawah adalah penerapan konkret dari prinsip-prinsip ini — kalau ada keputusan baru yang belum diatur eksplisit di dokumen lain, balik ke sini sebagai acuan.

- **Offline First** — semua fitur gratis harus jalan penuh tanpa koneksi internet, bukan sekadar "bisa offline" tapi offline-by-default. Lihat Aturan Keras #1.
- **Simplicity over Completeness** — pilih solusi paling simpel yang cukup buat kebutuhan sekarang, bukan yang paling lengkap/scalable buat skenario yang belum tentu terjadi. Lihat keputusan single `:app` module & MVVM (bukan multi-module/MVI) di `docs/ARCHITECTURE.md`.
- **Fast on Low-end Devices** — APK size & memory footprint adalah prioritas eksplisit, bukan afterthought. Hindari dependency berat. Lihat Aturan Keras #2 dan `docs/ARCHITECTURE.md` Section 11 (Non-Functional Constraints).
- **No Vendor Lock-in** — tanpa akun wajib, tanpa server proprietary; data usaha user gak disandera platform manapun. Selaras dengan "100% lokal, tanpa akun, tanpa server" di `docs/PROJECT_BRIEF.md`.
- **Backward Compatible** — perubahan gak boleh bikin data lama atau device lama berhenti berfungsi. Mencakup migration Room eksplisit (Aturan Keras #3) dan Minimum SDK yang cukup luas cakupannya (`docs/ARCHITECTURE.md` Section 1).

## Peta Dokumentasi

Semua dokumen ada di `docs/`, daftar lengkap + deskripsi ada di [`PROJECT_INDEX.md`](./PROJECT_INDEX.md). Ringkasnya:

| File | Isi |
|---|---|
| `docs/PROJECT_BRIEF.md` | Gambaran produk, target user, diferensiasi kompetitor |
| `docs/ARCHITECTURE.md` | Struktur aplikasi, keputusan teknis |
| `docs/DATA_MODEL.md` | Entity & schema Room |
| `docs/PRODUCT_RULES.md` | Business rules — alur status pesanan, model bisnis gratis vs premium |
| `docs/CODING_STYLE.md` | Gaya coding detail — General, Architecture, Kotlin, UI, Database, Dependency, Naming, Error Handling, Performance, Documentation |
| `docs/UI_FLOW.md` | User flow per layar (placeholder, belum final) |
| `docs/PARSING_ENGINE.md` | Aturan parsing WA → order (placeholder, algoritma belum final) |
| `docs/ROADMAP.md` | Progress implementasi per fase |
| `docs/CHANGELOG.md` | Catatan perubahan |
| `docs/ai-context.md` | Ringkasan padat 1 file buat AI/LLM lain (di luar Claude Code) yang butuh konteks cepat |

## Tech Stack

- Kotlin + Jetpack Compose (native Android, bukan cross-platform)
- Arsitektur: MVVM, package-by-feature, single `:app` module
- DI: Hilt
- Local DB: Room
- Navigation: Navigation Compose
- Async: Coroutines + StateFlow

## Aturan Keras (Non-Negotiable)

> Penerapan konkret dari Core Principles di atas.

1. **Tidak ada network call untuk fitur gratis.** Parsing WA, dashboard, pencatatan pesanan/keuangan — semua harus jalan tanpa internet. Kalau ada kode yang butuh koneksi internet di luar fitur premium opt-in ("Smart parsing AI cloud"), itu bug arsitektur, bukan fitur.
2. **Jangan tambah dependency berat tanpa alasan kuat.** Cek dulu apakah bisa diselesaikan dengan API Android standar atau library ringan. Target device low-end — APK size & memory footprint itu prioritas, bukan afterthought.
3. **Jangan pakai `fallbackToDestructiveMigration()` di Room.** Data usaha user gak boleh hilang. Setiap schema change wajib `Migration` object eksplisit.
4. **Jangan hard-delete data yang direferensikan histori** (mis. MenuItem yang pernah dipakai di order lama) — pakai soft-delete (`isActive` flag) atau `RESTRICT` di foreign key.
5. **Snapshot data penting saat transaksi terjadi** (nama menu & harga di `OrderItem`) — jangan bergantung ke data master yang bisa berubah di kemudian hari.

## Build & Test Commands

```bash
./gradlew assembleDebug          # build debug APK
./gradlew testDebugUnitTest      # unit test
./gradlew connectedAndroidTest   # instrumented test (butuh emulator/device jalan)
./gradlew lint                   # static analysis
```

> Catatan: sesuaikan command di atas kalau konfigurasi Gradle project berbeda dari default — cek `build.gradle.kts` di root & module `app` dulu sebelum asumsi command ini akurat 100%.

## Struktur Folder

Lihat `docs/ARCHITECTURE.md` Section 2 untuk detail lengkap. Ringkas: `data/` (Room + repository), `domain/` (model + use case selektif), `feature/*` (UI per fitur: dashboard, order, finance, printing), `navigation/`, `di/`.

## Konvensi Kode

Panduan gaya coding lengkap (General, Architecture, Kotlin, UI, Database, Dependency, Naming, Error Handling, Performance, Documentation) ada di [`docs/CODING_STYLE.md`](./docs/CODING_STYLE.md). Beberapa konvensi spesifik project yang paling sering dipakai:

- Naming: `PascalCase` untuk class/composable, `camelCase` untuk function/variable, `UPPER_SNAKE_CASE` untuk const.
- Compose: satu file per screen utama (`XxxScreen.kt`), state hoisting — Composable sebisa mungkin stateless, terima `UiState` + lambda event dari ViewModel.
- ViewModel expose `StateFlow<UiState>` immutable, bukan mutable state langsung ke UI.
- Uang selalu disimpan sebagai `Long` (Rupiah, bukan Double) — hindari floating point error untuk kalkulasi keuangan.
- Tulis KDoc singkat untuk public function di `domain/usecase` dan `data/repository` — bagian ini paling sering jadi acuan logic bisnis.

## Urutan Kerja yang Disarankan

Kalau mulai dari nol, urutan implementasi yang masuk akal (checklist progress lengkap ada di `docs/ROADMAP.md`):
1. Setup Room schema (`docs/DATA_MODEL.md`) + DAO + test migration dasar
2. Repository layer (CRUD dasar dulu, belum ada logic parsing)
3. Dashboard screen (paling sering dites manual, kasih feedback cepat kalau data model kurang pas)
4. Order input manual (belum parsing WA) → validasi flow end-to-end dulu
5. Parsing WA fuzzy-match (baru diimplementasi setelah flow order manual solid) — lihat `docs/PARSING_ENGINE.md`
6. Finance screen + export xlsx
7. Cetak struk thermal (paling terakhir, butuh device fisik buat test Bluetooth)

## Yang TIDAK Perlu Dikerjakan Dulu (Fase 2/3)

Jangan implementasi hal-hal berikut kecuali diminta eksplisit — ini di luar scope Fase 1 (lihat `docs/ROADMAP.md` dan `docs/PRODUCT_RULES.md` Section 2):
- Multi-outlet, manajemen karyawan/role, cloud backup otomatis
- Smart parsing AI cloud
- Kalkulasi HPP/margin, estimasi pajak UMKM otomatis
- Custom branding struk & invoice PDF
