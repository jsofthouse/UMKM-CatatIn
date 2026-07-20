# Parsing Engine — Aturan Parsing WA → Order

> **Status: PLACEHOLDER.** Algoritma fuzzy-matching detail belum pernah dibahas di project ini — secara eksplisit ditandai "dibahas terpisah" di `PROJECT_BRIEF.md` Section 8 dan direferensikan (belum ditulis) di `ARCHITECTURE.md` Section 9. Dokumen ini nampung constraint yang **sudah** disepakati, sisanya nunggu dibahas & diisi.

## 1. Constraint yang Sudah Fix (jangan dilanggar)

- **Tanpa API pihak ketiga.** Parsing teks WA ke struktur order WAJIB jalan 100% lokal di device untuk fitur gratis. Ini bagian dari Aturan Keras `CLAUDE.md` #1 — kalau ada kode parsing yang manggil network, itu bug arsitektur.
- **Target matching: katalog `MenuItem` milik toko sendiri.** Bukan database menu global — tiap toko fuzzy-match ke menu yang mereka input sendiri (lihat `DATA_MODEL.md` — `MenuItemEntity.name` jadi basis matching).
- **Hasil parsing = draft, bukan langsung final.** User harus bisa review/edit draft PO sebelum disimpan (lihat `ARCHITECTURE.md` Section 10, Data Flow).
- **Simpan teks asli.** `OrderEntity.rawWaText` menyimpan teks WA mentah buat audit/re-parse kalau parsing salah — jangan buang setelah parsing.
- **"Smart parsing" AI cloud itu fitur premium terpisah**, opt-in eksplisit. Jangan campur logic-nya dengan parser lokal gratis (lihat `PRODUCT_RULES.md` Section 2).

## 2. Yang Belum Diputuskan (TODO — isi saat dibahas)

- [ ] Algoritma fuzzy-match yang dipakai (Levenshtein? Jaro-Winkler? token-based?) dan library/implementasi manual di Kotlin
- [ ] Threshold similarity buat nentuin "match" vs "gak ketemu, minta user pilih manual"
- [ ] Cara handle qty & satuan dalam teks bebas (mis. "2 nasi goreng pedes", "nasgor 2x", "es teh x3")
- [ ] Cara handle multi-item dalam satu pesan (pemisah baris vs koma vs baris baru per item)
- [ ] Cara handle catatan/note per item (mis. "pedes level 2", "tanpa bawang") — dipisah dari nama item atau ikut sebagai `itemNote`
- [ ] Cara ekstrak info pelanggan dari teks (nama, alamat) kalau ada, atau murni dari kontak yang dipilih manual
- [ ] Format contoh input WA riil dari UMKM target (butuh sample teks asli sebagai test case)
- [ ] Behaviour kalau parsing gagal total (fallback ke input manual penuh)

## 3. Referensi

- Constraint arsitektur & data flow: `ARCHITECTURE.md` Section 9 & 10
- Schema `MenuItem` & `OrderItem` (snapshot nama/harga): `DATA_MODEL.md`
- Aturan bisnis terkait smart parsing premium: `PRODUCT_RULES.md`
