package viewmodel;

import dao.PengaturanBiayaDAO;
import model.PengaturanBiaya;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PengaturanBiayaViewModel {
    private final PengaturanBiayaDAO dao = new PengaturanBiayaDAO();

    public List<PengaturanBiaya> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, Integer periodeId, Integer prodiId, String angkatanTeks,
                       String regUlangTeks, String perSksTeks) throws Exception {

        if (periodeId == null) throw new IllegalArgumentException("Pilih periode dulu.");

        Integer angkatan = null;
        if (angkatanTeks != null && !angkatanTeks.isBlank()) {
            try {
                angkatan = Integer.parseInt(angkatanTeks.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Angkatan harus berupa angka, contoh 2025.");
            }
            if (angkatan < 2000 || angkatan > LocalDate.now().getYear() + 1) {
                throw new IllegalArgumentException("Angkatan tidak masuk akal.");
            }
        }

        BigDecimal regUlang = rupiah("Biaya registrasi ulang", regUlangTeks);
        BigDecimal perSks = rupiah("Biaya per SKS", perSksTeks);

        int idBaris = id == null ? 0 : id;
        if (dao.sudahAda(periodeId, prodiId, angkatan, idBaris)) {
            throw new IllegalArgumentException(
                "Aturan untuk periode, prodi, dan angkatan ini sudah ada. Pilih barisnya di tabel untuk mengubah.");
        }

        PengaturanBiaya b = new PengaturanBiaya(idBaris, periodeId, null, prodiId, null,
                angkatan, regUlang, perSks);
        if (id == null) dao.insert(b);
        else dao.update(b);
    }

    public void hapus(int id) throws Exception {
        dao.delete(id);
    }

    // terima "1500000", "1.500.000", atau "Rp 1.500.000"
    private BigDecimal rupiah(String nama, String teks) {
        String angka = teks == null ? "" : teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) throw new IllegalArgumentException(nama + " wajib diisi (angka).");
        if (angka.length() > 10) throw new IllegalArgumentException(nama + " terlalu besar.");
        return new BigDecimal(angka);
    }
}
