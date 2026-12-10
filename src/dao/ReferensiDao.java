package dao;

import util.DaoUtil;
import util.Koneksi;
import model.KelasInfo;
import model.MahasiswaInfo;
import model.PeriodeInfo;
import model.SkalaNilai;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** DAO data referensi: periode, kelas, mahasiswa, dan skala nilai. */
public class ReferensiDao {

    public List<PeriodeInfo> daftarPeriode() {
        String sql = """
                SELECT id, tahun_ajaran, semester, is_aktif
                FROM periode_akademik
                ORDER BY is_aktif DESC, tahun_ajaran DESC, semester DESC
                """;
        return Koneksi.baca(koneksi -> {
            List<PeriodeInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new PeriodeInfo(
                            rs.getInt("id"),
                            rs.getString("tahun_ajaran"),
                            rs.getString("semester"),
                            rs.getBoolean("is_aktif")
                    ));
                }
            }
            return hasil;
        });
    }

    /**
     * Kelas yang diampu seorang dosen.
     *
     * @param hanyaPeriodeAktif true = hanya kelas pada periode_akademik.is_aktif = 1
     */
    public List<KelasInfo> kelasDosen(int dosenId, boolean hanyaPeriodeAktif) {
        String sql = """
                SELECT k.id, k.periode_id, mk.kode_mk, mk.nama AS nama_mk, k.nama_kelas,
                       k.hari, k.jam_mulai, k.jam_selesai,
                       CONCAT(r.kode, ' - ', r.nama) AS ruang,
                       k.jumlah_terisi, k.kapasitas,
                       CONCAT(p.tahun_ajaran, ' ', p.semester) AS periode_label
                FROM kelas k
                JOIN matakuliah mk ON mk.id = k.matakuliah_id
                JOIN ruang r ON r.id = k.ruang_id
                JOIN periode_akademik p ON p.id = k.periode_id
                WHERE k.dosen_id = ?
                """ + (hanyaPeriodeAktif ? " AND p.is_aktif = 1 " : "") + """
                ORDER BY p.is_aktif DESC, k.hari, k.jam_mulai
                """;

        return Koneksi.baca(koneksi -> {
            List<KelasInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, dosenId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new KelasInfo(
                                rs.getInt("id"),
                                rs.getInt("periode_id"),
                                rs.getString("kode_mk"),
                                rs.getString("nama_mk"),
                                rs.getString("nama_kelas"),
                                rs.getString("hari"),
                                DaoUtil.jam(rs, "jam_mulai"),
                                DaoUtil.jam(rs, "jam_selesai"),
                                rs.getString("ruang"),
                                rs.getInt("jumlah_terisi"),
                                rs.getInt("kapasitas"),
                                rs.getString("periode_label")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Mahasiswa bimbingan wali dosen. */
    public List<MahasiswaInfo> mahasiswaWali(int dosenId) {
        String sql = """
                SELECT id, nim, nama, angkatan
                FROM mahasiswa
                WHERE dosen_wali_id = ?
                ORDER BY nama
                """;
        return Koneksi.baca(koneksi -> {
            List<MahasiswaInfo> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, dosenId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new MahasiswaInfo(
                                rs.getInt("id"),
                                rs.getString("nim"),
                                rs.getString("nama"),
                                rs.getInt("angkatan")
                        ));
                    }
                }
            }
            return hasil;
        });
    }

    /** Skala nilai dari tabel skala_nilai. */
    public List<SkalaNilai> daftarSkalaNilai() {
        String sql = """
                SELECT grade, bobot, nilai_min, nilai_max
                FROM skala_nilai
                ORDER BY nilai_min DESC
                """;
        return Koneksi.baca(koneksi -> {
            List<SkalaNilai> hasil = new ArrayList<>();
            try (PreparedStatement ps = koneksi.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new SkalaNilai(
                            rs.getString("grade"),
                            rs.getBigDecimal("bobot"),
                            rs.getBigDecimal("nilai_min"),
                            rs.getBigDecimal("nilai_max")
                    ));
                }
            }
            return hasil;
        });
    }

    /** Grade untuk nilai angka. Fallback dipakai jika tabel skala_nilai masih kosong. */
    public String cariGrade(BigDecimal nilai) {
        if (nilai == null) {
            return null;
        }
        String sql = """
                SELECT grade FROM skala_nilai
                WHERE ? BETWEEN nilai_min AND nilai_max
                ORDER BY nilai_min DESC
                LIMIT 1
                """;
        String grade = Koneksi.baca(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setBigDecimal(1, nilai);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getString("grade") : null;
                }
            }
        });
        if (grade != null) {
            return grade;
        }
        return gradeFallback(nilai);
    }

    /** Skala nilai standar, dipakai hanya bila tabel skala_nilai kosong. */
    public List<SkalaNilai> skalaNilaiEfektif() {
        List<SkalaNilai> skala = daftarSkalaNilai();
        if (!skala.isEmpty()) {
            return skala;
        }
        return List.of(
                new SkalaNilai("A", new BigDecimal("4.00"), new BigDecimal("85"), new BigDecimal("100")),
                new SkalaNilai("A-", new BigDecimal("3.75"), new BigDecimal("80"), new BigDecimal("84.99")),
                new SkalaNilai("B+", new BigDecimal("3.50"), new BigDecimal("75"), new BigDecimal("79.99")),
                new SkalaNilai("B", new BigDecimal("3.00"), new BigDecimal("70"), new BigDecimal("74.99")),
                new SkalaNilai("B-", new BigDecimal("2.75"), new BigDecimal("65"), new BigDecimal("69.99")),
                new SkalaNilai("C+", new BigDecimal("2.50"), new BigDecimal("60"), new BigDecimal("64.99")),
                new SkalaNilai("C", new BigDecimal("2.00"), new BigDecimal("55"), new BigDecimal("59.99")),
                new SkalaNilai("D", new BigDecimal("1.00"), new BigDecimal("40"), new BigDecimal("54.99")),
                new SkalaNilai("E", new BigDecimal("0.00"), new BigDecimal("0"), new BigDecimal("39.99"))
        );
    }

    private static String gradeFallback(BigDecimal nilai) {
        double n = nilai.doubleValue();
        if (n >= 85) return "A";
        if (n >= 80) return "A-";
        if (n >= 75) return "B+";
        if (n >= 70) return "B";
        if (n >= 65) return "B-";
        if (n >= 60) return "C+";
        if (n >= 55) return "C";
        if (n >= 40) return "D";
        return "E";
    }

    /** Pastikan kelas memang diampu dosen tersebut. */
    public boolean kelasMilikDosen(int kelasId, int dosenId) {
        String sql = "SELECT 1 FROM kelas WHERE id = ? AND dosen_id = ?";
        return Koneksi.baca(koneksi -> {
            try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
                ps.setInt(1, kelasId);
                ps.setInt(2, dosenId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }
}
