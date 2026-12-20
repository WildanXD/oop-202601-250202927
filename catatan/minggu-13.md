# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
- Melengkapi code pada `AsetRequest.java`, `api/.../laporan/LaporanController.java`, dan menambahkan sedikit code pada `AsetController.java`

- Membuat folder baru bernama common untuk meletakkan file Halaman.java

- Melakukan test pada `Minggu13LanjutanApiTest.java`

## Keputusan 
### 1. Validasi Input dan Error Seragam
- `AsetRequest` (`id.ac.upb.asetpinjam.api.aset`) memasang anotasi Jakarta Validation pada 3 atribut umum yang wajib bagi semua jenis aset:
  - `@NotNull` pada `jenis` (tidak boleh `null`).
  - `@NotBlank` pada `kode` dan `nama` (tidak boleh `null`, string kosong `""`, atau hanya spasi).
- `AsetController.buat(...)` memasang `@Valid` pada `@RequestBody AsetRequest permintaan` sehingga validasi berjalan otomatis saat `POST /api/aset` dipanggil.
- `AsetService.buat(...)` memeriksa duplikasi berdasarkan `aset.getKode()` setelah pemanggilan `AsetFactory.buat(...)` dan melempar `AsetSudahAdaException` jika kode sudah terdaftar.
- `GlobalExceptionHandler` (`id.ac.upb.asetpinjam.api.error`) memetakan semua exception ke format JSON seragam `KesalahanApi(status, pesan, kesalahan)`:
  - `MethodArgumentNotValidException` → HTTP `400` dengan rincian pesan per field di `kesalahan`.
  - `IllegalArgumentException` dan `AsetPinjamException` → HTTP `400` dengan pesan aturan domain.
  - `AsetTidakDitemukanException` → HTTP `404`.
  - `AsetSudahAdaException` → HTTP `409`.

### 2. Validasi Atribut yang Bergantung pada Jenis
- Lima atribut khusus di `AsetRequest` tidak diberi anotasi wajib (`@NotNull` atau `@NotBlank`): `kapasitas` (`RUANG`), `spesifikasi` dan `nomorInventaris` (`LAPTOP`), serta `laboratorium` dan `tingkatRisiko` (`ALAT_LAB`).
- Alasan: satu record `AsetRequest` dipakai bersama oleh semua jenis aset. Jika atribut khusus diberi anotasi wajib, pembuatan `RUANG` akan ikut ditolak karena atribut milik `LAPTOP` dan `ALAT_LAB` bernilai `null`.
- Validasi kelengkapan dan aturan nilai per jenis (termasuk `kapasitas` negatif) ditangani terpusat di `AsetFactory.buat(...)` pada modul `core`, lalu dipetakan menjadi HTTP `400` melalui `GlobalExceptionHandler`.
- Anotasi `@Positive` pada `kapasitas` sebenarnya tetap membolehkan `null`, tetapi tidak dipasang agar validasi nilai `kapasitas` tetap melalui satu jalur (`AsetFactory`).

### 3. Laporan dengan Java Stream
- Endpoint `GET /api/laporan/aset-per-jenis` pada `LaporanController` (`id.ac.upb.asetpinjam.api.laporan`) memakai Java Stream dengan `Collectors.groupingBy(aset -> aset.getJenis().name(), Collectors.counting())` untuk menghitung jumlah aset per jenis dalam bentuk `Map<String, Long>`.
- Jenis aset yang belum memiliki data tidak muncul; jika belum ada aset sama sekali, respons berupa `{}`.

