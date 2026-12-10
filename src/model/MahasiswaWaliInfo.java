package model;

import java.time.LocalDateTime;

/** Satu baris KST mahasiswa wali pada halaman Perwalian. */
public record MahasiswaWaliInfo(
        int kstId,
        int mahasiswaId,
        String nim,
        String nama,
        int angkatan,
        int totalSks,
        int batasSks,
        String statusPerwalian,
        String statusSemester,
        String catatanWali,
        LocalDateTime tglDisetujui
) {
    public String statusSemesterLabel() {
        return switch (statusSemester == null ? "" : statusSemester) {
            case "belum_reg_ulang" -> "Belum Reg Ulang";
            case "sudah_reg_ulang" -> "Sudah Reg Ulang";
            case "perwalian_disetujui" -> "Perwalian Disetujui";
            case "rmk_selesai" -> "RMK Selesai";
            default -> statusSemester == null ? "-" : statusSemester;
        };
    }
}
