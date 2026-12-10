package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Tabel: tugas */
public record Tugas(
        int id,
        int kelasId,
        String judul,
        String deskripsi,
        LocalDateTime deadline,
        BigDecimal bobot,
        String tipePengumpulan,
        String formatFile,
        Integer maxSizeMb,
        LocalDateTime createdAt
) {
}
