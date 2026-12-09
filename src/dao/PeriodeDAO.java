package dao;

import model.Periode;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeriodeDAO {

    public List<Periode> findAll() throws SQLException {
        List<Periode> list = new ArrayList<>();
        String sql = "SELECT * FROM periode_akademik ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Periode(
                    rs.getInt("id"), rs.getString("tahun_ajaran"), rs.getString("semester"),
                    rs.getDate("tgl_buka_reg_ulang").toLocalDate(),
                    rs.getDate("tgl_tutup_reg_ulang").toLocalDate(),
                    rs.getDate("tgl_buka_rmk").toLocalDate(),
                    rs.getDate("tgl_tutup_rmk").toLocalDate(),
                    rs.getDate("tgl_buka_adjustment").toLocalDate(),
                    rs.getDate("tgl_tutup_adjustment").toLocalDate(),
                    rs.getInt("is_aktif") == 1));
            }
        }
        return list;
    }

    public void insert(Periode p) throws SQLException {
        String sql = "INSERT INTO periode_akademik (tahun_ajaran, semester, tgl_buka_reg_ulang, "
                   + "tgl_tutup_reg_ulang, tgl_buka_rmk, tgl_tutup_rmk, tgl_buka_adjustment, "
                   + "tgl_tutup_adjustment, is_aktif) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.executeUpdate();
        }
    }

    public void update(Periode p) throws SQLException {
        String sql = "UPDATE periode_akademik SET tahun_ajaran = ?, semester = ?, "
                   + "tgl_buka_reg_ulang = ?, tgl_tutup_reg_ulang = ?, tgl_buka_rmk = ?, "
                   + "tgl_tutup_rmk = ?, tgl_buka_adjustment = ?, tgl_tutup_adjustment = ? "
                   + "WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(9, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM periode_akademik WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Transaksi: semua periode dinonaktifkan, lalu satu diaktifkan.
    // Kalau langkah kedua gagal, langkah pertama dibatalkan (rollback).
    public void aktifkan(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (Statement st = c.createStatement();
                 PreparedStatement ps = c.prepareStatement(
                     "UPDATE periode_akademik SET is_aktif = 1 WHERE id = ?")) {
                st.executeUpdate("UPDATE periode_akademik SET is_aktif = 0");
                ps.setInt(1, id);
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
    
    public void nonaktifkan(int id) throws SQLException {
    try (Connection c = DBConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(
             "UPDATE periode_akademik SET is_aktif = 0 WHERE id = ?")) {
        ps.setInt(1, id);
        ps.executeUpdate();
    }
}

    private void isiParameter(PreparedStatement ps, Periode p) throws SQLException {
        ps.setString(1, p.getTahunAjaran());
        ps.setString(2, p.getSemester());
        ps.setDate(3, Date.valueOf(p.getBukaReg()));
        ps.setDate(4, Date.valueOf(p.getTutupReg()));
        ps.setDate(5, Date.valueOf(p.getBukaRmk()));
        ps.setDate(6, Date.valueOf(p.getTutupRmk()));
        ps.setDate(7, Date.valueOf(p.getBukaAdj()));
        ps.setDate(8, Date.valueOf(p.getTutupAdj()));
    }
}