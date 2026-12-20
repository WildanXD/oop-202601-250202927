package id.ac.upb.asetpinjam.api.common;

import java.util.List;

/**
 * Pembungkus generik untuk data berhalaman (pagination) yang type-safe
 * dan dapat dipakai ulang untuk berbagai tipe DTO.
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public static <T> Halaman<T> dari(List<T> semua, int halaman, int ukuran) {
        if (halaman < 0 || ukuran <= 0) {
            throw new IllegalArgumentException("Halaman harus >= 0 dan ukuran harus > 0");
        }
        int total = semua.size();
        long awalLong = Math.min((long) halaman * ukuran, total);
        int awal = (int) awalLong;
        int akhir = (int) Math.min(awalLong + ukuran, total);
        return new Halaman<>(List.copyOf(semua.subList(awal, akhir)), halaman, ukuran, total);
    }
}
