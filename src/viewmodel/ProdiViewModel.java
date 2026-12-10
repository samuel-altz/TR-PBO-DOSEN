package viewmodel;

import dao.ProdiDAO;
import model.Prodi;
import java.util.List;

public class ProdiViewModel {
    private final ProdiDAO dao = new ProdiDAO();

    public List<Prodi> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, Integer fakultasId, String nama, String jenjang) throws Exception {
        if (fakultasId == null) {
            throw new IllegalArgumentException("Pilih fakultas dulu.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama prodi wajib diisi.");
        }
        if (id == null) dao.insert(fakultasId, nama.trim(), jenjang);
        else dao.update(id, fakultasId, nama.trim(), jenjang);
    }

    public void hapus(int id) throws Exception {
        try {
            dao.delete(id);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Prodi masih dipakai (mahasiswa/dosen/mata kuliah), tidak bisa dihapus.");
        }
    }
}