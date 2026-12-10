package viewmodel;

import dao.FakultasDAO;
import model.Fakultas;
import java.util.List;

public class FakultasViewModel {
    private final FakultasDAO dao = new FakultasDAO();

    public List<Fakultas> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, String nama) throws Exception {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama fakultas wajib diisi.");
        }
        if (id == null) dao.insert(nama.trim());
        else dao.update(id, nama.trim());
    }

    public void hapus(int id) throws Exception {
        try {
            dao.delete(id);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Fakultas masih dipakai oleh prodi, tidak bisa dihapus.");
        }
    }
}