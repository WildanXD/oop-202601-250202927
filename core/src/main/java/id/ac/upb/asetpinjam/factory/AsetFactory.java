package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut aset tidak boleh null");
        }

        return switch (jenis) {
            case RUANG -> {
                if (atribut.length != 1 || atribut[0] == null) {
                    throw new IllegalArgumentException("RUANG membutuhkan tepat 1 atribut: kapasitas");
                }
                int kapasitas;
                try {
                    kapasitas = Integer.parseInt(atribut[0].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Kapasitas ruang harus berupa angka valid: " + atribut[0], e);
                }
                yield new Ruang(kode, nama, kapasitas);
            }
            case LAPTOP -> {
                if (atribut.length != 2) {
                    throw new IllegalArgumentException("LAPTOP membutuhkan tepat 2 atribut: spesifikasi, nomor inventaris");
                }
                yield new Laptop(kode, nama, atribut[0], atribut[1]);
            }
            case ALAT_LAB -> {
                if (atribut.length != 2 || atribut[0] == null || atribut[1] == null) {
                    throw new IllegalArgumentException("ALAT_LAB membutuhkan tepat 2 atribut: laboratorium, tingkat risiko");
                }
                TingkatRisiko risiko;
                try {
                    risiko = TingkatRisiko.valueOf(atribut[1].trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Tingkat risiko tidak valid: " + atribut[1], e);
                }
                yield new AlatLab(kode, nama, atribut[0], risiko);
            }
        };
    };
}
