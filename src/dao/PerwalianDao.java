package dao;

import util.DaoUtil;
import util.Koneksi;
import model.KstDetailInfo;
import model.MahasiswaWaliInfo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Perwalian (KST mahasiswa wali). */
public class PerwalianDao {

    /**
     * Daftar KST mahasiswa wali.
     *
     * @param periodeId 0 = semua periode
     * @param status    null / "Semua" = semua status
     */
    public List<MahasiswaWaliInfo> daftar(int dosenId, int periodeId, String status) {
        StringBuilder sql = new StringBuilder("""
                SELECT kst.id, kst.mahasiswa_id, m.nim, m.nama, m.angkatan,
                       kst.total_sks, kst.batas_sks, kst.status_perwalian,
                       kst.status_semester, kst.catatan_wali, kst.tgl_disetujui
                FROM kst
                JOIN mahasiswa m ON m.id = kst.mahasiswa_id
                WHERE kst.dosen_wali_id = ?
                """);
        if (periodeId > 0) {
            sql.append(" AND kst.periode_id = ? ");
        }
        if (status != null && !status.isBlank() && !"Semua".equalsIgnoreCase(status)) {
            sql.append(" AND kst.status_perwalian = ? ");
        }
        sql.append(" ORDER BY m.nama ");

        return Koneksi.baca(koneksi -> {
            List<MahasiswaWaliInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql.toString())) {
                int indeks = 1;
                ps.setInt(indeks++, dosenId);
                if (periodeId > 0) {
                    ps.setInt(indeks++, periodeId);
                }
                if (status != null && !status.isBlank() && !"Semua".equalsIgnoreCase(status)) {
                    ps.setString(indeks, status);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new MahasiswaWaliInfo(
                                rs.getInt("id"),
                                rs.getInt("mahasiswa_id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                rs.getInt("angkatan"),
                                rs.getInt("total_sks"),
                                rs.getInt("batas_sks"),
                                rs.getString("status_perwalian"),
                                rs.getString("status_semester"),
                                DaoUtil.teksAtauKosong(rs, "catatan_wali"),
                                DaoUtil.waktu(rs, "tgl_disetujui")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    public List<KstDetailInfo> detail(int kstId) {
        String sql = """
                SELECT kd.id, mk.kode_mk, mk.nama AS nama_mk, mk.sks, k.nama_kelas,
                       k.hari, k.jam_mulai, k.jam_selesai
                FROM kst_detail kd
                JOIN kelas k ON k.id = kd.kelas_id
                JOIN matakuliah mk ON mk.id = k.matakuliah_id
                WHERE kd.kst_id = ?
                ORDER BY mk.kode_mk
                """;
        return Koneksi.baca(koneksi -> {
            List<KstDetailInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, kstId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new KstDetailInfo(
                                rs.getInt("id"),
                                rs.getString("kode_mk"),
                                rs.getString("nama_mk"),
                                rs.getInt("sks"),
                                rs.getString("nama_kelas"),
                                rs.getString("hari"),
                                DaoUtil.jam(rs, "jam_mulai"),
                                DaoUtil.jam(rs, "jam_selesai")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Setujui / tolak KST mahasiswa wali. */
    public void putuskan(int kstId, int dosenId, boolean setujui, String catatan) {
        String catatanFinal = catatan == null || catatan.isBlank() ? null : catatan.trim();
        Koneksi.tulis(koneksi -> {
            String sql;
            if (setujui) {
                sql = """
                        UPDATE kst
                        SET status_perwalian = 'disetujui',
                            catatan_wali = ?,
                            tgl_disetujui = NOW(),
                            status_semester = CASE
                                WHEN status_semester = 'rmk_selesai' THEN 'rmk_selesai'
                                ELSE 'perwalian_disetujui'
                            END
                        WHERE id = ? AND dosen_wali_id = ?
                        """;
            } else {
                sql = """
                        UPDATE kst
                        SET status_perwalian = 'ditolak',
                            catatan_wali = ?,
                            tgl_disetujui = NULL,
                            status_semester = CASE
                                WHEN status_semester = 'perwalian_disetujui' THEN 'sudah_reg_ulang'
                                ELSE status_semester
                            END
                        WHERE id = ? AND dosen_wali_id = ?
                        """;
            }
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setString(1, catatanFinal);
                ps.setInt(2, kstId);
                ps.setInt(3, dosenId);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("KST tidak ditemukan atau bukan mahasiswa wali Anda.");
                }
            }
            return null;
        });
    }
}
