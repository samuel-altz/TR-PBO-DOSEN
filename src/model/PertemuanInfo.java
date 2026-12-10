package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Satu pertemuan pada halaman Pertemuan & Absen. */
public record PertemuanInfo(
        int id,
        int kelasId,
        int pertemuanKe,
        LocalDate tanggal,
        String materi,
        String statusAbsen,
        LocalDateTime waktuBuka,
        LocalDateTime waktuTutup
) {
    public String label() {
        return "Pertemuan " + pertemuanKe + " - " + tanggal;
    }
}
