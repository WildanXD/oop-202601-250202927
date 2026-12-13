# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
- Menyalin `.env.example` ke `.env` dan mengisi `DB_PASSWORD` lalu melakukan `docker compose up -d`.
- Melakukan set variabel lingkungan `DB_URL`, `DB_USER`, `DB_PASSWORD` di terminal.
- Mengisi code pada - `core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcAsetDAO.java` dan `JdbcPeminjamanDAO.java`.
- Melakukan test dengan 
```bash
mvn -pl core test -Dtest=Minggu11DaoTest 
.\scripts\uji.ps1 -Minggu 11
```

## A-08: pemetaan hierarki aset ke satu tabel relasional
- Pertanyaan: Bagaimana memetakan hierarki kelas `Aset` (`Ruang`, `Laptop`, `AlatLab`) ke tabel relasional PostgreSQL?
- Keputusan: Menggunakan pola *Single Table Inheritance* pada satu tabel `aset` (`sql/schema.sql` bawaan tanpa menambah kolom/tabel baru) dengan kolom `jenis` (`RUANG`, `LAPTOP`, `ALAT_LAB`) sebagai diskriminator dan `NULL` untuk atribut subkelas lain.
- Alasan: Jumlah subkelas dan atribut tambahannya terbatas sehingga satu tabel menghindari `JOIN` saat memuat daftar aset, sementara kelengkapan atribut per jenis dijaga oleh konstruktor model dan `AsetFactory`.
- Dampak ke kode: `JdbcAsetDAO.simpan` dan `perbarui` memeriksa tipe konkret dengan `instanceof` lalu mengisi `ps.setNull(...)` untuk kolom subkelas lain; `cariByKode` dan `semua` merekonstruksi objek lewat `AsetFactory.buat(...)` lalu memulihkan `setStatus` dan `setKondisi`.
- Tes yang membuktikan: `Minggu11DaoTest#simpanLaluCariRuang`, `Minggu11DaoTest#simpanLaluCariLaptop`, `Minggu11DaoTest#semuaMengembalikanSemuaAset`, dan `Minggu11DaoTest#perbaruiMengubahNamaStatusDanKondisi`.

## Kendala
Lumayan kesulitan memahami instruksi yang diberikan

## Penggunaan AI
- Alat yang dipakai: Gemini 
- Bagian yang dibantu AI: Semua code pada `core/src/main/java/id/ac/upb/asetpinjam/dao/JdbcAsetDAO.java` dan `JdbcPeminjamanDAO.java`.
- Prompt utama: 
```text
Saya sedang mengerjakan lapisan akses data JDBC dengan PostgreSQL untuk proyek Java Maven `asetpinjam-core` dan ingin melengkapi implementasi `JdbcAsetDAO` serta `JdbcPeminjamanDAO`.

Beberapa pendekatan desain yang ingin saya terapkan pada kedua kelas DAO tersebut:
- Semua operasi SQL menggunakan `PreparedStatement` dan `try-with-resources`, lalu setiap `SQLException` dibungkus menjadi `DataAksesException`.
- Pada `JdbcAsetDAO`, satu tabel `aset` dipakai untuk menyimpan `Ruang`, `Laptop`, dan `AlatLab`, sedangkan kolom atribut milik subtipe lain diisi `NULL`. Saat membaca data dari `ResultSet`, objeknya dibangun lewat `AsetFactory.buat` lalu nilai `status` dan `kondisi`-nya dipulihkan menggunakan `setStatus` dan `setKondisi`.
- Pada `JdbcPeminjamanDAO`, metode `simpan` mengonversi `LocalDateTime` ke `Timestamp.valueOf` dan memastikan baris di tabel `peminjam` sudah tersedia sebelum menyimpan ke `peminjaman` agar tidak melanggar foreign key. Saat `cariById`, objek `Aset` dimuat lewat `asetDao.cariByKode`, `Peminjam` diambil dari tabel `peminjam`, dan statusnya dipulihkan menggunakan `setStatusDariPenyimpanan` supaya tidak terbentur validasi transisi status bisnis.

Berikut skema tabel PostgreSQL dari file `sql/schema.sql` yang saya gunakan:

CREATE TABLE IF NOT EXISTS aset (
    kode              VARCHAR(30) PRIMARY KEY,
    nama              VARCHAR(100) NOT NULL,
    jenis             VARCHAR(20)  NOT NULL CHECK (jenis IN ('RUANG', 'LAPTOP', 'ALAT_LAB')),
    status            VARCHAR(20)  NOT NULL DEFAULT 'TERSEDIA',
    kondisi           VARCHAR(20)  NOT NULL DEFAULT 'BAIK',
    kapasitas         INTEGER,
    spesifikasi       VARCHAR(200),
    nomor_inventaris  VARCHAR(50),
    laboratorium      VARCHAR(100),
    tingkat_risiko    VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS peminjam (
    id    VARCHAR(30) PRIMARY KEY,
    nama  VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS peminjaman (
    id           VARCHAR(40) PRIMARY KEY,
    peminjam_id  VARCHAR(30) NOT NULL REFERENCES peminjam (id),
    aset_kode    VARCHAR(30) NOT NULL REFERENCES aset (kode),
    mulai        TIMESTAMP   NOT NULL,
    selesai      TIMESTAMP   NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'DIAJUKAN',
    CHECK (selesai > mulai)
);
```
- Yang saya ubah atau tolak dari saran AI, dan alasannya: output dari prompt pertama untuk code dari`JdbcPeminjamanDAO.java` karna code tidak memakai `p.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(...))`
- Satu hal yang saya pahami lebih baik sekarang: 
1. Alur Docker, PostgreSQL, dan tes Maven: "Satu hal yang saya pahami lebih baik sekarang: PostgreSQL di Docker berjalan terpisah dari service database lokal Windows sebagai penyimpanan permanen di port 5432, dan tes integrasi Maven baru bisa terhubung setelah variabel koneksi dari .env dimuat ke sesi terminal yang sama."

2. Keamanan dan pengelolaan koneksi JDBC: "Satu hal yang saya pahami lebih baik sekarang: penggunaan PreparedStatement dengan placeholder ? menjaga kueri tetap aman dari SQL injection, sementara try-with-resources dan pembungkusan ke DataAksesException memastikan koneksi database selalu tertutup rapi meski terjadi error SQL."

3. Pemetaan hierarki objek ke tabel: "Satu hal yang saya pahami lebih baik sekarang: beberapa subkelas aset (Ruang, Laptop, AlatLab) dapat dipetakan ke satu tabel relasional menggunakan kolom diskriminator jenis, lalu dibentuk kembali menjadi objek utuh melalui AsetFactory beserta pemulihan status dan kondisinya."

## HASIL

![alt text](<HASIL/Screenshot 2026-12-13 114140.png>) 

![alt text](<HASIL/Screenshot 2026-12-13 114230.png>) 
