package dao;

import model.Fakultas;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FakultasDAO {

    public List<Fakultas> findAll() throws SQLException {
        List<Fakultas> list = new ArrayList<>();
        String sql = "SELECT id, nama FROM fakultas ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Fakultas(rs.getInt("id"), rs.getString("nama")));
            }
        }
        return list;
    }

    public void insert(String nama) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO fakultas (nama) VALUES (?)")) {
            ps.setString(1, nama);
            ps.executeUpdate();
        }
    }

    public void update(int id, String nama) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE fakultas SET nama = ? WHERE id = ?")) {
            ps.setString(1, nama);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM fakultas WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}