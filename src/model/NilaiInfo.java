package model;

import java.math.BigDecimal;

/** Nilai akhir mahasiswa pada satu kelas. */
public record NilaiInfo(
        int nilaiId,
        int mahasiswaId,
        String nim,
        String nama,
        BigDecimal nilaiAngka,
        String grade,
        String status
) {
    public boolean terkunci() {
        return "terkunci".equals(status);
    }
}
