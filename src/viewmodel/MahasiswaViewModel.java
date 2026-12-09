package viewmodel;

import dao.MahasiswaDAO;
import model.Mahasiswa;
import util.PasswordUtil;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MahasiswaViewModel {
    private final MahasiswaDAO dao = new MahasiswaDAO();

    public List<Mahasiswa> daftar() throws Exception {
        return dao.findAll();
    }

    public void simpan(Mahasiswa lama, Integer prodiId, Integer dosenWaliId, String nim,
                       String nama, String password, String angkatanTeks, String batasTeks,
                       String tempatLahir, String tglLahirTeks, String nik, String noHp,
                       String email, String alamat) throws Exception {

        if (prodiId == null) throw new IllegalArgumentException("Pilih prodi dulu.");
        if (nim == null || nim.isBlank()) throw new IllegalArgumentException("NIM wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama wajib diisi.");

        int angkatan;
        try {
            angkatan = Integer.parseInt(angkatanTeks.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Angkatan harus berupa angka, contoh 2025.");
        }
        if (angkatan < 2000 || angkatan > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("Angkatan tidak masuk akal.");
        }

        LocalDate batas = tglOpsional("Batas akhir studi", batasTeks);
        LocalDate lahir = tglOpsional("Tanggal lahir", tglLahirTeks);
        if (nik != null && !nik.isBlank() && !nik.trim().matches("\\d{16}")) {
            throw new IllegalArgumentException("NIK harus 16 digit angka.");
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }

        Mahasiswa m = new Mahasiswa(lama == null ? 0 : lama.getId(),
                lama == null ? 0 : lama.getUserId(), prodiId, null, dosenWaliId, null,
                nim.trim(), nama.trim(), nul(tempatLahir), lahir, nul(nik), nul(noHp),
                nul(email), nul(alamat), angkatan, batas, true);
        try {
            if (lama == null) {
                cekPassword(password);
                dao.insert(m, PasswordUtil.hash(password));
            } else {
                dao.update(m);
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIM sudah dipakai akun lain.");
        }
    }

    public void resetPassword(int userId, String password) throws Exception {
        cekPassword(password);
        dao.resetPassword(userId, PasswordUtil.hash(password));
    }

    public void setAktif(int userId, boolean aktif) throws Exception {
        dao.setAktif(userId, aktif);
    }

    public void tetapkanDosenWali(List<Integer> mahasiswaIds, Integer dosenId) throws Exception {
        if (mahasiswaIds == null || mahasiswaIds.isEmpty()) {
            throw new IllegalArgumentException("Centang minimal satu mahasiswa.");
        }
        dao.setDosenWali(mahasiswaIds, dosenId);
    }

    private void cekPassword(String p) {
        if (p == null || p.length() < 6) throw new IllegalArgumentException("Password minimal 6 karakter.");
    }

    private LocalDate tglOpsional(String nama, String teks) {
        if (teks == null || teks.isBlank()) return null;
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nama + " harus berformat yyyy-MM-dd.");
        }
    }

    private String nul(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}