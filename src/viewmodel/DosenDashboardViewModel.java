package viewmodel;

import dao.DosenDashboardDao;
import dao.ReferensiDao;
import model.KelasInfo;

import java.util.ArrayList;
import java.util.List;

/** ViewModel tab Dashboard. */
public class DosenDashboardViewModel extends BaseViewModel {

    private final Session session;
    private final DosenDashboardDao dao = new DosenDashboardDao();
    private final ReferensiDao referensiDao = new ReferensiDao();

    private int jumlahKelas;
    private int jumlahMahasiswaWali;
    private int jumlahPerwalianMenunggu;
    private int jumlahTugasAktif;
    private List<KelasInfo> jadwal = new ArrayList<>();

    public DosenDashboardViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            DosenDashboardDao.StatistikDashboard statistik =
                    dao.statistik(session.getDosenId());
            jumlahKelas = statistik.kelasDiampu();
            jumlahMahasiswaWali = statistik.mahasiswaWali();
            jumlahPerwalianMenunggu = statistik.perwalianMenunggu();
            jumlahTugasAktif = statistik.tugasAktif();

            List<KelasInfo> kelasAktif = referensiDao.kelasDosen(session.getDosenId(), true);
            jadwal = kelasAktif.isEmpty()
                    ? referensiDao.kelasDosen(session.getDosenId(), false)
                    : kelasAktif;
        });
    }

    public int getJumlahKelas() {
        return jumlahKelas;
    }

    public int getJumlahMahasiswaWali() {
        return jumlahMahasiswaWali;
    }

    public int getJumlahPerwalianMenunggu() {
        return jumlahPerwalianMenunggu;
    }

    public int getJumlahTugasAktif() {
        return jumlahTugasAktif;
    }

    public List<KelasInfo> getJadwal() {
        return jadwal;
    }

    public Session getSession() {
        return session;
    }
}
