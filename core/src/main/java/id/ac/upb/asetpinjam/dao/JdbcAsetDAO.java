package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("Sumber koneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }

        String sql = """
                INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(4, aset.getStatus() != null ? aset.getStatus().name() : StatusAset.TERSEDIA.name());
            ps.setString(5, aset.getKondisi() != null ? aset.getKondisi().name() : Kondisi.BAIK.name());
            isiParameterSubtipe(ps, aset, 3, 6);

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset dengan kode: " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        if (kode == null) {
            throw new IllegalArgumentException("Kode aset tidak boleh null");
        }

        String sql = """
                SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko
                FROM aset
                WHERE kode = ?
                """;

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapBarisKeAset(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode: " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = """
                SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko
                FROM aset
                ORDER BY kode
                """;

        List<Aset> daftarAset = new ArrayList<>();
        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarAset.add(mapBarisKeAset(rs));
            }
            return daftarAset;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat daftar seluruh aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }

        String sql = """
                UPDATE aset
                SET nama = ?, jenis = ?, status = ?, kondisi = ?, kapasitas = ?, spesifikasi = ?, nomor_inventaris = ?, laboratorium = ?, tingkat_risiko = ?
                WHERE kode = ?
                """;

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, aset.getNama());
            ps.setString(3, aset.getStatus() != null ? aset.getStatus().name() : StatusAset.TERSEDIA.name());
            ps.setString(4, aset.getKondisi() != null ? aset.getKondisi().name() : Kondisi.BAIK.name());
            isiParameterSubtipe(ps, aset, 2, 5);
            ps.setString(10, aset.getKode());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset dengan kode: " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            throw new IllegalArgumentException("Kode aset tidak boleh null");
        }

        String sql = "DELETE FROM aset WHERE kode = ?";

        try (Connection conn = sumberKoneksi.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset dengan kode: " + kode, e);
        }
    }

    private void isiParameterSubtipe(PreparedStatement ps, Aset aset, int indeksJenis, int indeksAwalAtribut)
            throws SQLException {
        if (aset instanceof Ruang ruang) {
            ps.setString(indeksJenis, JenisAset.RUANG.name());
            ps.setInt(indeksAwalAtribut, ruang.getKapasitas());
            ps.setNull(indeksAwalAtribut + 1, Types.VARCHAR);
            ps.setNull(indeksAwalAtribut + 2, Types.VARCHAR);
            ps.setNull(indeksAwalAtribut + 3, Types.VARCHAR);
            ps.setNull(indeksAwalAtribut + 4, Types.VARCHAR);
        } else if (aset instanceof Laptop laptop) {
            ps.setString(indeksJenis, JenisAset.LAPTOP.name());
            ps.setNull(indeksAwalAtribut, Types.INTEGER);
            ps.setString(indeksAwalAtribut + 1, laptop.getSpesifikasi());
            ps.setString(indeksAwalAtribut + 2, laptop.getNomorInventaris());
            ps.setNull(indeksAwalAtribut + 3, Types.VARCHAR);
            ps.setNull(indeksAwalAtribut + 4, Types.VARCHAR);
        } else if (aset instanceof AlatLab alatLab) {
            ps.setString(indeksJenis, JenisAset.ALAT_LAB.name());
            ps.setNull(indeksAwalAtribut, Types.INTEGER);
            ps.setNull(indeksAwalAtribut + 1, Types.VARCHAR);
            ps.setNull(indeksAwalAtribut + 2, Types.VARCHAR);
            ps.setString(indeksAwalAtribut + 3, alatLab.getLaboratorium());
            ps.setString(indeksAwalAtribut + 4, alatLab.getTingkatRisiko().name());
        } else {
            throw new IllegalArgumentException("Subtipe aset tidak dikenali: " + aset.getClass().getName());
        }
    }

    private Aset mapBarisKeAset(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));

        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(
                    jenis,
                    kode,
                    nama,
                    String.valueOf(rs.getInt("kapasitas"))
            );
            case LAPTOP -> AsetFactory.buat(
                    jenis,
                    kode,
                    nama,
                    rs.getString("spesifikasi"),
                    rs.getString("nomor_inventaris")
            );
            case ALAT_LAB -> AsetFactory.buat(
                    jenis,
                    kode,
                    nama,
                    rs.getString("laboratorium"),
                    rs.getString("tingkat_risiko")
            );
        };

        String status = rs.getString("status");
        if (status != null) {
            aset.setStatus(StatusAset.valueOf(status));
        }

        String kondisi = rs.getString("kondisi");
        if (kondisi != null) {
            aset.setKondisi(Kondisi.valueOf(kondisi));
        }

        return aset;
    }
}