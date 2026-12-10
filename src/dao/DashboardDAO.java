package dao;

import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public int getTotalMahasiswa() throws SQLException {
        String sql = "SELECT COUNT(*) FROM mahasiswa m JOIN users u ON u.id = m.user_id WHERE u.status_aktif = 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getTotalDosen() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dosen d JOIN users u ON u.id = d.user_id WHERE u.status_aktif = 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getTotalKelasDibuka() throws SQLException {
        String sql = "SELECT COUNT(*) FROM kelas";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public String getPeriodeAktif() throws SQLException {
        String sql = "SELECT CONCAT(tahun_ajaran, ' ', semester) FROM periode_akademik WHERE is_aktif = 1 LIMIT 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "-";
        }
    }

    public List<Object[]> getBelumRegistrasiUlang() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        // Mencari mahasiswa aktif yang belum ada di tabel registrasi_ulang untuk periode yang aktif
        String sql = "SELECT m.nim, m.nama, p.nama AS prodi, m.angkatan "
                   + "FROM mahasiswa m "
                   + "JOIN prodi p ON p.id = m.prodi_id "
                   + "JOIN users u ON u.id = m.user_id "
                   + "WHERE u.status_aktif = 1 "
                   + "AND m.id NOT IN ( "
                   + "    SELECT ru.mahasiswa_id FROM registrasi_ulang ru "
                   + "    JOIN periode_akademik pa ON pa.id = ru.periode_id "
                   + "    WHERE pa.is_aktif = 1 AND ru.status = 'sudah' "
                   + ")";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("nim"), rs.getString("nama"), rs.getString("prodi"), rs.getInt("angkatan")});
            }
        }
        return list;
    }

    public List<Object[]> getSudahRegBelumRmk() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        // Mahasiswa yang sudah reg ulang tapi status_semester-nya BUKAN 'rmk_selesai'
        String sql = "SELECT m.nim, m.nama, p.nama AS prodi, m.angkatan "
                   + "FROM kst k "
                   + "JOIN mahasiswa m ON m.id = k.mahasiswa_id "
                   + "JOIN prodi p ON p.id = m.prodi_id "
                   + "JOIN periode_akademik pa ON pa.id = k.periode_id "
                   + "WHERE pa.is_aktif = 1 AND k.status_semester != 'rmk_selesai'";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("nim"), rs.getString("nama"), rs.getString("prodi"), rs.getInt("angkatan")});
            }
        }
        return list;
    }

    public List<Object[]> getKelasPenuh() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        // Kelas yang jumlah terisinya sudah sama atau lebih dari kapasitas
        String sql = "SELECT mk.kode_mk, mk.nama AS matakuliah, k.nama_kelas, d.nama AS dosen, r.nama AS ruang, k.jumlah_terisi "
                   + "FROM kelas k "
                   + "JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "JOIN dosen d ON d.id = k.dosen_id "
                   + "JOIN ruang r ON r.id = k.ruang_id "
                   + "WHERE k.jumlah_terisi >= k.kapasitas";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("kode_mk"), rs.getString("matakuliah"), rs.getString("nama_kelas"), rs.getString("dosen"), rs.getString("ruang"), rs.getInt("jumlah_terisi")});
            }
        }
        return list;
    }
}