package viewmodel;

import dao.KelasDAO;
import dao.MahasiswaPortalDAO;
import dao.MataKuliahDAO;
import dao.UserDAO;
import model.Kelas;
import model.Mahasiswa;
import model.MataKuliah;
import model.PengaturanBiaya;
import model.Periode;
import model.User;
import util.PasswordUtil;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ViewModel khusus MahasiswaFrame. Memakai ulang ViewModel/DAO yang sudah ada
 * (MahasiswaViewModel, PeriodeViewModel, PengaturanBiayaViewModel, KeuanganViewModel,
 * KelasDAO, MataKuliahDAO, UserDAO) dan MahasiswaPortalDAO untuk data milik mahasiswa.
 */
public class MahasiswaPortalViewModel {
    private final MahasiswaPortalDAO dao = new MahasiswaPortalDAO();
    private final MahasiswaViewModel mhsVM = new MahasiswaViewModel();
    private final PeriodeViewModel periodeVM = new PeriodeViewModel();
    private final PengaturanBiayaViewModel biayaVM = new PengaturanBiayaViewModel();
    private final KeuanganViewModel keuanganVM = new KeuanganViewModel();
    private final KelasDAO kelasDAO = new KelasDAO();
    private final MataKuliahDAO mkDAO = new MataKuliahDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Pasangan kelas + mata kuliahnya, untuk tabel "Kelas Tersedia". */
    public static class KelasPilihan {
        public final Kelas kelas;
        public final MataKuliah mk;
        public KelasPilihan(Kelas kelas, MataKuliah mk) { this.kelas = kelas; this.mk = mk; }
    }

    /** Hasil hitung KHS. */
    public static class Khs {
        public List<Object[]> baris = new ArrayList<>(); // kodeMk, matakuliah, sks, nilaiAngka, grade, bobot
        public double ipSemester, ipk;
        public int sksSemester, sksLulus;
    }

    // ================= DATA DASAR =================

    public Mahasiswa cariMahasiswa(User u) throws Exception {
        if (u == null || !"mahasiswa".equals(u.getRole())) {
            throw new IllegalStateException("Silakan login sebagai mahasiswa.");
        }
        for (Mahasiswa m : mhsVM.daftar()) {
            if (m.getUserId() == u.getId()) return m;
        }
        throw new IllegalStateException("Data mahasiswa untuk akun ini tidak ditemukan.");
    }

    public List<Periode> daftarPeriode() throws Exception { return periodeVM.daftar(); }

    public Periode periodeAktif() throws Exception {
        for (Periode p : periodeVM.daftar()) if (p.isAktif()) return p;
        return null;
    }

    public static boolean dalamRentang(LocalDate buka, LocalDate tutup) {
        LocalDate hariIni = LocalDate.now();
        return buka != null && tutup != null && !hariIni.isBefore(buka) && !hariIni.isAfter(tutup);
    }

    // ================= PROFIL =================

    public void simpanProfil(Mahasiswa m, String noHp, String email, String alamat) throws Exception {
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        dao.updateKontak(m.getId(), nul(noHp), nul(email), nul(alamat));
    }

