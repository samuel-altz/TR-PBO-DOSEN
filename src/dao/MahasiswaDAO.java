package dao;

import model.Mahasiswa;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDAO {

    public List<Mahasiswa> findAll() throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT m.id, m.user_id, m.prodi_id, p.nama AS nama_prodi, m.dosen_wali_id, "
                   + "w.nama AS nama_wali, m.nim, m.nama, m.tempat_lahir, m.tgl_lahir, m.nik, "
                   + "m.no_hp, m.email, m.alamat, CAST(m.angkatan AS UNSIGNED) AS angkatan, "
                   + "m.batas_akhir_studi, u.status_aktif "
                   + "FROM mahasiswa m JOIN prodi p ON p.id = m.prodi_id "
                   + "JOIN users u ON u.id = m.user_id "
                   + "LEFT JOIN dosen w ON w.id = m.dosen_wali_id ORDER BY m.nim";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int w = rs.getInt("dosen_wali_id");
                Integer waliId = rs.wasNull() ? null : w;
                list.add(new Mahasiswa(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("prodi_id"),
                    rs.getString("nama_prodi"), waliId, rs.getString("nama_wali"),
                    rs.getString("nim"), rs.getString("nama"), rs.getString("tempat_lahir"),
                    tgl(rs.getDate("tgl_lahir")), rs.getString("nik"), rs.getString("no_hp"),
                    rs.getString("email"), rs.getString("alamat"), rs.getInt("angkatan"),
                    tgl(rs.getDate("batas_akhir_studi")), rs.getInt("status_aktif") == 1));
            }
        }
        return list;
    }

    // Transaksi: buat akun (users) lalu data mahasiswa.
    public void insert(Mahasiswa m, String passwordHash) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users (username, password, role, status_aktif) "
                      + "VALUES (?, ?, 'mahasiswa', 1)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, m.getNim());
                    ps.setString(2, passwordHash);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        userId = k.getInt(1);
                    }
                }
                String sql = "INSERT INTO mahasiswa (user_id, prodi_id, dosen_wali_id, nim, nama, "
                           + "tempat_lahir, tgl_lahir, nik, no_hp, email, alamat, angkatan, "
                           + "batas_akhir_studi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, userId);
                    isi(ps, m, 2);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void update(Mahasiswa m) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            String sql = "UPDATE mahasiswa SET prodi_id = ?, dosen_wali_id = ?, nim = ?, nama = ?, "
                       + "tempat_lahir = ?, tgl_lahir = ?, nik = ?, no_hp = ?, email = ?, "
                       + "alamat = ?, angkatan = ?, batas_akhir_studi = ? WHERE id = ?";
            try (PreparedStatement p1 = c.prepareStatement(sql);
                 PreparedStatement p2 = c.prepareStatement(
                     "UPDATE users SET username = ? WHERE id = ?")) {
                isi(p1, m, 1);
                p1.setInt(13, m.getId());
                p1.executeUpdate();
                p2.setString(1, m.getNim());
                p2.setInt(2, m.getUserId());
                p2.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void resetPassword(int userId, String passwordHash) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void setAktif(int userId, boolean aktif) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET status_aktif = ? WHERE id = ?")) {
            ps.setInt(1, aktif ? 1 : 0);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // Menetapkan dosen wali untuk banyak mahasiswa sekaligus (dosenId null = kosongkan).
    public void setDosenWali(List<Integer> mahasiswaIds, Integer dosenId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE mahasiswa SET dosen_wali_id = ? WHERE id = ?")) {
                for (int id : mahasiswaIds) {
                    if (dosenId == null) ps.setNull(1, Types.INTEGER);
                    else ps.setInt(1, dosenId);
                    ps.setInt(2, id);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Mengisi 12 parameter (prodi ... batas akhir studi) mulai dari posisi 'awal'.
    private void isi(PreparedStatement ps, Mahasiswa m, int awal) throws SQLException {
        int i = awal;
        ps.setInt(i++, m.getProdiId());
        if (m.getDosenWaliId() == null) ps.setNull(i++, Types.INTEGER);
        else ps.setInt(i++, m.getDosenWaliId());
        ps.setString(i++, m.getNim());
        ps.setString(i++, m.getNama());
        ps.setString(i++, m.getTempatLahir());
        if (m.getTglLahir() == null) ps.setNull(i++, Types.DATE);
        else ps.setDate(i++, Date.valueOf(m.getTglLahir()));
        ps.setString(i++, m.getNik());
        ps.setString(i++, m.getNoHp());
        ps.setString(i++, m.getEmail());
        ps.setString(i++, m.getAlamat());
        ps.setInt(i++, m.getAngkatan());
        if (m.getBatasAkhirStudi() == null) ps.setNull(i++, Types.DATE);
        else ps.setDate(i++, Date.valueOf(m.getBatasAkhirStudi()));
    }

    private LocalDate tgl(Date d) {
        return d == null ? null : d.toLocalDate();
    }
}