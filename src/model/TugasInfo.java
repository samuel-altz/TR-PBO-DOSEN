package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Data tugas beserta jumlah pengumpulan. */
public record TugasInfo(
        int id,
        int kelasId,
        String judul,
        String deskripsi,
        LocalDateTime deadline,
        BigDecimal bobot,
        String tipePengumpulan,
        String formatFile,
        Integer maxSizeMb,
        int terkumpul
) {
}
