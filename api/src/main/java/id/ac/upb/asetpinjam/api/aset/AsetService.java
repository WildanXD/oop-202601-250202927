package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null || permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }

        String[] atribut = switch (permintaan.jenis()) {
            case RUANG -> new String[] {
                permintaan.kapasitas() != null ? String.valueOf(permintaan.kapasitas()) : null
            };
            case LAPTOP -> new String[] {
                permintaan.spesifikasi(),
                permintaan.nomorInventaris()
            };
            case ALAT_LAB -> new String[] {
                permintaan.laboratorium(),
                permintaan.tingkatRisiko()
            };
        };

        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut);

        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }

        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }
}
