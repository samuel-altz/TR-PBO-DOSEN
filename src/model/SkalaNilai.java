package model;

import java.math.BigDecimal;

/** Tabel: skala_nilai */
public record SkalaNilai(
        String grade,
        BigDecimal bobot,
        BigDecimal nilaiMin,
        BigDecimal nilaiMax
) {
}
