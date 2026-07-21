# Changelog

Format mengikuti prinsip [Keep a Changelog](https://keepachangelog.com/) — disederhanakan buat kebutuhan project ini. Urutan terbaru di atas.

## [Unreleased]

### Fixed
- Popup detail pesanan (`OrderDetailSheet`) — tombol aksi (ubah status/batalkan) ketutup layar & butuh drag manual kalau pesanan item-nya banyak atau teks WA panjang. Root cause: `ModalBottomSheet` M3 default-nya buka di posisi "PartiallyExpanded" (50% layar) begitu tinggi konten lebih dari separuh layar — bukan soal scroll konten, tapi posisi awal sheet-nya sendiri. Fix: `skipPartiallyExpanded = true` di sheet state (sheet selalu full-expand), dikombinasi batas tinggi maksimal 85% layar + area info di-scroll internal dengan tombol aksi fixed di bawah (buat kasus konten yang beneran lebih tinggi dari 1 layar).

### Added
- Fitur **Pengaturan** (Settings): **Profil Toko** (nama, alamat, no HP, catatan struk — form tersimpan ke Room via entity baru `StoreEntity` + migration eksplisit `MIGRATION_1_2`, default `"Warung Ibu Sari"` di-seed otomatis baik buat install baru maupun install lama yang migrate) dan **Tentang** (nama & versi app dibaca dinamis, kredit developer JSoftHouse - Janoko Lintang Pratama, tombol donasi yang beneran buka `https://saweria.co/gennosukenokoga` via browser eksternal, placeholder Privacy Policy). Plus 3 menu placeholder "Segera Hadir" (Printer Thermal, Tampilan, Backup & Restore). Diakses dari icon gear di `TopAppBar` yang baru ditambahkan di level `MainActivity` (sebelumnya app gak punya TopAppBar sama sekali) — bottom nav otomatis sembunyi & muncul tombol back selama di layar Pengaturan. Nama toko hardcoded `"Halo, Warung Ibu Sari"` di Dashboard sekarang dinamis dari `StoreRepository`. Menutup backlog item "Setting nama toko" di `ROADMAP.md`.
- Implementasi Fase 1 langkah 1–6 dari desain `UMKM CatatIn.dc.html` (claude.ai/design): Room schema + DAO + repository (`MenuItem`/`Customer`/`Order`/`OrderItem`), seed data demo "Warung Ibu Sari" (10 menu + 9 contoh pesanan) di first-run, 4 layar (Dashboard, Pesanan, Catat Pesanan, Keuangan) + bottom sheet detail pesanan dengan alur ubah status (termasuk dialog konfirmasi Batalkan, lihat `UI_FLOW.md` Section 2), parsing WA fuzzy-match lokal (`ParseWaOrderUseCase`), Navigation Compose + Hilt DI, tema warna/tipografi (Poppins + Inter) mengikuti palet desain. Export xlsx & cetak struk thermal (langkah 6 sisanya & langkah 7) belum termasuk — di luar cakupan file desain ini.

### Docs
- Sesi planning PM: putuskan SQLCipher **skip untuk MVP** (plain Room) — riset overhead APK size/query speed vs proteksi FBE bawaan Android API 24+ udah cukup, update `ARCHITECTURE.md` Section 5 & 12, `ai-context.md` Section 8.
- Isi `UI_FLOW.md` — draf alur per layar (dashboard, order via WA, order via form manual, ubah status, finance, cetak struk, empty/error state, onboarding) disepakati sebagai acuan implementasi, status file diubah dari PLACEHOLDER.
- Tambah scope **channel order** (`WA_CHAT` vs `LANGSUNG`/walk-in) — extend ringan dari flow existing, bukan modul POS terpisah. Field `channel` baru di `OrderEntity` (`DATA_MODEL.md`), aturan skip status `Diantar` untuk channel `Langsung` (`PRODUCT_RULES.md` Section 1), update `ai-context.md` Section 5 & 6.
- Revisi `ROADMAP.md` step 4 — perjelas form order manual sebagai basis 3 skenario (review parsing WA, entry manual, entry walk-in), bukan cuma langkah transisi ke parsing WA.

### Docs (sebelumnya)
- Reorganisasi dokumentasi project: pisahkan `PROJECT_BRIEF.md` jadi beberapa file khusus — `PRODUCT_RULES.md` (business rules), `ROADMAP.md` (progress tracking). Tambah placeholder `PARSING_ENGINE.md` dan `UI_FLOW.md` buat konten yang belum pernah dibahas. Tambah `PROJECT_INDEX.md` sebagai daftar isi. Perbaiki referensi file yang salah/putus di `CLAUDE.md` dan `ARCHITECTURE.md`.
- Perbaiki `README.md` yang kesimpan dengan encoding UTF-16LE (bikin isinya berantakan/gak kebaca saat dibuka editor lain) — dikonversi balik ke UTF-8, isi teks gak berubah.
- Putuskan Minimum SDK = API 24 (Android 7.0) — update `ARCHITECTURE.md` & `ai-context.md`. Library export xlsx tetap ditunda (riset pas implementasi), SQLCipher masih didiskusikan (belum final).
- Tambah section **Core Principles** (Offline First, Simplicity over Completeness, Fast on Low-end Devices, No Vendor Lock-in, Backward Compatible) di `CLAUDE.md` sebagai acuan di atas Aturan Keras, digabung juga ke `ai-context.md` Section 3 (section-section setelahnya di-renumber).
- Tambah `docs/CODING_STYLE.md` (General, Architecture, Kotlin, UI, Database, Dependency, Naming, Error Handling, Performance, Documentation). `CLAUDE.md` Section "Konvensi Kode" disederhanain jadi pointer + tetap simpan detail spesifik project. Nuansa "domain layer/UseCase selektif" dari `ARCHITECTURE.md` dipertahankan (bukan wajib UseCase buat semua business logic). Design system "Material 3" ditandai sebagai open item, belum final. Update `PROJECT_INDEX.md` & `ai-context.md` buat referensi file baru ini.

### Code
- Initial commit — skeleton default Android Studio Compose project, belum ada implementasi fitur.

---

> Catatan: entry di atas level kode (bukan docs) harus ditambahkan tiap ada perubahan fungsional yang masuk ke `main` — bukan tiap commit kecil. Kelompokkan pakai heading `### Added` / `### Changed` / `### Fixed` / `### Removed` sesuai konvensi Keep a Changelog.
