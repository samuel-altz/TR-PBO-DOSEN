package dao;

import model.User;
import util.Koneksi;
import util.PasswordUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk autentikasi pada tabel users.
 * Password di database disimpan sebagai hash bcrypt.
 */
public class AuthDao {

    /**
     * Memverifikasi username + password.
     *
     * @return data user jika username ditemukan, aktif, dan password cocok; null jika gagal.
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return null;
        }

        String sql = """
                SELECT id, username, password, role, status_aktif
                FROM users
                WHERE username = ? AND status_aktif = 1
                LIMIT 1
                """;

        return Koneksi.baca(koneksi -> {
            User user;
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setString(1, username.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    user = new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getBoolean("status_aktif")
                    );
                }
            }

            if (!PasswordUtil.verify(password, user.getPassword())) {
                return null;
            }

            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE users SET last_login = NOW() WHERE id = ?")) {
                ps.setInt(1, user.getId());
                ps.executeUpdate();
            }
            return user;
        });
    }

    /** Cek apakah password cocok dengan hash milik user tertentu. */
    public boolean cocokPassword(int userId, String password) {
        if (password == null) {
            return false;
        }
        String sql = "SELECT password FROM users WHERE id = ?";
        return Koneksi.baca(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && PasswordUtil.verify(password, rs.getString("password"));
                }
            }
        });
    }

    /** Mengganti password user dengan hash bcrypt baru. */
    public void ubahPassword(int userId, String passwordBaru) {
        if (passwordBaru == null || passwordBaru.length() < 8) {
            throw new IllegalArgumentException("Password baru minimal 8 karakter.");
        }
        String hash = PasswordUtil.hash(passwordBaru);
        Koneksi.tulis(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE users SET password = ? WHERE id = ?")) {
                ps.setString(1, hash);
                ps.setInt(2, userId);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("User tidak ditemukan.");
                }
            }
            return null;
        });
    }
}
