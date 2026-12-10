package viewmodel;

import dao.ReferensiDao;
import dao.TugasDao;
import model.KelasInfo;
import model.PengumpulanInfo;
import model.TugasInfo;
import model.Tugas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** ViewModel tab Tugas. */
public class TugasViewModel extends BaseViewModel {

    public static final List<String> OPSI_TIPE = List.of("file", "teks");
    private static final Set<String> TIPE = Set.of("file", "teks");
    private static final DateTimeFormatter FORMAT_DEADLINE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FORMAT_DEADLINE_DETIK =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Session session;
    private final ReferensiDao referensiDao = new ReferensiDao();
    private final TugasDao tugasDao = new TugasDao();

    private List<KelasInfo> kelas = new ArrayList<>();
    private List<TugasInfo> daftarTugas = new ArrayList<>();
    private List<PengumpulanInfo> pengumpulan = new ArrayList<>();
    private int kelasId;
    private TugasInfo tugasTerpilih;
    private PengumpulanInfo pengumpulanTerpilih;

    public TugasViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            kelas = referensiDao.kelasDosen(session.getDosenId(), false);
            if (kelasId == 0 && !kelas.isEmpty()) {
                kelasId = kelas.get(0).id();
            }
            muatTugasInternal(null);
        });
    }

    public void pilihKelas(int kelasId) {
        this.kelasId = kelasId;
        this.tugasTerpilih = null;
        this.pengumpulanTerpilih = null;
        this.daftarTugas = new ArrayList<>();
        this.pengumpulan = new ArrayList<>();
        jalankan(() -> muatTugasInternal(null));
    }

    /** Dipanggil saat baris daftar tugas dipilih. */
    public void pilihTugas(int tugasId) {
        TugasInfo data = cariTugas(tugasId);
        if (data != null) {
            tugasTerpilih = data;
            pengumpulanTerpilih = null;
            jalankan(() -> {
                muatPengumpulanInternal(null);
            });
        }
    }

    public void baru() {
        tugasTerpilih = null;
        pengumpulanTerpilih = null;
        pengumpulan = new ArrayList<>();
        bersihkanPesan();
        beritahu();
    }

    public void simpanTugas(String judul, String deadline, String bobot,
                            String tipe, String formatFile, String maxSize, String deskripsi) {
        if (kelasId <= 0) {
            gagal("Pilih kelas terlebih dahulu.");
            beritahu();
            return;
        }
        if (judul == null || judul.isBlank()) {
            gagal("Judul tugas wajib diisi.");
            beritahu();
            return;
        }
        if (judul.trim().length() > 150) {
            gagal("Judul tugas maksimal 150 karakter.");
            beritahu();
            return;
        }
        if (tipe == null || !TIPE.contains(tipe)) {
            gagal("Tipe pengumpulan tidak valid.");
            beritahu();
            return;
        }

        LocalDateTime batas;
        BigDecimal bobotNilai;
        Integer ukuranMaks;
        try {
            if (deadline == null || deadline.isBlank()) {
                throw new IllegalArgumentException("Deadline wajib diisi (yyyy-mm-dd HH:mm).");
            }
            batas = parseDeadline(deadline);
            bobotNilai = new BigDecimal(bobot == null || bobot.isBlank()
                    ? "0" : bobot.trim().replace(',', '.'));
            if (bobotNilai.compareTo(BigDecimal.ZERO) < 0
                    || bobotNilai.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Bobot harus di antara 0 dan 100.");
            }
            if (maxSize == null || maxSize.isBlank()) {
                ukuranMaks = null;
            } else {
                ukuranMaks = Integer.parseInt(maxSize.trim());
                if (ukuranMaks <= 0) {
                    throw new IllegalArgumentException("Max size harus lebih dari 0 MB.");
                }
            }
        } catch (NumberFormatException e) {
            gagal("Bobot / max size harus berupa angka.");
            beritahu();
            return;
        } catch (DateTimeParseException e) {
            gagal("Format deadline tidak valid. Gunakan yyyy-mm-dd HH:mm.");
            beritahu();
            return;
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            beritahu();
            return;
        }

        String judulFinal = judul.trim();
        String deskripsiFinal = deskripsi == null ? "" : deskripsi.trim();
        String formatFinal = formatFile == null ? "" : formatFile.trim();
        int idLama = tugasTerpilih == null ? 0 : tugasTerpilih.id();

        Tugas data = new Tugas(
                idLama, kelasId, judulFinal,
                deskripsiFinal.isBlank() ? null : deskripsiFinal,
                batas, bobotNilai, tipe,
                formatFinal.isBlank() ? null : formatFinal,
                ukuranMaks, null
        );

        jalankan("Tugas berhasil disimpan.", () -> {
            int idBaru = tugasDao.simpan(session.getDosenId(), data);
            muatTugasInternal(idBaru);
        });
    }

    public void hapusTugas() {
        if (tugasTerpilih == null) {
            gagal("Pilih tugas yang akan dihapus.");
            beritahu();
            return;
        }
        int id = tugasTerpilih.id();
        jalankan("Tugas berhasil dihapus.", () -> {
            tugasDao.hapus(session.getDosenId(), id);
            tugasTerpilih = null;
            pengumpulanTerpilih = null;
            muatTugasInternal(null);
        });
    }

    /** Dipanggil saat baris tabel pengumpulan dipilih. */
    public void pilihPengumpulan(int indeks) {
        if (indeks >= 0 && indeks < pengumpulan.size()) {
            pengumpulanTerpilih = pengumpulan.get(indeks);
            bersihkanPesan();
            beritahu();
        }
    }

    public void simpanNilai(String nilai, String komentar) {
        if (pengumpulanTerpilih == null) {
            gagal("Pilih pengumpulan mahasiswa terlebih dahulu.");
            beritahu();
            return;
        }

        BigDecimal nilaiAngka;
        try {
            if (nilai == null || nilai.isBlank()) {
                throw new IllegalArgumentException("Nilai wajib diisi.");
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

        PengumpulanInfo data = pengumpulanTerpilih;
        jalankan("Nilai tugas berhasil disimpan.", () -> {
            tugasDao.simpanNilai(session.getDosenId(), data.id(), nilaiAngka, komentar);
            muatPengumpulanInternal(data.id());
            muatDaftarTugasSaja();
        });
    }

    private void muatTugasInternal(Integer idPilih) {
        daftarTugas = tugasDao.daftar(kelasId);
        if (idPilih != null) {
            tugasTerpilih = cariTugas(idPilih);
        } else if (tugasTerpilih != null) {
            tugasTerpilih = cariTugas(tugasTerpilih.id());
        }
        muatPengumpulanInternal(null);
    }

    private void muatDaftarTugasSaja() {
        daftarTugas = tugasDao.daftar(kelasId);
        if (tugasTerpilih != null) {
            TugasInfo baru = cariTugas(tugasTerpilih.id());
            if (baru != null) {
                tugasTerpilih = baru;
            }
        }
    }

    private void muatPengumpulanInternal(Integer idPilih) {
        if (tugasTerpilih == null) {
            pengumpulan = new ArrayList<>();
            pengumpulanTerpilih = null;
            return;
        }
        pengumpulan = tugasDao.pengumpulan(tugasTerpilih.id());
        PengumpulanInfo data = null;
        if (idPilih != null) {
            data = cariPengumpulan(idPilih);
        } else if (pengumpulanTerpilih != null) {
            data = cariPengumpulan(pengumpulanTerpilih.id());
        }
        pengumpulanTerpilih = data;
    }

    private TugasInfo cariTugas(int id) {
        for (TugasInfo data : daftarTugas) {
            if (data.id() == id) {
                return data;
            }
        }
        return null;
    }

    private PengumpulanInfo cariPengumpulan(int id) {
        for (PengumpulanInfo data : pengumpulan) {
            if (data.id() == id) {
                return data;
            }
        }
        return null;
    }

    private static LocalDateTime parseDeadline(String teks) {
        String nilai = teks.trim().replace('T', ' ');
        try {
            return LocalDateTime.parse(nilai, FORMAT_DEADLINE);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(nilai, FORMAT_DEADLINE_DETIK);
        }
    }

    public List<Item> getOpsiKelas() {
        List<Item> hasil = new ArrayList<>();
        for (KelasInfo k : kelas) {
            hasil.add(new Item(k.id(), k.label()));
        }
        return hasil;
    }

    public List<TugasInfo> getDaftarTugas() {
        return daftarTugas;
    }

    public List<PengumpulanInfo> getPengumpulan() {
        return pengumpulan;
    }

    public int getKelasId() {
        return kelasId;
    }

    public TugasInfo getTugasTerpilih() {
        return tugasTerpilih;
    }

    public PengumpulanInfo getPengumpulanTerpilih() {
        return pengumpulanTerpilih;
    }

    public String getFilePathTerpilih() {
        if (pengumpulanTerpilih == null) {
            return null;
        }
        String path = pengumpulanTerpilih.filePath();
        return path == null || path.isBlank() ? null : path;
    }
}
