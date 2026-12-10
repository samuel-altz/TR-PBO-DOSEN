package viewmodel;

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
