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

## Workflow Wrap-Up (Rekap & Update Docs)

Dijalankan tiap kali sebuah fitur/debug session dianggap selesai (bukan tiap commit kecil). Tujuan: progress tercatat di docs supaya bisa diakses dari obrolan lain di project yang sama — file ini otomatis dibaca tiap sesi baru.

**Trigger otomatis.** Selain dipicu manual, workflow ini WAJIB langsung jalan begitu user bilang salah satu dari (atau variasi senada): "oke beres", "wrap up", "wrap-up", "wrapup", "closing", "fitur selesai", "implementasi selesai". Gak perlu nunggu diminta detail — kalimat pendek itu sendiri sudah cukup jadi sinyal buat mulai langkah 1 di bawah.

### Langkah

1. **Recap singkat di chat** — sebelum apa pun ditulis ke file, kasih ringkasan: apa yang dikerjakan, kenapa (keputusan/trade-off penting), file kode apa yang kena.
2. **Analisa dampak dokumentasi** — cek checklist di bawah, docs mana yang perlu diupdate. Tampilkan rencana perubahan (poin-poin, bukan isi lengkap) ke user.
3. **Konfirmasi ulang** — tampilkan ulang recap + rencana update, minta persetujuan eksplisit sebelum edit file (sesuai aturan review-first di atas). Kalau user cuma bilang trigger pendek ("oke beres", dll) tanpa detail tambahan, recap ini sekaligus jadi cara mengonfirmasi bahwa pemahaman soal apa yang "selesai" sudah benar sebelum docs diubah.
4. **Eksekusi update** — setelah disetujui, edit semua file terkait dalam satu batch.
5. **Konfirmasi akhir** — list file yang berhasil diupdate.

### Checklist Docs — mana yang kena?

| Perubahan | File yang diupdate |
|---|---|
| Semua progress selesai (fitur/fix/keputusan) — wajib | `docs/CHANGELOG.md` (entry baru di bawah `[Unreleased]`, section `Added`/`Fixed`/`Changed`/`Removed`/`Docs` sesuai jenis) |
| Progress terhadap checklist Fase 1/2/3 | `docs/ROADMAP.md` (centang `[x]`, update "Status Saat Ini") |
| Keputusan arsitektur/tech stack baru | `docs/ARCHITECTURE.md` |
| Schema Room berubah (entity/kolom/migration) | `docs/DATA_MODEL.md` |
| Business rule berubah (alur status, model bisnis) | `docs/PRODUCT_RULES.md` |
| User flow layar berubah | `docs/UI_FLOW.md` |
| Aturan parsing WA berubah | `docs/PARSING_ENGINE.md` |
| Dokumen baru ditambah/dihapus | `PROJECT_INDEX.md` |
| Ringkasan project berubah cukup signifikan | `docs/ai-context.md` (section terkait) |

Kalau ragu satu perubahan masuk kategori mana, default: minimal update `CHANGELOG.md` + tanya user butuh update lain apa nggak.

### Format Entry Changelog

Ikuti pola yang udah ada di `docs/CHANGELOG.md` — grouped by `### Added` / `### Fixed` / `### Changed` / `### Removed` / `### Docs`, bahasa Indonesia, sebut nama file yang relevan pakai backtick.

## Workflow Commit Git (Audit-Ready)

Dijalankan saat user minta commit ("commit dong", "siap commit", "tolong commit-in", dll), atau sebagai lanjutan Workflow Wrap-Up di atas setelah docs selesai diupdate. Tujuan: histori git rapi, granular, bisa ditelusuri (`git log`/`git blame`), dan aman dari perubahan yang gak sengaja melanggar Aturan Keras.

### Langkah

1. **Cek status git** — jalankan `git status` (dan `git diff` bila perlu) buat lihat kondisi working tree terkini.
2. **Identifikasi semua file yang berubah** — kelompokkan jadi: baru (untracked/added), dimodifikasi, dihapus, dan di-rename kalau ada.
3. **Cek area sensitif** — cocokkan file yang berubah terhadap Aturan Keras & Core Principles di atas. Termasuk area sensitif: migration Room baru/berubah tanpa `Migration` eksplisit, pemakaian `fallbackToDestructiveMigration()`, hard-delete pada entity yang direferensikan histori (harusnya soft-delete), penambahan/upgrade dependency di `build.gradle.kts`/`libs.versions.toml`, potensi network call baru di fitur gratis (non-premium), perubahan representasi uang dari `Long` ke tipe desimal, atau perubahan pada `docs/PRODUCT_RULES.md`/skema `docs/DATA_MODEL.md` itu sendiri. Kalau ada yang match, **STOP** — jangan lanjut ke `git add`/`git commit`, tampilkan temuan ke user dan minta konfirmasi eksplisit dulu sebelum lanjut.
4. **Ringkas per file/kelompok file** — 1-3 kalimat inti perubahan per file, atau per kelompok file yang jelas-jelas satu kesatuan fitur/perubahan logis.
5. **Timestamp presisi** — tiap entry ringkasan dicatat dengan waktu lengkap hingga detik (ambil dari waktu sistem saat ini), bukan cuma tanggal — buat keperluan audit & histori.
6. **Susun rencana commit granular** — pecah per Logical Change (1 commit = 1 perubahan logis yang berdiri sendiri & bisa dijelaskan dalam 1 kalimat), bukan 1 commit gado-gado. Tampilkan rencana pembagian commit ke user dulu sebelum eksekusi (sesuai aturan review-first).
7. **Format pesan commit** — Conventional Commits berbahasa Indonesia, konsisten sama histori project yang sudah berjalan (`feat:`, `fix:`, `chore:`, `docs:`, `refactor:`, `test:`, dst + deskripsi singkat jelas).
8. **Eksekusi setelah disetujui** — jalankan `git add` scoped per commit lalu `git commit -m ...` sesuai rencana yang sudah disetujui user.
9. **Rekap akhir** — list commit yang berhasil dibuat (hash pendek + pesan lengkap), sebutkan juga kalau ada perubahan yang sengaja belum di-commit (misal masih nunggu keputusan area sensitif). Kalau ada lebih dari satu kategori perubahan yang belum dieksekusi, tampilkan juga saran pesan commit per kategori supaya user tinggal pilih/edit.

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
