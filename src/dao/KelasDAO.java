package dao;

import model.Kelas;
import util.DBConnection;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class KelasDAO {

    public List<Kelas> findAll() throws SQLException {
        List<Kelas> list = new ArrayList<>();
        String sql = "SELECT k.*, CONCAT(pa.tahun_ajaran, ' ', pa.semester) AS label_periode, "
                   + "CONCAT(mk.kode_mk, ' - ', mk.nama) AS label_mk, d.nama AS nama_dosen, "
                   + "r.kode AS kode_ruang "
                   + "FROM kelas k JOIN periode_akademik pa ON pa.id = k.periode_id "
                   + "JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "JOIN dosen d ON d.id = k.dosen_id JOIN ruang r ON r.id = k.ruang_id "
                   + "ORDER BY pa.id DESC, "
                   + "FIELD(k.hari, 'Senin','Selasa','Rabu','Kamis','Jumat','Sabtu'), k.jam_mulai";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Kelas(rs.getInt("id"), rs.getInt("matakuliah_id"),
                    rs.getInt("periode_id"), rs.getInt("dosen_id"), rs.getInt("ruang_id"),
                    rs.getString("nama_kelas"), rs.getString("hari"),
                    rs.getTime("jam_mulai").toLocalTime(), rs.getTime("jam_selesai").toLocalTime(),
                    rs.getInt("kapasitas"), rs.getInt("jumlah_terisi"),
                    rs.getString("label_periode"), rs.getString("label_mk"),
                    rs.getString("nama_dosen"), rs.getString("kode_ruang")));
            }
        }
        return list;
    }

    public void insert(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas (matakuliah_id, periode_id, dosen_id, ruang_id, nama_kelas, "
                   + "hari, jam_mulai, jam_selesai, kapasitas, jumlah_terisi) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, k);
            ps.executeUpdate();
        }
    }

    // jumlah_terisi sengaja tidak diubah di sini (dihitung dari KST).
    public void update(Kelas k) throws SQLException {
        String sql = "UPDATE kelas SET matakuliah_id = ?, periode_id = ?, dosen_id = ?, ruang_id = ?, "
                   + "nama_kelas = ?, hari = ?, jam_mulai = ?, jam_selesai = ?, kapasitas = ? "
                   + "WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, k);
            ps.setInt(10, k.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kelas WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Mengembalikan deskripsi kelas yang bentrok, atau null kalau aman.
    // kolom hanya boleh "dosen_id" atau "ruang_id" (nilai tetap dari kode kita sendiri).
    public String cariBentrok(String kolom, int nilai, int periodeId, String hari,
                              LocalTime mulai, LocalTime selesai, int excludeId) throws SQLException {
        if (!kolom.equals("dosen_id") && !kolom.equals("ruang_id")) {
            throw new IllegalArgumentException("Kolom tidak valid.");
        }
        String sql = "SELECT k.nama_kelas, k.jam_mulai, k.jam_selesai, mk.kode_mk "
                   + "FROM kelas k JOIN matakuliah mk ON mk.id = k.matakuliah_id "
                   + "WHERE k.periode_id = ? AND k." + kolom + " = ? AND k.hari = ? AND k.id <> ? "
                   + "AND k.jam_mulai < ? AND k.jam_selesai > ? LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, periodeId);
            ps.setInt(2, nilai);
            ps.setString(3, hari);
            ps.setInt(4, excludeId);
            ps.setTime(5, Time.valueOf(selesai));
            ps.setTime(6, Time.valueOf(mulai));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String m = rs.getTime("jam_mulai").toLocalTime().toString();
                    String s = rs.getTime("jam_selesai").toLocalTime().toString();
                    return rs.getString("kode_mk") + " (" + rs.getString("nama_kelas") + ") jam " + m + "-" + s;
                }
            }
        }
        return null;
    }

    public boolean namaKelasAda(int mkId, int periodeId, String nama, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kelas WHERE matakuliah_id = ? AND periode_id = ? "
                   + "AND nama_kelas = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mkId);
            ps.setInt(2, periodeId);
            ps.setString(3, nama);
            ps.setInt(4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int jumlahTerisi(int kelasId) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT jumlah_terisi FROM kelas WHERE id = ?")) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Jumlah data yang masih menempel pada kelas (peserta, pertemuan, tugas, nilai).
    public int jumlahDataTerkait(int kelasId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM kst_detail WHERE kelas_id = ?) "
                   + "+ (SELECT COUNT(*) FROM pertemuan WHERE kelas_id = ?) "
                   + "+ (SELECT COUNT(*) FROM tugas WHERE kelas_id = ?) "
                   + "+ (SELECT COUNT(*) FROM nilai_akhir WHERE kelas_id = ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setInt(i, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void isi(PreparedStatement ps, Kelas k) throws SQLException {
        ps.setInt(1, k.getMatakuliahId());
        ps.setInt(2, k.getPeriodeId());
        ps.setInt(3, k.getDosenId());
        ps.setInt(4, k.getRuangId());
        ps.setString(5, k.getNamaKelas());
        ps.setString(6, k.getHari());
        ps.setTime(7, Time.valueOf(k.getJamMulai()));
        ps.setTime(8, Time.valueOf(k.getJamSelesai()));
        ps.setInt(9, k.getKapasitas());
    }
}