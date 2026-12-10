package viewmodel;

import dao.PerwalianDao;
import dao.ReferensiDao;
import model.KstDetailInfo;
import model.MahasiswaWaliInfo;
import model.PeriodeInfo;

import java.util.ArrayList;
import java.util.List;

/** ViewModel tab Perwalian. */
public class PerwalianViewModel extends BaseViewModel {

    public static final List<String> OPSI_STATUS =
            List.of("Semua", "menunggu", "disetujui", "ditolak");

    private final Session session;
    private final PerwalianDao perwalianDao = new PerwalianDao();
    private final ReferensiDao referensiDao = new ReferensiDao();

    private List<PeriodeInfo> periode = new ArrayList<>();
    private List<MahasiswaWaliInfo> daftar = new ArrayList<>();
    private List<KstDetailInfo> detail = new ArrayList<>();
    private int periodeId;
    private String statusFilter = "Semua";
    private MahasiswaWaliInfo terpilih;

    public PerwalianViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            periode = referensiDao.daftarPeriode();
            muatDaftarInternal(null);
        });
    }

    public void pilihPeriode(int periodeId) {
        this.periodeId = periodeId;
        jalankan(() -> muatDaftarInternal(null));
    }

    public void pilihStatus(String status) {
        this.statusFilter = status == null || status.isBlank() ? "Semua" : status;
        jalankan(() -> muatDaftarInternal(null));
    }

    /** Dipanggil saat baris tabel dipilih. */
    public void pilihKst(int kstId) {
        jalankan(() -> pilihKstInternal(kstId));
    }

    public void setujui(String catatan) {
        putuskan(true, catatan);
    }

    public void tolak(String catatan) {
        putuskan(false, catatan);
    }

    private void putuskan(boolean setujui, String catatan) {
        if (terpilih == null) {
            gagal("Pilih salah satu KST mahasiswa terlebih dahulu.");
            beritahu();
            return;
        }
        int id = terpilih.kstId();
        String aksi = setujui ? "Perwalian berhasil disetujui." : "Perwalian berhasil ditolak.";
        jalankan(aksi, () -> {
            perwalianDao.putuskan(id, session.getDosenId(), setujui, catatan);
            muatDaftarInternal(id);
        });
    }

    private void muatDaftarInternal(Integer idPilih) {
        daftar = perwalianDao.daftar(session.getDosenId(), periodeId, statusFilter);
        if (idPilih != null) {
            pilihKstInternal(idPilih);
            return;
        }
        if (terpilih != null) {
            MahasiswaWaliInfo lama = cariDiDaftar(terpilih.kstId());
            if (lama != null) {
                pilihKstInternal(lama.kstId());
                return;
            }
        }
        if (!daftar.isEmpty()) {
            pilihKstInternal(daftar.get(0).kstId());
        } else {
            terpilih = null;
            detail = new ArrayList<>();
        }
    }

    private void pilihKstInternal(int kstId) {
        MahasiswaWaliInfo data = cariDiDaftar(kstId);
        if (data == null) {
            terpilih = null;
            detail = new ArrayList<>();
            return;
        }
        terpilih = data;
        detail = perwalianDao.detail(kstId);
    }

    private MahasiswaWaliInfo cariDiDaftar(int kstId) {
        for (MahasiswaWaliInfo data : daftar) {
            if (data.kstId() == kstId) {
                return data;
            }
        }
        return null;
    }

    public List<Item> getOpsiPeriode() {
        List<Item> hasil = new ArrayList<>();
        hasil.add(new Item(0, "Semua Periode"));
        for (PeriodeInfo p : periode) {
            hasil.add(new Item(p.id(), p.label()));
        }
        return hasil;
    }

    public List<String> getOpsiStatus() {
        return OPSI_STATUS;
    }

    public List<MahasiswaWaliInfo> getDaftar() {
        return daftar;
    }

    public List<KstDetailInfo> getDetail() {
        return detail;
    }

    public int getPeriodeId() {
        return periodeId;
    }

    public String getStatusFilter() {
        return statusFilter;
    }

    public MahasiswaWaliInfo getTerpilih() {
        return terpilih;
    }

    public String getCatatanTerpilih() {
        return terpilih == null ? "" : terpilih.catatanWali();
    }
}
