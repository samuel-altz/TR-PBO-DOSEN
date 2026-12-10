package viewmodel;

import dao.KeaktifanDao;
import dao.ReferensiDao;
import model.KeaktifanInfo;
import model.MahasiswaInfo;
import model.PeriodeInfo;
import model.KeaktifanMahasiswa;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** ViewModel tab Keaktifan. */
public class KeaktifanViewModel extends BaseViewModel {

    public static final List<String> OPSI_TINGKAT =
            List.of("Prodi", "Fakultas", "Universitas", "Nasional", "Internasional");
    private static final Set<String> TINGKAT = Set.copyOf(OPSI_TINGKAT);

    private final Session session;
    private final ReferensiDao referensiDao = new ReferensiDao();
    private final KeaktifanDao keaktifanDao = new KeaktifanDao();

    private List<MahasiswaInfo> mahasiswa = new ArrayList<>();
    private List<PeriodeInfo> periode = new ArrayList<>();
    private List<KeaktifanInfo> daftar = new ArrayList<>();
    private int mahasiswaId;
    private int periodeId;
    private KeaktifanInfo terpilih;

    public KeaktifanViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            mahasiswa = referensiDao.mahasiswaWali(session.getDosenId());
            periode = referensiDao.daftarPeriode();
            if (mahasiswaId == 0 && !mahasiswa.isEmpty()) {
                mahasiswaId = mahasiswa.get(0).id();
            }
            if (periodeId == 0) {
                periodeId = pilihPeriodeAwal();
            }
            muatDaftarInternal(null);
        });
    }

    public void pilihMahasiswa(int mahasiswaId) {
        this.mahasiswaId = mahasiswaId;
    }

    public void pilihPeriode(int periodeId) {
        this.periodeId = periodeId;
    }

    /** Dipanggil saat baris daftar keaktifan dipilih; mengisi form. */
    public void pilih(int keaktifanId) {
        for (KeaktifanInfo data : daftar) {
            if (data.id() == keaktifanId) {
                terpilih = data;
                mahasiswaId = data.mahasiswaId();
                periodeId = data.periodeId();
                bersihkanPesan();
                beritahu();
                return;
            }
        }
    }

    public void baru() {
        terpilih = null;
        if (!mahasiswa.isEmpty()) {
            mahasiswaId = mahasiswa.get(0).id();
        }
        if (periodeId == 0) {
            periodeId = pilihPeriodeAwal();
        }
        bersihkanPesan();
        beritahu();
    }

    public void simpan(String namaKegiatan, String tingkat, String poin) {
        if (mahasiswaId <= 0) {
            gagal("Pilih mahasiswa terlebih dahulu.");
            beritahu();
            return;
        }
        if (periodeId <= 0) {
            gagal("Pilih periode terlebih dahulu.");
            beritahu();
            return;
        }
        if (namaKegiatan == null || namaKegiatan.isBlank()) {
            gagal("Nama kegiatan wajib diisi.");
            beritahu();
            return;
        }
        if (namaKegiatan.trim().length() > 150) {
            gagal("Nama kegiatan maksimal 150 karakter.");
            beritahu();
            return;
        }
        if (tingkat == null || !TINGKAT.contains(tingkat)) {
            gagal("Tingkat kegiatan tidak valid.");
            beritahu();
            return;
        }

        int poinNilai;
        try {
            poinNilai = Integer.parseInt(poin == null ? "" : poin.trim());
            if (poinNilai < 0) {
                throw new IllegalArgumentException("Poin tidak boleh negatif.");
            }
        } catch (NumberFormatException e) {
            gagal("Poin harus berupa angka bulat.");
            beritahu();
            return;
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            beritahu();
            return;
        }

        int idLama = terpilih == null ? 0 : terpilih.id();
        KeaktifanMahasiswa data = new KeaktifanMahasiswa(
                idLama, mahasiswaId, periodeId,
                namaKegiatan.trim(), tingkat, poinNilai, session.getUserId()
        );

        jalankan("Data keaktifan berhasil disimpan.", () -> {
            int idBaru = keaktifanDao.simpan(session.getDosenId(), session.getUserId(), data);
            muatDaftarInternal(idBaru);
        });
    }

    public void hapus() {
        if (terpilih == null) {
            gagal("Pilih data keaktifan yang akan dihapus.");
            beritahu();
            return;
        }
        int id = terpilih.id();
        jalankan("Data keaktifan berhasil dihapus.", () -> {
            keaktifanDao.hapus(session.getDosenId(), id);
            terpilih = null;
            muatDaftarInternal(null);
        });
    }

    private void muatDaftarInternal(Integer idPilih) {
        daftar = keaktifanDao.daftar(session.getDosenId());
        terpilih = null;
        if (idPilih != null) {
            for (KeaktifanInfo data : daftar) {
                if (data.id() == idPilih) {
                    terpilih = data;
                    mahasiswaId = data.mahasiswaId();
                    periodeId = data.periodeId();
                    return;
                }
            }
        }
    }

    private int pilihPeriodeAwal() {
        for (PeriodeInfo p : periode) {
            if (p.aktif()) {
                return p.id();
            }
        }
        return periode.isEmpty() ? 0 : periode.get(0).id();
    }

    public List<Item> getOpsiMahasiswa() {
        List<Item> hasil = new ArrayList<>();
        for (MahasiswaInfo m : mahasiswa) {
            hasil.add(new Item(m.id(), m.label()));
        }
        return hasil;
    }

    public List<Item> getOpsiPeriode() {
        List<Item> hasil = new ArrayList<>();
        for (PeriodeInfo p : periode) {
            hasil.add(new Item(p.id(), p.label()));
        }
        return hasil;
    }

    public List<String> getOpsiTingkat() {
        return OPSI_TINGKAT;
    }

    public List<KeaktifanInfo> getDaftar() {
        return daftar;
    }

    public int getMahasiswaId() {
        return mahasiswaId;
    }

    public int getPeriodeId() {
        return periodeId;
    }

    public KeaktifanInfo getTerpilih() {
        return terpilih;
    }
}
