package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        if (sumberKoneksi == null || asetDao == null) {
            throw new IllegalArgumentException("Sumber koneksi dan AsetDAO tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }

        String sqlPeminjam = """
                INSERT INTO peminjam (id, nama)
                VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE SET nama = EXCLUDED.nama
                """;

        String sqlPeminjaman = """
                INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = sumberKoneksi.get()) {
            try (PreparedStatement psPeminjam = conn.prepareStatement(sqlPeminjam)) {
                psPeminjam.setString(1, peminjaman.getPeminjam().id());
                psPeminjam.setString(2, peminjaman.getPeminjam().nama());
                psPeminjam.executeUpdate();
            }

            try (PreparedStatement psPeminjaman = conn.prepareStatement(sqlPeminjaman)) {
                psPeminjaman.setString(1, peminjaman.getId());
                psPeminjaman.setString(2, peminjaman.getPeminjam().id());
                psPeminjaman.setString(3, peminjaman.getAset().getKode());
                psPeminjaman.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
                psPeminjaman.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
                psPeminjaman.setString(6, peminjaman.getStatus().name());
                psPeminjaman.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman dengan ID: " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        if (id == null) {
            throw new IllegalArgumentException("ID peminjaman tidak boleh null");
        }

        String sql = """
                SELECT p.id, p.peminjam_id, m.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status
                FROM peminjaman p
                JOIN peminjam m ON p.peminjam_id = m.id
                WHERE p.id = ?
                """;

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                String peminjamId = rs.getString("peminjam_id");
                String peminjamNama = rs.getString("peminjam_nama");
                String asetKode = rs.getString("aset_kode");
                LocalDateTime mulai = rs.getTimestamp("mulai").toLocalDateTime();
                LocalDateTime selesai = rs.getTimestamp("selesai").toLocalDateTime();
                StatusPeminjaman status = StatusPeminjaman.valueOf(rs.getString("status"));

                Aset aset = asetDao.cariByKode(asetKode)
                        .orElseThrow(() -> new DataAksesException("Aset tidak ditemukan untuk kode: " + asetKode, null));

                Peminjam peminjam = new Peminjam(peminjamId, peminjamNama);
                Peminjaman peminjaman = new Peminjaman(id, peminjam, aset, mulai, selesai);
                peminjaman.setStatusDariPenyimpanan(status);

                return Optional.of(peminjaman);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman dengan ID: " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (id == null || status == null) {
            throw new IllegalArgumentException("ID dan status peminjaman tidak boleh null");
        }

        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman dengan ID: " + id, e);
        }
    }
}