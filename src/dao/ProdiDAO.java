package dao;

import model.Prodi;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdiDAO {

    public List<Prodi> findAll() throws SQLException {
        List<Prodi> list = new ArrayList<>();
        String sql = "SELECT p.id, p.fakultas_id, f.nama AS nama_fakultas, p.nama, p.jenjang "
                   + "FROM prodi p JOIN fakultas f ON f.id = p.fakultas_id ORDER BY p.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Prodi(rs.getInt("id"), rs.getInt("fakultas_id"),
                        rs.getString("nama_fakultas"), rs.getString("nama"),
                        rs.getString("jenjang")));
            }
        }
        return list;
    }

    public void insert(int fakultasId, String nama, String jenjang) throws SQLException {
        String sql = "INSERT INTO prodi (fakultas_id, nama, jenjang) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, fakultasId);
            ps.setString(2, nama);
            ps.setString(3, jenjang);
            ps.executeUpdate();
        }
    }

    public void update(int id, int fakultasId, String nama, String jenjang) throws SQLException {
        String sql = "UPDATE prodi SET fakultas_id = ?, nama = ?, jenjang = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, fakultasId);
            ps.setString(2, nama);
            ps.setString(3, jenjang);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM prodi WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}