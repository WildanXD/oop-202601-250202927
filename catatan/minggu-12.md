# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
- membuat code pada `api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetController.java` dan `AsetService.java`.
- menjalankan mvn -pl core install -DskipTests dan mvn -pl api spring-boot:run
- Membuat endpoint REST.
- menguji dengan swegger dan postman

## Keputusan 
- Cara memetakan `AsetRequest` ke atribut `AsetFactory` (kelola atribut yang null).
```text
AsetRequest dirancang sebagai Data Transfer Object (DTO) tunggal yang menampung seluruh atribut dari semua jenis aset (RUANG, LAPTOP, dan ALAT_LAB). Saat permintaan JSON dari klien dibaca, field yang tidak relevan dengan jenis aset yang dipilih otomatis bernilai null. Di dalam AsetService, ekspresi switch berdasarkan jenis aset digunakan untuk menyusun atribut-atribut tersebut ke dalam array String sesuai urutan parameter metode AsetFactory.buat pada modul core, yakni kapasitas untuk RUANG, spesifikasi serta nomor inventaris untuk LAPTOP, dan laboratorium serta tingkat risiko untuk ALAT_LAB.

Untuk memastikan atribut yang bernilai null tidak memicu NullPointerException (HTTP 500) maupun kesalahan konversi tipe data, diterapkan tiga mekanisme penanganan:

- Pengecekan awal jenis aset sebelum blok switch: Nilai permintaan dan jenis aset diperiksa terlebih dahulu agar tidak bernilai null sebelum dievaluasi oleh switch. Jika kosong, sistem langsung melempar IllegalArgumentException sehingga dipetakan menjadi HTTP 400, bukan NullPointerException bawaan Java.

- Konversi aman tipe numerik ke teks: Pada jenis RUANG, atribut kapasitas bertipe Integer dikonversi menggunakan Objects.toString dengan nilai cadangan null. Cara ini mempertahankan nilai null asli apabila kapasitas tidak diisi, sehingga terhindar dari NullPointerException saat pemanggilan metode .toString() maupun terbentuknya teks literal "null" yang memicu gagal parsing angka.

- Penyusunan array secara langsung: Array argumen untuk parameter varargs dibentuk langsung menggunakan inisialisasi array Java alih-alih List.of, karena array mengizinkan elemen bernilai null tanpa memicu eksepsi.

Dengan meneruskan nilai null secara aman ke dalam array atribut, pemeriksaan kelengkapan data wajib untuk masing-masing jenis aset tetap terpusat di dalam AsetFactory pada modul core. Apabila terdapat atribut wajib yang kosong atau tidak sesuai, AsetFactory akan melempar IllegalArgumentException yang kemudian ditangkap oleh GlobalExceptionHandler dan dikembalikan kepada klien sebagai respons JSON KesalahanApi berstatus 400 Bad Request.
```
## Kendala
-

## Penggunaan AI
- Alat yang dipakai: Gemini Plus
- Bagian yang dibantu AI: Semua code pada `api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetController.java` dan `AsetService.java`. 
- Prompt utama: 
```text
Bantu lengkapi implementasi REST API Minggu 12 pada modul api (AsetService, AsetController, dan GlobalExceptionHandler) berdasarkan kerangka kode dosen (InMemoryAsetRepository, KesalahanApi) dengan mengikuti pedoman berikut:

- POST /api/aset -> 201 dan isi aset; GET /api/aset -> daftar aset; GET /api/aset/{kode} -> 200 atau 404; DELETE /api/aset/{kode} -> 204 atau 404.

- ontroller tidak berisi logika bisnis, pembuatan objek aset lewat AsetFactory dari modul core.

- Format JSON respons berisi: kode, nama, jenis, status, kondisi.

- Penyimpanan menggunakan InMemoryAsetRepository.
```
- Yang saya ubah atau tolak dari saran AI, dan alasannya: beberapa code yang tidak mengikuti aturan pasti dan code yang menyebabkan error.
- Satu hal yang saya pahami lebih baik sekarang: penggunaan API dan Spring Boot

### HASIL

![alt text](<HASIL/Screenshot 2026-12-15 133240.png>)

![alt text](<HASIL/Screenshot 2026-12-15 134252.png>) 

![alt text](<HASIL/Screenshot 2026-12-15 135903.png>) 