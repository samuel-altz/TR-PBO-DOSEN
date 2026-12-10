package dao;

import util.DaoUtil;
import util.Koneksi;
import model.PertemuanInfo;
import model.Pertemuan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Pertemuan & Absen. */
public class PertemuanDao {

    public List<PertemuanInfo> daftar(int kelasId) {
        String sql = """
                SELECT id, kelas_id, pertemuan_ke, tanggal, materi,
                       status_absen, waktu_buka, waktu_tutup
                FROM pertemuan
                WHERE kelas_id = ?
                ORDER BY pertemuan_ke DESC
                """;
        return Koneksi.baca(koneksi -> {
            List<PertemuanInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, kelasId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new PertemuanInfo(
                                rs.getInt("id"),
                                rs.getInt("kelas_id"),
                                rs.getInt("pertemuan_ke"),
                                DaoUtil.tanggal(rs, "tanggal"),
                                DaoUtil.teksAtauKosong(rs, "materi"),
                                rs.getString("status_absen"),
                                DaoUtil.waktu(rs, "waktu_buka"),
                                DaoUtil.waktu(rs, "waktu_tutup")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Insert jika id = 0, update jika id > 0. Mengembalikan id pertemuan. */
    public int simpan(Pertemuan pertemuan) {
        return Koneksi.transaksi(koneksi -> {
            if (pertemuan.id() > 0) {
                simpanUpdate(koneksi, pertemuan);
                return pertemuan.id();
            }

            // Hindari duplikasi pertemuan ke-n pada kelas yang sama.
            try (PreparedStatement cari = koneksi.prepareStatement(
                    "SELECT id FROM pertemuan WHERE kelas_id = ? AND pertemuan_ke = ? LIMIT 1")) {
                cari.setInt(1, pertemuan.kelasId());
                cari.setInt(2, pertemuan.pertemuanKe());
                try (ResultSet rs = cari.executeQuery()) {
                    if (rs.next()) {
                        int idLama = rs.getInt("id");
                        simpanUpdate(koneksi, new Pertemuan(
                                idLama, pertemuan.kelasId(), pertemuan.pertemuanKe(),
                                pertemuan.tanggal(), pertemuan.materi(), pertemuan.statusAbsen(),
                                pertemuan.waktuBuka(), pertemuan.waktuTutup()));
                        return idLama;
                    }
                }
            }

            String sql = """
                    INSERT INTO pertemuan
                        (kelas_id, pertemuan_ke, tanggal, materi, status_absen, waktu_buka, waktu_tutup)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                isiParameter(ps, pertemuan);
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        return kunci.getInt(1);
                    }
                }
            }
            throw new SQLException("Gagal menyimpan pertemuan.");
        });
    }

    private void simpanUpdate(java.sql.Connection koneksi, Pertemuan p) throws SQLException {
        String sql = """
                UPDATE pertemuan
                SET pertemuan_ke = ?, tanggal = ?, materi = ?, status_absen = ?,
                    waktu_buka = ?, waktu_tutup = ?
                WHERE id = ? AND kelas_id = ?
                """;
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, p.pertemuanKe());
            ps.setDate(2, java.sql.Date.valueOf(p.tanggal()));
            ps.setString(3, p.materi());
            ps.setString(4, p.statusAbsen());
            ps.setTimestamp(5, p.waktuBuka() == null ? null : Timestamp.valueOf(p.waktuBuka()));
            ps.setTimestamp(6, p.waktuTutup() == null ? null : Timestamp.valueOf(p.waktuTutup()));
            ps.setInt(7, p.id());
            ps.setInt(8, p.kelasId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Pertemuan tidak ditemukan.");
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Pertemuan p) throws SQLException {
        ps.setInt(1, p.kelasId());
        ps.setInt(2, p.pertemuanKe());
        ps.setDate(3, java.sql.Date.valueOf(p.tanggal()));
        ps.setString(4, p.materi());
        ps.setString(5, p.statusAbsen());
        ps.setTimestamp(6, p.waktuBuka() == null ? null : Timestamp.valueOf(p.waktuBuka()));
        ps.setTimestamp(7, p.waktuTutup() == null ? null : Timestamp.valueOf(p.waktuTutup()));
    }

    public void bukaAbsen(int pertemuanId) {
        Koneksi.transaksi(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement("""
                    UPDATE pertemuan
                    SET status_absen = 'dibuka', waktu_buka = NOW(), waktu_tutup = NULL
                    WHERE id = ?
                    """)) {
                ps.setInt(1, pertemuanId);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Pertemuan tidak ditemukan.");
                }
            }
            // Siapkan baris presensi default (alpa) agar mahasiswa bisa langsung diabsen.
            insertPresensiKosong(koneksi, pertemuanId);
            return null;
        });
    }

    public void tutupAbsen(int pertemuanId) {
        Koneksi.tulis(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement("""
                    UPDATE pertemuan
                    SET status_absen = 'ditutup', waktu_tutup = NOW()
                    WHERE id = ?
                    """)) {
                ps.setInt(1, pertemuanId);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Pertemuan tidak ditemukan.");
                }
            }
            return null;
        });
    }

    /**
     * Membuat baris presensi default (alpa) untuk semua mahasiswa yang mengambil kelas
     * pada pertemuan ini, supaya dosen bisa langsung mengubah status.
     */
    public void buatPresensiKosong(int pertemuanId) {
        Koneksi.tulis(koneksi -> {
            insertPresensiKosong(koneksi, pertemuanId);
            return null;
        });
    }

    private static void insertPresensiKosong(java.sql.Connection koneksi, int pertemuanId)
            throws SQLException {
        String sql = """
                INSERT INTO presensi (pertemuan_id, mahasiswa_id, status)
                SELECT DISTINCT pt.id, m.id, 'alpa'
                FROM pertemuan pt
                JOIN kst_detail kd ON kd.kelas_id = pt.kelas_id
                JOIN kst ks ON ks.id = kd.kst_id AND ks.status_perwalian <> 'ditolak'
                JOIN mahasiswa m ON m.id = ks.mahasiswa_id
                WHERE pt.id = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM presensi p
                      WHERE p.pertemuan_id = pt.id AND p.mahasiswa_id = m.id
                  )
                """;
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, pertemuanId);
            ps.executeUpdate();
        }
    }
}
