package dao;

import model.Dosen;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DosenDAO {

    public List<Dosen> findAll() throws SQLException {
        List<Dosen> list = new ArrayList<>();
        String sql = "SELECT d.id, d.user_id, d.prodi_id, p.nama AS nama_prodi, d.nidn, d.nama, "
                   + "d.email, d.no_hp, d.jabatan, u.status_aktif "
                   + "FROM dosen d JOIN prodi p ON p.id = d.prodi_id "
                   + "JOIN users u ON u.id = d.user_id ORDER BY d.nama";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Dosen(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("prodi_id"),
                    rs.getString("nama_prodi"), rs.getString("nidn"), rs.getString("nama"),
                    rs.getString("email"), rs.getString("no_hp"), rs.getString("jabatan"),
                    rs.getInt("status_aktif") == 1));
            }
        }
        return list;
    }

    // Transaksi: buat akun (users) lalu data dosen. Gagal salah satu = batal semua.
    public void insert(Dosen d, String passwordHash) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users (username, password, role, status_aktif) VALUES (?, ?, 'dosen', 1)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, d.getNidn());
                    ps.setString(2, passwordHash);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        userId = k.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO dosen (user_id, prodi_id, nidn, nama, email, no_hp, jabatan) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setInt(1, userId);
                    ps.setInt(2, d.getProdiId());
                    ps.setString(3, d.getNidn());
                    ps.setString(4, d.getNama());
                    ps.setString(5, d.getEmail());
                    ps.setString(6, d.getNoHp());
                    ps.setString(7, d.getJabatan());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // NIDN = username, jadi kalau NIDN berubah, username ikut berubah.
    public void update(Dosen d) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p1 = c.prepareStatement(
                     "UPDATE dosen SET prodi_id = ?, nidn = ?, nama = ?, email = ?, no_hp = ?, "
                   + "jabatan = ? WHERE id = ?");
                 PreparedStatement p2 = c.prepareStatement(
                     "UPDATE users SET username = ? WHERE id = ?")) {
                p1.setInt(1, d.getProdiId());
                p1.setString(2, d.getNidn());
                p1.setString(3, d.getNama());
                p1.setString(4, d.getEmail());
                p1.setString(5, d.getNoHp());
                p1.setString(6, d.getJabatan());
                p1.setInt(7, d.getId());
                p1.executeUpdate();
                p2.setString(1, d.getNidn());
                p2.setInt(2, d.getUserId());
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
}