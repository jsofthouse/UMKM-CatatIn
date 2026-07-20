# Coding Style

> Panduan gaya coding buat project ini. Beberapa poin di sini sengaja re-state (versi ringkas) dari `CLAUDE.md` — Core Principles & Aturan Keras tetap jadi single source of truth kalau ada perubahan, dokumen ini fokus ke gaya/konvensi coding sehari-hari yang lebih detail & granular.

## General

- Keep It Simple (KISS) — selaras Core Principle **Simplicity over Completeness** di `CLAUDE.md`.
- Readability over cleverness.
- Prefer standard Android API sebelum nambah library.
- Avoid premature optimization — catatan: ini bukan alasan buat abai ke performa device low-end (lihat Aturan Keras #2 & section Performance di bawah), cuma jangan optimize hal yang belum jadi bottleneck nyata.
- Write maintainable code over reusable abstractions — selaras keputusan single `:app` module & domain layer selektif di `ARCHITECTURE.md` Section 3.

## Architecture

- Follow MVVM (bukan MVI) — sudah final, lihat `ARCHITECTURE.md` Section 3.
- Package by feature, single `:app` module — sudah final, lihat `ARCHITECTURE.md` Section 2.
- Single responsibility per class.
- UI (Compose) tidak boleh mengandung business logic — state hoisting, Composable stateless.
- Business logic ada di UseCase/Repository/ViewModel — **tapi selektif**: UseCase cuma dipakai buat logic yang genuinely butuh dipisah dari ViewModel (mis. `ParseWaOrderUseCase`, `CalculateDailySummaryUseCase`). CRUD sederhana boleh langsung `Repository → ViewModel` tanpa wrapper UseCase yang cuma delegasi 1 baris (lihat `ARCHITECTURE.md` Section 3 — ini keputusan final, jangan diubah jadi "wajib UseCase buat semua").

## Kotlin

- Prefer immutable (`val`) dibanding mutable (`var`).
- Pakai idiom Kotlin: `data class`, extension function, `sealed class`.
- Hindari inheritance yang gak perlu — lebih pilih composition.
- Jaga function tetap kecil (target <50 baris kalau memungkinkan — bukan hard limit, panduan aja).

## UI (Compose)

- Satu composable = satu tanggung jawab.
- Hoist state sebisa mungkin — Composable terima `UiState` + lambda event dari ViewModel (sudah ada di `CLAUDE.md` Konvensi Kode).
- Jaga recomposition tetap murah (hindari alokasi objek baru tiap recomposition, pakai `remember`/`derivedStateOf` kalau perlu).
- Follow Material 3 — **sudah final**: fixed brand warm palette (bukan Material You dynamic color) + token tambahan lewat `LocalExtendedColors`, lihat `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` (Poppins + Inter). Keputusan ini dipindah dari "Keputusan yang Masih Bisa Didiskusikan" setelah implementasi Fase 1 part 1.

## Database

- Room only — sudah final, lihat `ARCHITECTURE.md` Section 5.
- Migration eksplisit wajib, jangan `fallbackToDestructiveMigration()` → Aturan Keras #3.
- Uang selalu `Long` (Rupiah), jangan `Double` — hindari floating point error (sudah ada di `CLAUDE.md` Konvensi Kode).
- Jangan hard-delete data transaksional yang direferensikan histori (mis. `MenuItem` yang pernah dipakai order lama) → Aturan Keras #4.

## Dependency

- Android SDK dulu sebelum cari library eksternal.
- Nambah library pihak ketiga cuma kalau ngasih value signifikan (bukan sekadar shortcut kecil) → Aturan Keras #2.
- Hindari library yang berat atau udah gak di-maintain — cek dulu ukuran & aktivitas maintenance sebelum pakai.

## Naming

- Nama class/function/variable jelas & deskriptif.
- Hindari singkatan yang gak umum (pengecualian: istilah domain yang emang lazim dipakai di project ini, mis. "WA" buat WhatsApp, "PO" buat purchase order/pesanan).
- Ikuti [konvensi naming resmi Kotlin](https://kotlinlang.org/docs/coding-conventions.html) sebagai baseline: `PascalCase` untuk class/composable, `camelCase` untuk function/variable, `UPPER_SNAKE_CASE` untuk const.
- Konvensi spesifik project: satu file per screen utama Compose (`XxxScreen.kt`), lihat `CLAUDE.md` Konvensi Kode.

## Error Handling

- Fail gracefully — jangan biarkan satu error bikin seluruh flow rusak.
- Jangan pernah crash gara-gara input user (mis. teks WA yang gak bisa di-parse, format aneh) — ini nyambung ke keputusan "Behaviour kalau parsing gagal total" yang masih TODO di `PARSING_ENGINE.md`.
- Tampilkan pesan error yang user-friendly, bukan stack trace atau pesan teknis — nyambung ke "Empty states & error states" yang masih TODO di `UI_FLOW.md`.

## Performance

- Optimize buat device low-end — Core Principle **Fast on Low-end Devices**, lihat `ARCHITECTURE.md` Section 11 (Non-Functional Constraints).
- Minimalkan pemakaian memori.
- Hindari alokasi objek yang gak perlu, terutama di path yang sering dipanggil ulang (list rendering, recomposition).

## Documentation

- Self-documenting code diutamakan — nama yang jelas lebih penting daripada komentar.
- Tambahkan komentar cuma kalau intent-nya emang gak obvious dari kode itu sendiri.
- Pengecualian: tetap wajib KDoc singkat untuk public function di `domain/usecase` dan `data/repository` (sudah ada di `CLAUDE.md` Konvensi Kode) — bagian ini paling sering jadi acuan logic bisnis, jadi butuh dokumentasi minimal meski kodenya sendiri udah cukup jelas.

## Keputusan yang Masih Bisa Didiskusikan

- [x] ~~**Design system: Material 3**~~ — **selesai diputuskan** saat implementasi Fase 1 part 1 (`feature/ui-implementation`). Lihat section "UI (Compose)" di atas.

## Referensi

- Core Principles & Aturan Keras (non-negotiable): `../CLAUDE.md`
- Keputusan arsitektur (MVVM, struktur modul, domain layer selektif): `ARCHITECTURE.md`
- Schema database & aturan snapshot data: `DATA_MODEL.md`
