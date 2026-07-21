# Parsing Engine — Aturan Parsing WA → Order

> **Status: Pipeline matching & confidence score sudah diimplementasi** (`domain/usecase/parsing/` — `MenuMatcher`, `TrigramMatcher`, `TokenSetMatcher`, `ParseWaOrderUseCase`), lihat Section 2. Detail edge-case lain (qty/satuan multi-format, multi-item per pesan, note extraction) masih pakai regex sederhana yang sama seperti sebelumnya — belum direvisi, tetap TODO di Section 3.

## 1. Constraint yang Sudah Fix (jangan dilanggar)

- **Tanpa API pihak ketiga.** Parsing teks WA ke struktur order WAJIB jalan 100% lokal di device untuk fitur gratis. Ini bagian dari Aturan Keras `CLAUDE.md` #1 — kalau ada kode parsing yang manggil network, itu bug arsitektur.
- **Target matching: katalog `MenuItem` milik toko sendiri.** Bukan database menu global — tiap toko fuzzy-match ke menu yang mereka input sendiri (lihat `DATA_MODEL.md` — `MenuItemEntity.name` jadi basis matching).
- **Hasil parsing = draft, bukan langsung final.** User harus bisa review/edit draft PO sebelum disimpan (lihat `ARCHITECTURE.md` Section 10, Data Flow).
- **Simpan teks asli.** `OrderEntity.rawWaText` menyimpan teks WA mentah buat audit/re-parse kalau parsing salah — jangan buang setelah parsing.
- **"Smart parsing" AI cloud itu fitur premium terpisah**, opt-in eksplisit. Jangan campur logic-nya dengan parser lokal gratis (lihat `PRODUCT_RULES.md` Section 2).

## 2. Pipeline Matching (Disepakati)

Semua tahap berjalan 100% lokal di device, tanpa network call sama sekali (Aturan Keras #1) — termasuk tahap fuzzy match, gak ada API online yang dipanggil.

```
Normalize Text (lowercase, trim, hapus tanda baca berlebih)
        ↓
Remove Ignore Words (lihat IgnoreWordEntity — kak, bang, mba, dong, dll)
        ↓
Alias Exact Match (MenuItemAliasEntity.aliasText, per token/frasa)
        ↓
Alias Contains Match (substring match ke alias)
        ↓
Fuzzy Match — fallback terakhir, baru dipanggil kalau alias gagal
        ↓
Confidence Score
        ↓
Manual Confirmation (kalau skor di bawah threshold auto-match)
```

### Metode Fuzzy Match

Kombinasi **trigram similarity + token-set matching**, bukan alias manual semata — supaya user gak wajib input alias satu-satu buat tiap menu di awal:

- **Trigram similarity**: pecah nama menu jadi potongan 3-huruf, hitung overlap dengan teks input. Toleran typo & singkatan ("nasgor" vs "nasi goreng" tetap punya overlap trigram signifikan).
- **Token-set matching**: pecah per kata, match tiap token independen lalu gabung skor — toleran urutan kata beda ("goreng nasi" tetap match "nasi goreng").
- Alasan pemilihan: ringan secara compute (cocok device low-end, Aturan Keras #2), gak butuh library berat, implementasi native Kotlin.
- Levenshtein/Jaro-Winkler dan phonetic matching (Soundex/Metaphone versi Indonesia) dipertimbangkan tapi ditunda — Jaro-Winkler bisa jadi tambahan scoring di fase berikut kalau trigram+token-set kurang akurat di testing; phonetic matching effort-nya besar buat MVP.

### Confidence Score

- **> 90%** → auto-match, langsung dipakai di draft order.
- **70–90%** → tampilkan sebagai saran, minta user konfirmasi sebelum masuk draft.
- **< 70%** → dianggap unknown, masuk ke alur manual selection.

**Implementasi konkret** (`MenuMatcher.kt`) — mapping skor ke tiga tier di atas:

| Sumber match | Confidence | Status |
|---|---|---|
| Alias/nama exact match | `1.0` | AUTO |
| Alias/nama contains match | `0.95` | AUTO |
| Fuzzy (trigram × 0.5 + token-set × 0.5) | `≥ 0.90` | AUTO |
| Fuzzy | `0.70 – 0.89` | CONFIRM |
| Fuzzy | `< 0.70` atau katalog kosong | UNKNOWN |

Bobot `0.5/0.5` antara trigram similarity dan token-set matching, serta batas `0.90`/`0.70`, adalah nilai awal yang divalidasi lewat unit test (`TrigramMatcherTest`, `TokenSetMatcherTest`, `MenuMatcherTest`) — kalau data pemakaian riil menunjukkan hasil kurang akurat, tinggal disesuaikan di satu tempat (`MenuMatcher.kt`), gak perlu ubah pipeline lain. `MatchStatus.UNKNOWN` didesain selalu tanpa kandidat menu (`menuItemId = null`) walau `MenuMatcher` internal sempat punya skor tertinggi di bawah threshold — biar user pilih manual, gak auto-fill kandidat lemah.

### Unknown Item Learning

Kalau parser gagal kenali item (skor < 70% atau user override saran), user pilih menu yang benar secara manual. Sistem otomatis simpan teks yang gagal dikenali sebagai `MenuItemAliasEntity` baru (`isAutoLearned = true`) terhubung ke menu yang dipilih user — parsing berikutnya buat teks serupa langsung kena Alias Exact/Contains Match, gak perlu lewat fuzzy lagi. Semua proses ini lokal, gak ada AI/cloud terlibat (beda total dari fitur premium "Smart Parsing AI Cloud").

**Implementasi:** `CatatOrderViewModel.resolveParsedItem()` — belajar (insert alias baru) kalau item awalnya UNKNOWN (belum ada saran sama sekali), atau CONFIRM tapi user ganti ke menu lain dari yang disarankan. Kalau user cuma konfirmasi saran CONFIRM apa adanya (`confirmParsedItem()`), gak ada alias baru yang tersimpan — bukan override, jadi bukan sinyal belajar.

## 3. Yang Belum Diputuskan (TODO — isi saat dibahas)

- [x] ~~Threshold trigram/token-set exact~~ — **selesai diimplementasi**, lihat tabel confidence score di atas.
- [x] ~~Seed default list buat `IgnoreWordEntity`~~ — **selesai**, lihat `DEFAULT_IGNORE_WORDS` di `data/local/Migrations.kt` (kak, bang, bro, sis, mba, mbak, mas, pak, bu, min, dong, ya, yah, nih, deh, gan, tolong, please).
- [ ] Cara handle qty & satuan dalam teks bebas (mis. "2 nasi goreng pedes", "nasgor 2x", "es teh x3")
- [ ] Cara handle multi-item dalam satu pesan (pemisah baris vs koma vs baris baru per item)
- [ ] Cara handle catatan/note per item (mis. "pedes level 2", "tanpa bawang") — dipisah dari nama item atau ikut sebagai `itemNote`
- [ ] Cara ekstrak info pelanggan dari teks (nama, alamat) kalau ada, atau murni dari kontak yang dipilih manual
- [ ] Format contoh input WA riil dari UMKM target (butuh sample teks asli sebagai test case)
- [ ] Behaviour kalau parsing gagal total (fallback ke input manual penuh)

## 4. Referensi

- Constraint arsitektur & data flow: `ARCHITECTURE.md` Section 9 & 10
- Schema `MenuItem` & `OrderItem` (snapshot nama/harga): `DATA_MODEL.md`
- Aturan bisnis terkait smart parsing premium: `PRODUCT_RULES.md`
