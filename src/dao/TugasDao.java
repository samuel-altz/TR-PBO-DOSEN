package dao;

import util.DaoUtil;
import util.Koneksi;
import model.PengumpulanInfo;
import model.TugasInfo;
import model.Tugas;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** DAO halaman Tugas dan pengumpulan tugas. */
public class TugasDao {

    public List<TugasInfo> daftar(int kelasId) {
        String sql = """
                SELECT t.id, t.kelas_id, t.judul, t.deskripsi, t.deadline, t.bobot,
                       t.tipe_pengumpulan, t.format_file, t.max_size_mb,
                       (SELECT COUNT(*) FROM pengumpulan_tugas p WHERE p.tugas_id = t.id) AS terkumpul
                FROM tugas t
                WHERE t.kelas_id = ?
                ORDER BY t.deadline DESC, t.id DESC
                """;
        return Koneksi.baca(koneksi -> {
            List<TugasInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, kelasId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new TugasInfo(
                                rs.getInt("id"),
                                rs.getInt("kelas_id"),
                                rs.getString("judul"),
                                DaoUtil.teksAtauKosong(rs, "deskripsi"),
                                DaoUtil.waktu(rs, "deadline"),
                                rs.getBigDecimal("bobot"),
                                rs.getString("tipe_pengumpulan"),
                                DaoUtil.teksAtauKosong(rs, "format_file"),
                                DaoUtil.integerAtauNull(rs, "max_size_mb"),
                                rs.getInt("terkumpul")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Insert jika id = 0, update jika id > 0. Mengembalikan id tugas. */
    public int simpan(int dosenId, Tugas tugas) {
        return Koneksi.transaksi(koneksi -> {
            pastikanKelasMilikDosen(koneksi, tugas.kelasId(), dosenId);

            if (tugas.id() > 0) {
                String sql = """
                        UPDATE tugas
                        SET judul = ?, deskripsi = ?, deadline = ?, bobot = ?,
                            tipe_pengumpulan = ?, format_file = ?, max_size_mb = ?
                        WHERE id = ? AND kelas_id = ?
                        """;
                try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                    isiParameter(ps, tugas);
                    ps.setInt(8, tugas.id());
                    ps.setInt(9, tugas.kelasId());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Tugas tidak ditemukan.");
                    }
                }
                return tugas.id();
            }

            String sql = """
                    INSERT INTO tugas
                        (judul, deskripsi, deadline, bobot,
                         tipe_pengumpulan, format_file, max_size_mb, kelas_id)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                isiParameter(ps, tugas);
                ps.setInt(8, tugas.kelasId());
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (kunci.next()) {
                        return kunci.getInt(1);
                    }
                }
            }
            throw new SQLException("Gagal menyimpan tugas.");
        });
    }

    private void isiParameter(PreparedStatement ps, Tugas t) throws SQLException {
        ps.setString(1, t.judul());
        ps.setString(2, t.deskripsi());
        ps.setTimestamp(3, Timestamp.valueOf(t.deadline()));
        ps.setBigDecimal(4, t.bobot());
        ps.setString(5, t.tipePengumpulan());
        ps.setString(6, t.formatFile());
        if (t.maxSizeMb() == null) {
            ps.setNull(7, java.sql.Types.INTEGER);
        } else {
            ps.setInt(7, t.maxSizeMb());
        }
    }

    public void hapus(int dosenId, int tugasId) {
        Koneksi.transaksi(koneksi -> {
            int kelasId;
            try (PreparedStatement cari = koneksi.prepareStatement(
                    "SELECT kelas_id FROM tugas WHERE id = ?")) {
                cari.setInt(1, tugasId);
                try (ResultSet rs = cari.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Tugas tidak ditemukan.");
                    }
                    kelasId = rs.getInt("kelas_id");
                }
            }
            pastikanKelasMilikDosen(koneksi, kelasId, dosenId);

            try (PreparedStatement hapusNilai = koneksi.prepareStatement(
                    "DELETE FROM pengumpulan_tugas WHERE tugas_id = ?")) {
                hapusNilai.setInt(1, tugasId);
                hapusNilai.executeUpdate();
            }
            try (PreparedStatement hapusTugas = koneksi.prepareStatement(
                    "DELETE FROM tugas WHERE id = ?")) {
                hapusTugas.setInt(1, tugasId);
                hapusTugas.executeUpdate();
            }
            return null;
        });
    }

    public List<PengumpulanInfo> pengumpulan(int tugasId) {
        String sql = """
                SELECT p.id, m.nim, m.nama, p.waktu_kirim, p.status,
                       p.file_path, p.jawaban_teks, p.nilai, p.komentar
                FROM pengumpulan_tugas p
                JOIN mahasiswa m ON m.id = p.mahasiswa_id
                WHERE p.tugas_id = ?
                ORDER BY m.nim
                """;
        return Koneksi.baca(koneksi -> {
            List<PengumpulanInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, tugasId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new PengumpulanInfo(
                                rs.getInt("id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                DaoUtil.waktu(rs, "waktu_kirim"),
                                rs.getString("status"),
                                DaoUtil.teksAtauKosong(rs, "file_path"),
                                DaoUtil.teksAtauKosong(rs, "jawaban_teks"),
                                rs.getBigDecimal("nilai"),
                                DaoUtil.teksAtauKosong(rs, "komentar")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Simpan nilai + komentar untuk satu pengumpulan tugas. */
    public void simpanNilai(int dosenId, int pengumpulanId, BigDecimal nilai, String komentar) {
        String komentarFinal = komentar == null || komentar.isBlank() ? null : komentar.trim();
        Koneksi.transaksi(koneksi -> {
            int tugasId;
            try (PreparedStatement cari = koneksi.prepareStatement(
                    "SELECT tugas_id FROM pengumpulan_tugas WHERE id = ?")) {
                cari.setInt(1, pengumpulanId);
                try (ResultSet rs = cari.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Pengumpulan tugas tidak ditemukan.");
                    }
                    tugasId = rs.getInt("tugas_id");
                }
            }
            int kelasId;
            try (PreparedStatement cari = koneksi.prepareStatement(
                    "SELECT kelas_id FROM tugas WHERE id = ?")) {
                cari.setInt(1, tugasId);
                try (ResultSet rs = cari.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Tugas tidak ditemukan.");
                    }
                    kelasId = rs.getInt("kelas_id");
                }
            }
            pastikanKelasMilikDosen(koneksi, kelasId, dosenId);

            try (PreparedStatement ps = koneksi.prepareStatement("""
                    UPDATE pengumpulan_tugas
                    SET nilai = ?, komentar = ?, waktu_dinilai = NOW()
                    WHERE id = ?
                    """)) {
                ps.setBigDecimal(1, nilai);
                ps.setString(2, komentarFinal);
                ps.setInt(3, pengumpulanId);
                ps.executeUpdate();
            }
            return null;
        });
    }

    private static void pastikanKelasMilikDosen(java.sql.Connection koneksi, int kelasId, int dosenId)
            throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(
                "SELECT 1 FROM kelas WHERE id = ? AND dosen_id = ?")) {
            ps.setInt(1, kelasId);
            ps.setInt(2, dosenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Kelas bukan milik dosen ini.");
                }
            }
        }
    }
}