    /** Mengembalikan User terbaru (hash baru) supaya Session tetap sinkron. */
    public User gantiPassword(User u, String lama, String baru, String konfirmasi) throws Exception {
        if (lama == null || lama.isEmpty() || baru == null || baru.isEmpty()) {
            throw new IllegalArgumentException("Password lama dan password baru wajib diisi.");
        }
        if (!PasswordUtil.verify(lama, u.getPassword())) {
            throw new IllegalArgumentException("Password lama salah.");
        }
        if (!baru.equals(konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama.");
        }
        if (baru.equals(lama)) {
            throw new IllegalArgumentException("Password baru tidak boleh sama dengan password lama.");
        }
        mhsVM.resetPassword(u.getId(), baru); // sekaligus cek minimal 6 karakter
        return userDAO.findByUsername(u.getUsername());
    }

    // ================= DASHBOARD / JADWAL =================

    public List<Kelas> kelasSaya(int mahasiswaId, int periodeId) throws Exception {
        return dao.findKelasSaya(mahasiswaId, periodeId);
    }

    public static String hariIni() {
        DayOfWeek d = LocalDate.now().getDayOfWeek();
        switch (d) {
            case MONDAY: return "Senin";
            case TUESDAY: return "Selasa";
            case WEDNESDAY: return "Rabu";
            case THURSDAY: return "Kamis";
            case FRIDAY: return "Jumat";
            case SATURDAY: return "Sabtu";
            default: return "Minggu";
        }
    }

    public static String kodeMk(Kelas k) {
        String l = k.getLabelMk();
        int i = l.indexOf(" - ");
        return i < 0 ? l : l.substring(0, i);
    }

    public static String namaMk(Kelas k) {
        String l = k.getLabelMk();
        int i = l.indexOf(" - ");
        return i < 0 ? l : l.substring(i + 3);
    }

    public int totalPoinKeaktifan(int mahasiswaId) throws Exception {
        int total = 0;
        for (Object[] r : dao.findKeaktifan(mahasiswaId)) total += (Integer) r[3];
        return total;
    }

    public List<Object[]> keaktifan(int mahasiswaId) throws Exception { return dao.findKeaktifan(mahasiswaId); }

    // ================= KHS =================

    /** periodeId null = tidak ada baris semester (hanya IPK & SKS lulus). */
    public Khs hitungKhs(int mahasiswaId, Integer periodeId) throws Exception {
        List<Object[]> semua = dao.findNilaiTerkunci(mahasiswaId);
        Khs hasil = new Khs();

        double bobotSks = 0; int sks = 0;
        for (Object[] r : semua) {
            if (periodeId == null || ((Integer) r[0]).intValue() != periodeId.intValue()) continue;
            BigDecimal bobot = (BigDecimal) r[7];
            int s = (Integer) r[4];
            hasil.baris.add(new Object[]{r[2], r[3], s, r[5], r[6], bobot});
            if (bobot != null) { bobotSks += bobot.doubleValue() * s; sks += s; }
        }
        hasil.sksSemester = sks;
        hasil.ipSemester = sks == 0 ? 0 : bobotSks / sks;

        // IPK & SKS lulus: kalau satu mata kuliah diulang, dipakai nilai terbaiknya.
        Map<Integer, Object[]> terbaik = new HashMap<>();
        for (Object[] r : semua) {
            BigDecimal bobot = (BigDecimal) r[7];
            if (bobot == null) continue;
            Object[] lama = terbaik.get((Integer) r[1]);
            if (lama == null || bobot.compareTo((BigDecimal) lama[7]) > 0) terbaik.put((Integer) r[1], r);
        }
        double totalBobot = 0; int totalSks = 0, lulus = 0;
        for (Object[] r : terbaik.values()) {
            double b = ((BigDecimal) r[7]).doubleValue();
            int s = (Integer) r[4];
            totalBobot += b * s;
            totalSks += s;
            if (b > 0) lulus += s;
        }
        hasil.ipk = totalSks == 0 ? 0 : totalBobot / totalSks;
        hasil.sksLulus = lulus;
        return hasil;
    }

    // ================= REGISTRASI ULANG & KEUANGAN =================

    /** Pengaturan biaya paling spesifik (prodi + angkatan) untuk periode tsb, atau null kalau belum diatur admin. */
    private PengaturanBiaya pengaturanBiaya(Mahasiswa m, Periode p) throws Exception {
        PengaturanBiaya terbaik = null;
        int skorTerbaik = -1;
        for (PengaturanBiaya b : biayaVM.daftar()) {
            if (b.getPeriodeId() != p.getId()) continue;
            if (b.getProdiId() != null && b.getProdiId() != m.getProdiId()) continue;
            if (b.getAngkatan() != null && b.getAngkatan() != m.getAngkatan()) continue;
            int skor = (b.getProdiId() != null ? 2 : 0) + (b.getAngkatan() != null ? 1 : 0);
            if (skor > skorTerbaik) { skorTerbaik = skor; terbaik = b; }
        }
        return terbaik;
    }

    /** Biaya registrasi ulang yang diatur admin untuk mahasiswa & periode ini (null kalau belum diatur). */
    public BigDecimal biayaRegUlang(Mahasiswa m, Periode p) throws Exception {
        PengaturanBiaya b = pengaturanBiaya(m, p);
        return b == null ? null : b.getBiayaRegUlang();
    }

    /** Biaya per SKS yang diatur admin untuk mahasiswa & periode ini (null kalau belum diatur). */
    public BigDecimal biayaPerSks(Mahasiswa m, Periode p) throws Exception {
        PengaturanBiaya b = pengaturanBiaya(m, p);
        return b == null ? null : b.getBiayaPerSks();
    }

    /** Membuat tagihan registrasi ulang periode aktif bila belum ada dan biayanya sudah diatur admin. */
    public void siapkanTagihanRegUlang(Mahasiswa m, Periode p) throws Exception {
        if (p == null) return;
        BigDecimal biaya = biayaRegUlang(m, p);
        if (biaya != null) dao.buatTagihanRegUlang(m.getId(), p.getId(), biaya);
    }

    public List<Object[]> tagihan(int mahasiswaId) throws Exception { return dao.findTagihan(mahasiswaId); }
    public List<Object[]> riwayatPembayaran(int mahasiswaId) throws Exception { return dao.findRiwayatPembayaran(mahasiswaId); }
    public boolean sudahRegistrasiUlang(int mahasiswaId, int periodeId) throws Exception {
        return dao.sudahRegistrasiUlang(mahasiswaId, periodeId);
    }

    private Object[] tagihanRegUlang(int mahasiswaId, int periodeId) throws Exception {
        for (Object[] t : dao.findTagihan(mahasiswaId)) {
            if ((Integer) t[1] == periodeId && "reg_ulang".equals(t[3])) return t;
        }
        return null;
    }

    /** Membayar sisa tagihan registrasi ulang (memakai KeuanganViewModel.validasi yang sudah ada). */
    public void bayarRegUlang(Mahasiswa m, Periode p, String metode, String referensi) throws Exception {
        if (p == null) throw new IllegalArgumentException("Belum ada periode aktif.");
        if (!dalamRentang(p.getBukaReg(), p.getTutupReg())) {
            throw new IllegalArgumentException("Registrasi ulang belum dibuka atau sudah ditutup ("
                    + p.getBukaReg() + " s/d " + p.getTutupReg() + ").");
        }
        Object[] t = tagihanRegUlang(m.getId(), p.getId());
        if (t == null) throw new IllegalArgumentException("Tagihan registrasi ulang belum tersedia. Hubungi admin.");
        if ("lunas".equals(t[7])) throw new IllegalArgumentException("Tagihan registrasi ulang sudah lunas.");
        BigDecimal sisa = ((BigDecimal) t[5]).subtract((BigDecimal) t[6]);
        keuanganVM.validasi((Integer) t[0], sisa.toPlainString(), metode, referensi);
    }

    // ---------- Tagihan SKS (pelunasan) ----------

    /** Rincian tagihan pelunasan SKS: total SKS yang diambil x biaya per SKS dari pengaturan admin. */
    public static class RincianTagihanSks {
        public int totalSks;
        public BigDecimal biayaPerSks = BigDecimal.ZERO;
        public BigDecimal total = BigDecimal.ZERO;         // totalSks x biayaPerSks
        public BigDecimal sudahDibayar = BigDecimal.ZERO;
        public BigDecimal sisa = BigDecimal.ZERO;          // yang masih harus dibayar (>= 0)
    }

    /**
     * Menghitung tagihan SKS periode aktif dari KST mahasiswa. Melempar IllegalArgumentException
     * (pesannya siap ditampilkan) kalau belum bisa dihitung: belum ada KST / SKS, atau biaya belum diatur.
     */
    public RincianTagihanSks rincianTagihanSks(Mahasiswa m, Periode p) throws Exception {
        if (p == null) throw new IllegalArgumentException("Belum ada periode aktif.");
        Object[] kst = dao.findKst(m.getId(), p.getId());
        if (kst == null) throw new IllegalArgumentException("Lakukan registrasi ulang terlebih dahulu.");
        int totalSks = (Integer) kst[1];
        if (totalSks <= 0) throw new IllegalArgumentException("Ambil minimal satu kelas terlebih dahulu.");
        BigDecimal perSks = biayaPerSks(m, p);
        if (perSks == null) {
            throw new IllegalArgumentException("Biaya per SKS untuk periode ini belum diatur admin. Hubungi admin.");
        }

        RincianTagihanSks r = new RincianTagihanSks();
        r.totalSks = totalSks;
        r.biayaPerSks = perSks;
        r.total = perSks.multiply(BigDecimal.valueOf(totalSks));
        for (Object[] t : dao.findTagihan(m.getId())) {
            if ((Integer) t[1] == p.getId() && "pelunasan".equals(t[3])) {
                r.sudahDibayar = (BigDecimal) t[6];
                break;
            }
        }
        r.sisa = r.total.subtract(r.sudahDibayar).max(BigDecimal.ZERO);
        return r;
    }

    /**
     * Membayar sisa tagihan SKS periode aktif. Tagihan 'pelunasan' dibuat / disesuaikan dulu dengan SKS
     * terbaru, lalu pembayaran dicatat lewat KeuanganViewModel.validasi (yang sudah dipakai admin).
     */
    public void bayarTagihanSks(Mahasiswa m, Periode p, String metode) throws Exception {
        RincianTagihanSks r = rincianTagihanSks(m, p);
        if (r.sisa.signum() <= 0) throw new IllegalArgumentException("Tagihan SKS sudah lunas.");
        int tagihanId = dao.siapkanTagihanSks(m.getId(), p.getId(), r.totalSks, r.total);
        String referensi = "PAY-" + java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "-" + tagihanId;
        keuanganVM.validasi(tagihanId, r.sisa.toPlainString(), metode, referensi);
    }

    /**
     * Menyiapkan (membuat / menyesuaikan) tagihan SKS periode aktif dari SKS yang diambil, supaya langsung
     * tampil di tabel tagihan. Diam-diam dilewati kalau belum bisa dihitung (belum ada SKS / biaya belum diatur).
     */
    public void siapkanTagihanSks(Mahasiswa m, Periode p) throws Exception {
        if (p == null) return;
        RincianTagihanSks r;
        try {
            r = rincianTagihanSks(m, p);
        } catch (IllegalArgumentException e) {
            return;
        }
        dao.siapkanTagihanSks(m.getId(), p.getId(), r.totalSks, r.total);
    }

    /**
     * Membayar sisa satu tagihan dari tabel tagihan (baris dari tagihan()). Tagihan SKS periode aktif
     * selalu dihitung ulang dari SKS yang diambil; registrasi ulang periode aktif lewat bayarRegUlang;
     * tagihan periode lain dibayar sebesar sisanya.
     */
    public void bayarTagihan(Mahasiswa m, Periode aktif, Object[] t, String metode) throws Exception {
        if (t == null) throw new IllegalArgumentException("Pilih tagihan di tabel dulu.");
        if ("lunas".equals(t[7])) throw new IllegalArgumentException("Tagihan ini sudah lunas.");
        String waktu = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        boolean periodeAktif = aktif != null && (Integer) t[1] == aktif.getId();
        if (periodeAktif && "pelunasan".equals(t[3])) {
            bayarTagihanSks(m, aktif, metode);
        } else if (periodeAktif && "reg_ulang".equals(t[3])) {
            bayarRegUlang(m, aktif, metode, "REG-" + waktu + "-" + m.getId());
        } else {
            BigDecimal sisa = ((BigDecimal) t[5]).subtract((BigDecimal) t[6]);
            keuanganVM.validasi((Integer) t[0], sisa.toPlainString(), metode, "PAY-" + waktu + "-" + t[0]);
        }
    }

    public void registrasiUlang(Mahasiswa m, Periode p) throws Exception {
        if (p == null) throw new IllegalArgumentException("Belum ada periode aktif.");
        if (!dalamRentang(p.getBukaReg(), p.getTutupReg())) {
            throw new IllegalArgumentException("Registrasi ulang belum dibuka atau sudah ditutup.");
        }
        if (dao.sudahRegistrasiUlang(m.getId(), p.getId())) {
            throw new IllegalArgumentException("Anda sudah melakukan registrasi ulang pada periode ini.");
        }
        Object[] t = tagihanRegUlang(m.getId(), p.getId());
        if (t == null || !"lunas".equals(t[7])) {
            throw new IllegalArgumentException("Lunasi tagihan registrasi ulang terlebih dahulu.");
        }
        if (m.getDosenWaliId() == null) {
            throw new IllegalArgumentException("Anda belum memiliki dosen wali. Hubungi admin.");
        }
        dao.registrasiUlang(m.getId(), p.getId(), m.getDosenWaliId());
    }

    // ================= RMK / KST =================

    public Object[] kst(int mahasiswaId, int periodeId) throws Exception { return dao.findKst(mahasiswaId, periodeId); }
    public List<Object[]> kstDetail(int kstId) throws Exception { return dao.findKstDetail(kstId); }

    /** KST boleh diubah selama belum diajukan, atau kalau ditolak dosen wali. */
    public static boolean kstBisaDiubah(Object[] kst) {
        if (kst == null) return false;
        return "disetujui".equals(kst[3]) && !"rmk_selesai".equals(kst[5]);
    }

    /** Kelas periode aktif untuk prodi mahasiswa yang belum diambil, disaring kata kunci (kode/nama MK, dosen). */
    public List<KelasPilihan> kelasTersedia(Mahasiswa m, Periode p, String kataKunci) throws Exception {
        Map<Integer, MataKuliah> mkById = new HashMap<>();
        for (MataKuliah mk : mkDAO.findAll()) mkById.put(mk.getId(), mk);

        Set<Integer> sudahDiambil = new HashSet<>();
        for (Kelas k : dao.findKelasSaya(m.getId(), p.getId())) sudahDiambil.add(k.getId());

        String kw = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        List<KelasPilihan> hasil = new ArrayList<>();
        for (Kelas k : kelasDAO.findAll()) {
            if (k.getPeriodeId() != p.getId() || sudahDiambil.contains(k.getId())) continue;
            MataKuliah mk = mkById.get(k.getMatakuliahId());
            if (mk == null || !mk.isAktif() || mk.getProdiId() != m.getProdiId()) continue;
            if (!kw.isEmpty() && !k.getLabelMk().toLowerCase().contains(kw)
                    && !k.getNamaDosen().toLowerCase().contains(kw)) continue;
            hasil.add(new KelasPilihan(k, mk));
        }
        return hasil;
    }

    private void cekBukaRmk(Periode p, Object[] kst) {
        if (p == null) throw new IllegalArgumentException("Belum ada periode aktif.");
        if (!dalamRentang(p.getBukaRmk(), p.getTutupRmk())) {
            throw new IllegalArgumentException("RMK belum dibuka atau sudah ditutup ("
                    + p.getBukaRmk() + " s/d " + p.getTutupRmk() + ").");
        }
        if (kst == null) throw new IllegalArgumentException("Lakukan registrasi ulang terlebih dahulu.");
        
        if (!"disetujui".equals(kst[3])) {
    throw new IllegalArgumentException("Perwalian belum disetujui dosen wali.");
}
    if (!kstBisaDiubah(kst)) {
    throw new IllegalArgumentException("RMK sudah diselesaikan dan tidak bisa diubah.");
}
    }

    public void ambilKelas(Mahasiswa m, Periode p, KelasPilihan pilihan) throws Exception {
        if (pilihan == null) throw new IllegalArgumentException("Pilih kelas di tabel dulu.");
        Object[] kst = dao.findKst(m.getId(), p.getId());
        cekBukaRmk(p, kst);

        Kelas k = pilihan.kelas;
        MataKuliah mk = pilihan.mk;
        List<Kelas> saya = dao.findKelasSaya(m.getId(), p.getId());

        for (Kelas s : saya) {
            if (s.getMatakuliahId() == k.getMatakuliahId()) {
                throw new IllegalArgumentException("Mata kuliah ini sudah Anda ambil di kelas lain.");
            }
            if (s.getHari().equals(k.getHari()) && s.getJamMulai().isBefore(k.getJamSelesai())
                    && s.getJamSelesai().isAfter(k.getJamMulai())) {
                throw new IllegalArgumentException("Jadwal bentrok dengan " + s.getLabelMk() + " ("
                        + s.getJamMulai() + "-" + s.getJamSelesai() + ").");
            }
        }
        int total = (Integer) kst[1], batas = (Integer) kst[2];
        if (total + mk.getSks() > batas) {
            throw new IllegalArgumentException("Melebihi batas SKS (" + total + " + " + mk.getSks() + " > " + batas + ").");
        }
        if (k.getJumlahTerisi() >= k.getKapasitas()) {
            throw new IllegalArgumentException("Kelas sudah penuh.");
        }
        if (mk.getPrasyaratId() != null) {
            boolean lulus = false;
            for (Object[] r : dao.findNilaiTerkunci(m.getId())) {
                BigDecimal bobot = (BigDecimal) r[7];
                if (((Integer) r[1]).intValue() == mk.getPrasyaratId().intValue() && bobot != null && bobot.signum() > 0) { lulus = true; break; }
            }
            if (!lulus) {
                throw new IllegalArgumentException("Prasyarat belum terpenuhi: lulus " + mk.getKodePrasyarat() + " dulu.");
            }
        }
        dao.ambilKelas((Integer) kst[0], k.getId());
    }

    public void hapusKelas(Mahasiswa m, Periode p, int kelasId) throws Exception {
        Object[] kst = dao.findKst(m.getId(), p.getId());
        cekBukaRmk(p, kst);
        dao.hapusKelas((Integer) kst[0], kelasId);
    }

    public void ajukanKeDosenWali(Mahasiswa m, Periode p) throws Exception {
        Object[] kst = dao.findKst(m.getId(), p.getId());
        cekBukaRmk(p, kst);
        if ((Integer) kst[1] <= 0) throw new IllegalArgumentException("Ambil minimal satu kelas sebelum mengajukan.");
        dao.ajukanKst((Integer) kst[0]);
    }

    // ================= PRESENSI =================

    public List<Object[]> riwayatPresensi(int mahasiswaId, int kelasId) throws Exception {
        return dao.findPertemuan(mahasiswaId, kelasId);
    }

    /** Urutan: hadir, izin, sakit, alpa. Pertemuan yang sudah ditutup tanpa catatan dihitung alpa. */
    public static int[] ringkasPresensi(List<Object[]> baris) {
        int[] n = new int[4];
        for (Object[] r : baris) {
            String saya = (String) r[5];
            if (saya == null) {
                if ("ditutup".equals(r[4])) n[3]++;
                continue;
            }
            switch (saya) {
                case "hadir": n[0]++; break;
                case "izin": n[1]++; break;
                case "sakit": n[2]++; break;
                default: n[3]++;
            }
        }
        return n;
    }

    public void absenSekarang(Mahasiswa m, List<Object[]> baris) throws Exception {
        for (Object[] r : baris) {
            if ("dibuka".equals(r[4])) {
                if ("hadir".equals(r[5])) throw new IllegalArgumentException("Anda sudah absen pada pertemuan ini.");
                dao.absen(m.getId(), (Integer) r[0]);
                return;
            }
        }
        throw new IllegalArgumentException("Tidak ada pertemuan yang absensinya sedang dibuka.");
    }

    // ================= TUGAS =================

    public List<Object[]> daftarTugas(int mahasiswaId, int kelasId) throws Exception {
        return dao.findTugas(mahasiswaId, kelasId);
    }

    /** tugas = baris dari daftarTugas(). File disalin ke folder uploads/tugas, yang disimpan di DB adalah path relatifnya. */
    public void kirimTugas(Mahasiswa m, Object[] tugas, File file, String jawabanTeks) throws Exception {
        if (tugas == null) throw new IllegalArgumentException("Pilih tugas di tabel dulu.");
        int tugasId = (Integer) tugas[0];
        String tipe = (String) tugas[3];
        String pathSimpan = null;
        String teks = null;

        if ("teks".equals(tipe)) {
            if (jawabanTeks == null || jawabanTeks.isBlank()) throw new IllegalArgumentException("Jawaban teks wajib diisi.");
            teks = jawabanTeks.trim();
        } else {
            if (file == null || !file.isFile()) throw new IllegalArgumentException("Pilih file tugas dulu.");
            String format = (String) tugas[4];
            if (format != null && !format.isBlank()) {
                String nama = file.getName().toLowerCase();
                int titik = nama.lastIndexOf('.');
                String ext = titik < 0 ? "" : nama.substring(titik + 1);
                boolean cocok = false;
                for (String f : format.toLowerCase().split("[,;/\\s]+")) {
                    if (f.replace(".", "").equals(ext)) { cocok = true; break; }
                }
                if (!cocok) throw new IllegalArgumentException("Format file harus: " + format + ".");
            }
            long maks = ((Integer) tugas[5]) * 1024L * 1024L;
            if (file.length() > maks) throw new IllegalArgumentException("Ukuran file melebihi " + tugas[5] + " MB.");

            Path folder = Paths.get("uploads", "tugas");
            Files.createDirectories(folder);
            Path tujuan = folder.resolve(tugasId + "_" + m.getNim() + "_" + System.currentTimeMillis()
                    + "_" + file.getName().replaceAll("[^A-Za-z0-9._-]", "_"));
            Files.copy(file.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);
            pathSimpan = tujuan.toString().replace('\\', '/');
        }
        dao.kirimTugas(m.getId(), tugasId, pathSimpan, teks);
    }

    private String nul(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
