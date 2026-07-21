# Architecture Doc — Aplikasi Pencatat Pesanan & Keuangan UMKM F&B

> Dokumen ini melengkapi `PROJECT_BRIEF.md` (khususnya Section 9) dengan detail teknis yang cukup buat mulai implementasi. Kalau ada keputusan di sini yang belum sesuai preferensi tim, tandai di bagian **Keputusan yang Masih Bisa Didiskusikan** di bawah — sisanya dianggap final buat Fase 1.

## 1. Context & Goals

- Aplikasi Android native (Kotlin + Jetpack Compose), 100% lokal, tanpa akun, tanpa server.
- Prioritas utama: **ringan** (target device low-end) dan **reliable offline**.
- Tim kecil (kemungkinan solo dev + AI pairing via Claude Code) → arsitektur harus simpel untuk dipahami & di-maintain, bukan over-engineered untuk skala besar yang belum tentu terjadi.
- **Minimum SDK: API 24 (Android 7.0, 2016).** Titik tengah antara cakupan device lama vs beban handle API gap — cukup luas buat target UMKM tanpa harus workaround API Bluetooth/permission yang terlalu jadul.

## 2. Struktur Modul

**Keputusan: single `:app` module, package-by-feature.**

Alasan:
- Multi-module (`:core`, `:feature-order`, `:feature-finance`, dst) baru worth it kalau build time jadi masalah atau ada tim besar yang kerja paralel. Untuk MVP solo/kecil, overhead konfigurasi Gradle multi-module lebih mahal daripada manfaatnya.
- Package-by-feature tetap kasih batas yang jelas antar fitur tanpa overhead build-system.

```
app/
├── data/
│   ├── local/
│   │   ├── entity/          # @Entity Room (Order, OrderItem, Customer, MenuItem)
│   │   ├── dao/              # @Dao interfaces
│   │   └── AppDatabase.kt
│   └── repository/           # Implementasi repository (single source of truth)
├── domain/
│   ├── model/                 # Domain model (bukan entity Room langsung, biar UI gak terikat schema DB)
│   └── usecase/               # Business logic yang lebih dari sekadar CRUD (mis. ParseWaOrderUseCase, CalculateDailySummaryUseCase)
├── feature/
│   ├── dashboard/
│   │   ├── DashboardScreen.kt
│   │   ├── DashboardViewModel.kt
│   │   └── DashboardUiState.kt
│   ├── order/
│   │   ├── OrderListScreen.kt
│   │   ├── OrderDetailScreen.kt
│   │   ├── OrderViewModel.kt
│   │   └── parsing/           # Fuzzy-match WA parser lokal (lihat PARSING_ENGINE.md)
│   ├── finance/
│   │   ├── FinanceScreen.kt
│   │   └── FinanceViewModel.kt
│   ├── settings/
│   │   ├── SettingsScreen.kt        # menu Pengaturan (Profil Toko, Tentang, placeholder Coming Soon)
│   │   ├── ComingSoonScreen.kt      # placeholder dipakai bareng buat Printer Thermal/Tampilan/Backup & Restore
│   │   ├── storeprofile/            # Profil Toko: Screen + ViewModel + UiState
│   │   └── about/                    # Tentang
│   └── printing/
│       └── ThermalPrintManager.kt  # ESC/POS via Bluetooth Classic
├── navigation/
│   ├── AppNavGraph.kt          # Navigation Compose
│   ├── Screen.kt                # sealed class buat 4 tab Bottom Navigation
│   └── SettingsRoute.kt         # sealed class terpisah buat route Pengaturan (sengaja dipisah dari Screen biar Screen tetap murni cuma isi tab)
├── di/
│   └── *Module.kt              # Hilt modules
└── MainActivity.kt
```

## 3. Pola Arsitektur: MVVM

**Keputusan: MVVM, bukan MVI.**

