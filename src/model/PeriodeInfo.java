package model;

/** Periode akademik untuk pilihan combo. */
public record PeriodeInfo(
        int id,
        String tahunAjaran,
        String semester,
        boolean aktif
) {
    public String label() {
        return tahunAjaran + " - " + semester + (aktif ? " (Aktif)" : "");
    }
}