### 4. Generics Bermakna: `Halaman<T>`
- Dibuat record generik `Halaman<T>(List<T> isi, int halaman, int ukuran, long total)` beserta factory method generik `Halaman.dari(List<T> semua, int halaman, int ukuran)` pada paket `id.ac.upb.asetpinjam.api.common`.
- **Fungsi nyata:** membagi daftar data per halaman (paginasi), memvalidasi batas parameter (`halaman >= 0` dan `ukuran > 0`), memotong urutan data, serta menyimpan total elemen.
- **Alasan *type-safety* (keamanan tipe data):**
  - Tanpa Generics, daftar data harus memakai tipe `Object` sehingga tipe data yang berbeda bisa tercampur.
  - Dengan parameter `<T>`, kompilator Java memeriksa tipe data sebelum aplikasi dijalankan (contoh: `Halaman<AsetResponse>` hanya menerima objek `AsetResponse`), sehingga mencegah error `ClassCastException` saat *runtime*.
  - Elemen pada `isi` dapat langsung digunakan sesuai tipe aslinya tanpa konversi tipe manual (*casting*).
- **Alasan pemakaian ulang (*reusability*):**
  - Satu record `Halaman<T>` dapat dipakai untuk berbagai tipe DTO pada pengembangan berikutnya tanpa membuat kelas kembar (`HalamanAset`, `HalamanPeminjaman`, dan seterusnya).
  - Logika pemotongan halaman dan format JSON (`isi`, `halaman`, `ukuran`, `total`) terpusat di satu file sehingga mudah dirawat.
- Tipe kembalian `GET /api/aset` tetap `List<AsetResponse>` agar kompatibel dengan kontrak dan tes otomatis yang sudah ada; `Halaman<T>` digunakan terpisah untuk kebutuhan paginasi.

### 5. Verifikasi OpenAPI
- Endpoint `GET /v3/api-docs` mengembalikan spesifikasi OpenAPI 3.1.0 yang memuat path `/api/aset`, `/api/aset/{kode}`, dan `/api/laporan/aset-per-jenis`.
- Skema `AsetRequest` menampilkan `jenis`, `kode`, dan `nama` sebagai field wajib (`required`) serta `minLength: 1` pada `kode` dan `nama`.

## Kendala
--

## Penggunaan AI
- Alat yang dipakai: GPT Plus
- Bagian yang dibantu AI: 
```text
code pada `AsetRequest.java`, `api/.../laporan/LaporanController.java`, dan menambahkan sedikit code pada `AsetController.java`.

penjelasan untuk pertanyaan

Semua test pada minggu 13 agar sesuai dengan panduan
```
- Prompt utama: 
```text
Bantu saya menyelesaikan dan mengecek tugas OOP proyek `aset-pinjam` untuk Minggu 13 dengan aturan kerja berikut:

### Konteks Proyek
- Teknologi: Java 21, Spring Boot 3.5.16, Maven (multi-modul: `core` dan `api`), Springdoc OpenAPI (`/v3/api-docs`).
- Paket utama API: `id.ac.upb.asetpinjam.api` (termasuk `aset`, `error`, `laporan`, `common`).
- Kontrak HTTP yang tidak boleh dirusak:
  - `POST /api/aset` -> 201 + `AsetResponse` (validasi `@Valid` pada `AsetRequest`)
  - `GET /api/aset` -> 200 + `List<AsetResponse>` (jangan ubah tipe kembaliannya)
  - `GET /api/aset/{kode}` -> 200 + `AsetResponse`, atau 404
  - `DELETE /api/aset/{kode}` -> 204, atau 404
  - `GET /api/laporan/aset-per-jenis` -> 200 + `Map<String, Long>` memakai Java Stream (`Collectors.groupingBy` dan `Collectors.counting`)
- Format error seragam: `KesalahanApi(status, pesan, kesalahan)` melalui `GlobalExceptionHandler` (`MethodArgumentNotValidException` -> 400 dengan detail per field, `IllegalArgumentException`/`AsetPinjamException` -> 400, `AsetTidakDitemukanException` -> 404, `AsetSudahAdaException` -> 409).
- Generics bermakna: `Halaman<T>` di `id.ac.upb.asetpinjam.api.common`.
- Dokumentasi wajib: `docs/asumsi.md` dan `catatan/minggu-13.md`.
- Penyimpanan saat ini masih in-memory; server berjalan di `http://localhost:8080`.

