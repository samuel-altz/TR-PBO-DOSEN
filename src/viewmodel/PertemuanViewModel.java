package viewmodel;

import dao.PertemuanDao;
import dao.ReferensiDao;
import model.KelasInfo;
import model.PertemuanInfo;
import model.Pertemuan;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** ViewModel tab Pertemuan & Absen. */
public class PertemuanViewModel extends BaseViewModel {

    private static final Set<String> STATUS_ABSEN =
            Set.of("belum_dibuka", "dibuka", "ditutup");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FORMAT_WAKTU_DETIK =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Session session;
    private final ReferensiDao referensiDao = new ReferensiDao();
    private final PertemuanDao pertemuanDao = new PertemuanDao();

    private List<KelasInfo> kelas = new ArrayList<>();
    private List<PertemuanInfo> daftar = new ArrayList<>();
    private int kelasId;
    private PertemuanInfo terpilih;

    public PertemuanViewModel(Session session) {
        this.session = session;
    }

    public void muat() {
        jalankan(() -> {
            kelas = referensiDao.kelasDosen(session.getDosenId(), false);
            if (kelasId == 0 && !kelas.isEmpty()) {
                kelasId = kelas.get(0).id();
            }
            muatDaftarInternal(null);
        });
    }

    public void pilihKelas(int kelasId) {
        this.kelasId = kelasId;
        this.terpilih = null;
        this.daftar = new ArrayList<>();
        jalankan(() -> muatDaftarInternal(null));
    }

    /** Dipanggil saat baris tabel pertemuan dipilih. */
    public void pilihPertemuan(int pertemuanId) {
        PertemuanInfo data = cariDiDaftar(pertemuanId);
        if (data != null) {
            terpilih = data;
            bersihkanPesan();
            beritahu();
        }
    }

    public void baru() {
        terpilih = null;
        bersihkanPesan();
        beritahu();
    }

    public void simpan(int pertemuanKe, String tanggal, String statusAbsen,
                       String waktuBuka, String waktuTutup, String materi) {
        if (kelasId <= 0) {
            gagal("Pilih kelas terlebih dahulu.");
            beritahu();
            return;
        }
        if (pertemuanKe <= 0) {
            gagal("Pertemuan ke harus lebih dari 0.");
            beritahu();
            return;
        }
        if (statusAbsen == null || !STATUS_ABSEN.contains(statusAbsen)) {
            gagal("Status absen tidak valid.");
            beritahu();
            return;
        }

        LocalDate tgl;
        LocalDateTime buka;
        LocalDateTime tutup;
        try {
            if (tanggal == null || tanggal.isBlank()) {
                throw new IllegalArgumentException("Tanggal wajib diisi (yyyy-mm-dd).");
            }
            tgl = LocalDate.parse(tanggal.trim(), FORMAT_TANGGAL);
            buka = parseWaktu(waktuBuka);
            tutup = parseWaktu(waktuTutup);
        } catch (DateTimeParseException e) {
            gagal("Format tanggal/waktu tidak valid. Gunakan yyyy-mm-dd dan yyyy-mm-dd HH:mm.");
            beritahu();
            return;
        } catch (IllegalArgumentException e) {
            gagal(e.getMessage());
            beritahu();
            return;
        }

        String materiFinal = materi == null ? "" : materi.trim();
        if (materiFinal.length() > 200) {
            gagal("Materi maksimal 200 karakter.");
            beritahu();
            return;
        }

        int idLama = (terpilih != null && terpilih.pertemuanKe() == pertemuanKe)
                ? terpilih.id() : 0;
        Pertemuan data = new Pertemuan(
                idLama, kelasId, pertemuanKe, tgl,
                materiFinal.isBlank() ? null : materiFinal,
                statusAbsen, buka, tutup
        );

        jalankan("Pertemuan berhasil disimpan.", () -> {
            int idBaru = pertemuanDao.simpan(data);
            muatDaftarInternal(idBaru);
        });
    }

    public void bukaAbsen() {
        if (terpilih == null) {
            gagal("Pilih pertemuan yang akan dibuka absennya.");
            beritahu();
            return;
        }
        int id = terpilih.id();
        jalankan("Absen berhasil dibuka.", () -> {
            pertemuanDao.bukaAbsen(id);
            muatDaftarInternal(id);
        });
    }

    public void tutupAbsen() {
        if (terpilih == null) {
            gagal("Pilih pertemuan yang akan ditutup absennya.");
            beritahu();
            return;
        }
        int id = terpilih.id();
        jalankan("Absen berhasil ditutup.", () -> {
            pertemuanDao.tutupAbsen(id);
            muatDaftarInternal(id);
        });
    }

    private void muatDaftarInternal(Integer idPilih) {
        daftar = pertemuanDao.daftar(kelasId);
        if (idPilih != null) {
            PertemuanInfo data = cariDiDaftar(idPilih);
            terpilih = data;
            return;
        }
        if (terpilih != null) {
            PertemuanInfo data = cariDiDaftar(terpilih.id());
            if (data != null) {
                terpilih = data;
                return;
            }
        }
        terpilih = daftar.isEmpty() ? null : daftar.get(0);
    }

    private PertemuanInfo cariDiDaftar(int id) {
        for (PertemuanInfo data : daftar) {
            if (data.id() == id) {
                return data;
            }
        }
        return null;
    }

    private static LocalDateTime parseWaktu(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        String nilai = teks.trim().replace('T', ' ');
        try {
            return LocalDateTime.parse(nilai, FORMAT_WAKTU);
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(nilai, FORMAT_WAKTU_DETIK);
        }
    }

    public List<Item> getOpsiKelas() {
        List<Item> hasil = new ArrayList<>();
        for (KelasInfo k : kelas) {
            hasil.add(new Item(k.id(), k.label()));
        }
        return hasil;
    }

    public List<PertemuanInfo> getDaftar() {
        return daftar;
    }

    public int getKelasId() {
        return kelasId;
    }

    public PertemuanInfo getTerpilih() {
        return terpilih;
    }
}
