package viewmodel;

import dao.PertemuanDao;
import dao.PresensiDao;
import dao.ReferensiDao;
import model.KelasInfo;
import model.PertemuanInfo;
import model.PresensiInfo;
import model.StatistikPresensi;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** ViewModel tab Presensi. */
public class PresensiViewModel extends BaseViewModel {

    private static final Set<String> STATUS = Set.of("hadir", "izin", "sakit", "alpa");

    private final Session session;
    private final ReferensiDao referensiDao = new ReferensiDao();
    private final PertemuanDao pertemuanDao = new PertemuanDao();
    private final PresensiDao presensiDao = new PresensiDao();

    private List<KelasInfo> kelas = new ArrayList<>();
    private List<PertemuanInfo> pertemuan = new ArrayList<>();
    private List<PresensiInfo> daftar = new ArrayList<>();
    private StatistikPresensi statistik = StatistikPresensi.kosong();
    private int kelasId;
    private int pertemuanId;
    private PresensiInfo terpilih;

    public PresensiViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            kelas = referensiDao.kelasDosen(session.getDosenId(), false);
            if (kelasId == 0 && !kelas.isEmpty()) {
                kelasId = kelas.get(0).id();
            }
            muatPertemuanInternal(null);
        });
    }

    public void pilihKelas(int kelasId) {
        this.kelasId = kelasId;
        this.pertemuanId = 0;
        this.terpilih = null;
        this.daftar = new ArrayList<>();
        this.statistik = StatistikPresensi.kosong();
        jalankan(() -> muatPertemuanInternal(null));
    }

    public void pilihPertemuan(int pertemuanId) {
        this.pertemuanId = pertemuanId;
        this.terpilih = null;
        jalankan(() -> muatBarisInternal(null));
    }

    /** Dipanggil saat baris tabel presensi dipilih. */
    public void pilihBaris(int indeks) {
        if (indeks >= 0 && indeks < daftar.size()) {
            terpilih = daftar.get(indeks);
            bersihkanPesan();
            beritahu();
        }
    }

    public void simpan(String status, String keterangan) {
        if (terpilih == null) {
            gagal("Pilih mahasiswa pada tabel presensi terlebih dahulu.");
            beritahu();
            return;
        }
        if (status == null || !STATUS.contains(status)) {
            gagal("Status presensi tidak valid.");
            beritahu();
            return;
        }

        PresensiInfo data = terpilih;
        int pertemuanAktif = pertemuanId;
        jalankan("Presensi berhasil disimpan.", () -> {
            presensiDao.simpan(data.presensiId(), pertemuanAktif,
                    data.mahasiswaId(), status, keterangan);
            muatBarisInternal(data.mahasiswaId());
        });
    }

    private void muatPertemuanInternal(Integer idPilih) {
        pertemuan = pertemuanDao.daftar(kelasId);
        if (idPilih != null) {
            pertemuanId = idPilih;
        } else if (pertemuanId == 0 && !pertemuan.isEmpty()) {
            pertemuanId = pertemuan.get(0).id();
        } else if (cariPertemuan(pertemuanId) == null && !pertemuan.isEmpty()) {
            pertemuanId = pertemuan.get(0).id();
        }
        muatBarisInternal(null);
    }

    private void muatBarisInternal(Integer pilihMahasiswaId) {
        if (pertemuanId <= 0) {
            daftar = new ArrayList<>();
            statistik = StatistikPresensi.kosong();
            terpilih = null;
            return;
        }

        daftar = presensiDao.daftar(kelasId, pertemuanId);
        statistik = presensiDao.statistik(pertemuanId);

        if (pilihMahasiswaId != null) {
            for (PresensiInfo data : daftar) {
                if (data.mahasiswaId() == pilihMahasiswaId) {
                    terpilih = data;
                    return;
                }
            }
        }
        if (terpilih != null) {
            for (PresensiInfo data : daftar) {
                if (data.mahasiswaId() == terpilih.mahasiswaId()) {
                    terpilih = data;
                    return;
                }
            }
        }
        terpilih = null;
    }

    private PertemuanInfo cariPertemuan(int id) {
        for (PertemuanInfo data : pertemuan) {
            if (data.id() == id) {
                return data;
            }
        }
        return null;
    }

    public List<Item> getOpsiKelas() {
        List<Item> hasil = new ArrayList<>();
        for (KelasInfo k : kelas) {
            hasil.add(new Item(k.id(), k.label()));
        }
        return hasil;
    }

    public List<Item> getOpsiPertemuan() {
        List<Item> hasil = new ArrayList<>();
        for (PertemuanInfo p : pertemuan) {
            hasil.add(new Item(p.id(), p.label()));
        }
        return hasil;
    }

    public List<PresensiInfo> getDaftar() {
        return daftar;
    }

    public StatistikPresensi getStatistik() {
        return statistik;
    }

    public int getKelasId() {
        return kelasId;
    }

    public int getPertemuanId() {
        return pertemuanId;
    }

    public PresensiInfo getTerpilih() {
        return terpilih;
    }
}
