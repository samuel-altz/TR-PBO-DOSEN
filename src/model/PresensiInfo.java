package model;

import java.time.LocalDateTime;

/** Satu baris presensi mahasiswa pada pertemuan tertentu. */
public record PresensiInfo(
        int presensiId,
        int mahasiswaId,
        String nim,
        String nama,
        String status,
        LocalDateTime waktuAbsen,
        String keterangan
) {
}
