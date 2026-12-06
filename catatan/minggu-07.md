# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Membuat logika untuk terjadinya bentrok dan mengisi code pada semuaUrutMulai, perAset, dan hapus pada JadwalPeminjaman.java
Membuat code untuk malakukan test bentrok pada BatasBentrokTest.java

## Keputusan desain
Saya menggunakan ArrayList karna Efisiensi Penambahannya yang cepat menggunakan metode tambah(p), dengan kompleksitas waktu O(1).
Saya juga Menggunakan model interval setengah terbuka untuk logika bentrok, di mana jam bersentuhan tepat di batas waktu dinyatakan tidak bentrok (false).

## Kendala
Kesulitan memahami logika bentroknya

## Penggunaan AI
- Alat yang dipakai: Gemini plus
- Bagian yang dibantu AI: Code pada JadwalPeminjaman.java dan BatasBentrokTest.java
- Prompt utama: Lanjut ke minggu ke 7 tentang Jadwal Peminjaman dengan tujuan Memilih List, Map, atau Set untuk masalah nyata dan pengurutan dengan Comparator. Untuk code yang harus diisi yaitu

/**

TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
*/

public boolean bentrok(Peminjaman baru) {

throw new UnsupportedOperationException("TODO minggu 7: bentrok");

}



/** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */

public List<Peminjaman> semuaUrutMulai() {

throw new UnsupportedOperationException("TODO minggu 7: semuaUrutMulai");

}



/** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */

public Map<String, List<Peminjaman>> perAset() {

throw new UnsupportedOperationException("TODO minggu 7: perAset");

}



/** TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */

public boolean hapus(String id) {

throw new UnsupportedOperationException("TODO minggu 7: hapus");

}

Dan aturan ini jan lupa, semuanya harus mengikuti aturan ini

### Aturan pasti (dipakai tes)

Bentrok hanya untuk aset yang sama.

Rentang yang jelas tumpang tindih atau terkandung adalah bentrok; yang terpisah jauh bukan.

`semuaUrutMulai` menaik menurut waktu mulai.

`perAset` mengelompokkan menurut kode aset.

`hapus(id)` true jika ada yang terhapus.

Serta buatkan code untuk test bentroknya

- Yang saya ubah atau tolak dari saran AI, dan alasannya: beberapa hasil dari promp untuk logika bentrok karna tidak sesuai dengan yang aku harapkan
- Satu hal yang saya pahami lebih baik sekarang: Penggunaan comparator dan logika bentrok
