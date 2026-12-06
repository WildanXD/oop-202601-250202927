package id.ac.upb.asetpinjam.model;

import java.time.LocalDateTime;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;

/**
 * Satu pengajuan peminjaman aset oleh seorang peminjam pada rentang waktu tertentu.
 * Konstruktor dan getter DISEDIAKAN dosen. Anda mengerjakan ubahStatus (minggu 9).
 */
public class Peminjaman {

    private final String id;
    private final Peminjam peminjam;
    private final Aset aset;
    private final LocalDateTime mulai;
    private final LocalDateTime selesai;
    private StatusPeminjaman status = StatusPeminjaman.DIAJUKAN;

    public Peminjaman(String id, Peminjam peminjam, Aset aset, LocalDateTime mulai, LocalDateTime selesai) {
        if (id == null || id.isBlank() || peminjam == null || aset == null || mulai == null || selesai == null) {
            throw new IllegalArgumentException("semua data peminjaman wajib diisi");
        }
        if (!selesai.isAfter(mulai)) {
            throw new IllegalArgumentException("waktu selesai harus setelah waktu mulai");
        }
        this.id = id;
        this.peminjam = peminjam;
        this.aset = aset;
        this.mulai = mulai;
        this.selesai = selesai;
    }

    public String getId() {
        return id;
    }

    public Peminjam getPeminjam() {
        return peminjam;
    }

    public Aset getAset() {
        return aset;
    }

    public LocalDateTime getMulai() {
        return mulai;
    }

    public LocalDateTime getSelesai() {
        return selesai;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    /** Dipakai DAO saat memuat data dari database. Tidak memvalidasi perpindahan. */
    public void setStatusDariPenyimpanan(StatusPeminjaman status) {
        this.status = status;
    }

    /**
     * TODO minggu 9: pindahkan ke status baru hanya jika perpindahan sah menurut
     * docs/aturan-bisnis.md. Jika tidak sah, lempar StatusTidakSahException (dengan pesan jelas).
     */
    /**
     * Memperbarui status peminjaman berdasarkan aturan transisi status bisnis.
     * 
     * @param statusBaru status yang dituju
     * @throws StatusTidakSahException jika perpindahan status dari status saat ini ke statusBaru tidak valid
     */
    public void ubahStatus(StatusPeminjaman statusBaru) {
        if (!isTransisiValid(this.status, statusBaru)) {
            throw new StatusTidakSahException(this.status, statusBaru);
        }
        this.status = statusBaru;
    }

    private boolean isTransisiValid(StatusPeminjaman asal, StatusPeminjaman tujuan) {
        if (asal == tujuan) return true;

        return switch (asal) {
            case DIAJUKAN  -> tujuan == StatusPeminjaman.DISETUJUI 
                           || tujuan == StatusPeminjaman.DITOLAK;
            case DISETUJUI -> tujuan == StatusPeminjaman.DIPINJAM 
                           || tujuan == StatusPeminjaman.DIBATALKAN;
            case DIPINJAM  -> tujuan == StatusPeminjaman.DIKEMBALIKAN 
                           || tujuan == StatusPeminjaman.TERLAMBAT;
            case TERLAMBAT -> tujuan == StatusPeminjaman.DIKEMBALIKAN;
            default        -> false; 
        };
    }
}