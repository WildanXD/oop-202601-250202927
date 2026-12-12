package id.ac.upb.asetpinjam.mahasiswa;

import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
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

    // =========================================================================
    // CONTOH BAWAAN & TES MINGGU 7 (Asumsi Jadwal & Bentrok)
    // =========================================================================

    @Test
    @Tag("week7")
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");

        LocalDateTime t09 = LocalDateTime.of(2026, 11, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 11, 1, 11, 0);
        LocalDateTime t13 = LocalDateTime.of(2026, 11, 1, 13, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);
        jadwal.tambah(p1);

        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop, t11, t13);

        assertThat(jadwal.bentrok(p2))
                .as("Peminjaman 11:00-13:00 tidak boleh bentrok dengan 09:00-11:00 pada aset yang sama")
                .isFalse();
    }

    @Test
    @Tag("week7")
    void bentrokHanyaUntukAsetYangSama() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);

        Aset laptop1 = new Laptop("L01", "ThinkPad", "i7", "INV-001");
        Aset laptop2 = new Laptop("L02", "Dell", "i5", "INV-002");
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");

        LocalDateTime t09 = LocalDateTime.of(2026, 11, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 11, 1, 11, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop1, t09, t11);
        jadwal.tambah(p1);

        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop2, t09, t11);

        assertThat(jadwal.bentrok(p2)).isFalse();
    }

    // =========================================================================
    // TES MINGGU 9 (Domain Exception & Invarian State)
    // =========================================================================

    @Test
    @Tag("week9")
    void ubahStatusIlegalMelemparStatusTidakSahExceptionDanStatusTidakBerubah() {
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p = new Peminjaman("P01", peminjam, laptop, t09, t11);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIKEMBALIKAN");

        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    @Tag("week9")
    void ajukanBentrokMelemparPeminjamanBentrokExceptionDanJadwalTetap() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);
        jadwal.tambah(p1);

        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop, t09.plusHours(1), t11.plusHours(1));

        assertThatThrownBy(() -> jadwal.ajukan(p2))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("L01");

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    @Tag("week9")
    void ajukanKuotaHabisMelemparKuotaHabisExceptionDanJadwalTetap() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop1 = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");
        Aset laptop2 = new Laptop("L02", "Dell Latitude", "i5 8GB", "INV-002");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);
        LocalDateTime t13 = LocalDateTime.of(2026, 12, 1, 13, 0);
        LocalDateTime t15 = LocalDateTime.of(2026, 12, 1, 15, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop1, t09, t11);
        p1.ubahStatus(StatusPeminjaman.DISETUJUI);
        jadwal.tambah(p1);

        Peminjaman p2 = new Peminjaman("P02", peminjam, laptop2, t13, t15);

        assertThatThrownBy(() -> jadwal.ajukan(p2))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("250202927")
                .hasMessageContaining("1");

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    @Tag("week9")
    void ajukanBerhasilSaatSemuaSyaratLolos() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjam peminjam = new Peminjam("250202927", "Mahasiswa Test");
        Aset laptop = new Laptop("L01", "ThinkPad", "i7 16GB", "INV-001");

        LocalDateTime t09 = LocalDateTime.of(2026, 12, 1, 9, 0);
        LocalDateTime t11 = LocalDateTime.of(2026, 12, 1, 11, 0);

        Peminjaman p1 = new Peminjaman("P01", peminjam, laptop, t09, t11);

        jadwal.ajukan(p1);

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }
// =========================================================================
    // TES MINGGU 10 (Factory & Strategy)
    // =========================================================================

    @Test
    @Tag("week10")
    void factoryMembuatRuangDenganKapasitasValid() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R01", "Lab Komputer 1", "40");

        assertThat(ruang).isInstanceOf(Ruang.class);
        assertThat(ruang.getKode()).isEqualTo("R01");
        assertThat(((Ruang) ruang).getKapasitas()).isEqualTo(40);
    }

    @Test
    @Tag("week10")
    void factoryMembuatLaptopDenganAtributValid() {
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L03", "MacBook Air", "M2 16GB", "INV-003");

        assertThat(laptop).isInstanceOf(Laptop.class);
        assertThat(laptop.getNama()).isEqualTo("MacBook Air");
    }

    @Test
    @Tag("week10")
    void factoryMembuatAlatLabDenganAtributValid() {
        TingkatRisiko risikoSample = TingkatRisiko.values()[0];
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "AL01", "Oscilloscope", "Lab Elektronika", risikoSample.name());

        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(risikoSample);
    }

    @Test
    @Tag("week10")
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X01", "Aset Null", "10"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("week10")
    void factoryMenolakJumlahAtributSalahDanAngkaTidakValid() {
        // LAPTOP butuh 2 atribut, tetapi hanya diberi 1
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L04", "ThinkPad", "i5"))
                .isInstanceOf(IllegalArgumentException.class);

        // RUANG butuh kapasitas angka, tetapi diberi teks
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R02", "Aula", "bukan-angka"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("week10")
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @Tag("week10")
    void layananDendaMenghitungSesuaiStrategiYangDisuntikkan() {
        AturanDenda tarifFlat = (aset, hariTerlambat) -> hariTerlambat * 5_000L;
        LayananDenda layanan = new LayananDenda(tarifFlat);
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L05", "Asus", "i7", "INV-005");

        assertThat(layanan.hitung(laptop, 3)).isEqualTo(15_000L);
    }

    @Test
    @Tag("week10")
    void layananDendaBisaDigantiStrategiBerbedaTanpaUbahKelas() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R03", "Ruang Rapat", "25");

        LayananDenda layananBebasDenda = new LayananDenda((aset, hari) -> 0L);
        LayananDenda layananTarifTinggi = new LayananDenda((aset, hari) -> hari * 20_000L);

        assertThat(layananBebasDenda.hitung(ruang, 4)).isZero();
        assertThat(layananTarifTinggi.hitung(ruang, 4)).isEqualTo(80_000L);
    }
}