- **View (Compose)** → observe `StateFlow<UiState>` dari ViewModel via `collectAsStateWithLifecycle()`.
- **ViewModel** → expose `UiState` (data class immutable per screen), terima event lewat function call langsung (bukan sealed-class Intent/Event seperti MVI).
- Alasan pilih MVVM: lebih idiomatic buat tim kecil/solo, less boilerplate dibanding MVI. MVI lebih worth it kalau state management sangat kompleks (banyak concurrent event) — untuk app pencatatan pesanan/keuangan, kompleksitasnya belum sampai situ.
- **Domain layer (use case)**: dipakai selektif, cuma buat logic yang genuinely butuh dipisah dari ViewModel (parsing WA, kalkulasi ringkasan harian). CRUD sederhana (misal simpan customer baru) boleh langsung repository → ViewModel, gak perlu use case wrapper yang cuma delegasi 1 baris.

## 4. Dependency Injection: Hilt

- Standar Google untuk Android, terintegrasi baik dengan ViewModel (`@HiltViewModel`) dan Compose Navigation.
- Alternatif yang dipertimbangkan: Koin (lebih ringan, tanpa code-gen/KSP) — tapi Hilt tetap dipilih karena compile-time safety-nya lebih membantu untuk project yang akan banyak di-generate/di-edit oleh AI coding agent (error ketauan saat build, bukan runtime).

## 5. Local Database: Room

- Detail skema ada di `DATA_MODEL.md`.
- Migration strategy: mulai dari `version = 1`, setiap schema change WAJIB pakai `Migration` object eksplisit (jangan `fallbackToDestructiveMigration()`) — karena ini data usaha orang, gak boleh hilang saat update app.
- Tanpa enkripsi tambahan (SQLCipher) untuk MVP — lihat Section 12 buat alasan & trade-off.

## 6. Navigation

- Jetpack Navigation Compose, routes didefinisikan sebagai sealed class (bukan string literal manual) biar type-safe.
- Dua sealed class terpisah: `Screen` (4 tab Bottom Navigation) dan `SettingsRoute` (Pengaturan + sub-halamannya — Profil Toko, Tentang, placeholder Coming Soon). Sengaja dipisah, bukan digabung jadi satu sealed class besar, karena `BottomNavBar` iterasi exhaustive `when` di atas `Screen` buat nentuin icon tab — kalau route Pengaturan ikut jadi subtype `Screen`, `when` itu jadi butuh branch buat route yang gak pernah tampil di bottom nav.
- `MainActivity` sekarang punya `TopAppBar` (sebelumnya app ini gak ada TopAppBar sama sekali, tiap layar nulis header sendiri inline) — nampilin icon gear ke Pengaturan di 4 tab utama, ganti jadi tombol back + judul layar pas lagi di salah satu `SettingsRoute`. Bottom nav otomatis disembunyikan pas di Pengaturan, muncul lagi begitu balik ke salah satu 4 tab.

## 7. Export XLSX

- **Hindari Apache POI** (berat, alokasi memori besar — tidak cocok device low-end, sesuai catatan Section 9 brief).
- Rekomendasi: pakai library ringan yang generate `.xlsx` langsung via format OOXML minimal tanpa reflection-heavy engine (mis. `dhatim/fastexcel` atau setara) — evaluasi ukuran APK & memory footprint saat implementasi, karena ini konsumen langsung dari prinsip "lightweight" di Section 9.

## 8. Thermal Printing

- Bluetooth Classic (`BluetoothSocket`), bukan BLE — printer thermal murah kebanyakan masih pakai SPP profile.
- Command set: ESC/POS langsung (byte array), tanpa library besar. Buat helper class `ThermalPrintManager` yang encapsulate connection + command building.

## 9. Parsing WA → Order

- Detail algoritma di `PARSING_ENGINE.md` (dokumen terpisah — saat ini masih placeholder, algoritma detail belum dibahas).
- Constraint penting: **tidak boleh panggil API pihak ketiga apapun** untuk fitur gratis (fuzzy-match lokal murni). "Smart parsing AI cloud" adalah fitur premium terpisah, opt-in eksplisit (lihat `PRODUCT_RULES.md` Section 2) — jangan campur logic-nya dengan parser lokal.

## 10. Data Flow (ringkas)

