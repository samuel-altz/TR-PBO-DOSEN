package dao;

import model.Ruang;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RuangDAO {

    public List<Ruang> findAll() throws SQLException {
        List<Ruang> list = new ArrayList<>();
        // PERBAIKAN: Tambahkan kolom gedung di query SELECT
        String sql = "SELECT id, kode, nama, gedung, kapasitas FROM ruang ORDER BY kode";
        
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                // PERBAIKAN: Sesuaikan dengan constructor model.Ruang kamu
                list.add(new Ruang(
                    rs.getInt("id"), 
                    rs.getString("kode"), 
                    rs.getString("nama"), 
                    rs.getString("gedung"), 
                    rs.getInt("kapasitas")
                ));
            }
        }
        return list;
    }

    public void insert(Ruang r) throws SQLException {
        String sql = "INSERT INTO ruang (kode, nama, gedung, kapasitas) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getKode());
            ps.setString(2, r.getNama());
            ps.setString(3, r.getGedung());
            ps.setInt(4, r.getKapasitas());
            ps.executeUpdate();
        }
    }

    public void update(Ruang r) throws SQLException {
        String sql = "UPDATE ruang SET kode = ?, nama = ?, gedung = ?, kapasitas = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getKode());
            ps.setString(2, r.getNama());
            ps.setString(3, r.getGedung());
            ps.setInt(4, r.getKapasitas());
            ps.setInt(5, r.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM ruang WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}