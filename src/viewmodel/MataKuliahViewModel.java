package viewmodel;

import dao.MataKuliahDAO;
import model.MataKuliah;
import java.util.List;

public class MataKuliahViewModel {
    private final MataKuliahDAO dao = new MataKuliahDAO();

    public List<MataKuliah> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, Integer prodiId, String kode, String nama,
                       String sksTeks, String semTeks, boolean aktif,
                       Integer prasyaratId) throws Exception {
        if (prodiId == null) throw new IllegalArgumentException("Pilih prodi dulu.");
        if (kode == null || kode.isBlank()) throw new IllegalArgumentException("Kode MK wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama mata kuliah wajib diisi.");

        int sks = angka("SKS", sksTeks);
        int sem = angka("Semester kurikulum", semTeks);

        if (id != null && prasyaratId != null && prasyaratId.equals(id)) {
            throw new IllegalArgumentException("Mata kuliah tidak boleh menjadi prasyarat dirinya sendiri.");
        }

        MataKuliah m = new MataKuliah(id == null ? 0 : id, prodiId, null, kode.trim(),
                                      nama.trim(), sks, sem, aktif, prasyaratId, null);
        try {
            dao.simpan(m);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode MK sudah dipakai mata kuliah lain.");
        }
    }

    public void hapus(int id) throws Exception {
        try {
            dao.delete(id);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                "Mata kuliah masih dipakai (kelas atau prasyarat mata kuliah lain), tidak bisa dihapus.");
        }
    }

    private int angka(String nama, String teks) {
        try {
            int n = Integer.parseInt(teks.trim());
            if (n <= 0) throw new IllegalArgumentException(nama + " harus lebih dari 0.");
            return n;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(nama + " harus berupa angka.");
        }
    }
}