```
User paste teks WA
   → OrderViewModel.onWaTextPasted(text)
   → ParseWaOrderUseCase (fuzzy-match lokal ke MenuItem katalog)
   → hasil: draft PO terstruktur (bisa direview/diedit user sebelum disimpan)
   → OrderRepository.saveOrder()
   → Room (AppDatabase)
   → Flow<List<Order>> otomatis reflect ke DashboardScreen & OrderListScreen
```

## 11. Non-Functional Constraints

| Constraint | Implikasi |
|---|---|
| Device low-end (target awal termasuk RAM kecil) | Hindari library berat, lazy-load list panjang (Paging 3 kalau data order banyak), profile memory saat development |
| 100% offline | Semua Flow/StateFlow berasal dari Room, tidak ada network layer di MVP sama sekali |
| Privasi data usaha | Tidak ada analytics/crash-reporting pihak ketiga yang kirim data user secara default (kalau mau crash reporting, harus opt-in eksplisit & didokumentasikan) |

## 12. Keputusan yang Masih Bisa Didiskusikan

- [ ] Library export xlsx final — perlu riset kecil saat implementasi (bandingkan ukuran APK & speed generate untuk ~1000 baris data)
- [ ] **Dependency `androidx.compose.material:material-icons-extended`** — ditambahkan di Fase 1 part 1 (`feature/ui-implementation`) cuma buat 1 icon (`Icons.AutoMirrored.Filled.ReceiptLong` di `BottomNavBar.kt`). Library ini dikenal berat (ribuan vector icon di dalamnya) — berpotensi nabrak Aturan Keras #2 & prinsip Fast on Low-end Devices kalau gak di-resource-shrink dengan benar. Untuk sekarang tetap dipakai, tapi perlu didiskusikan lagi: apakah worth it dipertahankan (kalau makin banyak icon dipakai ke depan) atau diganti custom vector drawable tunggal buat kasus 1 icon ini.

~~Minimum SDK version~~ — **Diputuskan: API 24** (Android 7.0).

~~Encrypted database (SQLCipher)~~ — **Diputuskan: skip untuk MVP, pakai Room polos (tanpa enkripsi tambahan).** Riset menunjukkan overhead SQLCipher signifikan buat device low-end: ~6MB tambahan APK per-ABI, insert ~25% lebih lambat, select di kolom non-indexed bisa sampai 10x lebih lambat — nabrak prinsip Fast on Low-end Devices. Karena minSdk udah API 24, semua device target otomatis dapet File-Based Encryption dari OS buat data privat app, dan data emang gak pernah keluar device (no server/cloud) — ancaman utama yang SQLCipher tangani sebagian besar udah ter-cover. Bisa dipertimbangkan ulang di Fase 2/3 kalau ada fitur premium yang butuh encryption tambahan (mis. cloud backup).

## 13. Versioning Convention

**Keputusan:** ikuti semver sederhana `MAJOR.MINOR.PATCH` buat `versionName`.

- **`0.x.y`** — dipakai selama Fase 1 (MVP) masih berjalan, belum feature-complete. Naikin `MINOR` (`0.1` → `0.2` dst) tiap milestone besar kelar (mis. fitur Master Menu, Pengaturan).
- **`1.0.0`** — baru dirilis begitu seluruh cakupan Fase 1/MVP kelar (lihat `ROADMAP.md`): dashboard, pencatatan pesanan + parsing WA, status pesanan, dan keuangan dasar. Export xlsx dan cetak struk thermal dipindah keluar dari syarat wajib v1.0 (jadi pengembangan lanjutan Fase 2, bareng dark/light tampilan & backup-restore) — dengan ini, checklist Fase 1/v1.0 sudah gak ada blocker tersisa, tapi versi tetap `0.x` sampai benar-benar dirilis.
- `versionCode` (build number internal) naik linear tiap rilis; `versionName` (user-facing) ikut pola semver di atas.

Versi berjalan saat ini: `versionCode = 1`, `versionName = "0.9.0"` (`app/build.gradle.kts`) — status release candidate (semua checklist Fase 1/v1.0 kelar & tervalidasi, tinggal nunggu improvement akurasi fuzzy-match WA sebelum naik ke `1.0.0`).
