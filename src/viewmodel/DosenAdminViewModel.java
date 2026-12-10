package viewmodel;

import dao.DosenDAO;
import model.Dosen;
import util.PasswordUtil;
import java.util.List;

public class DosenAdminViewModel {
    private final DosenDAO dao = new DosenDAO();

    public List<Dosen> daftar() throws Exception {
        return dao.findAll();
    }

    // Saat tambah baru, password wajib. Saat ubah, password diabaikan (pakai Reset Password).
    public void simpan(Dosen lama, Integer prodiId, String nidn, String nama, String password,
                       String email, String noHp, String jabatan) throws Exception {
        if (prodiId == null) throw new IllegalArgumentException("Pilih prodi dulu.");
        if (nidn == null || nidn.isBlank()) throw new IllegalArgumentException("NIDN wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama dosen wajib diisi.");
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }

        Dosen d = new Dosen(lama == null ? 0 : lama.getId(), lama == null ? 0 : lama.getUserId(),
                prodiId, null, nidn.trim(), nama.trim(), kosongJadiNull(email),
                kosongJadiNull(noHp), kosongJadiNull(jabatan), true);
        try {
            if (lama == null) {
                cekPassword(password);
                dao.insert(d, PasswordUtil.hash(password));
            } else {
                dao.update(d);
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIDN sudah dipakai akun lain.");
        }
    }

    public void resetPassword(int userId, String password) throws Exception {
        cekPassword(password);
        dao.resetPassword(userId, PasswordUtil.hash(password));
    }

    public void setAktif(int userId, boolean aktif) throws Exception {
        dao.setAktif(userId, aktif);
    }

    private void cekPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
    }

    private String kosongJadiNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}