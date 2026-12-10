package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Tabel: pertemuan */
public record Pertemuan(
        int id,
        int kelasId,
        int pertemuanKe,
        LocalDate tanggal,
        String materi,
        String statusAbsen,
        LocalDateTime waktuBuka,
        LocalDateTime waktuTutup
) {
}
