package viewmodel;

import dao.NilaiAkhirDao;
import dao.ReferensiDao;
import model.KelasInfo;
import model.NilaiInfo;
import model.SkalaNilai;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** ViewModel tab Nilai Akhir. */
public class NilaiAkhirViewModel extends BaseViewModel {

    private final Session session;
    private final ReferensiDao referensiDao = new ReferensiDao();
    private final NilaiAkhirDao nilaiAkhirDao = new NilaiAkhirDao();

    private List<KelasInfo> kelas = new ArrayList<>();
    private List<NilaiInfo> daftar = new ArrayList<>();
    private List<SkalaNilai> skala = new ArrayList<>();
    private int kelasId;
    private NilaiInfo terpilih;

    public NilaiAkhirViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            kelas = referensiDao.kelasDosen(session.getDosenId(), false);
            if (kelasId == 0 && !kelas.isEmpty()) {
                kelasId = kelas.get(0).id();
            }
            skala = nilaiAkhirDao.skalaNilai();
            muatNilaiInternal(null);
        });
    }

    public void pilihKelas(int kelasId) {
        this.kelasId = kelasId;
        this.terpilih = null;
        this.daftar = new ArrayList<>();
        jalankan(() -> muatNilaiInternal(null));
    }

    /** Dipanggil saat baris tabel nilai dipilih. */
    public void pilihBaris(int indeks) {
        if (indeks >= 0 && indeks < daftar.size()) {
            terpilih = daftar.get(indeks);
            bersihkanPesan();
            beritahu();
        }
    }

    public void simpanDraft(String nilai) {
        if (terpilih == null) {
            gagal("Pilih mahasiswa terlebih dahulu.");
            beritahu();
            return;
        }
        if (terpilih.terkunci()) {
            gagal("Nilai mahasiswa ini sudah dikunci dan tidak dapat diubah.");
            beritahu();
            return;
        }

        BigDecimal nilaiAngka;
        try {
            if (nilai == null || nilai.isBlank()) {
                throw new IllegalArgumentException("Nilai angka wajib diisi.");
            }
            nilaiAngka = new BigDecimal(nilai.trim().replace(',', '.'));
            if (nilaiAngka.compareTo(BigDecimal.ZERO) < 0
                    || nilaiAngka.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Nilai harus di antara 0 dan 100.");
            }
        } catch (NumberFormatException e) {
            gagal("Nilai harus berupa angka.");
            beritahu();
            return;
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            beritahu();
            return;
        }

        String grade = nilaiAkhirDao.cariGrade(nilaiAngka);
        NilaiInfo data = terpilih;
        jalankan("Draft nilai berhasil disimpan.", () -> {
            nilaiAkhirDao.simpanDraft(kelasId, data.mahasiswaId(), nilaiAngka, grade);
            muatNilaiInternal(data.mahasiswaId());
        });
    }

    public void kunciNilai() {
        if (kelasId <= 0) {
            gagal("Pilih kelas terlebih dahulu.");
            beritahu();
            return;
        }
        jalankan(() -> {
            int jumlah = nilaiAkhirDao.kunci(kelasId);
            muatNilaiInternal(terpilih == null ? null : terpilih.mahasiswaId());
            if (jumlah == 0) {
                gagal("Tidak ada nilai draft yang bisa dikunci pada kelas ini.");
            } else {
                sukses(jumlah + " nilai berhasil dikunci.");
            }
        });
    }

    /** Preview grade saat dosen mengetik nilai angka. */
    public String hitungGrade(String nilai) {
        if (nilai == null || nilai.isBlank()) {
            return "-";
        }
        try {
            BigDecimal angka = new BigDecimal(nilai.trim().replace(',', '.'));
            if (angka.compareTo(BigDecimal.ZERO) < 0
                    || angka.compareTo(new BigDecimal("100")) > 0) {
                return "-";
            }
            String grade = nilaiAkhirDao.cariGrade(angka);
            return grade == null ? "-" : grade;
        } catch (NumberFormatException e) {
            return "-";
        }
    }

    private void muatNilaiInternal(Integer pilihMahasiswaId) {
        daftar = nilaiAkhirDao.daftar(kelasId);
        terpilih = null;
        if (pilihMahasiswaId != null) {
            for (NilaiInfo data : daftar) {
                if (data.mahasiswaId() == pilihMahasiswaId) {
                    terpilih = data;
                    return;
                }
            }
        }
    }

    public List<Item> getOpsiKelas() {
        List<Item> hasil = new ArrayList<>();
        for (KelasInfo k : kelas) {
            hasil.add(new Item(k.id(), k.label()));
        }
        return hasil;
    }

    public List<NilaiInfo> getDaftar() {
        return daftar;
    }

    public List<SkalaNilai> getSkala() {
        return skala;
    }

    public int getKelasId() {
        return kelasId;
    }

    public NilaiInfo getTerpilih() {
        return terpilih;
    }
}
