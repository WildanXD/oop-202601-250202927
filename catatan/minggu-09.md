# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
- Pesan Kesalahan Spesifik (Domain Exception): Menolak transaksi ilegal (bentrok, kuota habis, status salah) secara halus tanpa membuat aplikasi crash.
- Alur Status Tertib: Memastikan alur perpindahan status (DIAJUKAN $\rightarrow$ DISETUJUI $\rightarrow$ DIPINJAM $\rightarrow$ DIKEMBALIKAN) tidak dapat dilompati. Jika gagal, status awal tidak akan berubah.
- Kuota Laptop Adil: Membatasi jatah peminjaman laptop aktif per peminjam (hanya menghitung status DISETUJUI dan DIPINJAM).
- Jadwal Bebas Bentrok: Mencegah dua peminjaman aset yang sama pada jam bersamaan, kecuali jika transaksi sebelumnya sudah DITOLAK, DIBATALKAN, atau DIKEMBALIKAN.

## Keputusan desain
## Pengaruh Status Peminjaman terhadap Hitungan Kuota dan Slot Jadwal Aset
- Pertanyaan: Apakah DIAJUKAN dihitung dalam kuota? 
- Pertanyaan: Apakah DITOLAK/DIBATALKAN masih menempati jadwal?
- Keputusan: DIAJUKAN Tidak Dihitung dalam Kuota Laptop 
- Keputusan: Status DITOLAK & DIBATALKAN Tidak Menempati Jadwal
- Alasan: Kuota laptop hanya menghitung transaksi aktif milik peminjam yang sama dengan status DISETUJUI atau DIPINJAM. Status DIAJUKAN belum diverifikasi sehingga diabaikan dalam perhitungan kuota.
- Alasan: Peminjaman dengan status DITOLAK maupun DIBATALKAN dikecualikan dari pemeriksaan bentrok(). Slot waktu transaksi tersebut otomatis bebas kembali untuk digunakan oleh peminjam lain.
- Tes yang membuktikan: BatasBentrokTest.java

## Kendala
--

## Penggunaan AI
- Alat yang dipakai: Gemini plus
- Bagian yang dibantu AI: semua code yang ada di minggu 09
- Prompt utama: jelaskan mengenai exeption handling secara rinci dan mudah dipahami lalu bantu mengisi code pada folder berikut
`core/src/main/java/id/ac/upb/asetpinjam/exception/PeminjamanBentrokException.java`, `KuotaHabisException.java`, `StatusTidakSahException.java`: ubah konstruktor agar pesan jelas.
`core/src/main/java/id/ac/upb/asetpinjam/model/Peminjaman.java`: `ubahStatus`.
`core/src/main/java/id/ac/upb/asetpinjam/jadwal/JadwalPeminjaman.java`: `ajukan`.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: output awal awal yang masih menggunakan RunTime contoh: 
```bash
public class StatusTidakSahException extends RuntimeException {
    public StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan) {
        super("Perpindahan status dari " + asal + " ke " + tujuan + " tidak sah.");
```
menjadi output 
```bash
public class StatusTidakSahException extends AsetPinjamException {
    public StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan) {
        super("Perpindahan status dari " + asal + " ke " + tujuan + " tidak sah.");
```
- Satu hal yang saya pahami lebih baik sekarang: 
```text
Domain Exception Design: Merancang hirarki exception kustom berstandar OOP (extends AsetPinjamException) yang secara spesifik membawa data konteks (ID peminjam, kode aset, status asal dan tujuan).

Exception Safety & Invariansi Objek: Menerapkan validasi ketat sebelum mengubah nilai variabel (this.status), sehingga jika terjadi kegagalan, data awal objek di memori tidak rusak atau korup.

Pemodelan Aturan Bisnis (State Machine): Mengunci alur transisi status yang sah dan memisahkan penanganan status aktif vs non-aktif (DITOLAK/DIBATALKAN) pada logika kuota dan bentrok jadwal.
```