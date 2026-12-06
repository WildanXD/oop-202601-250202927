package id.ac.upb.asetpinjam.mahasiswa;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * FOLDER INI MILIK ANDA. Tulis tes Anda sendiri di sini (minggu 7 dan seterusnya).
 *
 * <p>Tes dosen sengaja tidak menentukan: apakah peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama
 * bentrok? Putuskan, catat alasannya di docs/asumsi.md, lalu tuliskan tesnya di sini.
 * Hapus @Disabled setelah Anda mengisinya.
 *
 * <p>Syarat minggu 10: folder ini memuat minimal 8 tes (tidak termasuk contoh bawaan ini).
 */
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        // 1. Inisialisasi jadwal (kuota laptop = 2)
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");

        // 2. Buat dua peminjaman pada aset yang sama
        
        LocalDateTime t09 = LocalDateTime.of(2026, 11, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 11, 1, 11, 0);
        LocalDateTime t13 = LocalDateTime.of(2026, 11, 1, 13, 0);

        // Peminjaman 1: 09:00 - 11:00
        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);
        jadwal.tambah(p1);

        // Peminjaman 2: 11:00 - 13:00 (Selesai P1 persis sama dengan Mulai P2)
        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop, t11, t13);

        // 3. Verifikasi dengan assertThat: Hasil yang diputuskan adalah TIDAK bentrok (isFalse)
        assertThat(jadwal.bentrok(p2))
                .as("Peminjaman 11:00-13:00 tidak boleh bentrok dengan 09:00-11:00 pada aset yang sama")
                .isFalse();
    }

    @Test
    void bentrokHanyaUntukAsetYangSama() {
    JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
    
    // Buat 2 unit aset yang berbeda (kode L01 dan L02)
    Aset laptop1 = new Laptop("L01", "ThinkPad", "i7", "INV-001");
    Aset laptop2 = new Laptop("L02", "Dell", "i5", "INV-002");
    Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");

    LocalDateTime t09 = LocalDateTime.of(2026, 11, 1, 9, 0);
    LocalDateTime t11 = LocalDateTime.of(2026, 11, 1, 11, 0);

    // 1. Laptop1 dipinjam jam 09:00 - 11:00
    Peminjaman p1 = new Peminjaman("P01", peminjam, laptop1, t09, t11);
    jadwal.tambah(p1);

    // 2. Laptop2 dipinjam di JAM YANG SAMA PERSIS (09:00 - 11:00)
    Peminjaman p2 = new Peminjaman("P02", peminjam, laptop2, t09, t11);

    // 3. Pembuktian
    assertThat(jadwal.bentrok(p2)).isFalse();

}
    @Test
    void ubahStatusIlegalMelemparStatusTidakSahExceptionDanStatusTidakBerubah() {
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p = new Peminjaman("P01", peminjam, laptop, t09, t11);

        // 1. Transisi ilegal: DIAJUKAN -> DIKEMBALIKAN
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIKEMBALIKAN");

        // 2. Verifikasi invarian: Status harus TETAP DIAJUKAN (tidak berubah)
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void ajukanBentrokMelemparPeminjamanBentrokExceptionDanJadwalTetap() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);
        jadwal.tambah(p1);

        // Peminjaman 2: Tumpang tindih pada aset L01 (10:00 - 12:00)
        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop, t09.plusHours(1), t11.plusHours(1));

        // 1. Verifikasi Exception & Pesan memuat kode aset (L01)
        assertThatThrownBy(() -> jadwal.ajukan(p2))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("L01");

        // 2. Verifikasi invarian: Daftar jadwal tidak bertambah (tetap 1)
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void ajukanKuotaHabisMelemparKuotaHabisExceptionDanJadwalTetap() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1); // Kuota maksimal 1 laptop
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop1 = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        Aset laptop2 = new Laptop("L02", "Dell Latitude", "i5 8GB", "INV-002");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);
        LocalDateTime t13 = LocalDateTime.of(2026, 12, 1, 13, 0);
        LocalDateTime t15 = LocalDateTime.of(2026, 12, 1, 15, 0);

        // Peminjaman 1: Laptop1 berstatus DISETUJUI (mengurangi kuota)
        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop1, t09, t11);
        p1.ubahStatus(StatusPeminjaman.DISETUJUI);
        jadwal.tambah(p1);

        // Peminjaman 2: Mencoba ajukan Laptop2 pada jam terpisah (kuota habis)
        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop2, t13, t15);

        // 1. Verifikasi Exception & Pesan memuat ID peminjam dan angka kuota (1)
        assertThatThrownBy(() -> jadwal.ajukan(p2))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("250202927")
                .hasMessageContaining("1");

        // 2. Verifikasi invarian: Daftar jadwal tidak bertambah
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void ajukanBerhasilSaatSemuaSyaratLolos() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);

        // Pengajuan valid harus berhasil tanpa melempar exception
        jadwal.ajukan(p1);

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }
}

    