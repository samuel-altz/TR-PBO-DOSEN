package model;

/** Data ringan mahasiswa untuk combo / pilihan. */
public record MahasiswaInfo(
        int id,
        String nim,
        String nama,
        int angkatan
) {
    public String label() {
        return nim + " - " + nama;
    }
}
