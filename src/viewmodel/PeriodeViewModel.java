package viewmodel;

import dao.PeriodeDAO;
import model.Periode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PeriodeViewModel {
    private final PeriodeDAO dao = new PeriodeDAO();

    public List<Periode> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Integer id, String tahun, String semester,
                       String bukaReg, String tutupReg, String bukaRmk, String tutupRmk,
                       String bukaAdj, String tutupAdj) throws Exception {

        tahun = tahun == null ? "" : tahun.trim();
        if (!tahun.matches("\\d{4}/\\d{4}")) {
            throw new IllegalArgumentException("Tahun ajaran harus berformat 2026/2027.");
        }
        int a = Integer.parseInt(tahun.substring(0, 4));
        int b = Integer.parseInt(tahun.substring(5));
        if (b != a + 1) {
            throw new IllegalArgumentException("Tahun ajaran harus berurutan, contoh 2026/2027.");
        }

        LocalDate br = tgl("Buka registrasi ulang", bukaReg);
        LocalDate tr = tgl("Tutup registrasi ulang", tutupReg);
        LocalDate bm = tgl("Buka RMK", bukaRmk);
        LocalDate tm = tgl("Tutup RMK", tutupRmk);
        LocalDate ba = tgl("Buka adjustment", bukaAdj);
        LocalDate ta = tgl("Tutup adjustment", tutupAdj);

        if (tr.isBefore(br) || tm.isBefore(bm) || ta.isBefore(ba)) {
            throw new IllegalArgumentException("Tanggal tutup tidak boleh sebelum tanggal buka.");
        }

        Periode p = new Periode(id == null ? 0 : id, tahun, semester.toLowerCase(),
                                br, tr, bm, tm, ba, ta, false);
        if (id == null) dao.insert(p);
        else dao.update(p);
    }

    public void aktifkan(int id) throws Exception {
        dao.aktifkan(id);
    }
    
    public void nonaktifkan(int id) throws Exception {
    dao.nonaktifkan(id);
}
    
    public void hapus(int id) throws Exception {
        try {
            dao.delete(id);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Periode sudah dipakai (kelas/KST/tagihan), tidak bisa dihapus.");
        }
    }

    private LocalDate tgl(String nama, String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException(nama + " harus berformat yyyy-MM-dd.");
        }
    }
}