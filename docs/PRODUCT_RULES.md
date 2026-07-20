# Product Rules — Business Rules

> Dipisah dari `PROJECT_BRIEF.md` (Section 4b & 6) biar aturan bisnis gampang dicari tanpa harus baca ulang brief lengkap. Aturan teknis non-negotiable (network, migration, dsb) tetap ada di `CLAUDE.md` — dokumen ini fokus ke aturan *produk & bisnis*.

## 1. Alur Status Pesanan

Status pesanan cuma boleh salah satu dari lima ini, dan idealnya jalan satu arah (kecuali dibatalkan):

```
Baru → Diproses → Diantar → Selesai
                              ↑
                    (ditandai manual saat kurir kembali ke tempat usaha)

Dibatalkan  (bisa terjadi dari status manapun sebelum Selesai)
```

- Transisi status dilakukan manual oleh user (bukan otomatis dari waktu/lokasi).
- Order dengan status `Dibatalkan` **tidak dihitung** ke omzet (lihat query di `DATA_MODEL.md` Section 3 — `WHERE status != 'DIBATALKAN'`).
- Order `Selesai` = final, jadi basis rekap keuangan.

**Channel order (`WA_CHAT` vs `LANGSUNG`):** setiap order punya channel — `WA_CHAT` (dipesan lewat chat WA, diantar sendiri) atau `LANGSUNG` (walk-in, pelanggan datang & ambil langsung di tempat). Status `Diantar` cuma relevan buat channel `WA_CHAT`. Untuk channel `LANGSUNG`, alur status jadi `Baru → Diproses → Selesai` (skip `Diantar`), atau langsung `Baru → Selesai` kalau order gak butuh waktu siap-siap. UI order detail nyembunyiin tombol "Diantar" kalau channel-nya `Langsung`.

## 2. Model Bisnis: Gratis vs Premium

**Prinsip pemisah:** gratis = semua yang dibutuhkan buat jalanin usaha sehari-hari. Berbayar = yang dibutuhkan saat usaha berkembang atau butuh insight lebih dalam — bukan fitur yang ditahan biar orang terpaksa bayar.

### Gratis selamanya (fitur inti, gemuk fitur, tanpa iklan, tanpa data dijual)
- Dashboard ringkasan harian
- Pencatatan pesanan manual + parsing WA lokal (fuzzy-match)
- Pencatatan keuangan dasar (income harian, breakdown pelanggan, grafik, export xlsx)
- Cetak struk thermal

### Donasi sukarela ("seikhlasnya")
- Diarahkan ke platform eksternal (mis. Saweria/Trakteer) — di luar Google Play Billing karena tidak mengunci fitur apa pun, jadi gak kena potongan Play Store.

### Pendanaan ala-CSR (melengkapi donasi individu)
- Kerja sama dengan RT/RW, koperasi UMKM, atau CSR bisnis lokal.

### Langganan premium (opsional, wajib lewat Google Play Billing karena unlock fitur digital)
- Multi-outlet/cabang
- Manajemen karyawan (role kasir vs owner, log aktivitas staf)
- Cloud backup otomatis (default tetap manual/lokal & gratis)
- "Smart parsing" berbasis AI cloud, opt-in eksplisit — untuk kalimat WA yang gak kebaca fuzzy-match lokal
- Kalkulasi HPP & margin per menu
- Estimasi pajak UMKM (PPh final) otomatis dari omzet
- Analitik lanjutan (tren musiman, produk terlaris per jam/hari)
- Custom branding struk/invoice + invoice digital PDF

**Aturan keras terkait:** fitur gratis gak boleh butuh network call sama sekali (lihat `CLAUDE.md` Aturan Keras #1). Kalau ada fitur di atas garis "gratis" yang butuh internet, itu bug scope — bukan hal yang boleh diloloskan.

## 3. Referensi

- Detail fitur lengkap & konteks kompetitor: `PROJECT_BRIEF.md`
- Progress implementasi per fase: `ROADMAP.md`
