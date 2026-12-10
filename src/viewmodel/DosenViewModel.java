package viewmodel;

<<<<<<< HEAD
import dao.DosenDAO;
import model.Dosen;
import util.PasswordUtil;
import java.util.List;

public class DosenViewModel {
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
=======
import dao.ProfilDao;
import model.ProfilDosen;
import model.User;

/**
 * ViewModel utama role Dosen: memegang sesi dan seluruh ViewModel per tab.
 */
public class DosenViewModel {

    private final Session session;
    private final DosenDashboardViewModel dashboard;
    private final PerwalianViewModel perwalian;
    private final PertemuanViewModel pertemuan;
    private final PresensiViewModel presensi;
    private final TugasViewModel tugas;
    private final NilaiAkhirViewModel nilaiAkhir;
    private final KeaktifanViewModel keaktifan;
    private final ProfilViewModel profil;

    public DosenViewModel(Session session) {
        this.session = session;
        this.dashboard = new DosenDashboardViewModel(session);
        this.perwalian = new PerwalianViewModel(session);
        this.pertemuan = new PertemuanViewModel(session);
        this.presensi = new PresensiViewModel(session);
        this.tugas = new TugasViewModel(session);
        this.nilaiAkhir = new NilaiAkhirViewModel(session);
        this.keaktifan = new KeaktifanViewModel(session);
        this.profil = new ProfilViewModel(session);
    }

    /**
     * Membuat ViewModel dari user yang sudah login. Profil dosen diambil dari
     * tabel dosen berdasarkan user_id.
     */
    public static DosenViewModel dariUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Sesi login tidak ditemukan.");
        }
        ProfilDosen profil = new ProfilDao().cariBerdasarkanUserId(user.getId());
        if (profil == null) {
            throw new IllegalArgumentException("Akun ini tidak terhubung dengan data dosen.");
        }
        return new DosenViewModel(new Session(user, profil));
    }

    /** Membuat ViewModel dari sesi login aktif (util.Session). */
    public static DosenViewModel dariSesiAktif() {
        return dariUser(util.Session.getCurrentUser());
    }

    /** Memuat seluruh data awal untuk semua tab. */
    public void muatSemua() {
        profil.muat();
        dashboard.muat();
        perwalian.muat();
        pertemuan.muat();
        presensi.muat();
        tugas.muat();
        nilaiAkhir.muat();
        keaktifan.muat();
    }

    public Session getSession() {
        return session;
    }

    public ProfilDosen getProfilDosen() {
        return profil.getProfil();
    }

    public DosenDashboardViewModel getDashboard() {
        return dashboard;
    }

    public PerwalianViewModel getPerwalian() {
        return perwalian;
    }

    public PertemuanViewModel getPertemuan() {
        return pertemuan;
    }

    public PresensiViewModel getPresensi() {
        return presensi;
    }

    public TugasViewModel getTugas() {
        return tugas;
    }

    public NilaiAkhirViewModel getNilaiAkhir() {
        return nilaiAkhir;
    }

    public KeaktifanViewModel getKeaktifan() {
        return keaktifan;
    }

    public ProfilViewModel getProfil() {
        return profil;
    }
}
>>>>>>> origin/dosen
