package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null || baru.getAset() == null || baru.getMulai() == null || baru.getSelesai() == null) {
            return false;
        }

        // Memeriksa satu per satu peminjaman yang ada di dalam daftar
        for (Peminjaman existing : daftar) {
            if (existing == null || existing.getAset() == null || existing.getMulai() == null || existing.getSelesai() == null) {
                continue;
            }

            // 1. Pengecekan HANYA untuk aset yang sama (berdasarkan kode aset)
            boolean asetSama = existing.getAset().getKode().equals(baru.getAset().getKode());
            if (asetSama) {
                // 2. Logika Overlap Waktu: (MulaiA < SelesaiB) AND (SelesaiA > MulaiB)
                boolean tumpangTindih = baru.getMulai().isBefore(existing.getSelesai()) && 
                                        baru.getSelesai().isAfter(existing.getMulai());
                if (tumpangTindih) {
                    return true; // Ditemukan jadwal yang bentrok
                }
            }
        }
        

        return false;
    }

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai))
                .collect(Collectors.toList());
    }

    /** peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream()
                .collect(Collectors.groupingBy(p -> p.getAset().getKode()));
    }

    /** hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> id.equals(p.getId()));
    }


    /**
     * TODO minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     */
    /* @param baru data peminjaman yang diajukan
     * @throws PeminjamanBentrokException jika waktu peminjaman bentrok untuk aset yang sama
     * @throws KuotaHabisException jika peminjaman laptop melebihi kuota aktif peminjam
     */
    public void ajukan(Peminjaman baru) {
        // 1. Validasi Bentrok Jadwal (Aturan 4)
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }

        // 2. Validasi Kuota Laptop Aktif (Aturan 5: HANYA DISETUJUI atau DIPINJAM)
        if (baru.getAset() instanceof Laptop) {
            String idPeminjam = baru.getPeminjam().id();

            long jumlahAktif = daftar.stream()
                    .filter(p -> p.getAset() instanceof Laptop)
                    .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI 
                              || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();

            if (jumlahAktif >= this.kuotaLaptop) {
                throw new KuotaHabisException(idPeminjam, this.kuotaLaptop);
            }
        }

        // 3. Tambahkan ke daftar jika semua syarat lolos
        daftar.add(baru);
    }
}
    

