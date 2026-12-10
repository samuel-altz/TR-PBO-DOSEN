package model;

/** Jumlah mahasiswa per status presensi. */
public record StatistikPresensi(
        int hadir,
        int izin,
        int sakit,
        int alpa
) {
    public static StatistikPresensi kosong() {
        return new StatistikPresensi(0, 0, 0, 0);
    }
}
