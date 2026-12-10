package dao;

import model.PengaturanBiaya;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PengaturanBiayaDAO {

    public List<PengaturanBiaya> findAll() throws SQLException {
        List<PengaturanBiaya> list = new ArrayList<>();
        String sql = "SELECT b.id, b.periode_id, CONCAT(p.tahun_ajaran, ' ', p.semester) AS nama_periode, "
                   + "b.prodi_id, pr.nama AS nama_prodi, CAST(b.angkatan AS UNSIGNED) AS angkatan, "
                   + "b.angkatan IS NULL AS angkatan_kosong, b.biaya_reg_ulang, b.biaya_per_sks "
                   + "FROM pengaturan_biaya b JOIN periode_akademik p ON p.id = b.periode_id "
                   + "LEFT JOIN prodi pr ON pr.id = b.prodi_id ORDER BY b.periode_id DESC, b.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int pr = rs.getInt("prodi_id");
                Integer prodiId = rs.wasNull() ? null : pr;
                Integer angkatan = rs.getInt("angkatan_kosong") == 1 ? null : rs.getInt("angkatan");
                list.add(new PengaturanBiaya(rs.getInt("id"), rs.getInt("periode_id"),
                    rs.getString("nama_periode"), prodiId, rs.getString("nama_prodi"), angkatan,
                    rs.getBigDecimal("biaya_reg_ulang"), rs.getBigDecimal("biaya_per_sks")));
            }
        }
        return list;
    }

    // true kalau kombinasi periode + prodi + angkatan sudah ada (abaikan baris dengan id = idDiabaikan)
    public boolean sudahAda(int periodeId, Integer prodiId, Integer angkatan, int idDiabaikan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pengaturan_biaya WHERE periode_id = ? "
                   + "AND prodi_id <=> ? AND angkatan <=> ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, periodeId);
            isiNullable(ps, 2, prodiId);
            isiNullable(ps, 3, angkatan);
            ps.setInt(4, idDiabaikan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insert(PengaturanBiaya b) throws SQLException {
        String sql = "INSERT INTO pengaturan_biaya (periode_id, prodi_id, angkatan, "
                   + "biaya_reg_ulang, biaya_per_sks) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, b);
            ps.executeUpdate();
        }
    }

    public void update(PengaturanBiaya b) throws SQLException {
        String sql = "UPDATE pengaturan_biaya SET periode_id = ?, prodi_id = ?, angkatan = ?, "
                   + "biaya_reg_ulang = ?, biaya_per_sks = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, b);
            ps.setInt(6, b.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pengaturan_biaya WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void isi(PreparedStatement ps, PengaturanBiaya b) throws SQLException {
        ps.setInt(1, b.getPeriodeId());
        isiNullable(ps, 2, b.getProdiId());
        isiNullable(ps, 3, b.getAngkatan());
        ps.setBigDecimal(4, b.getBiayaRegUlang());
        ps.setBigDecimal(5, b.getBiayaPerSks());
    }

    private void isiNullable(PreparedStatement ps, int idx, Integer v) throws SQLException {
        if (v == null) ps.setNull(idx, Types.INTEGER);
        else ps.setInt(idx, v);
    }
}
