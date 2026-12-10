package dao;

import util.Koneksi;
import model.NilaiInfo;
import model.SkalaNilai;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Nilai Akhir. */
public class NilaiAkhirDao {

    private final ReferensiDao referensiDao = new ReferensiDao();

    public List<NilaiInfo> daftar(int kelasId) {
        String sql = """
                SELECT m.id AS mahasiswa_id, m.nim, m.nama,
                       na.id AS nilai_id, na.nilai_angka, na.grade, na.status
                FROM kst_detail kd
                JOIN kst ks ON ks.id = kd.kst_id AND ks.status_perwalian <> 'ditolak'
                JOIN mahasiswa m ON m.id = ks.mahasiswa_id
                LEFT JOIN nilai_akhir na
                       ON na.kelas_id = kd.kelas_id AND na.mahasiswa_id = m.id
                WHERE kd.kelas_id = ?
                GROUP BY m.id, m.nim, m.nama, na.id, na.nilai_angka, na.grade, na.status
                ORDER BY m.nim
                """;
        return Koneksi.baca(koneksi -> {
            List<NilaiInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, kelasId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new NilaiInfo(
                                rs.getInt("nilai_id"),
                                rs.getInt("mahasiswa_id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                rs.getBigDecimal("nilai_angka"),
                                rs.getString("grade"),
                                rs.getString("status")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Simpan draft nilai. Menolak perubahan bila nilai sudah terkunci. */
    public void simpanDraft(int kelasId, int mahasiswaId, BigDecimal nilaiAngka, String grade) {
        Koneksi.transaksi(koneksi -> {
            Integer nilaiId = null;
            String status = null;
            try (PreparedStatement cari = koneksi.prepareStatement("""
                    SELECT id, status FROM nilai_akhir
                    WHERE kelas_id = ? AND mahasiswa_id = ?
                    ORDER BY id DESC LIMIT 1
                    """)) {
                cari.setInt(1, kelasId);
                cari.setInt(2, mahasiswaId);
                try (ResultSet rs = cari.executeQuery()) {
                    if (rs.next()) {
                        nilaiId = rs.getInt("id");
                        status = rs.getString("status");
                    }
                }
            }

            if (nilaiId != null) {
                if ("terkunci".equals(status)) {
                    throw new SQLException("Nilai mahasiswa ini sudah dikunci.");
                }
                try (PreparedStatement ps = koneksi.prepareStatement("""
                        UPDATE nilai_akhir
                        SET nilai_angka = ?, grade = ?, status = 'draft'
                        WHERE id = ?
                        """)) {
                    ps.setBigDecimal(1, nilaiAngka);
                    ps.setString(2, grade);
                    ps.setInt(3, nilaiId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = koneksi.prepareStatement("""
                        INSERT INTO nilai_akhir (mahasiswa_id, kelas_id, nilai_angka, grade, status)
                        VALUES (?, ?, ?, ?, 'draft')
                        """)) {
                    ps.setInt(1, mahasiswaId);
                    ps.setInt(2, kelasId);
                    ps.setBigDecimal(3, nilaiAngka);
                    ps.setString(4, grade);
                    ps.executeUpdate();
                }
            }
            return null;
        });
    }

    /** Kunci semua nilai draft pada kelas. */
    public int kunci(int kelasId) {
        return Koneksi.transaksi(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement("""
                    UPDATE nilai_akhir
                    SET status = 'terkunci', tgl_dikunci = NOW()
                    WHERE kelas_id = ? AND status = 'draft'
                    """)) {
                ps.setInt(1, kelasId);
                return ps.executeUpdate();
            }
        });
    }

    public List<SkalaNilai> skalaNilai() {
        return referensiDao.skalaNilaiEfektif();
    }

    public String cariGrade(BigDecimal nilai) {
        return referensiDao.cariGrade(nilai);
    }
}