### Gaya Jawaban yang Saya Mau
1. Gunakan bahasa Indonesia yang jelas, ringkas, langsung ke inti, dan mudah dipahami pemula.
2. Jangan pakai perumpamaan atau analogi saat menjelaskan konsep teknis (misalnya type-safety, reusability, validasi, atau Generics); jelaskan langsung fakta teknisnya secara sederhana.
3. Setiap kali saya kirim isi file kode untuk dicek:
   - Sebutkan dulu apa yang sudah benar/lengkap (jangan menyuruh ubah kode yang sudah tepat).
   - Pisahkan hal yang wajib diperbaiki dengan catatan opsional.
   - Jika perlu diubah, berikan path file lengkap dan kode utuh yang siap salin.
4. Untuk teks dokumentasi (`catatan/minggu-13.md` dan `docs/asumsi.md`):
   - Buat versi siap copy-paste yang rapi.
   - Tidak perlu menyalin blok kode panjang; cukup sebut nama file/kelas/method dan nama anotasi yang dipakai (seperti `@NotNull`, `@NotBlank`, `@Valid`).
5. Untuk langkah pengujian:
   - Beri skenario Postman lengkap (method, URL, body JSON, status HTTP yang diharapkan) agar mudah disimpan ke collection.
   - Sertakan cara cek `/v3/api-docs` dan perintah tes `mvn test -Dgroups=week13 -DfailIfNoTests=false`.
6. Tahan diri agar tidak melompat terlalu jauh: fokus pada file atau pertanyaan yang sedang saya kirim, lalu sebutkan singkat langkah berikutnya di akhir jika masih ada checklist yang tersisa.

Mulai dari panduan/file yang saya kirim berikut ini:
Minggu 13: REST API Lanjutan dan Modern OOP

## Tujuan

- Validasi input dan penanganan error yang seragam.
- Memakai generics, lambda, dan stream bermakna.

## Yang dikerjakan

- `AsetRequest.java`: anotasi validasi Jakarta.
- `api/.../error/GlobalExceptionHandler.java`: petakan exception ke `KesalahanApi`.
- `api/.../laporan/LaporanController.java`: `asetPerJenis` dengan stream.

## Aturan pasti (dipakai tes)

- Validasi gagal -> 400 dengan `kesalahan` berisi pesan per field (`kode`, `jenis`, dan seterusnya).
- Aturan domain dilanggar (mis. kapasitas negatif) -> 400 dengan `pesan`.
- Kode ganda -> 409. Tidak ditemukan -> 404. Semua memakai bentuk `KesalahanApi`.
- `GET /api/laporan/aset-per-jenis` -> jumlah per jenis, dibuat dengan stream.
- Dokumentasi OpenAPI tersedia di `/v3/api-docs`.

## Tes

`api/src/test/java/id/ac/upb/asetpinjam/api/Minggu13LanjutanApiTest.java`

Jalankan: `bash scripts/uji.sh` (atau `.\scripts\uji.ps1` di PowerShell).
```

- Yang saya ubah atau tolak dari saran AI, dan alasannya: --
- Satu hal yang saya pahami lebih baik sekarang: pemisahan validasi dan penanganan error secara terpusat: input umum diperiksa lebih dulu di DTO (AsetRequest + @Valid), aturan bisnis per jenis dan duplikasi kode diperiksa di AsetFactory/AsetService, lalu semua exception dipetakan di satu tempat (GlobalExceptionHandler) ke status HTTP yang tepat (400, 404, 409) dengan format JSON seragam (KesalahanApi).

HASIL

![alt text](<HASIL/Screenshot 2026-12-20 144306.png>) 


![alt text](<HASIL/Screenshot 2026-12-20 144338.png>) 


![alt text](<HASIL/Screenshot 2026-12-20 150157.png>) 


![alt text](<HASIL/Screenshot_20-12-2026_145947.jpeg>) 
