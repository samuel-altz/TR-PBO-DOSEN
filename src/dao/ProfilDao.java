package dao;

import util.DaoUtil;
import util.Koneksi;
import model.ProfilDosen;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** DAO untuk profil dosen (tabel dosen + prodi + fakultas). */
public class ProfilDao {

    private static final String SELECT_PROFIL = """
            SELECT d.id, d.user_id, d.nidn, d.nama, d.email, d.no_hp, d.jabatan,
                   p.nama AS prodi, f.nama AS fakultas
            FROM dosen d
            JOIN prodi p ON p.id = d.prodi_id
            JOIN fakultas f ON f.id = p.fakultas_id
            """;

    public ProfilDosen cariBerdasarkanUserId(int userId) {
        return cari(SELECT_PROFIL + " WHERE d.user_id = ?", userId);
    }

    public ProfilDosen cariBerdasarkanId(int dosenId) {
        return cari(SELECT_PROFIL + " WHERE d.id = ?", dosenId);
    }

    private ProfilDosen cari(String sql, int id) {
        return Koneksi.baca(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    return new ProfilDosen(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("nidn"),
                            rs.getString("nama"),
                            rs.getString("prodi"),
                            rs.getString("fakultas"),
                            rs.getString("jabatan"),
                            DaoUtil.teksAtauKosong(rs, "email"),
                            DaoUtil.teksAtauKosong(rs, "no_hp")
                    );
                }
            }
        });
    }

    public void perbaruiKontak(int dosenId, String email, String noHp) {
        Koneksi.tulis(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE dosen SET email = ?, no_hp = ? WHERE id = ?")) {
                ps.setString(1, kosongJadiNull(email));
                ps.setString(2, kosongJadiNull(noHp));
                ps.setInt(3, dosenId);
                if (ps.executeUpdate() == 0) {
                    throw new java.sql.SQLException("Data dosen tidak ditemukan.");
                }
            }
            return null;
        });
    }

    private static String kosongJadiNull(String teks) {
        return teks == null || teks.isBlank() ? null : teks.trim();
    }
}
