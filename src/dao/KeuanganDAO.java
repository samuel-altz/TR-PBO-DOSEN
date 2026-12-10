package dao;

import model.Tagihan;
import util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KeuanganDAO {
    
    public List<Tagihan> findTagihan(String status, Integer periodeId, String cari) throws SQLException {
        List<Tagihan> list = new ArrayList<>();
        String sql = "SELECT t.id, t.mahasiswa_id, t.periode_id, m.nim, m.nama, "
                   + "CONCAT(p.tahun_ajaran, ' ', p.semester) AS periode, "
                   + "t.jenis, t.total_sks, t.jumlah, t.sudah_dibayar, "
                   + "(t.jumlah - t.sudah_dibayar) AS sisa, t.status "
                   + "FROM tagihan t "
                   + "JOIN mahasiswa m ON m.id = t.mahasiswa_id "
                   + "JOIN periode_akademik p ON p.id = t.periode_id "
                   + "WHERE 1=1 ";
        
        if (status != null && !status.equals("Semua")) sql += "AND t.status = ? ";
        if (periodeId != null) sql += "AND t.periode_id = ? ";
        if (cari != null && !cari.trim().isEmpty()) sql += "AND (m.nim LIKE ? OR m.nama LIKE ?) ";
        
        sql += "ORDER BY t.id DESC";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (status != null && !status.equals("Semua")) ps.setString(idx++, status.toLowerCase());
            if (periodeId != null) ps.setInt(idx++, periodeId);
            if (cari != null && !cari.trim().isEmpty()) {
                ps.setString(idx++, "%" + cari.trim() + "%");
                ps.setString(idx++, "%" + cari.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Tagihan(
                        rs.getInt("id"), rs.getInt("mahasiswa_id"), rs.getInt("periode_id"),
                        rs.getString("nim"), rs.getString("nama"), rs.getString("periode"),
                        rs.getString("jenis"), rs.getInt("total_sks"),
                        rs.getBigDecimal("jumlah"), rs.getBigDecimal("sudah_dibayar"),
                        rs.getBigDecimal("sisa"), rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }
    
    public List<Object[]> findRiwayatPembayaran() throws SQLException {
    List<Object[]> list = new ArrayList<>();
    String sql = "SELECT py.tgl_bayar, m.nim, m.nama, t.jenis, py.jumlah_bayar, py.metode, py.referensi "
               + "FROM pembayaran py "
               + "JOIN tagihan t ON t.id = py.tagihan_id "
               + "JOIN mahasiswa m ON m.id = t.mahasiswa_id "
               + "ORDER BY py.tgl_bayar DESC LIMIT 30";
    try (Connection c = DBConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            list.add(new Object[]{
                rs.getTimestamp("tgl_bayar"),
                rs.getString("nim"),
                rs.getString("nama"),
                rs.getString("jenis"),
                rs.getBigDecimal("jumlah_bayar"),
                rs.getString("metode"),
                rs.getString("referensi"),
                "Tervalidasi" // karena otomatis masuk saat klik validasi
            });
        }
    }
    return list;
}

    public void validasiPembayaran(int tagihanId, BigDecimal jumlahBayar, String metode, String referensi) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false); // Mulai transaksi
            try {
                // 1. Insert ke tabel pembayaran
                String sqlIns = "INSERT INTO pembayaran (tagihan_id, jumlah_bayar, metode, referensi, tgl_bayar) VALUES (?, ?, ?, ?, NOW())";
                try (PreparedStatement ps = c.prepareStatement(sqlIns)) {
                    ps.setInt(1, tagihanId);
                    ps.setBigDecimal(2, jumlahBayar);
                    ps.setString(3, metode);
                    ps.setString(4, referensi);
                    ps.executeUpdate();
                }

                // 2. Update tabel tagihan
                String sqlUpd = "UPDATE tagihan SET sudah_dibayar = sudah_dibayar + ?, "
                              + "status = IF((jumlah - (sudah_dibayar + ?)) <= 0, 'lunas', 'belum'), "
                              + "tgl_bayar = IF((jumlah - (sudah_dibayar + ?)) <= 0, NOW(), NULL) "
                              + "WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlUpd)) {
                    ps.setBigDecimal(1, jumlahBayar);
                    ps.setBigDecimal(2, jumlahBayar);
                    ps.setBigDecimal(3, jumlahBayar);
                    ps.setInt(4, tagihanId);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}