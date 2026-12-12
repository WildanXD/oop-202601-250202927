# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Melengkapi code pada LayananDenda.java dan AsetFactory.java
Membuat dan mengubah code pada BatasBentrokTest.java
Melakukan test pada Minggu10PatternTest.java dan BatasBentrokTest.java

## Keputusan 
#### Tes Batas Waktu (selesaiSamaDenganMulai)
- Kesalahan logika batas (off-by-one error, seperti tertukarnya operator < dan <=) adalah sumber bug paling umum pada sistem penjadwalan. Tes ini memastikan keputusan interval setengah terbuka dari docs/asumsi.md terkunci secara otomatis, sehingga jam serah terima aset (misalnya pukul 11:00) tidak pernah ditolak secara keliru sebagai bentrok.

#### Tes Invarian State saat Terjadi Error 
- Memastikan program melempar exception saja sebenarnya baru setengah jalan; bagian paling berharga dari tes ini adalah asersi setelahnya (status tetap DIAJUKAN dan ukuran daftar jadwal tetap 1). Ini membuktikan strong exception safety—ketika sebuah transaksi ditolak, data yang sudah tersimpan di memori dijamin tidak ikut korup atau berubah setengah jalan.

#### Tes Polimorfisme Strategy & Fail-Fast 
- Tes pergantian strategi membuktikan prinsip Open/Closed berjalan nyata: aturan tarif denda dapat diganti secara dinamis lewat injeksi konstruktor tanpa mengubah satu baris pun kode di dalam LayananDenda. Sementara penolakan null di awal menerapkan prinsip fail-fast agar kesalahan konfigurasi tertangkap saat objek dibuat, bukan meledak menjadi NullPointerException saat perhitungan denda sedang berjalan.

#### Tes Validasi Gerbang Pembuatan Objek 
- AsetFactory berfungsi sebagai gerbang yang menerjemahkan input mentah (String...) menjadi objek domain bertipe ketat seperti Ruang (int kapasitas) dan AlatLab (enum TingkatRisiko). Menguji input yang cacat memastikan objek aset dengan kondisi tidak valid mustahil tercipta di dalam sistem.

## Kendala
--

## Penggunaan AI
- Alat yang dipakai: Gemini plus
- Bagian yang dibantu AI: semua code pada LayananDenda.java, AsetFactory.java, dan BatasBentrokTest.java
- Prompt utama: 
```text 
Bantu saya menyelesaikan spesifikasi Minggu 10 pada modul asetpinjam-core dengan tetap menjaga sinkronisasi terhadap struktur model dan aturan validasi dari minggu-minggu sebelumnya:

1. Pola Factory (AsetFactory.buat): Implementasikan pembuatan objek Aset berdasarkan JenisAset (RUANG dengan 1 atribut kapasitas numerik, LAPTOP dengan atribut spesifikasi dan nomor inventaris, serta ALAT_LAB dengan atribut laboratorium dan enum TingkatRisiko). Validasi seluruh masukan dan lempar IllegalArgumentException jika jenis bernilai null, jumlah atribut tidak sesuai, atau nilai kapasitas/enum tidak valid.

2. Pola Strategy (LayananDenda): Terapkan constructor injection untuk menyuntikkan objek AturanDenda ke dalam field final, tolak nilai null dengan IllegalArgumentException, dan delegasikan perhitungan pada metode long hitung(Aset, int) ke strategi tersebut.

3. Unit Testing Mandiri (BatasBentrokTest): Tambahkan minimal 8 pengujian baru bertag @Tag("week10") menggunakan JUnit 5 dan AssertJ untuk menguji AsetFactory, fleksibilitas strategi LayananDenda, serta aturan batas waktu di docs/asumsi.md, dengan tetap mempertahankan tag pengujian dari minggu sebelumnya (@Tag("week7") dan @Tag("week9"))
```
- Yang saya ubah atau tolak dari saran AI, dan alasannya: code yang terasa ambigu dan menyebabkan error
- Satu hal yang saya pahami lebih baik sekarang: cara menerapkan pola Factory dan Strategy agar benar-benar selaras dengan struktur kelas dan tipe data yang sudah ada di dalam proyek. Lewat pengerjaan Minggu 10 ini, saya jadi lebih paham bagaimana memusatkan logika pembuatan dan validasi objek di AsetFactory, menyuntikkan aturan denda secara terpisah lewat konstruktor di LayananDenda tanpa mengubah kode intinya, serta memanfaatkan anotasi @Tag pada JUnit 5 untuk menguji fitur baru secara terisolasi maupun kumulatif.
