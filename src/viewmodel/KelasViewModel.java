package viewmodel;

import dao.*;
import model.*;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class KelasViewModel {
    private final KelasDAO kelasDAO = new KelasDAO();
    private final RuangDAO ruangDAO = new RuangDAO();
    private final PeriodeDAO periodeDAO = new PeriodeDAO();
    private final MataKuliahDAO mkDAO = new MataKuliahDAO();
    private final DosenDAO dosenDAO = new DosenDAO();

    public List<Kelas> daftarKelas() throws Exception { return kelasDAO.findAll(); }
    public List<Ruang> daftarRuang() throws Exception { return ruangDAO.findAll(); }
    public List<Periode> daftarPeriode() throws Exception { return periodeDAO.findAll(); }

    public List<MataKuliah> daftarMkAktif() throws Exception {
        List<MataKuliah> hasil = new ArrayList<>();
        for (MataKuliah m : mkDAO.findAll()) if (m.isAktif()) hasil.add(m);
        return hasil;
    }

    public List<Dosen> daftarDosenAktif() throws Exception {
        List<Dosen> hasil = new ArrayList<>();
        for (Dosen d : dosenDAO.findAll()) if (d.isAktif()) hasil.add(d);
        return hasil;
    }

    public void simpan(Integer id, Integer periodeId, Integer mkId, Integer dosenId, Integer ruangId,
                       String namaKelas, String hari, String mulaiTeks, String selesaiTeks,
                       String kapasitasTeks) throws Exception {

        if (periodeId == null || mkId == null || dosenId == null || ruangId == null) {
            throw new IllegalArgumentException("Periode, mata kuliah, dosen, dan ruang wajib dipilih.");
        }
        if (namaKelas == null || namaKelas.isBlank()) {
            throw new IllegalArgumentException("Nama kelas wajib diisi.");
        }
        namaKelas = namaKelas.trim();
        if (namaKelas.length() > 5) {
            throw new IllegalArgumentException("Nama kelas maksimal 5 karakter.");
        }

        LocalTime mulai = jam("Jam mulai", mulaiTeks);
        LocalTime selesai = jam("Jam selesai", selesaiTeks);
        if (!mulai.isBefore(selesai)) {
            throw new IllegalArgumentException("Jam mulai harus lebih awal dari jam selesai.");
        }

        int kapasitas;
        try {
            kapasitas = Integer.parseInt(kapasitasTeks.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka.");
        }
        if (kapasitas <= 0) throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");

        int excludeId = id == null ? 0 : id;

        for (Ruang r : ruangDAO.findAll()) {
            if (r.getId() == ruangId && kapasitas > r.getKapasitas()) {
                throw new IllegalArgumentException("Kapasitas kelas (" + kapasitas
                        + ") melebihi kapasitas ruang " + r.getKode() + " (" + r.getKapasitas() + ").");
            }
        }
        if (id != null && kapasitas < kelasDAO.jumlahTerisi(id)) {
            throw new IllegalArgumentException("Kapasitas tidak boleh lebih kecil dari peserta yang sudah terisi ("
                    + kelasDAO.jumlahTerisi(id) + ").");
        }
        if (kelasDAO.namaKelasAda(mkId, periodeId, namaKelas, excludeId)) {
            throw new IllegalArgumentException("Nama kelas untuk mata kuliah dan periode ini sudah ada.");
        }
        String bd = kelasDAO.cariBentrok("dosen_id", dosenId, periodeId, hari, mulai, selesai, excludeId);
        if (bd != null) throw new IllegalArgumentException("Jadwal dosen bentrok dengan " + bd);
        String br = kelasDAO.cariBentrok("ruang_id", ruangId, periodeId, hari, mulai, selesai, excludeId);
        if (br != null) throw new IllegalArgumentException("Jadwal ruang bentrok dengan " + br);

        Kelas k = new Kelas(excludeId, mkId, periodeId, dosenId, ruangId, namaKelas, hari,
                mulai, selesai, kapasitas, 0, null, null, null, null);
        if (id == null) kelasDAO.insert(k);
        else kelasDAO.update(k);
    }

    public void hapus(int id) throws Exception {
        if (kelasDAO.jumlahTerisi(id) > 0) {
            throw new IllegalArgumentException("Kelas tidak boleh dihapus karena sudah memiliki peserta.");
        }
        if (kelasDAO.jumlahDataTerkait(id) > 0) {
            throw new IllegalArgumentException(
                "Kelas tidak boleh dihapus karena masih punya data (peserta, pertemuan, tugas, atau nilai).");
        }
        kelasDAO.delete(id);
    }

    private LocalTime jam(String nama, String teks) {
        try {
            return LocalTime.parse(teks.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException(nama + " harus berformat HH:mm, contoh 08:00.");
        }
    }
}