package dao;

import util.DaoUtil;
import util.Koneksi;
import model.PresensiInfo;
import model.StatistikPresensi;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Presensi. */
public class PresensiDao {

    /** Daftar mahasiswa yang terdaftar di kelas + status presensi pada pertemuan. */
    public List<PresensiInfo> daftar(int kelasId, int pertemuanId) {
        String sql = """
                SELECT DISTINCT pr.id AS presensi_id, m.id AS mahasiswa_id, m.nim, m.nama,
                       pr.status, pr.waktu_absen, pr.keterangan
                FROM kst_detail kd
                JOIN kst ks ON ks.id = kd.kst_id AND ks.status_perwalian <> 'ditolak'
                JOIN mahasiswa m ON m.id = ks.mahasiswa_id
                LEFT JOIN presensi pr
                       ON pr.pertemuan_id = ? AND pr.mahasiswa_id = m.id
                WHERE kd.kelas_id = ?
                ORDER BY m.nim
                """;
        return Koneksi.baca(koneksi -> {
            List<PresensiInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, pertemuanId);
                ps.setInt(2, kelasId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new PresensiInfo(
                                rs.getInt("presensi_id"),
                                rs.getInt("mahasiswa_id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                rs.getString("status"),
                                DaoUtil.waktu(rs, "waktu_absen"),
                                DaoUtil.teksAtauKosong(rs, "keterangan")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    public StatistikPresensi statistik(int pertemuanId) {
        String sql = """
                SELECT status, COUNT(*) AS jumlah
                FROM presensi
                WHERE pertemuan_id = ?
                GROUP BY status
                """;
        return Koneksi.baca(koneksi -> {
            int hadir = 0, izin = 0, sakit = 0, alpa = 0;
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, pertemuanId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        switch (rs.getString("status")) {
                            case "hadir" -> hadir = rs.getInt("jumlah");
                            case "izin" -> izin = rs.getInt("jumlah");
                            case "sakit" -> sakit = rs.getInt("jumlah");
                            case "alpa" -> alpa = rs.getInt("jumlah");
                        }
                    }
                }
            }
            return new StatistikPresensi(hadir, izin, sakit, alpa);
        });
    }

    /** Simpan perubahan status presensi satu mahasiswa. */
    public void simpan(int presensiId, int pertemuanId, int mahasiswaId, String status, String keterangan) {
        String keteranganFinal = keterangan == null || keterangan.isBlank() ? null : keterangan.trim();
        Koneksi.tulis(koneksi -> {
            if (presensiId > 0) {
                String sql = """
                        UPDATE presensi
                        SET status = ?,
                            keterangan = ?,
                            waktu_absen = CASE WHEN ? = 'alpa' THEN NULL ELSE NOW() END
                        WHERE id = ?
                        """;
                try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                    ps.setString(1, status);
                    ps.setString(2, keteranganFinal);
                    ps.setString(3, status);
                    ps.setInt(4, presensiId);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Data presensi tidak ditemukan.");
                    }
                }
            } else {
                String sql = """
                        INSERT INTO presensi (pertemuan_id, mahasiswa_id, status, keterangan, waktu_absen)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                    ps.setInt(1, pertemuanId);
                    ps.setInt(2, mahasiswaId);
                    ps.setString(3, status);
                    ps.setString(4, keteranganFinal);
                    ps.setTimestamp(5, "alpa".equals(status) ? null : new Timestamp(System.currentTimeMillis()));
                    ps.executeUpdate();
                }
            }
            return null;
        });
    }
}
