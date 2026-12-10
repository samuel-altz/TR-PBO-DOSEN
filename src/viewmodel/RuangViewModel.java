package viewmodel;

import dao.RuangDAO;
import model.Ruang;
import java.util.List;

public class RuangViewModel {
    private final RuangDAO dao = new RuangDAO();

    public List<Ruang> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, String kode, String nama, String gedung, String kapasitasTeks) throws Exception {
        if (kode == null || kode.trim().isEmpty()) throw new IllegalArgumentException("Kode wajib diisi.");
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama wajib diisi.");
        
        int kapasitas = 0;
        try {
            kapasitas = Integer.parseInt(kapasitasTeks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka.");
        }

        Ruang r = new Ruang(id == null ? 0 : id, kode.trim(), nama.trim(), gedung.trim(), kapasitas);
        
        if (id == null) dao.insert(r);
        else dao.update(r);
    }

    public void hapus(int id) throws Exception {
        dao.delete(id);
    }
}