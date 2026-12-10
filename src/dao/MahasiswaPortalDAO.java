package dao;

import model.Kelas;
import util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO khusus MahasiswaFrame (data milik mahasiswa yang sedang login).
 * Gaya sama dengan DashboardDAO / KeuanganDAO: baris tabel dikembalikan sebagai Object[].
 * Susunan kolom tiap Object[] dijelaskan di komentar masing-masing method.
 */
public class MahasiswaPortalDAO {

    private static final String URUT_HARI = "FIELD(k.hari, 'Senin','Selasa','Rabu','Kamis','Jumat','Sabtu')";

    // ================= PROFIL =================

    public void updateKontak(int mahasiswaId, String noHp, String email, String alamat) throws SQLException {
        String sql = "UPDATE mahasiswa SET no_hp = ?, email = ?, alamat = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noHp);
            ps.setString(2, email);
            ps.setString(3, alamat);
            ps.setInt(4, mahasiswaId);
            ps.executeUpdate();
        }
    }

    // ================= REGISTRASI ULANG & TAGIHAN =================

    public boolean sudahRegistrasiUlang(int mahasiswaId, int periodeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registrasi_ulang "
                   + "WHERE mahasiswa_id = ? AND periode_id = ? AND status = 'sudah'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Membuat tagihan registrasi ulang kalau belum ada (aman dipanggil berulang).
    public void buatTagihanRegUlang(int mahasiswaId, int periodeId, BigDecimal jumlah) throws SQLException {
        String sql = "INSERT INTO tagihan (mahasiswa_id, periode_id, jenis, jumlah) "
                   + "SELECT ?, ?, 'reg_ulang', ? FROM DUAL WHERE NOT EXISTS ("
                   + "SELECT 1 FROM tagihan WHERE mahasiswa_id = ? AND periode_id = ? AND jenis = 'reg_ulang')";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, periodeId);
            ps.setBigDecimal(3, jumlah);
            ps.setInt(4, mahasiswaId);
            ps.setInt(5, periodeId);
            ps.executeUpdate();
        }
    }

    // Membuat tagihan pelunasan SKS (jenis 'pelunasan') untuk satu periode, atau menyesuaikannya
    // kalau sudah ada: total_sks & jumlah diperbarui mengikuti SKS yang diambil sekarang, status
    // dihitung ulang dari sudah_dibayar (tagihan lunas yang SKS-nya bertambah menjadi 'belum' lagi).
    // Mengembalikan id tagihan.
    public int siapkanTagihanSks(int mahasiswaId, int periodeId, int totalSks, BigDecimal jumlah) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Integer id = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT id FROM tagihan WHERE mahasiswa_id = ? AND periode_id = ? "
                      + "AND jenis = 'pelunasan' LIMIT 1 FOR UPDATE")) {
                    ps.setInt(1, mahasiswaId);
                    ps.setInt(2, periodeId);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) id = rs.getInt(1); }
                }
                if (id == null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO tagihan (mahasiswa_id, periode_id, jenis, total_sks, jumlah) "
                          + "VALUES (?, ?, 'pelunasan', ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, mahasiswaId);
                        ps.setInt(2, periodeId);
                        ps.setInt(3, totalSks);
                        ps.setBigDecimal(4, jumlah);
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            rs.next();
                            id = rs.getInt(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE tagihan SET total_sks = ?, jumlah = ?, "
                          + "status = IF(sudah_dibayar >= ?, 'lunas', 'belum'), "
                          + "tgl_bayar = IF(sudah_dibayar >= ?, COALESCE(tgl_bayar, NOW()), NULL) "
                          + "WHERE id = ?")) {
                        ps.setInt(1, totalSks);
                        ps.setBigDecimal(2, jumlah);
                        ps.setBigDecimal(3, jumlah);
                        ps.setBigDecimal(4, jumlah);
                        ps.setInt(5, id);
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Kolom: 0 id, 1 periodeId, 2 periode, 3 jenis, 4 totalSks(Integer/null), 5 jumlah,
    //        6 sudahDibayar, 7 status, 8 tglBayar(Timestamp/null)
    public List<Object[]> findTagihan(int mahasiswaId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.id, t.periode_id, CONCAT(p.tahun_ajaran, ' ', p.semester) AS periode, "
                   + "t.jenis, t.total_sks, t.jumlah, t.sudah_dibayar, t.status, t.tgl_bayar "
                   + "FROM tagihan t JOIN periode_akademik p ON p.id = t.periode_id "
                   + "WHERE t.mahasiswa_id = ? ORDER BY t.id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int sks = rs.getInt("total_sks");
                    Integer totalSks = rs.wasNull() ? null : sks;
                    list.add(new Object[]{rs.getInt("id"), rs.getInt("periode_id"), rs.getString("periode"),
                        rs.getString("jenis"), totalSks, rs.getBigDecimal("jumlah"),
                        rs.getBigDecimal("sudah_dibayar"), rs.getString("status"),
                        rs.getTimestamp("tgl_bayar")});
                }
            }
        }
        return list;
    }

    // Kolom: 0 tglBayar, 1 jumlah, 2 metode, 3 referensi
    public List<Object[]> findRiwayatPembayaran(int mahasiswaId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT py.tgl_bayar, py.jumlah_bayar, py.metode, py.referensi "
                   + "FROM pembayaran py JOIN tagihan t ON t.id = py.tagihan_id "
                   + "WHERE t.mahasiswa_id = ? ORDER BY py.tgl_bayar DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getTimestamp("tgl_bayar"), rs.getBigDecimal("jumlah_bayar"),
                        rs.getString("metode"), rs.getString("referensi")});
                }
            }
        }
        return list;
    }

    // Transaksi: tandai registrasi ulang 'sudah' + siapkan KST periode tsb.
    public void registrasiUlang(int mahasiswaId, int periodeId, int dosenWaliId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                boolean adaRegistrasi;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT id FROM registrasi_ulang WHERE mahasiswa_id = ? AND periode_id = ? LIMIT 1")) {
                    ps.setInt(1, mahasiswaId);
                    ps.setInt(2, periodeId);
                    try (ResultSet rs = ps.executeQuery()) { adaRegistrasi = rs.next(); }
                }
                String sqlReg = adaRegistrasi
                    ? "UPDATE registrasi_ulang SET status = 'sudah', tanggal = NOW() "
                      + "WHERE mahasiswa_id = ? AND periode_id = ?"
                    : "INSERT INTO registrasi_ulang (mahasiswa_id, periode_id, status, tanggal) "
                      + "VALUES (?, ?, 'sudah', NOW())";
                try (PreparedStatement ps = c.prepareStatement(sqlReg)) {
                    ps.setInt(1, mahasiswaId);
                    ps.setInt(2, periodeId);
                    ps.executeUpdate();
                }

                Integer kstId = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT id FROM kst WHERE mahasiswa_id = ? AND periode_id = ? LIMIT 1")) {
                    ps.setInt(1, mahasiswaId);
                    ps.setInt(2, periodeId);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) kstId = rs.getInt(1); }
                }
                if (kstId == null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO kst (mahasiswa_id, periode_id, dosen_wali_id, status_semester) "
                          + "VALUES (?, ?, ?, 'sudah_reg_ulang')")) {
                        ps.setInt(1, mahasiswaId);
                        ps.setInt(2, periodeId);
                        ps.setInt(3, dosenWaliId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE kst SET status_semester = 'sudah_reg_ulang' "
                          + "WHERE id = ? AND status_semester = 'belum_reg_ulang'")) {
                        ps.setInt(1, kstId);
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ================= RMK / KST =================

    // Kolom: 0 id, 1 totalSks, 2 batasSks, 3 statusPerwalian, 4 catatanWali(String/null),
    //        5 statusSemester. Mengembalikan null kalau KST belum ada.
    public Object[] findKst(int mahasiswaId, int periodeId) throws SQLException {
        String sql = "SELECT id, total_sks, batas_sks, status_perwalian, catatan_wali, status_semester "
                   + "FROM kst WHERE mahasiswa_id = ? AND periode_id = ? LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{rs.getInt("id"), rs.getInt("total_sks"), rs.getInt("batas_sks"),
                        rs.getString("status_perwalian"), rs.getString("catatan_wali"),
                        rs.getString("status_semester")};
                }
            }
        }
        return null;
    }

    // Kelas yang sudah diambil mahasiswa pada satu periode (dipakai jadwal, presensi, tugas, cek bentrok).
    public List<Kelas> findKelasSaya(int mahasiswaId, int periodeId) throws SQLException {
        List<Kelas> list = new ArrayList<>();
        String sql = "SELECT k.*, CONCAT(pa.tahun_ajaran, ' ', pa.semester) AS label_periode, "
                   + "CONCAT(mk.kode_mk, ' - ', mk.nama) AS label_mk, d.nama AS nama_dosen, "
                   + "r.kode AS kode_ruang "
                   + "FROM kst_detail kd JOIN kst s ON s.id = kd.kst_id "
                   + "JOIN kelas k ON k.id = kd.kelas_id "
                   + "JOIN periode_akademik pa ON pa.id = k.periode_id "
                   + "JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "JOIN dosen d ON d.id = k.dosen_id JOIN ruang r ON r.id = k.ruang_id "
                   + "WHERE s.mahasiswa_id = ? AND s.periode_id = ? "
                   + "ORDER BY " + URUT_HARI + ", k.jam_mulai";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Kelas(rs.getInt("id"), rs.getInt("matakuliah_id"),
                        rs.getInt("periode_id"), rs.getInt("dosen_id"), rs.getInt("ruang_id"),
                        rs.getString("nama_kelas"), rs.getString("hari"),
                        rs.getTime("jam_mulai").toLocalTime(), rs.getTime("jam_selesai").toLocalTime(),
                        rs.getInt("kapasitas"), rs.getInt("jumlah_terisi"),
                        rs.getString("label_periode"), rs.getString("label_mk"),
                        rs.getString("nama_dosen"), rs.getString("kode_ruang")));
                }
            }
        }
        return list;
    }

    // Kolom: 0 kelasId, 1 kodeMk, 2 matakuliah, 3 sks, 4 namaKelas, 5 jadwal(String), 6 tglAmbil(Timestamp)
    public List<Object[]> findKstDetail(int kstId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT k.id, mk.kode_mk, mk.nama, mk.sks, k.nama_kelas, k.hari, "
                   + "k.jam_mulai, k.jam_selesai, kd.tgl_ambil "
                   + "FROM kst_detail kd JOIN kelas k ON k.id = kd.kelas_id "
                   + "JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "WHERE kd.kst_id = ? ORDER BY kd.tgl_ambil, kd.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kstId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String jadwal = rs.getString("hari") + " "
                        + rs.getTime("jam_mulai").toLocalTime() + "-"
                        + rs.getTime("jam_selesai").toLocalTime();
                    list.add(new Object[]{rs.getInt("id"), rs.getString("kode_mk"), rs.getString("nama"),
                        rs.getInt("sks"), rs.getString("nama_kelas"), jadwal, rs.getTimestamp("tgl_ambil")});
                }
            }
        }
        return list;
    }

    // Transaksi: tambah kelas ke KST, naikkan jumlah_terisi (atomik terhadap kapasitas), hitung ulang total SKS.
    public void ambilKelas(int kstId, int kelasId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE kelas SET jumlah_terisi = jumlah_terisi + 1 "
                      + "WHERE id = ? AND jumlah_terisi < kapasitas")) {
                    ps.setInt(1, kelasId);
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalArgumentException("Kelas sudah penuh.");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO kst_detail (kst_id, kelas_id) VALUES (?, ?)")) {
                    ps.setInt(1, kstId);
                    ps.setInt(2, kelasId);
                    ps.executeUpdate();
                }
                hitungUlangSks(c, kstId);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void hapusKelas(int kstId, int kelasId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int terhapus;
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM kst_detail WHERE kst_id = ? AND kelas_id = ?")) {
                    ps.setInt(1, kstId);
                    ps.setInt(2, kelasId);
                    terhapus = ps.executeUpdate();
                }
                if (terhapus > 0) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE kelas SET jumlah_terisi = GREATEST(jumlah_terisi - ?, 0) WHERE id = ?")) {
                        ps.setInt(1, terhapus);
                        ps.setInt(2, kelasId);
                        ps.executeUpdate();
                    }
                }
                hitungUlangSks(c, kstId);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void ajukanKst(int kstId) throws SQLException {
        String sql = "UPDATE kst SET status_semester = 'rmk_selesai' "
           + "WHERE id = ? AND status_perwalian = 'disetujui'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kstId);
            ps.executeUpdate();
        }
    }

    private void hitungUlangSks(Connection c, int kstId) throws SQLException {
        String sql = "UPDATE kst SET total_sks = (SELECT COALESCE(SUM(mk.sks), 0) FROM kst_detail kd "
                   + "JOIN kelas k ON k.id = kd.kelas_id JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "WHERE kd.kst_id = ?) WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kstId);
            ps.setInt(2, kstId);
            ps.executeUpdate();
        }
    }

    // ================= PRESENSI =================

    // Kolom: 0 pertemuanId, 1 pertemuanKe, 2 tanggal(Date), 3 materi, 4 statusAbsen(belum_dibuka/dibuka/ditutup),
    //        5 statusSaya(String/null), 6 waktuAbsen(Timestamp/null)
    public List<Object[]> findPertemuan(int mahasiswaId, int kelasId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.id, p.pertemuan_ke, p.tanggal, p.materi, p.status_absen, "
                   + "pr.status AS status_saya, pr.waktu_absen "
                   + "FROM pertemuan p LEFT JOIN presensi pr "
                   + "ON pr.pertemuan_id = p.id AND pr.mahasiswa_id = ? "
                   + "WHERE p.kelas_id = ? ORDER BY p.pertemuan_ke";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getInt("id"), rs.getInt("pertemuan_ke"), rs.getDate("tanggal"),
                        rs.getString("materi"), rs.getString("status_absen"), rs.getString("status_saya"),
                        rs.getTimestamp("waktu_absen")});
                }
            }
        }
        return list;
    }

    // Mahasiswa menekan "Absen Sekarang": hanya sah kalau terdaftar di kelas & absensi sedang dibuka.
    public void absen(int mahasiswaId, int pertemuanId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            String statusAbsen = null;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT p.status_absen FROM pertemuan p "
                  + "JOIN kst_detail kd ON kd.kelas_id = p.kelas_id "
                  + "JOIN kst s ON s.id = kd.kst_id "
                  + "WHERE p.id = ? AND s.mahasiswa_id = ? LIMIT 1")) {
                ps.setInt(1, pertemuanId);
                ps.setInt(2, mahasiswaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) statusAbsen = rs.getString(1);
                }
            }
            if (statusAbsen == null) throw new IllegalArgumentException("Anda tidak terdaftar di kelas ini.");
            if (!statusAbsen.equals("dibuka")) throw new IllegalArgumentException("Absensi tidak sedang dibuka.");

            Integer presensiId = null;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM presensi WHERE pertemuan_id = ? AND mahasiswa_id = ? LIMIT 1")) {
                ps.setInt(1, pertemuanId);
                ps.setInt(2, mahasiswaId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) presensiId = rs.getInt(1); }
            }
            String sql = presensiId == null
                ? "INSERT INTO presensi (status, waktu_absen, pertemuan_id, mahasiswa_id) VALUES ('hadir', NOW(), ?, ?)"
                : "UPDATE presensi SET status = 'hadir', waktu_absen = NOW() WHERE pertemuan_id = ? AND mahasiswa_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, pertemuanId);
                ps.setInt(2, mahasiswaId);
                ps.executeUpdate();
            }
        }
    }

    // ================= TUGAS =================

    // Kolom: 0 tugasId, 1 judul, 2 deadline(Timestamp), 3 tipe(file/teks), 4 formatFile(String/null),
    //        5 maxSizeMb, 6 deskripsi, 7 statusKirim(tepat_waktu/terlambat/null), 8 nilai(BigDecimal/null),
    //        9 komentar, 10 jawabanTeks, 11 filePath
    public List<Object[]> findTugas(int mahasiswaId, int kelasId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.id, t.judul, t.deadline, t.tipe_pengumpulan, t.format_file, t.max_size_mb, "
                   + "t.deskripsi, pt.status, pt.nilai, pt.komentar, pt.jawaban_teks, pt.file_path "
                   + "FROM tugas t LEFT JOIN pengumpulan_tugas pt "
                   + "ON pt.tugas_id = t.id AND pt.mahasiswa_id = ? "
                   + "WHERE t.kelas_id = ? ORDER BY t.deadline DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getInt("id"), rs.getString("judul"), rs.getTimestamp("deadline"),
                        rs.getString("tipe_pengumpulan"), rs.getString("format_file"), rs.getInt("max_size_mb"),
                        rs.getString("deskripsi"), rs.getString("status"), rs.getBigDecimal("nilai"),
                        rs.getString("komentar"), rs.getString("jawaban_teks"), rs.getString("file_path")});
                }
            }
        }
        return list;
    }

    // Kirim / kirim ulang tugas (selama belum dinilai). Status tepat_waktu/terlambat ditentukan dari deadline.
    public void kirimTugas(int mahasiswaId, int tugasId, String filePath, String jawabanTeks) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            Timestamp deadline = null;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT t.deadline FROM tugas t "
                  + "JOIN kst_detail kd ON kd.kelas_id = t.kelas_id "
                  + "JOIN kst s ON s.id = kd.kst_id "
                  + "WHERE t.id = ? AND s.mahasiswa_id = ? LIMIT 1")) {
                ps.setInt(1, tugasId);
                ps.setInt(2, mahasiswaId);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) deadline = rs.getTimestamp(1); }
            }
            if (deadline == null) throw new IllegalArgumentException("Anda tidak terdaftar di kelas tugas ini.");

            Integer pengumpulanId = null;
            boolean sudahDinilai = false;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, nilai FROM pengumpulan_tugas WHERE tugas_id = ? AND mahasiswa_id = ? "
                  + "ORDER BY id DESC LIMIT 1")) {
                ps.setInt(1, tugasId);
                ps.setInt(2, mahasiswaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        pengumpulanId = rs.getInt("id");
                        sudahDinilai = rs.getBigDecimal("nilai") != null;
                    }
                }
            }
            if (sudahDinilai) throw new IllegalArgumentException("Tugas sudah dinilai dosen, tidak bisa dikirim ulang.");

            Timestamp sekarang = new Timestamp(System.currentTimeMillis());
            String status = sekarang.after(deadline) ? "terlambat" : "tepat_waktu";
            if (pengumpulanId == null) {
                String sql = "INSERT INTO pengumpulan_tugas (tugas_id, mahasiswa_id, file_path, jawaban_teks, "
                           + "waktu_kirim, status) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, tugasId);
                    ps.setInt(2, mahasiswaId);
                    ps.setString(3, filePath);
                    ps.setString(4, jawabanTeks);
                    ps.setTimestamp(5, sekarang);
                    ps.setString(6, status);
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE pengumpulan_tugas SET file_path = ?, jawaban_teks = ?, waktu_kirim = ?, "
                           + "status = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, filePath);
                    ps.setString(2, jawabanTeks);
                    ps.setTimestamp(3, sekarang);
                    ps.setString(4, status);
                    ps.setInt(5, pengumpulanId);
                    ps.executeUpdate();
                }
            }
        }
    }

    // ================= KHS / NILAI =================

    // Hanya nilai yang sudah dikunci dosen.
    // Kolom: 0 periodeId, 1 matakuliahId, 2 kodeMk, 3 matakuliah, 4 sks, 5 nilaiAngka,
    //        6 grade, 7 bobot(BigDecimal/null)
    public List<Object[]> findNilaiTerkunci(int mahasiswaId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT k.periode_id, mk.id AS mk_id, mk.kode_mk, mk.nama, mk.sks, "
                   + "na.nilai_angka, na.grade, sn.bobot "
                   + "FROM nilai_akhir na JOIN kelas k ON k.id = na.kelas_id "
                   + "JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "LEFT JOIN skala_nilai sn ON sn.grade = na.grade "
                   + "WHERE na.mahasiswa_id = ? AND na.status = 'terkunci' "
                   + "ORDER BY k.periode_id, mk.kode_mk";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getInt("periode_id"), rs.getInt("mk_id"), rs.getString("kode_mk"),
                        rs.getString("nama"), rs.getInt("sks"), rs.getBigDecimal("nilai_angka"),
                        rs.getString("grade"), rs.getBigDecimal("bobot")});
                }
            }
        }
        return list;
    }

    // ================= KEAKTIFAN =================

    // Kolom: 0 periode, 1 kegiatan, 2 tingkat, 3 poin
    public List<Object[]> findKeaktifan(int mahasiswaId) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT CONCAT(pa.tahun_ajaran, ' ', pa.semester) AS periode, ka.nama_kegiatan, "
                   + "ka.tingkat, ka.poin FROM keaktifan_mahasiswa ka "
                   + "JOIN periode_akademik pa ON pa.id = ka.periode_id "
                   + "WHERE ka.mahasiswa_id = ? ORDER BY ka.periode_id DESC, ka.id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString("periode"), rs.getString("nama_kegiatan"),
                        rs.getString("tingkat"), rs.getInt("poin")});
                }
            }
        }
        return list;
    }
}
