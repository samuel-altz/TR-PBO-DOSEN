package dao;

import util.Koneksi;
import model.KeaktifanInfo;
import model.KeaktifanMahasiswa;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Keaktifan mahasiswa wali. */
public class KeaktifanDao {

    public List<KeaktifanInfo> daftar(int dosenId) {
        String sql = """
                SELECT km.id, km.mahasiswa_id, km.periode_id,
                       m.nim, m.nama,
                       CONCAT(p.tahun_ajaran, ' ', p.semester) AS periode_label,
                       km.nama_kegiatan, km.tingkat, km.poin
                FROM keaktifan_mahasiswa km
                JOIN mahasiswa m ON m.id = km.mahasiswa_id
                JOIN periode_akademik p ON p.id = km.periode_id
                WHERE m.dosen_wali_id = ?
                ORDER BY p.is_aktif DESC, p.tahun_ajaran DESC, m.nama, km.id DESC
                """;
        return Koneksi.baca(koneksi -> {
            List<KeaktifanInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, dosenId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new KeaktifanInfo(
                                rs.getInt("id"),
                                rs.getInt("mahasiswa_id"),
                                rs.getInt("periode_id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                rs.getString("periode_label"),
                                rs.getString("nama_kegiatan"),
                                rs.getString("tingkat"),
                                rs.getInt("poin")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Insert jika id = 0, update jika id > 0. Mengembalikan id keaktifan. */
    public int simpan(int dosenId, int userId, KeaktifanMahasiswa data) {
        return Koneksi.transaksi(koneksi -> {
            pastikanMahasiswaWali(koneksi, data.mahasiswaId(), dosenId);

            if (data.id() > 0) {
                try (PreparedStatement ps = koneksi.prepareStatement("""
                        UPDATE keaktifan_mahasiswa
                        SET mahasiswa_id = ?, periode_id = ?, nama_kegiatan = ?,
                            tingkat = ?, poin = ?, diinput_oleh = ?
                        WHERE id = ?
                        """)) {
                    ps.setInt(1, data.mahasiswaId());
                    ps.setInt(2, data.periodeId());
                    ps.setString(3, data.namaKegiatan());
                    ps.setString(4, data.tingkat());
                    ps.setInt(5, data.poin());
                    if (data.diinputOleh() == null) {
                        ps.setNull(6, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(6, data.diinputOleh());
                    }
                    ps.setInt(7, data.id());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Data keaktifan tidak ditemukan.");
                    }
                }
                return data.id();
            }

            try (PreparedStatement ps = koneksi.prepareStatement("""
                    INSERT INTO keaktifan_mahasiswa
                        (mahasiswa_id, periode_id, nama_kegiatan, tingkat, poin, diinput_oleh)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, data.mahasiswaId());
                ps.setInt(2, data.periodeId());
                ps.setString(3, data.namaKegiatan());
                ps.setString(4, data.tingkat());
                ps.setInt(5, data.poin());
                ps.setInt(6, userId);
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        return kunci.getInt(1);
                    }
                }
            }
            throw new SQLException("Gagal menyimpan data keaktifan.");
        });
    }

    public void hapus(int dosenId, int keaktifanId) {
        Koneksi.transaksi(koneksi -> {
            int mahasiswaId;
            try (PreparedStatement cari = koneksi.prepareStatement(
                    "SELECT mahasiswa_id FROM keaktifan_mahasiswa WHERE id = ?")) {
                cari.setInt(1, keaktifanId);
                try (ResultSet rs = cari.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data keaktifan tidak ditemukan.");
                    }
                    mahasiswaId = rs.getInt("mahasiswa_id");
                }
            }
            pastikanMahasiswaWali(koneksi, mahasiswaId, dosenId);

            try (PreparedStatement ps = koneksi.prepareStatement(
                    "DELETE FROM keaktifan_mahasiswa WHERE id = ?")) {
                ps.setInt(1, keaktifanId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    private static void pastikanMahasiswaWali(java.sql.Connection koneksi, int mahasiswaId, int dosenId)
            throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT 1 FROM mahasiswa WHERE id = ? AND dosen_wali_id = ?")) {
            ps.setInt(1, mahasiswaId);
            ps.setInt(2, dosenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Mahasiswa bukan bimbingan wali dosen ini.");
                }
            }
        }
    }
}
