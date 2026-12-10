package dao;

import util.Koneksi;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** DAO angka statistik untuk halaman Dashboard dosen. */
public class DosenDashboardDao {

    public record StatistikDashboard(int kelasDiampu, int mahasiswaWali,
                                     int perwalianMenunggu, int tugasAktif) {
    }

    public StatistikDashboard statistik(int dosenId) {
        String sqlKelas = "SELECT COUNT(*) FROM kelas WHERE dosen_id = ?";
        String sqlWali = "SELECT COUNT(*) FROM mahasiswa WHERE dosen_wali_id = ?";
        String sqlMenunggu = """
                SELECT COUNT(*) FROM kst
                WHERE dosen_wali_id = ? AND status_perwalian = 'menunggu'
                """;
        String sqlTugas = """
                SELECT COUNT(*) FROM tugas t
                JOIN kelas k ON k.id = t.kelas_id
                WHERE k.dosen_id = ? AND t.deadline >= NOW()
                """;

        return Koneksi.baca(koneksi -> {
            int kelas = hitung(koneksi, sqlKelas, dosenId);
            int wali = hitung(koneksi, sqlWali, dosenId);
            int menunggu = hitung(koneksi, sqlMenunggu, dosenId);
            int tugas = hitung(koneksi, sqlTugas, dosenId);
            return new StatistikDashboard(kelas, wali, menunggu, tugas);
        });
    }

    private static int hitung(java.sql.Connection koneksi, String sql, int dosenId)
            throws java.sql.SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, dosenId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
