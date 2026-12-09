package dao;

import model.MataKuliah;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahDAO {

    public List<MataKuliah> findAll() throws SQLException {
        List<MataKuliah> list = new ArrayList<>();
        String sql = "SELECT m.id, m.prodi_id, p.nama AS nama_prodi, m.kode_mk, m.nama, m.sks, "
                   + "m.semester_kurikulum, m.status_aktif, pr.id AS prasyarat_id, "
                   + "pr.kode_mk AS kode_prasyarat "
                   + "FROM matakuliah m JOIN prodi p ON p.id = m.prodi_id "
                   + "LEFT JOIN prasyarat_mk x ON x.matakuliah_id = m.id "
                   + "LEFT JOIN matakuliah pr ON pr.id = x.prasyarat_id "
                   + "ORDER BY m.kode_mk";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int prId = rs.getInt("prasyarat_id");
                Integer prasyaratId = rs.wasNull() ? null : prId;
                list.add(new MataKuliah(
                    rs.getInt("id"), rs.getInt("prodi_id"), rs.getString("nama_prodi"),
                    rs.getString("kode_mk"), rs.getString("nama"), rs.getInt("sks"),
                    rs.getInt("semester_kurikulum"), rs.getInt("status_aktif") == 1,
                    prasyaratId, rs.getString("kode_prasyarat")));
            }
        }
        return list;
    }

    // Transaksi: simpan mata kuliah + prasyaratnya (dua tabel) sebagai satu kesatuan.
    public void simpan(MataKuliah m) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int id = m.getId();
                if (id == 0) {
                    String ins = "INSERT INTO matakuliah (prodi_id, kode_mk, nama, sks, "
                               + "semester_kurikulum, status_aktif) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = c.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                        isi(ps, m);
                        ps.executeUpdate();
                        try (ResultSet k = ps.getGeneratedKeys()) {
                            k.next();
                            id = k.getInt(1);
                        }
                    }
                } else {
                    String upd = "UPDATE matakuliah SET prodi_id = ?, kode_mk = ?, nama = ?, sks = ?, "
                               + "semester_kurikulum = ?, status_aktif = ? WHERE id = ?";
                    try (PreparedStatement ps = c.prepareStatement(upd)) {
                        isi(ps, m);
                        ps.setInt(7, id);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement del = c.prepareStatement(
                        "DELETE FROM prasyarat_mk WHERE matakuliah_id = ?")) {
                    del.setInt(1, id);
                    del.executeUpdate();
                }
                if (m.getPrasyaratId() != null) {
                    try (PreparedStatement pra = c.prepareStatement(
                            "INSERT INTO prasyarat_mk (matakuliah_id, prasyarat_id) VALUES (?, ?)")) {
                        pra.setInt(1, id);
                        pra.setInt(2, m.getPrasyaratId());
                        pra.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p1 = c.prepareStatement(
                     "DELETE FROM prasyarat_mk WHERE matakuliah_id = ?");
                 PreparedStatement p2 = c.prepareStatement(
                     "DELETE FROM matakuliah WHERE id = ?")) {
                p1.setInt(1, id);
                p1.executeUpdate();
                p2.setInt(1, id);
                p2.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void isi(PreparedStatement ps, MataKuliah m) throws SQLException {
        ps.setInt(1, m.getProdiId());
        ps.setString(2, m.getKodeMk());
        ps.setString(3, m.getNama());
        ps.setInt(4, m.getSks());
        ps.setInt(5, m.getSemesterKurikulum());
        ps.setInt(6, m.isAktif() ? 1 : 0);
    }
}