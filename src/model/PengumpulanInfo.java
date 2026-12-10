package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Pengumpulan tugas oleh mahasiswa. */
public record PengumpulanInfo(
        int id,
        String nim,
        String nama,
        LocalDateTime waktuKirim,
        String status,
        String filePath,
        String jawabanTeks,
        BigDecimal nilai,
        String komentar
) {
    public String berkasAtauJawaban() {
        if (filePath != null && !filePath.isBlank()) {
            return filePath;
        }
        return jawabanTeks == null ? "" : jawabanTeks;
    }
}
