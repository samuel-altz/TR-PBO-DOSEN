package view;

/**
 * SIAKAD - Admin
 * Form GUI NetBeans (drag & drop) - responsive (GridBagLayout/BorderLayout), ukuran awal 1920 x 1080.
 * Tanpa logika: tambahkan event & DAO sendiri.
 */
public class AdminFrame extends javax.swing.JFrame {

    public AdminFrame() {
        initComponents();
        muatFakultas();
tblDaftarFakultas.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarFakultas.getSelectedRow();
    if (!ev.getValueIsAdjusting() && r >= 0) {
        fakultasIdTerpilih = (Integer) tblDaftarFakultas.getValueAt(r, 0);
        txtNamaFakultas.setText(tblDaftarFakultas.getValueAt(r, 1).toString());
    }
});
tblDaftarProdi.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarProdi.getSelectedRow();
    if (!ev.getValueIsAdjusting() && r >= 0 && r < listProdi.size()) {
        model.Prodi p = listProdi.get(r);
        prodiIdTerpilih = p.getId();
        txtNamaProdi.setText(p.getNama());
        cmbJenjang.setSelectedItem(p.getJenjang());
        for (int i = 0; i < listFakultasCombo.size(); i++) {
            if (listFakultasCombo.get(i).getId() == p.getFakultasId()) {
                cmbFakultas.setSelectedIndex(i + 1);
                break;
            }
        }
    }
});

muatPeriode();
tblDaftarPeriode.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarPeriode.getSelectedRow();
    if (!ev.getValueIsAdjusting() && r >= 0 && r < listPeriode.size()) {
        model.Periode p = listPeriode.get(r);
        periodeIdTerpilih = p.getId();
        btnAktifkan.setText(p.isAktif() ? "Nonaktifkan" : "Aktifkan");
        txtTahunAjaran20262027.setText(p.getTahunAjaran());
        cmbSemester.setSelectedItem(
            p.getSemester().substring(0, 1).toUpperCase() + p.getSemester().substring(1));
        txtBukaRegistrasiUlang.setText(p.getBukaReg().toString());
        txtTutupRegistrasiUlang.setText(p.getTutupReg().toString());
        txtBukaRmk.setText(p.getBukaRmk().toString());
        txtTutupRmk.setText(p.getTutupRmk().toString());
        txtBukaAdjustment.setText(p.getBukaAdj().toString());
        txtTutupAdjustment.setText(p.getTutupAdj().toString());
    }
});

tblDaftarMatakuliah.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarMatakuliah.getSelectedRow();
    if (!ev.getValueIsAdjusting() && r >= 0 && r < listMk.size()) {
        model.MataKuliah m = listMk.get(r);
        mkIdTerpilih = m.getId();
        txtKodeMk.setText(m.getKodeMk());
        txtNamaMatakuliah.setText(m.getNama());
        txtSks.setText(String.valueOf(m.getSks()));
        txtSemesterKurikulum.setText(String.valueOf(m.getSemesterKurikulum()));
        chkStatus.setSelected(m.isAktif());
        for (int i = 0; i < listProdiMk.size(); i++) {
            if (listProdiMk.get(i).getId() == m.getProdiId()) {
                cmbProdi2.setSelectedIndex(i + 1);
                break;
            }
        }
        cmbPrasyarat.setSelectedIndex(0);
        for (int i = 0; i < listMk.size(); i++) {
            if (m.getPrasyaratId() != null && listMk.get(i).getId() == m.getPrasyaratId()) {
                cmbPrasyarat.setSelectedIndex(i + 1);
                break;
            }
        }
    }
});

txtCariDosen.addKeyListener(new java.awt.event.KeyAdapter() {
    @Override public void keyReleased(java.awt.event.KeyEvent e) { muatDosen(); }
});
tblDaftarDosen.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarDosen.getSelectedRow();
    if (ev.getValueIsAdjusting()) return;
    if (r < 0 || r >= listDosen.size()) { dosenTerpilih = null; return; }
    model.Dosen d = listDosen.get(r);
    dosenTerpilih = d;
    txtNidnJadiUsername.setText(d.getNidn());
    txtNamaDosen.setText(d.getNama());
    pwdPasswordDosen.setText("");
    txtEmailDosen.setText(d.getEmail() == null ? "" : d.getEmail());
    txtNoHpDosen.setText(d.getNoHp() == null ? "" : d.getNoHp());
    txtJabatan.setText(d.getJabatan() == null ? "" : d.getJabatan());
    btnNonaktifkanDosen.setText(d.isAktif() ? "Nonaktifkan" : "Aktifkan");
    for (int i = 0; i < listProdiDosen.size(); i++) {
        if (listProdiDosen.get(i).getId() == d.getProdiId()) {
            cmbProdiDosen.setSelectedIndex(i + 1);
            break;
        }
    }
});

txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
    @Override public void keyReleased(java.awt.event.KeyEvent e) { muatMahasiswa(); }
});
tblDaftarMahasiswa.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarMahasiswa.getSelectedRow();
    if (ev.getValueIsAdjusting()) return;
    if (r < 0 || r >= listMhs.size()) { mhsTerpilih = null; return; }
    model.Mahasiswa m = listMhs.get(r);
    mhsTerpilih = m;
    txtNimJadiUsername.setText(m.getNim());
    txtNama2.setText(m.getNama());
    pwdPassword.setText("");
    txtAngkatan.setText(String.valueOf(m.getAngkatan()));
    txtBatasAkhirStudiYyyyMmDd.setText(m.getBatasAkhirStudi() == null ? "" : m.getBatasAkhirStudi().toString());
    txtTempatLahir.setText(m.getTempatLahir() == null ? "" : m.getTempatLahir());
    txtTanggalLahirYyyyMmDd.setText(m.getTglLahir() == null ? "" : m.getTglLahir().toString());
    txtNik.setText(m.getNik() == null ? "" : m.getNik());
    txtNoHp.setText(m.getNoHp() == null ? "" : m.getNoHp());
    txtEmail.setText(m.getEmail() == null ? "" : m.getEmail());
    txaAlamat.setText(m.getAlamat() == null ? "" : m.getAlamat());
    btnNonaktifkan.setText(m.isAktif() ? "Nonaktifkan" : "Aktifkan");
    for (int i = 0; i < listProdiMhs.size(); i++) {
        if (listProdiMhs.get(i).getId() == m.getProdiId()) { cmbProdi.setSelectedIndex(i + 1); break; }
    }
    cmbDosenWali.setSelectedIndex(0);
    for (int i = 0; i < listWali.size(); i++) {
        if (m.getDosenWaliId() != null && listWali.get(i).getId() == m.getDosenWaliId()) {
            cmbDosenWali.setSelectedIndex(i + 1);
            break;
        }
    }
});

tabMenu.addChangeListener(ev -> {
    if (tabMenu.getSelectedComponent() == scrKelasDibuka) {
        muatComboKelas();
        muatKelas();
        bersihKelas();
    }
});

tabMenu.addChangeListener(ev -> {
    if (tabMenu.getSelectedComponent() == scrDashboard) {
        muatDashboard();
    }
});

cmbFilterPeriode.addActionListener(ev -> { if (!sedangMuatComboKelas) muatKelas(); });
tblDaftarKelas.getSelectionModel().addListSelectionListener(ev -> {
    int r = tblDaftarKelas.getSelectedRow();
    if (ev.getValueIsAdjusting()) return;
    if (r < 0 || r >= listKelas.size()) { kelasIdTerpilih = null; return; }
    model.Kelas k = listKelas.get(r);
    kelasIdTerpilih = k.getId();
    txtNamaKelas.setText(k.getNamaKelas());
    txtJamMulaiHhMm.setText(k.getJamMulai().toString());
    txtJamSelesaiHhMm.setText(k.getJamSelesai().toString());
    txtKapasitas2.setText(String.valueOf(k.getKapasitas()));
    cmbHari.setSelectedItem(k.getHari());
    cmbPeriode.setSelectedIndex(0);
    for (int i = 0; i < listPeriodeKls.size(); i++)
        if (listPeriodeKls.get(i).getId() == k.getPeriodeId()) { cmbPeriode.setSelectedIndex(i + 1); break; }
    cmbMatakuliah.setSelectedIndex(0);
    for (int i = 0; i < listMkKls.size(); i++)
        if (listMkKls.get(i).getId() == k.getMatakuliahId()) { cmbMatakuliah.setSelectedIndex(i + 1); break; }
    cmbDosenPengampu.setSelectedIndex(0);
    for (int i = 0; i < listDosenKls.size(); i++)
        if (listDosenKls.get(i).getId() == k.getDosenId()) { cmbDosenPengampu.setSelectedIndex(i + 1); break; }
    cmbRuang.setSelectedIndex(0);
    for (int i = 0; i < listRuang.size(); i++)
        if (listRuang.get(i).getId() == k.getRuangId()) { cmbRuang.setSelectedIndex(i + 1); break; }
});
// muat sekali saat aplikasi dibuka
muatComboKelas();
muatKelas();
bersihKelas();



// ===== Tab Dosen Wali =====
siapkanTabelDosenWali();
btnTerapkanFilter.addActionListener(ev -> muatMahasiswaWali());
btnTetapkanDosenWali.addActionListener(ev -> tetapkanDosenWali());
tblDaftarMahasiswa2.getTableHeader().addMouseListener(new java.awt.event.MouseAdapter() {
    @Override public void mouseClicked(java.awt.event.MouseEvent e) {
        if (tblDaftarMahasiswa2.columnAtPoint(e.getPoint()) == 0) pilihSemuaMahasiswaWali();
    }
});
tabMenu.addChangeListener(ev -> {
    if (tabMenu.getSelectedComponent() == scrDosenWali) {
        muatComboWali();
        muatMahasiswaWali();
    }
});

// ===== Tab Pengaturan Biaya =====
siapkanTabPengaturanBiaya();
siapkanTabRuang();
siapkanTabKeuangan();
muatDashboard();



        Tema.pasangScroll(this);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    private final viewmodel.ProdiViewModel prodiVM = new viewmodel.ProdiViewModel();
private Integer prodiIdTerpilih = null;
private java.util.List<model.Fakultas> listFakultasCombo = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdi = new java.util.ArrayList<>();
    private final viewmodel.FakultasViewModel fakultasVM = new viewmodel.FakultasViewModel();
private Integer fakultasIdTerpilih = null;
private final viewmodel.PeriodeViewModel periodeVM = new viewmodel.PeriodeViewModel();
private Integer periodeIdTerpilih = null;
private java.util.List<model.Periode> listPeriode = new java.util.ArrayList<>();
private final viewmodel.MataKuliahViewModel mkVM = new viewmodel.MataKuliahViewModel();
private Integer mkIdTerpilih = null;
private java.util.List<model.MataKuliah> listMk = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdiMk = new java.util.ArrayList<>();
private final viewmodel.DosenAdminViewModel dosenVM = new viewmodel.DosenAdminViewModel();
private model.Dosen dosenTerpilih = null;
private java.util.List<model.Dosen> listDosen = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdiDosen = new java.util.ArrayList<>();
private final viewmodel.MahasiswaViewModel mhsVM = new viewmodel.MahasiswaViewModel();
private model.Mahasiswa mhsTerpilih = null;
private java.util.List<model.Mahasiswa> listMhs = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdiMhs = new java.util.ArrayList<>();
private java.util.List<model.Dosen> listWali = new java.util.ArrayList<>();
private final viewmodel.KelasViewModel kelasVM = new viewmodel.KelasViewModel();
private Integer kelasIdTerpilih = null;
private boolean sedangMuatComboKelas = false;
private java.util.List<model.Kelas> listKelas = new java.util.ArrayList<>();
private java.util.List<model.Periode> listPeriodeKls = new java.util.ArrayList<>();
private java.util.List<model.MataKuliah> listMkKls = new java.util.ArrayList<>();
private java.util.List<model.Dosen> listDosenKls = new java.util.ArrayList<>();
private java.util.List<model.Ruang> listRuang = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdiWali = new java.util.ArrayList<>();
private java.util.List<model.Dosen> listDosenPilih = new java.util.ArrayList<>();
private java.util.List<model.Mahasiswa> listMhsWali = new java.util.ArrayList<>();
private final viewmodel.PengaturanBiayaViewModel biayaVM = new viewmodel.PengaturanBiayaViewModel();
private Integer biayaIdTerpilih = null;
private java.util.List<model.PengaturanBiaya> listBiaya = new java.util.ArrayList<>();
private java.util.List<model.Periode> listPeriodeBiaya = new java.util.ArrayList<>();
private java.util.List<model.Prodi> listProdiBiaya = new java.util.ArrayList<>();
private final viewmodel.RuangViewModel ruangVM = new viewmodel.RuangViewModel();
private Integer ruangIdTerpilih = null;
private java.util.List<model.Ruang> listRuangAdmin = new java.util.ArrayList<>();
private final viewmodel.KeuanganViewModel keuanganVM = new viewmodel.KeuanganViewModel();
private Integer tagihanIdTerpilih = null;
private java.util.List<model.Tagihan> listTagihan = new java.util.ArrayList<>();
private final viewmodel.DashboardViewModel dashboardVM = new viewmodel.DashboardViewModel();


private void muatDashboard() {
    try {
        // 1. Set Statistik Cards
        lblStatMahasiswa.setText(String.valueOf(dashboardVM.getTotalMahasiswa()));
        lblStatDosen.setText(String.valueOf(dashboardVM.getTotalDosen()));
        lblStatKelasDibuka.setText(String.valueOf(dashboardVM.getTotalKelasDibuka()));
        lblStatPeriodeAktif.setText(dashboardVM.getPeriodeAktif());

        // 2. Tabel Belum Registrasi Ulang
        javax.swing.table.DefaultTableModel m1 = (javax.swing.table.DefaultTableModel) tblBelumRegistrasiUlang.getModel();
        m1.setRowCount(0);
        for (Object[] row : dashboardVM.getBelumRegistrasiUlang()) m1.addRow(row);

        // 3. Tabel Sudah Reg Ulang Belum RMK
        javax.swing.table.DefaultTableModel m2 = (javax.swing.table.DefaultTableModel) tblSudahRegUlangBelumRmk.getModel();
        m2.setRowCount(0);
        for (Object[] row : dashboardVM.getSudahRegBelumRmk()) m2.addRow(row);

        // 4. Tabel Kelas Penuh
        javax.swing.table.DefaultTableModel m3 = (javax.swing.table.DefaultTableModel) tblKelasPenuh.getModel();
        m3.setRowCount(0);
        for (Object[] row : dashboardVM.getKelasPenuh()) m3.addRow(row);

    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat dashboard: " + e.getMessage());
        e.printStackTrace();
    }
}

private void siapkanTabKeuangan() {
    btnFilter.addActionListener(ev -> muatTagihan());
    
    // Isi combo Status
    cmbStatus.removeAllItems();
    cmbStatus.addItem("Semua");
    cmbStatus.addItem("Belum");
    cmbStatus.addItem("Lunas");

    // Pasang listener tombol Validasi
    btnValidasi.addActionListener(ev -> prosesValidasiPembayaran());

    // Pasang listener tabel tagihan
    tblDaftarTagihan.getSelectionModel().addListSelectionListener(ev -> {
        if (ev.getValueIsAdjusting()) return;
        int r = tblDaftarTagihan.getSelectedRow();
        if (r < 0 || r >= listTagihan.size()) { 
            tagihanIdTerpilih = null; 
            lblValTagihanDipilih.setText("-");
            return; 
        }
        model.Tagihan t = listTagihan.get(r);
        tagihanIdTerpilih = t.getId();
        lblValTagihanDipilih.setText(t.getNim() + " - " + t.getNama() + " (" + t.getJenis() + ")");
        txtJumlahBayar.setText(t.getSisa().toPlainString()); // Isi otomatis sisa tagihan
    });

    // Muat saat tab dibuka
    tabMenu.addChangeListener(ev -> {
        if (tabMenu.getSelectedComponent() == scrKeuangan) {
            muatComboKeuangan();
            muatTagihan();
            muatRiwayatPembayaran();
        }
    });
}

private void muatComboKeuangan() {
    try {
        cmbPeriode3.removeAllItems();
        cmbPeriode3.addItem("Semua");
        // (Asumsi kamu sudah punya listPeriode dari periodeVM, kalau belum gunakan periodeVM.daftar())
        for (model.Periode p : periodeVM.daftar()) {
            cmbPeriode3.addItem(p.getTahunAjaran() + " " + p.getSemester());
        }
    } catch (Exception e) { e.printStackTrace(); }
}

private void muatTagihan() {
    javax.swing.table.DefaultTableModel m = (javax.swing.table.DefaultTableModel) tblDaftarTagihan.getModel();
    m.setRowCount(0);
    try {
        String status = String.valueOf(cmbStatus.getSelectedItem());
        Integer periodeId = cmbPeriode3.getSelectedIndex() <= 0 ? null : periodeVM.daftar().get(cmbPeriode3.getSelectedIndex() - 1).getId();
        String cari = txtCariMahasiswa.getText();

        listTagihan = keuanganVM.cariTagihan(status, periodeId, cari);
        for (model.Tagihan t : listTagihan) {
            m.addRow(new Object[]{
                t.getNim(), t.getNama(), t.getNamaPeriode(), t.getJenis(), 
                t.getJumlah(), t.getSudahDibayar(), t.getSisa(), t.getStatus()
            });
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat tagihan: " + e.getMessage());
    }
}

private void prosesValidasiPembayaran() {
    if (tagihanIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih tagihan di tabel dulu.");
        return;
    }
    try {
        // 1. Ambil tagihan yang dipilih
        int r = tblDaftarTagihan.getSelectedRow();
        model.Tagihan tagihanDipilih = listTagihan.get(r);

        // 2. Ambil input dari form (JANGAN hapus titiknya, biarkan BigDecimal yang mengurus)
        String teksJumlah = txtJumlahBayar.getText().trim();
        if (teksJumlah.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Jumlah bayar wajib diisi.");
            return;
        }
        
        // Gunakan replace koma ke titik jika user ngetik pake koma, lalu buat BigDecimal
        teksJumlah = teksJumlah.replace(",", ".");
        java.math.BigDecimal jumlahInput = new java.math.BigDecimal(teksJumlah);

        // 3. Cek validasi menggunakan .compareTo()
        if (jumlahInput.compareTo(tagihanDipilih.getSisa()) > 0) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Jumlah bayar (" + jumlahInput + ") melebihi sisa tagihan (" + tagihanDipilih.getSisa() + ")");
            return;
        }

        // 4. Panggil ViewModel
        keuanganVM.validasi(
            tagihanIdTerpilih,
            teksJumlah,
            String.valueOf(cmbMetode.getSelectedItem()),
            txtReferensi.getText()
        );

        // 5. Refresh tabel
        muatTagihan();
        muatRiwayatPembayaran();
        
        javax.swing.JOptionPane.showMessageDialog(this, "Pembayaran berhasil divalidasi!");
        
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal validasi: " + e.getMessage());
        e.printStackTrace();
    }
}

private void muatRiwayatPembayaran() {
    javax.swing.table.DefaultTableModel m = 
        (javax.swing.table.DefaultTableModel) tblRiwayatPembayaran30Terakhir.getModel();
    m.setRowCount(0);
    try {
        for (Object[] row : keuanganVM.riwayatPembayaran()) {
            m.addRow(row);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void siapkanTabelDosenWali() {
    tblDaftarMahasiswa2.setModel(new javax.swing.table.DefaultTableModel(
        new Object[][]{},
        new String[]{"Pilih", "NIM", "Nama", "Prodi", "Angkatan", "Dosen Wali"}) {
        @Override public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : Object.class;
        }
        @Override public boolean isCellEditable(int r, int c) {
            return c == 0;
        }
    });
    tblDaftarMahasiswa2.getColumnModel().getColumn(0).setMaxWidth(70);
}

private void muatComboWali() {
    try {
        listProdiWali = prodiVM.daftar();
        cmbProdi3.removeAllItems();
        cmbProdi3.addItem("Semua");
        for (model.Prodi p : listProdiWali) cmbProdi3.addItem(p.getNama());

        listDosenPilih = new java.util.ArrayList<>();
        for (model.Dosen d : dosenVM.daftar()) {
            if (d.isAktif()) listDosenPilih.add(d);
        }
        cmbDosenWali2.removeAllItems();
        cmbDosenWali2.addItem("-- pilih dosen --");
        cmbDosenWali2.addItem("(kosongkan dosen wali)");
        for (model.Dosen d : listDosenPilih) cmbDosenWali2.addItem(d.getNama());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data dosen wali.");
        e.printStackTrace();
    }
}

private void muatMahasiswaWali() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarMahasiswa2.getModel();
    t.setRowCount(0);
    try {
        int ip = cmbProdi3.getSelectedIndex();
        Integer prodiId = (ip > 0 && ip - 1 < listProdiWali.size()) ? listProdiWali.get(ip - 1).getId() : null;

        String angkatanTeks = txtAngkatan2.getText().trim();
        Integer angkatan = null;
        if (!angkatanTeks.isEmpty()) {
            try {
                angkatan = Integer.parseInt(angkatanTeks);
            } catch (NumberFormatException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Angkatan harus berupa angka, contoh 2025.");
                return;
            }
        }
        String status = String.valueOf(cmbStatusDosenWali.getSelectedItem());

        listMhsWali = new java.util.ArrayList<>();
        for (model.Mahasiswa m : mhsVM.daftar()) {
            if (prodiId != null && m.getProdiId() != prodiId) continue;
            if (angkatan != null && m.getAngkatan() != angkatan) continue;
            if (status.equals("Sudah ada") && m.getDosenWaliId() == null) continue;
            if (status.equals("Belum ada") && m.getDosenWaliId() != null) continue;
            listMhsWali.add(m);
        }
        for (model.Mahasiswa m : listMhsWali) {
            t.addRow(new Object[]{false, m.getNim(), m.getNama(), m.getNamaProdi(), m.getAngkatan(),
                m.getNamaDosenWali() == null ? "-" : m.getNamaDosenWali()});
        }
        lblPengisiFilter.setText(listMhsWali.size() + " mahasiswa");
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data mahasiswa.");
        e.printStackTrace();
    }
}

// klik header kolom "Pilih": jika semua sudah tercentang maka dilepas, selain itu dicentang semua
private void pilihSemuaMahasiswaWali() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarMahasiswa2.getModel();
    if (t.getRowCount() == 0) return;
    boolean semuaTercentang = true;
    for (int i = 0; i < t.getRowCount(); i++) {
        if (!Boolean.TRUE.equals(t.getValueAt(i, 0))) { semuaTercentang = false; break; }
    }
    for (int i = 0; i < t.getRowCount(); i++) t.setValueAt(!semuaTercentang, i, 0);
}

private void tetapkanDosenWali() {
    try {
        int ip = cmbDosenWali2.getSelectedIndex();
        if (ip <= 0) throw new IllegalArgumentException("Pilih dosen wali dulu.");
        Integer dosenId = ip == 1 ? null : listDosenPilih.get(ip - 2).getId();

        javax.swing.table.DefaultTableModel t =
            (javax.swing.table.DefaultTableModel) tblDaftarMahasiswa2.getModel();
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        for (int i = 0; i < t.getRowCount() && i < listMhsWali.size(); i++) {
            if (Boolean.TRUE.equals(t.getValueAt(i, 0))) ids.add(listMhsWali.get(i).getId());
        }
        mhsVM.tetapkanDosenWali(ids, dosenId);
        muatMahasiswaWali();
        muatMahasiswa();
        cmbDosenWali2.setSelectedIndex(0);
        javax.swing.JOptionPane.showMessageDialog(this, ids.size() + " mahasiswa berhasil diperbarui.");
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menetapkan dosen wali.");
        e.printStackTrace();
    }
}


private void muatFakultas() {
    javax.swing.table.DefaultTableModel m =
        (javax.swing.table.DefaultTableModel) tblDaftarFakultas.getModel();
    m.setRowCount(0);
    try {
        for (model.Fakultas f : fakultasVM.daftar()) {
            m.addRow(new Object[]{f.getId(), f.getNama()});
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data fakultas.");
        e.printStackTrace();
    }
    muatComboFakultas();
    muatProdi();
    muatComboProdiDosen();
    muatDosen();
    muatComboMahasiswa();
    muatMahasiswa();
}

private void siapkanTabPengaturanBiaya() {
    cmbProdi4.removeAllItems();
    cmbProdi4.addItem("Semua Prodi");

    tblDaftarAturanBiaya.getSelectionModel().addListSelectionListener(ev -> {
        if (ev.getValueIsAdjusting()) return;
        int r = tblDaftarAturanBiaya.getSelectedRow();
        if (r < 0 || r >= listBiaya.size()) { biayaIdTerpilih = null; return; }
        model.PengaturanBiaya b = listBiaya.get(r);
        biayaIdTerpilih = b.getId();
        txtAngkatanKosongSemua.setText(b.getAngkatan() == null ? "" : String.valueOf(b.getAngkatan()));
        txtBiayaRegistrasiUlang.setText(b.getBiayaRegUlang().toPlainString());
        txtBiayaPerSks.setText(b.getBiayaPerSks().toPlainString());

        // combo periode
        for (int i = 0; i < listPeriodeBiaya.size(); i++) {
            if (listPeriodeBiaya.get(i).getId() == b.getPeriodeId()) {
                cmbPeriode2.setSelectedIndex(i + 1);
                break;
            }
        }
        // combo prodi
        if (b.getProdiId() == null) {
            cmbProdi4.setSelectedIndex(0);
        } else {
            for (int i = 0; i < listProdiBiaya.size(); i++) {
                if (listProdiBiaya.get(i).getId() == b.getProdiId()) {
                    cmbProdi4.setSelectedIndex(i + 1);
                    break;
                }
            }
        }
    });

    // muat saat tab dibuka
    tabMenu.addChangeListener(ev -> {
        if (tabMenu.getSelectedComponent() == scrPengaturanBiaya) {
            muatComboPengaturanBiaya();
            muatTabelPengaturanBiaya();
        }
    });
}



private void siapkanTabRuang() {
    // Pasang listener tombol
    btnSimpan3.addActionListener(ev -> simpanRuang());
    btnHapus3.addActionListener(ev -> hapusRuang());

    // Pasang listener tabel (kalau baris diklik, isi form)
    tblDaftarRuang.getSelectionModel().addListSelectionListener(ev -> {
        if (ev.getValueIsAdjusting()) return;
        int r = tblDaftarRuang.getSelectedRow();
        if (r < 0 || r >= listRuangAdmin.size()) { ruangIdTerpilih = null; return; }
        model.Ruang ruang = listRuangAdmin.get(r);
        ruangIdTerpilih = ruang.getId();
        txtKode.setText(ruang.getKode());
        txtNama.setText(ruang.getNama());
        txtGedung.setText(ruang.getGedung() == null ? "" : ruang.getGedung());
        txtKapasitas.setText(String.valueOf(ruang.getKapasitas()));
    });

    // Muat data saat tab dibuka
    tabMaster.addChangeListener(ev -> {
        if (tabMaster.getSelectedComponent() == scrRuangKuliah) {
            muatRuang();
        }
    });
    
    // Muat sekali di awal
    muatRuang();
}

private void muatRuang() {
    javax.swing.table.DefaultTableModel t = 
        (javax.swing.table.DefaultTableModel) tblDaftarRuang.getModel();
    t.setRowCount(0);
    
    try {
        listRuangAdmin = ruangVM.daftar();
        for (model.Ruang r : listRuangAdmin) {
            t.addRow(new Object[]{
                r.getKode(),
                r.getNama(),
                r.getGedung() == null ? "-" : r.getGedung(),
                r.getKapasitas()
            });
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat daftar ruang.");
        e.printStackTrace();
    }
}

private void simpanRuang() {
    try {
        ruangVM.simpan(
            ruangIdTerpilih,
            txtKode.getText(),
            txtNama.getText(),
            txtGedung.getText(),
            txtKapasitas.getText()
        );
        muatRuang();
        bersihRuang();
        javax.swing.JOptionPane.showMessageDialog(this, "Data ruang berhasil disimpan.");
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan data ruang.");
        e.printStackTrace();
    }
}

private void hapusRuang() {
    if (ruangIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih baris di tabel dulu.");
        return;
    }
    int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
        "Hapus ruang ini?", "Konfirmasi", javax.swing.JOptionPane.YES_NO_OPTION);
    if (jawab != javax.swing.JOptionPane.YES_OPTION) return;
    
    try {
        ruangVM.hapus(ruangIdTerpilih);
        muatRuang();
        bersihRuang();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus data ruang.");
        e.printStackTrace();
    }
}

private void bersihRuang() {
    ruangIdTerpilih = null;
    txtKode.setText("");
    txtNama.setText("");
    txtGedung.setText("");
    txtKapasitas.setText("");
    tblDaftarRuang.clearSelection();
}

private void siapkanTabelBiaya() {
    tblDaftarAturanBiaya.setModel(new javax.swing.table.DefaultTableModel(
        new Object[][]{},
        new String[]{"ID", "Periode", "Prodi", "Angkatan", "Reg Ulang", "Per SKS"}) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    });
    tblDaftarAturanBiaya.getColumnModel().getColumn(0).setMinWidth(0);
    tblDaftarAturanBiaya.getColumnModel().getColumn(0).setMaxWidth(0);
    tblDaftarAturanBiaya.getColumnModel().getColumn(0).setWidth(0);
}

private void simpanPengaturanBiaya() {
    try {
        int ip = cmbPeriode2.getSelectedIndex();
        if (ip <= 0) throw new IllegalArgumentException("Pilih periode dulu.");
        Integer periodeId = listPeriodeBiaya.get(ip - 1).getId();

        int ipr = cmbProdi4.getSelectedIndex();
        Integer prodiId = ipr <= 0 ? null : listProdiBiaya.get(ipr - 1).getId();

        biayaVM.simpan(
            biayaIdTerpilih,
            periodeId,
            prodiId,
            txtAngkatanKosongSemua.getText(),
            txtBiayaRegistrasiUlang.getText(),
            txtBiayaPerSks.getText()
        );

        muatTabelPengaturanBiaya();
        bersihPengaturanBiaya();
        javax.swing.JOptionPane.showMessageDialog(this, "Data biaya berhasil disimpan.");
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan data biaya.");
        e.printStackTrace();
    }
}

private void hapusPengaturanBiaya() {
    if (biayaIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih baris di tabel dulu.");
        return;
    }
    int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
        "Hapus aturan biaya ini?", "Konfirmasi", javax.swing.JOptionPane.YES_NO_OPTION);
    if (jawab != javax.swing.JOptionPane.YES_OPTION) return;
    try {
        biayaVM.hapus(biayaIdTerpilih);
        muatTabelPengaturanBiaya();
        bersihPengaturanBiaya();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus data biaya.");
        e.printStackTrace();
    }
}

private void bersihPengaturanBiaya() {
    biayaIdTerpilih = null;
    cmbPeriode2.setSelectedIndex(0);
    cmbProdi4.setSelectedIndex(0);
    txtAngkatanKosongSemua.setText("");
    txtBiayaRegistrasiUlang.setText("");
    txtBiayaPerSks.setText("");
    tblDaftarAturanBiaya.clearSelection();
}



    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlHeader = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabMenu = new javax.swing.JTabbedPane();
        scrDashboard = new javax.swing.JScrollPane();
        pnlHalamandashboard = new javax.swing.JPanel();
        lblDashboard = new javax.swing.JLabel();
        pnlDashboardstatistik = new javax.swing.JPanel();
        pnlKartumahasiswa = new javax.swing.JPanel();
        lblMahasiswa = new javax.swing.JLabel();
        lblStatMahasiswa = new javax.swing.JLabel();
        pnlKartudosen = new javax.swing.JPanel();
        lblDosen = new javax.swing.JLabel();
        lblStatDosen = new javax.swing.JLabel();
        pnlKartukelasDibuka = new javax.swing.JPanel();
        lblKelasDibuka = new javax.swing.JLabel();
        lblStatKelasDibuka = new javax.swing.JLabel();
        pnlKartuperiodeAktif = new javax.swing.JPanel();
        lblPeriodeAktif = new javax.swing.JLabel();
        lblStatPeriodeAktif = new javax.swing.JLabel();
        lblBelumRegistrasiUlang = new javax.swing.JLabel();
        spBelumRegistrasiUlang = new javax.swing.JScrollPane();
        tblBelumRegistrasiUlang = new javax.swing.JTable();
        lblSudahRegUlangBelumRmk = new javax.swing.JLabel();
        spSudahRegUlangBelumRmk = new javax.swing.JScrollPane();
        tblSudahRegUlangBelumRmk = new javax.swing.JTable();
        lblKelasPenuh = new javax.swing.JLabel();
        spKelasPenuh = new javax.swing.JScrollPane();
        tblKelasPenuh = new javax.swing.JTable();
        scrMasterData = new javax.swing.JScrollPane();
        pnlHalamanmasterData = new javax.swing.JPanel();
        lblMasterData = new javax.swing.JLabel();
        tabMaster = new javax.swing.JTabbedPane();
        scrFakultas = new javax.swing.JScrollPane();
        pnlHalamanfakultas = new javax.swing.JPanel();
        pnlFakultasform = new javax.swing.JPanel();
        lblNamaFakultas = new javax.swing.JLabel();
        txtNamaFakultas = new javax.swing.JTextField();
        lblKosongFakultas = new javax.swing.JLabel();
        pnlAksiFakultas = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        lblDaftarFakultas = new javax.swing.JLabel();
        spDaftarFakultas = new javax.swing.JScrollPane();
        tblDaftarFakultas = new javax.swing.JTable();
        scrProgramStudi = new javax.swing.JScrollPane();
        pnlHalamanprogramStudi = new javax.swing.JPanel();
        pnlProgramStudiform = new javax.swing.JPanel();
        lblFakultas = new javax.swing.JLabel();
        cmbFakultas = new javax.swing.JComboBox<>();
        lblNamaProdi = new javax.swing.JLabel();
        txtNamaProdi = new javax.swing.JTextField();
        lblJenjang = new javax.swing.JLabel();
        cmbJenjang = new javax.swing.JComboBox<>();
        pnlAksiProgramStudi = new javax.swing.JPanel();
        btnSimpan2 = new javax.swing.JButton();
        btnHapus2 = new javax.swing.JButton();
        lblDaftarProdi = new javax.swing.JLabel();
        spDaftarProdi = new javax.swing.JScrollPane();
        tblDaftarProdi = new javax.swing.JTable();
        scrRuangKuliah = new javax.swing.JScrollPane();
        pnlHalamanruangKuliah = new javax.swing.JPanel();
        pnlRuangKuliahform = new javax.swing.JPanel();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblGedung = new javax.swing.JLabel();
        txtGedung = new javax.swing.JTextField();
        lblKapasitas = new javax.swing.JLabel();
        txtKapasitas = new javax.swing.JTextField();
        pnlAksiRuangKuliah = new javax.swing.JPanel();
        btnSimpan3 = new javax.swing.JButton();
        btnHapus3 = new javax.swing.JButton();
        lblDaftarRuang = new javax.swing.JLabel();
        spDaftarRuang = new javax.swing.JScrollPane();
        tblDaftarRuang = new javax.swing.JTable();
        scrKelolaUser = new javax.swing.JScrollPane();
        pnlHalamankelolaUser = new javax.swing.JPanel();
        lblKelolaUser = new javax.swing.JLabel();
        tabUser = new javax.swing.JTabbedPane();
        scrMahasiswa = new javax.swing.JScrollPane();
        pnlHalamanmahasiswa = new javax.swing.JPanel();
        pnlMahasiswaform = new javax.swing.JPanel();
        lblCari = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        lblKosongMahasiswa = new javax.swing.JLabel();
        lblKosongMahasiswa2 = new javax.swing.JLabel();
        pnlIdentitasAkun = new javax.swing.JPanel();
        pnlIdentitasAkunisi = new javax.swing.JPanel();
        lblIdentitasAkun = new javax.swing.JLabel();
        pnlIdentitasAkunform = new javax.swing.JPanel();
        lblNimJadiUsername = new javax.swing.JLabel();
        txtNimJadiUsername = new javax.swing.JTextField();
        lblNama2 = new javax.swing.JLabel();
        txtNama2 = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        lblAngkatan = new javax.swing.JLabel();
        txtAngkatan = new javax.swing.JTextField();
        lblPengisiIdentitasAkun = new javax.swing.JLabel();
        pnlDataAkademik = new javax.swing.JPanel();
        pnlDataAkademikisi = new javax.swing.JPanel();
        lblDataAkademik = new javax.swing.JLabel();
        pnlDataAkademikform = new javax.swing.JPanel();
        lblProdi = new javax.swing.JLabel();
        cmbProdi = new javax.swing.JComboBox<>();
        lblDosenWali = new javax.swing.JLabel();
        cmbDosenWali = new javax.swing.JComboBox<>();
        lblBatasAkhirStudiYyyyMmDd = new javax.swing.JLabel();
        txtBatasAkhirStudiYyyyMmDd = new javax.swing.JTextField();
        lblPengisiDataAkademik = new javax.swing.JLabel();
        pnlDataPribadiKontak = new javax.swing.JPanel();
        pnlDataPribadiKontakisi = new javax.swing.JPanel();
        lblDataPribadiKontak = new javax.swing.JLabel();
        pnlDataPribadiKontakform = new javax.swing.JPanel();
        lblTempatLahir = new javax.swing.JLabel();
        txtTempatLahir = new javax.swing.JTextField();
        lblTanggalLahirYyyyMmDd = new javax.swing.JLabel();
        txtTanggalLahirYyyyMmDd = new javax.swing.JTextField();
        lblNik = new javax.swing.JLabel();
        txtNik = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        spAlamat = new javax.swing.JScrollPane();
        txaAlamat = new javax.swing.JTextArea();
        lblPengisiDataPribadiKontak = new javax.swing.JLabel();
        pnlAksiMahasiswa = new javax.swing.JPanel();
        btnSimpan4 = new javax.swing.JButton();
        btnResetPassword = new javax.swing.JButton();
        btnNonaktifkan = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        lblDaftarMahasiswa = new javax.swing.JLabel();
        spDaftarMahasiswa = new javax.swing.JScrollPane();
        tblDaftarMahasiswa = new javax.swing.JTable();
        scrDosen = new javax.swing.JScrollPane();
        pnlHalamandosen = new javax.swing.JPanel();
        pnlDosenform = new javax.swing.JPanel();
        lblCariDosen = new javax.swing.JLabel();
        txtCariDosen = new javax.swing.JTextField();
        lblKosongDosen = new javax.swing.JLabel();
        lblKosongDosen2 = new javax.swing.JLabel();
        pnlIdentitasDosen = new javax.swing.JPanel();
        pnlIdentitasDosenisi = new javax.swing.JPanel();
        lblIdentitasAkun2 = new javax.swing.JLabel();
        pnlIdentitasDosenform = new javax.swing.JPanel();
        lblNidnJadiUsername = new javax.swing.JLabel();
        txtNidnJadiUsername = new javax.swing.JTextField();
        lblNamaDosen = new javax.swing.JLabel();
        txtNamaDosen = new javax.swing.JTextField();
        lblPasswordDosen = new javax.swing.JLabel();
        pwdPasswordDosen = new javax.swing.JPasswordField();
        lblProdiDosen = new javax.swing.JLabel();
        cmbProdiDosen = new javax.swing.JComboBox<>();
        lblPengisiIdentitasDosen = new javax.swing.JLabel();
        pnlKontakJabatan = new javax.swing.JPanel();
        pnlKontakJabatanisi = new javax.swing.JPanel();
        lblKontakJabatan = new javax.swing.JLabel();
        pnlKontakJabatanform = new javax.swing.JPanel();
        lblEmailDosen = new javax.swing.JLabel();
        txtEmailDosen = new javax.swing.JTextField();
        lblNoHpDosen = new javax.swing.JLabel();
        txtNoHpDosen = new javax.swing.JTextField();
        lblJabatan = new javax.swing.JLabel();
        txtJabatan = new javax.swing.JTextField();
        lblPengisiKontakJabatan = new javax.swing.JLabel();
        pnlAksiDosen = new javax.swing.JPanel();
        btnSimpanDosen = new javax.swing.JButton();
        btnResetPasswordDosen = new javax.swing.JButton();
        btnNonaktifkanDosen = new javax.swing.JButton();
        lblDaftarDosen = new javax.swing.JLabel();
        spDaftarDosen = new javax.swing.JScrollPane();
        tblDaftarDosen = new javax.swing.JTable();
        scrMatakuliah = new javax.swing.JScrollPane();
        pnlHalamanmatakuliah = new javax.swing.JPanel();
        lblMatakuliah = new javax.swing.JLabel();
        pnlInformasiMatakuliah = new javax.swing.JPanel();
        pnlInformasiMatakuliahisi = new javax.swing.JPanel();
        lblInformasiMatakuliah = new javax.swing.JLabel();
        pnlInformasiMatakuliahform = new javax.swing.JPanel();
        lblProdi2 = new javax.swing.JLabel();
        cmbProdi2 = new javax.swing.JComboBox<>();
        lblKodeMk = new javax.swing.JLabel();
        txtKodeMk = new javax.swing.JTextField();
        lblNamaMatakuliah = new javax.swing.JLabel();
        txtNamaMatakuliah = new javax.swing.JTextField();
        lblSks = new javax.swing.JLabel();
        txtSks = new javax.swing.JTextField();
        lblSemesterKurikulum = new javax.swing.JLabel();
        txtSemesterKurikulum = new javax.swing.JTextField();
        lblPrasyarat = new javax.swing.JLabel();
        cmbPrasyarat = new javax.swing.JComboBox<>();
        lblStatus = new javax.swing.JLabel();
        chkStatus = new javax.swing.JCheckBox();
        lblPengisiInformasiMatakuliah = new javax.swing.JLabel();
        pnlAksiMatakuliah = new javax.swing.JPanel();
        btnSimpan5 = new javax.swing.JButton();
        btnHapus4 = new javax.swing.JButton();
        btnBersihkan2 = new javax.swing.JButton();
        lblDaftarMatakuliah = new javax.swing.JLabel();
        spDaftarMatakuliah = new javax.swing.JScrollPane();
        tblDaftarMatakuliah = new javax.swing.JTable();
        scrKelasDibuka = new javax.swing.JScrollPane();
        pnlHalamankelasDibuka = new javax.swing.JPanel();
        lblKelasDibuka2 = new javax.swing.JLabel();
        pnlKelasDibukaform = new javax.swing.JPanel();
        lblFilterPeriode = new javax.swing.JLabel();
        cmbFilterPeriode = new javax.swing.JComboBox<>();
        lblKosongKelasDibuka = new javax.swing.JLabel();
        lblKosongKelasDibuka2 = new javax.swing.JLabel();
        pnlKelasDibukakolom = new javax.swing.JPanel();
        pnlKelasDibukakol1 = new javax.swing.JPanel();
        pnlIdentitasKelas = new javax.swing.JPanel();
        pnlIdentitasKelasisi = new javax.swing.JPanel();
        lblIdentitasKelas = new javax.swing.JLabel();
        pnlIdentitasKelasform = new javax.swing.JPanel();
        lblPeriode = new javax.swing.JLabel();
        cmbPeriode = new javax.swing.JComboBox<>();
        lblMatakuliah2 = new javax.swing.JLabel();
        cmbMatakuliah = new javax.swing.JComboBox<>();
        lblNamaKelas = new javax.swing.JLabel();
        txtNamaKelas = new javax.swing.JTextField();
        lblPengisiIdentitasKelas = new javax.swing.JLabel();
        lblPengisiKelasDibuka1 = new javax.swing.JLabel();
        pnlKelasDibukakol2 = new javax.swing.JPanel();
        pnlDosenRuang = new javax.swing.JPanel();
        pnlDosenRuangisi = new javax.swing.JPanel();
        lblDosenRuang = new javax.swing.JLabel();
        pnlDosenRuangform = new javax.swing.JPanel();
        lblDosenPengampu = new javax.swing.JLabel();
        cmbDosenPengampu = new javax.swing.JComboBox<>();
        lblRuang = new javax.swing.JLabel();
        cmbRuang = new javax.swing.JComboBox<>();
        lblPengisiDosenRuang = new javax.swing.JLabel();
        lblPengisiKelasDibuka2 = new javax.swing.JLabel();
        pnlKelasDibukakol3 = new javax.swing.JPanel();
        pnlJadwalKapasitas = new javax.swing.JPanel();
        pnlJadwalKapasitasisi = new javax.swing.JPanel();
        lblJadwalKapasitas = new javax.swing.JLabel();
        pnlJadwalKapasitasform = new javax.swing.JPanel();
        lblHari = new javax.swing.JLabel();
        cmbHari = new javax.swing.JComboBox<>();
        lblJamMulaiHhMm = new javax.swing.JLabel();
        txtJamMulaiHhMm = new javax.swing.JTextField();
        lblJamSelesaiHhMm = new javax.swing.JLabel();
        txtJamSelesaiHhMm = new javax.swing.JTextField();
        lblKapasitas2 = new javax.swing.JLabel();
        txtKapasitas2 = new javax.swing.JTextField();
        lblPengisiJadwalKapasitas = new javax.swing.JLabel();
        lblPengisiKelasDibuka3 = new javax.swing.JLabel();
        pnlAksiKelasDibuka = new javax.swing.JPanel();
        btnSimpanKelas = new javax.swing.JButton();
        btnHapus5 = new javax.swing.JButton();
        lblDaftarKelas = new javax.swing.JLabel();
        spDaftarKelas = new javax.swing.JScrollPane();
        tblDaftarKelas = new javax.swing.JTable();
        scrPeriodeAkademik = new javax.swing.JScrollPane();
        pnlHalamanperiodeAkademik = new javax.swing.JPanel();
        lblPeriodeAkademik = new javax.swing.JLabel();
        pnlPeriodeAkademikkolom = new javax.swing.JPanel();
        pnlPeriodeAkademikkol1 = new javax.swing.JPanel();
        pnlIdentitasPeriode = new javax.swing.JPanel();
        pnlIdentitasPeriodeisi = new javax.swing.JPanel();
        lblIdentitasPeriode = new javax.swing.JLabel();
        pnlIdentitasPeriodeform = new javax.swing.JPanel();
        lblTahunAjaran20262027 = new javax.swing.JLabel();
        txtTahunAjaran20262027 = new javax.swing.JTextField();
        lblSemester = new javax.swing.JLabel();
        cmbSemester = new javax.swing.JComboBox<>();
        lblPengisiIdentitasPeriode = new javax.swing.JLabel();
        lblPengisiPeriodeAkademik1 = new javax.swing.JLabel();
        pnlPeriodeAkademikkol2 = new javax.swing.JPanel();
        pnlJadwalRegistrasiUlang = new javax.swing.JPanel();
        pnlJadwalRegistrasiUlangisi = new javax.swing.JPanel();
        lblJadwalRegistrasiUlang = new javax.swing.JLabel();
        pnlJadwalRegistrasiUlangform = new javax.swing.JPanel();
        lblBukaRegistrasiUlang = new javax.swing.JLabel();
        txtBukaRegistrasiUlang = new javax.swing.JTextField();
        lblTutupRegistrasiUlang = new javax.swing.JLabel();
        txtTutupRegistrasiUlang = new javax.swing.JTextField();
        lblPengisiJadwalRegistrasiUlang = new javax.swing.JLabel();
        lblPengisiPeriodeAkademik2 = new javax.swing.JLabel();
        pnlPeriodeAkademikkol3 = new javax.swing.JPanel();
        pnlJadwalRmk = new javax.swing.JPanel();
        pnlJadwalRmkisi = new javax.swing.JPanel();
        lblJadwalRmk = new javax.swing.JLabel();
        pnlJadwalRmkform = new javax.swing.JPanel();
        lblBukaRmk = new javax.swing.JLabel();
        txtBukaRmk = new javax.swing.JTextField();
        lblTutupRmk = new javax.swing.JLabel();
        txtTutupRmk = new javax.swing.JTextField();
        lblPengisiJadwalRmk = new javax.swing.JLabel();
        lblPengisiPeriodeAkademik3 = new javax.swing.JLabel();
        pnlPeriodeAkademikkol4 = new javax.swing.JPanel();
        pnlJadwalAdjustment = new javax.swing.JPanel();
        pnlJadwalAdjustmentisi = new javax.swing.JPanel();
        lblJadwalAdjustment = new javax.swing.JLabel();
        pnlJadwalAdjustmentform = new javax.swing.JPanel();
        lblBukaAdjustment = new javax.swing.JLabel();
        txtBukaAdjustment = new javax.swing.JTextField();
        lblTutupAdjustment = new javax.swing.JLabel();
        txtTutupAdjustment = new javax.swing.JTextField();
        lblPengisiJadwalAdjustment = new javax.swing.JLabel();
        lblPengisiPeriodeAkademik4 = new javax.swing.JLabel();
        lblFormatTanggalYyyyMmDd = new javax.swing.JLabel();
        pnlAksiPeriodeAkademik = new javax.swing.JPanel();
        btnSimpanPeriode = new javax.swing.JButton();
        btnAktifkan = new javax.swing.JButton();
        btnHapus6 = new javax.swing.JButton();
        lblDaftarPeriode = new javax.swing.JLabel();
        spDaftarPeriode = new javax.swing.JScrollPane();
        tblDaftarPeriode = new javax.swing.JTable();
        scrDosenWali = new javax.swing.JScrollPane();
        pnlHalamandosenWali = new javax.swing.JPanel();
        lblDosenWali2 = new javax.swing.JLabel();
        pnlFilter = new javax.swing.JPanel();
        pnlFilterisi = new javax.swing.JPanel();
        pnlFilterform = new javax.swing.JPanel();
        lblProdi3 = new javax.swing.JLabel();
        cmbProdi3 = new javax.swing.JComboBox<>();
        lblAngkatan2 = new javax.swing.JLabel();
        txtAngkatan2 = new javax.swing.JTextField();
        lblStatusDosenWali = new javax.swing.JLabel();
        cmbStatusDosenWali = new javax.swing.JComboBox<>();
        pnlAksiFilter = new javax.swing.JPanel();
        btnTerapkanFilter = new javax.swing.JButton();
        lblPengisiFilter = new javax.swing.JLabel();
        lblTetapkanDosenWaliUntukMahasi = new javax.swing.JLabel();
        pnlDosenWaliform = new javax.swing.JPanel();
        lblDosenWali3 = new javax.swing.JLabel();
        cmbDosenWali2 = new javax.swing.JComboBox<>();
        lblKosongDosenWali = new javax.swing.JLabel();
        lblKosongDosenWali2 = new javax.swing.JLabel();
        pnlAksiDosenWali = new javax.swing.JPanel();
        btnTetapkanDosenWali = new javax.swing.JButton();
        lblDaftarMahasiswa2 = new javax.swing.JLabel();
        spDaftarMahasiswa2 = new javax.swing.JScrollPane();
        tblDaftarMahasiswa2 = new javax.swing.JTable();
        scrPengaturanBiaya = new javax.swing.JScrollPane();
        pnlHalamanpengaturanBiaya = new javax.swing.JPanel();
        lblPengaturanBiaya = new javax.swing.JLabel();
        pnlAturanBiaya = new javax.swing.JPanel();
        pnlAturanBiayaisi = new javax.swing.JPanel();
        pnlAturanBiayaform = new javax.swing.JPanel();
        lblPeriode2 = new javax.swing.JLabel();
        cmbPeriode2 = new javax.swing.JComboBox<>();
        lblProdi4 = new javax.swing.JLabel();
        cmbProdi4 = new javax.swing.JComboBox<>();
        lblAngkatanKosongSemua = new javax.swing.JLabel();
        txtAngkatanKosongSemua = new javax.swing.JTextField();
        lblBiayaRegistrasiUlang = new javax.swing.JLabel();
        txtBiayaRegistrasiUlang = new javax.swing.JTextField();
        lblBiayaPerSks = new javax.swing.JLabel();
        txtBiayaPerSks = new javax.swing.JTextField();
        lblPengisiAturanBiaya = new javax.swing.JLabel();
        pnlAksiPengaturanBiaya = new javax.swing.JPanel();
        btnSimpan6 = new javax.swing.JButton();
        btnHapus7 = new javax.swing.JButton();
        lblDaftarAturanBiaya = new javax.swing.JLabel();
        spDaftarAturanBiaya = new javax.swing.JScrollPane();
        tblDaftarAturanBiaya = new javax.swing.JTable();
        scrKeuangan = new javax.swing.JScrollPane();
        pnlHalamankeuangan = new javax.swing.JPanel();
        lblKeuangan = new javax.swing.JLabel();
        pnlFilter2 = new javax.swing.JPanel();
        pnlFilterisi2 = new javax.swing.JPanel();
        pnlFilterform2 = new javax.swing.JPanel();
        lblStatus2 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblPeriode3 = new javax.swing.JLabel();
        cmbPeriode3 = new javax.swing.JComboBox<>();
        lblCariMahasiswa = new javax.swing.JLabel();
        txtCariMahasiswa = new javax.swing.JTextField();
        pnlAksiFilter2 = new javax.swing.JPanel();
        btnFilter = new javax.swing.JButton();
        lblPengisiFilter2 = new javax.swing.JLabel();
        lblDaftarTagihan = new javax.swing.JLabel();
        spDaftarTagihan = new javax.swing.JScrollPane();
        tblDaftarTagihan = new javax.swing.JTable();
        pnlValidasiPembayaran = new javax.swing.JPanel();
        pnlValidasiPembayaranisi = new javax.swing.JPanel();
        lblValidasiPembayaran = new javax.swing.JLabel();
        pnlValidasiPembayaranform = new javax.swing.JPanel();
        lblTagihanDipilih = new javax.swing.JLabel();
        lblValTagihanDipilih = new javax.swing.JLabel();
        lblJumlahBayar = new javax.swing.JLabel();
        txtJumlahBayar = new javax.swing.JTextField();
        lblMetode = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox<>();
        lblReferensi = new javax.swing.JLabel();
        txtReferensi = new javax.swing.JTextField();
        pnlAksiValidasiPembayaran = new javax.swing.JPanel();
        btnValidasi = new javax.swing.JButton();
        lblPengisiValidasiPembayaran = new javax.swing.JLabel();
        lblRiwayatPembayaran30Terakhir = new javax.swing.JLabel();
        spRiwayatPembayaran30Terakhir = new javax.swing.JScrollPane();
        tblRiwayatPembayaran30Terakhir = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIAKAD - Admin");
        setMinimumSize(new java.awt.Dimension(1024, 640));

        pnlHeader.setBackground(new java.awt.Color(220, 229, 242));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 28, 12, 28));
        pnlHeader.setPreferredSize(new java.awt.Dimension(100, 72));
        pnlHeader.setLayout(new java.awt.GridBagLayout());

        lblLogo.setText("SIAKAD");
        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlHeader.add(lblLogo, gridBagConstraints);

        lblRole.setText("Sistem Informasi Akademik — Admin");
        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblRole.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlHeader.add(lblRole, gridBagConstraints);

        lblUser.setText("Administrator");
        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUser.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlHeader.add(lblUser, gridBagConstraints);

        btnLogout.setBackground(new java.awt.Color(248, 215, 218));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(155, 28, 28));
        btnLogout.setText("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new java.awt.Dimension(110, 36));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        pnlHeader.add(btnLogout, gridBagConstraints);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        tabMenu.setBackground(new java.awt.Color(255, 255, 255));
        tabMenu.setTabPlacement(javax.swing.JTabbedPane.LEFT);
        tabMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        scrDashboard.setBorder(null);

        pnlHalamandashboard.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamandashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamandashboard.setLayout(new java.awt.GridBagLayout());

        lblDashboard.setText("Dashboard");
        lblDashboard.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblDashboard.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamandashboard.add(lblDashboard, gridBagConstraints);

        pnlDashboardstatistik.setOpaque(false);
        pnlDashboardstatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartumahasiswa.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartumahasiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartumahasiswa.setLayout(new java.awt.GridBagLayout());

        lblMahasiswa.setText("Mahasiswa");
        lblMahasiswa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMahasiswa.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartumahasiswa.add(lblMahasiswa, gridBagConstraints);

        lblStatMahasiswa.setText("0");
        lblStatMahasiswa.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatMahasiswa.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartumahasiswa.add(lblStatMahasiswa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartumahasiswa, gridBagConstraints);

        pnlKartudosen.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartudosen.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartudosen.setLayout(new java.awt.GridBagLayout());

        lblDosen.setText("Dosen");
        lblDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartudosen.add(lblDosen, gridBagConstraints);

        lblStatDosen.setText("0");
        lblStatDosen.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatDosen.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartudosen.add(lblStatDosen, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartudosen, gridBagConstraints);

        pnlKartukelasDibuka.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartukelasDibuka.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartukelasDibuka.setLayout(new java.awt.GridBagLayout());

        lblKelasDibuka.setText("Kelas Dibuka");
        lblKelasDibuka.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKelasDibuka.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartukelasDibuka.add(lblKelasDibuka, gridBagConstraints);

        lblStatKelasDibuka.setText("0");
        lblStatKelasDibuka.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatKelasDibuka.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartukelasDibuka.add(lblStatKelasDibuka, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartukelasDibuka, gridBagConstraints);

        pnlKartuperiodeAktif.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuperiodeAktif.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuperiodeAktif.setLayout(new java.awt.GridBagLayout());

        lblPeriodeAktif.setText("Periode Aktif");
        lblPeriodeAktif.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriodeAktif.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuperiodeAktif.add(lblPeriodeAktif, gridBagConstraints);

        lblStatPeriodeAktif.setText("-");
        lblStatPeriodeAktif.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatPeriodeAktif.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuperiodeAktif.add(lblStatPeriodeAktif, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlDashboardstatistik.add(pnlKartuperiodeAktif, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamandashboard.add(pnlDashboardstatistik, gridBagConstraints);

        lblBelumRegistrasiUlang.setText("Belum Registrasi Ulang");
        lblBelumRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblBelumRegistrasiUlang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandashboard.add(lblBelumRegistrasiUlang, gridBagConstraints);

        spBelumRegistrasiUlang.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spBelumRegistrasiUlang.setPreferredSize(new java.awt.Dimension(100, 150));

        tblBelumRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblBelumRegistrasiUlang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Prodi", "Angkatan"
            }
        ));
        tblBelumRegistrasiUlang.setRowHeight(30);
        tblBelumRegistrasiUlang.setGridColor(new java.awt.Color(220, 229, 242));
        tblBelumRegistrasiUlang.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblBelumRegistrasiUlang.setFillsViewportHeight(true);
        spBelumRegistrasiUlang.setViewportView(tblBelumRegistrasiUlang);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandashboard.add(spBelumRegistrasiUlang, gridBagConstraints);

        lblSudahRegUlangBelumRmk.setText("Sudah Reg Ulang, Belum RMK");
        lblSudahRegUlangBelumRmk.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSudahRegUlangBelumRmk.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandashboard.add(lblSudahRegUlangBelumRmk, gridBagConstraints);

        spSudahRegUlangBelumRmk.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spSudahRegUlangBelumRmk.setPreferredSize(new java.awt.Dimension(100, 150));

        tblSudahRegUlangBelumRmk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblSudahRegUlangBelumRmk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Prodi", "Angkatan"
            }
        ));
        tblSudahRegUlangBelumRmk.setRowHeight(30);
        tblSudahRegUlangBelumRmk.setGridColor(new java.awt.Color(220, 229, 242));
        tblSudahRegUlangBelumRmk.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblSudahRegUlangBelumRmk.setFillsViewportHeight(true);
        spSudahRegUlangBelumRmk.setViewportView(tblSudahRegUlangBelumRmk);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandashboard.add(spSudahRegUlangBelumRmk, gridBagConstraints);

        lblKelasPenuh.setText("Kelas Penuh");
        lblKelasPenuh.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblKelasPenuh.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandashboard.add(lblKelasPenuh, gridBagConstraints);

        spKelasPenuh.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spKelasPenuh.setPreferredSize(new java.awt.Dimension(100, 150));

        tblKelasPenuh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKelasPenuh.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Matakuliah", "Kelas", "Dosen", "Ruang", "Terisi"
            }
        ));
        tblKelasPenuh.setRowHeight(30);
        tblKelasPenuh.setGridColor(new java.awt.Color(220, 229, 242));
        tblKelasPenuh.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblKelasPenuh.setFillsViewportHeight(true);
        spKelasPenuh.setViewportView(tblKelasPenuh);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.5;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandashboard.add(spKelasPenuh, gridBagConstraints);

        scrDashboard.setViewportView(pnlHalamandashboard);

        tabMenu.addTab("Dashboard", scrDashboard);

        scrMasterData.setBorder(null);

        pnlHalamanmasterData.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanmasterData.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanmasterData.setLayout(new java.awt.GridBagLayout());

        lblMasterData.setText("Master Data");
        lblMasterData.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblMasterData.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanmasterData.add(lblMasterData, gridBagConstraints);

        tabMaster.setBackground(new java.awt.Color(255, 255, 255));
        tabMaster.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        scrFakultas.setBorder(null);

        pnlHalamanfakultas.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanfakultas.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlHalamanfakultas.setLayout(new java.awt.GridBagLayout());

        pnlFakultasform.setOpaque(false);
        pnlFakultasform.setLayout(new java.awt.GridBagLayout());

        lblNamaFakultas.setText("Nama Fakultas");
        lblNamaFakultas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaFakultas.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlFakultasform.add(lblNamaFakultas, gridBagConstraints);

        txtNamaFakultas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNamaFakultas.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlFakultasform.add(txtNamaFakultas, gridBagConstraints);

        lblKosongFakultas.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlFakultasform.add(lblKosongFakultas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanfakultas.add(pnlFakultasform, gridBagConstraints);

        pnlAksiFakultas.setOpaque(false);
        pnlAksiFakultas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setFocusPainted(false);
        btnSimpan.setPreferredSize(new java.awt.Dimension(110, 36));
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });
        pnlAksiFakultas.add(btnSimpan);

        btnHapus.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus.setText("Hapus");
        btnHapus.setFocusPainted(false);
        btnHapus.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        pnlAksiFakultas.add(btnHapus);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanfakultas.add(pnlAksiFakultas, gridBagConstraints);

        lblDaftarFakultas.setText("Daftar Fakultas");
        lblDaftarFakultas.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarFakultas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanfakultas.add(lblDaftarFakultas, gridBagConstraints);

        spDaftarFakultas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarFakultas.setPreferredSize(new java.awt.Dimension(100, 300));

        tblDaftarFakultas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarFakultas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Fakultas"
            }
        ));
        tblDaftarFakultas.setRowHeight(30);
        tblDaftarFakultas.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarFakultas.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarFakultas.setFillsViewportHeight(true);
        spDaftarFakultas.setViewportView(tblDaftarFakultas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanfakultas.add(spDaftarFakultas, gridBagConstraints);

        scrFakultas.setViewportView(pnlHalamanfakultas);

        tabMaster.addTab("Fakultas", scrFakultas);

        scrProgramStudi.setBorder(null);

        pnlHalamanprogramStudi.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanprogramStudi.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlHalamanprogramStudi.setLayout(new java.awt.GridBagLayout());

        pnlProgramStudiform.setOpaque(false);
        pnlProgramStudiform.setLayout(new java.awt.GridBagLayout());

        lblFakultas.setText("Fakultas");
        lblFakultas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFakultas.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProgramStudiform.add(lblFakultas, gridBagConstraints);

        cmbFakultas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbFakultas.setBackground(new java.awt.Color(255, 255, 255));
        cmbFakultas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbFakultas.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProgramStudiform.add(cmbFakultas, gridBagConstraints);

        lblNamaProdi.setText("Nama Prodi");
        lblNamaProdi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaProdi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProgramStudiform.add(lblNamaProdi, gridBagConstraints);

        txtNamaProdi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNamaProdi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProgramStudiform.add(txtNamaProdi, gridBagConstraints);

        lblJenjang.setText("Jenjang");
        lblJenjang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJenjang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlProgramStudiform.add(lblJenjang, gridBagConstraints);

        cmbJenjang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbJenjang.setBackground(new java.awt.Color(255, 255, 255));
        cmbJenjang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "D3", "S1", "S2", "S3" }));
        cmbJenjang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProgramStudiform.add(cmbJenjang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanprogramStudi.add(pnlProgramStudiform, gridBagConstraints);

        pnlAksiProgramStudi.setOpaque(false);
        pnlAksiProgramStudi.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan2.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan2.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan2.setText("Simpan");
        btnSimpan2.setFocusPainted(false);
        btnSimpan2.setPreferredSize(new java.awt.Dimension(110, 36));
        btnSimpan2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpan2ActionPerformed(evt);
            }
        });
        pnlAksiProgramStudi.add(btnSimpan2);

        btnHapus2.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus2.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus2.setText("Hapus");
        btnHapus2.setFocusPainted(false);
        btnHapus2.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapus2ActionPerformed(evt);
            }
        });
        pnlAksiProgramStudi.add(btnHapus2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanprogramStudi.add(pnlAksiProgramStudi, gridBagConstraints);

        lblDaftarProdi.setText("Daftar Prodi");
        lblDaftarProdi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarProdi.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanprogramStudi.add(lblDaftarProdi, gridBagConstraints);

        spDaftarProdi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarProdi.setPreferredSize(new java.awt.Dimension(100, 300));

        tblDaftarProdi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarProdi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Fakultas", "Prodi", "Jenjang"
            }
        ));
        tblDaftarProdi.setRowHeight(30);
        tblDaftarProdi.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarProdi.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarProdi.setFillsViewportHeight(true);
        spDaftarProdi.setViewportView(tblDaftarProdi);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanprogramStudi.add(spDaftarProdi, gridBagConstraints);

        scrProgramStudi.setViewportView(pnlHalamanprogramStudi);

        tabMaster.addTab("Program Studi", scrProgramStudi);

        scrRuangKuliah.setBorder(null);

        pnlHalamanruangKuliah.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanruangKuliah.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlHalamanruangKuliah.setLayout(new java.awt.GridBagLayout());

        pnlRuangKuliahform.setOpaque(false);
        pnlRuangKuliahform.setLayout(new java.awt.GridBagLayout());

        lblKode.setText("Kode");
        lblKode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKode.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRuangKuliahform.add(lblKode, gridBagConstraints);

        txtKode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtKode.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRuangKuliahform.add(txtKode, gridBagConstraints);

        lblNama.setText("Nama");
        lblNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNama.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRuangKuliahform.add(lblNama, gridBagConstraints);

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNama.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRuangKuliahform.add(txtNama, gridBagConstraints);

        lblGedung.setText("Gedung");
        lblGedung.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblGedung.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRuangKuliahform.add(lblGedung, gridBagConstraints);

        txtGedung.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtGedung.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRuangKuliahform.add(txtGedung, gridBagConstraints);

        lblKapasitas.setText("Kapasitas");
        lblKapasitas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKapasitas.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlRuangKuliahform.add(lblKapasitas, gridBagConstraints);

        txtKapasitas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtKapasitas.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlRuangKuliahform.add(txtKapasitas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanruangKuliah.add(pnlRuangKuliahform, gridBagConstraints);

        pnlAksiRuangKuliah.setOpaque(false);
        pnlAksiRuangKuliah.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan3.setText("Simpan");
        btnSimpan3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan3.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan3.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan3.setFocusPainted(false);
        btnSimpan3.setPreferredSize(new java.awt.Dimension(110, 36));
        pnlAksiRuangKuliah.add(btnSimpan3);

        btnHapus3.setText("Hapus");
        btnHapus3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus3.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus3.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus3.setFocusPainted(false);
        btnHapus3.setPreferredSize(new java.awt.Dimension(110, 36));
        pnlAksiRuangKuliah.add(btnHapus3);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanruangKuliah.add(pnlAksiRuangKuliah, gridBagConstraints);

        lblDaftarRuang.setText("Daftar Ruang");
        lblDaftarRuang.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarRuang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanruangKuliah.add(lblDaftarRuang, gridBagConstraints);

        spDaftarRuang.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarRuang.setPreferredSize(new java.awt.Dimension(100, 300));

        tblDaftarRuang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarRuang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama", "Gedung", "Kapasitas"
            }
        ));
        tblDaftarRuang.setRowHeight(30);
        tblDaftarRuang.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarRuang.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarRuang.setFillsViewportHeight(true);
        spDaftarRuang.setViewportView(tblDaftarRuang);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanruangKuliah.add(spDaftarRuang, gridBagConstraints);

        scrRuangKuliah.setViewportView(pnlHalamanruangKuliah);

        tabMaster.addTab("Ruang Kuliah", scrRuangKuliah);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 10.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanmasterData.add(tabMaster, gridBagConstraints);

        scrMasterData.setViewportView(pnlHalamanmasterData);

        tabMenu.addTab("Master Data", scrMasterData);

        scrKelolaUser.setBorder(null);

        pnlHalamankelolaUser.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamankelolaUser.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamankelolaUser.setLayout(new java.awt.GridBagLayout());

        lblKelolaUser.setText("Kelola User");
        lblKelolaUser.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKelolaUser.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankelolaUser.add(lblKelolaUser, gridBagConstraints);

        tabUser.setBackground(new java.awt.Color(255, 255, 255));
        tabUser.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        scrMahasiswa.setBorder(null);

        pnlHalamanmahasiswa.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanmahasiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlHalamanmahasiswa.setLayout(new java.awt.GridBagLayout());

        pnlMahasiswaform.setOpaque(false);
        pnlMahasiswaform.setLayout(new java.awt.GridBagLayout());

        lblCari.setText("Cari");
        lblCari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCari.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlMahasiswaform.add(lblCari, gridBagConstraints);

        txtCari.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCari.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlMahasiswaform.add(txtCari, gridBagConstraints);

        lblKosongMahasiswa.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlMahasiswaform.add(lblKosongMahasiswa, gridBagConstraints);

        lblKosongMahasiswa2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlMahasiswaform.add(lblKosongMahasiswa2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanmahasiswa.add(pnlMahasiswaform, gridBagConstraints);

        pnlIdentitasAkun.setBackground(new java.awt.Color(244, 247, 252));
        pnlIdentitasAkun.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlIdentitasAkun.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasAkunisi.setOpaque(false);
        pnlIdentitasAkunisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlIdentitasAkunisi.setLayout(new java.awt.GridBagLayout());

        lblIdentitasAkun.setText("Identitas & Akun");
        lblIdentitasAkun.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblIdentitasAkun.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlIdentitasAkunisi.add(lblIdentitasAkun, gridBagConstraints);

        pnlIdentitasAkunform.setOpaque(false);
        pnlIdentitasAkunform.setLayout(new java.awt.GridBagLayout());

        lblNimJadiUsername.setText("NIM (jadi username)");
        lblNimJadiUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNimJadiUsername.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasAkunform.add(lblNimJadiUsername, gridBagConstraints);

        txtNimJadiUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNimJadiUsername.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasAkunform.add(txtNimJadiUsername, gridBagConstraints);

        lblNama2.setText("Nama");
        lblNama2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNama2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasAkunform.add(lblNama2, gridBagConstraints);

        txtNama2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNama2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasAkunform.add(txtNama2, gridBagConstraints);

        lblPassword.setText("Password");
        lblPassword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPassword.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasAkunform.add(lblPassword, gridBagConstraints);

        pwdPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pwdPassword.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasAkunform.add(pwdPassword, gridBagConstraints);

        lblAngkatan.setText("Angkatan");
        lblAngkatan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAngkatan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasAkunform.add(lblAngkatan, gridBagConstraints);

        txtAngkatan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAngkatan.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasAkunform.add(txtAngkatan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlIdentitasAkunisi.add(pnlIdentitasAkunform, gridBagConstraints);

        lblPengisiIdentitasAkun.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasAkunisi.add(lblPengisiIdentitasAkun, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasAkun.add(pnlIdentitasAkunisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanmahasiswa.add(pnlIdentitasAkun, gridBagConstraints);

        pnlDataAkademik.setBackground(new java.awt.Color(244, 247, 252));
        pnlDataAkademik.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlDataAkademik.setLayout(new java.awt.GridBagLayout());

        pnlDataAkademikisi.setOpaque(false);
        pnlDataAkademikisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlDataAkademikisi.setLayout(new java.awt.GridBagLayout());

        lblDataAkademik.setText("Data Akademik");
        lblDataAkademik.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblDataAkademik.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlDataAkademikisi.add(lblDataAkademik, gridBagConstraints);

        pnlDataAkademikform.setOpaque(false);
        pnlDataAkademikform.setLayout(new java.awt.GridBagLayout());

        lblProdi.setText("Prodi");
        lblProdi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataAkademikform.add(lblProdi, gridBagConstraints);

        cmbProdi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbProdi.setBackground(new java.awt.Color(255, 255, 255));
        cmbProdi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbProdi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataAkademikform.add(cmbProdi, gridBagConstraints);

        lblDosenWali.setText("Dosen Wali");
        lblDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosenWali.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataAkademikform.add(lblDosenWali, gridBagConstraints);

        cmbDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbDosenWali.setBackground(new java.awt.Color(255, 255, 255));
        cmbDosenWali.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- belum ditentukan --" }));
        cmbDosenWali.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataAkademikform.add(cmbDosenWali, gridBagConstraints);

        lblBatasAkhirStudiYyyyMmDd.setText("Batas Akhir Studi (yyyy-mm-dd)");
        lblBatasAkhirStudiYyyyMmDd.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBatasAkhirStudiYyyyMmDd.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDataAkademikform.add(lblBatasAkhirStudiYyyyMmDd, gridBagConstraints);

        txtBatasAkhirStudiYyyyMmDd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBatasAkhirStudiYyyyMmDd.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDataAkademikform.add(txtBatasAkhirStudiYyyyMmDd, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlDataAkademikisi.add(pnlDataAkademikform, gridBagConstraints);

        lblPengisiDataAkademik.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDataAkademikisi.add(lblPengisiDataAkademik, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDataAkademik.add(pnlDataAkademikisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanmahasiswa.add(pnlDataAkademik, gridBagConstraints);

        pnlDataPribadiKontak.setBackground(new java.awt.Color(244, 247, 252));
        pnlDataPribadiKontak.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlDataPribadiKontak.setLayout(new java.awt.GridBagLayout());

        pnlDataPribadiKontakisi.setOpaque(false);
        pnlDataPribadiKontakisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlDataPribadiKontakisi.setLayout(new java.awt.GridBagLayout());

        lblDataPribadiKontak.setText("Data Pribadi & Kontak");
        lblDataPribadiKontak.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblDataPribadiKontak.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlDataPribadiKontakisi.add(lblDataPribadiKontak, gridBagConstraints);

        pnlDataPribadiKontakform.setOpaque(false);
        pnlDataPribadiKontakform.setLayout(new java.awt.GridBagLayout());

        lblTempatLahir.setText("Tempat Lahir");
        lblTempatLahir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTempatLahir.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataPribadiKontakform.add(lblTempatLahir, gridBagConstraints);

        txtTempatLahir.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTempatLahir.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataPribadiKontakform.add(txtTempatLahir, gridBagConstraints);

        lblTanggalLahirYyyyMmDd.setText("Tanggal Lahir (yyyy-mm-dd)");
        lblTanggalLahirYyyyMmDd.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTanggalLahirYyyyMmDd.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataPribadiKontakform.add(lblTanggalLahirYyyyMmDd, gridBagConstraints);

        txtTanggalLahirYyyyMmDd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTanggalLahirYyyyMmDd.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataPribadiKontakform.add(txtTanggalLahirYyyyMmDd, gridBagConstraints);

        lblNik.setText("NIK");
        lblNik.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNik.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDataPribadiKontakform.add(lblNik, gridBagConstraints);

        txtNik.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNik.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDataPribadiKontakform.add(txtNik, gridBagConstraints);

        lblNoHp.setText("No HP");
        lblNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataPribadiKontakform.add(lblNoHp, gridBagConstraints);

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNoHp.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataPribadiKontakform.add(txtNoHp, gridBagConstraints);

        lblEmail.setText("Email");
        lblEmail.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDataPribadiKontakform.add(lblEmail, gridBagConstraints);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDataPribadiKontakform.add(txtEmail, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlDataPribadiKontakisi.add(pnlDataPribadiKontakform, gridBagConstraints);

        lblAlamat.setText("Alamat");
        lblAlamat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAlamat.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDataPribadiKontakisi.add(lblAlamat, gridBagConstraints);

        spAlamat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(122, 150, 199)));
        spAlamat.setPreferredSize(new java.awt.Dimension(100, 60));

        txaAlamat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaAlamat.setColumns(20);
        txaAlamat.setRows(3);
        txaAlamat.setLineWrap(true);
        txaAlamat.setWrapStyleWord(true);
        spAlamat.setViewportView(txaAlamat);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlDataPribadiKontakisi.add(spAlamat, gridBagConstraints);

        lblPengisiDataPribadiKontak.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDataPribadiKontakisi.add(lblPengisiDataPribadiKontak, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDataPribadiKontak.add(pnlDataPribadiKontakisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanmahasiswa.add(pnlDataPribadiKontak, gridBagConstraints);

        pnlAksiMahasiswa.setOpaque(false);
        pnlAksiMahasiswa.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan4.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan4.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan4.setText("Simpan");
        btnSimpan4.setFocusPainted(false);
        btnSimpan4.setPreferredSize(new java.awt.Dimension(110, 36));
        btnSimpan4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpan4ActionPerformed(evt);
            }
        });
        pnlAksiMahasiswa.add(btnSimpan4);

        btnResetPassword.setBackground(new java.awt.Color(220, 229, 242));
        btnResetPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnResetPassword.setForeground(new java.awt.Color(15, 32, 65));
        btnResetPassword.setText("Reset Password");
        btnResetPassword.setFocusPainted(false);
        btnResetPassword.setPreferredSize(new java.awt.Dimension(162, 36));
        btnResetPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPasswordActionPerformed(evt);
            }
        });
        pnlAksiMahasiswa.add(btnResetPassword);

        btnNonaktifkan.setBackground(new java.awt.Color(248, 215, 218));
        btnNonaktifkan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnNonaktifkan.setForeground(new java.awt.Color(155, 28, 28));
        btnNonaktifkan.setText("Nonaktifkan");
        btnNonaktifkan.setFocusPainted(false);
        btnNonaktifkan.setPreferredSize(new java.awt.Dimension(135, 36));
        btnNonaktifkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNonaktifkanActionPerformed(evt);
            }
        });
        pnlAksiMahasiswa.add(btnNonaktifkan);

        btnBersihkan.setBackground(new java.awt.Color(220, 229, 242));
        btnBersihkan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBersihkan.setForeground(new java.awt.Color(15, 32, 65));
        btnBersihkan.setText("Bersihkan");
        btnBersihkan.setFocusPainted(false);
        btnBersihkan.setPreferredSize(new java.awt.Dimension(117, 36));
        btnBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBersihkanActionPerformed(evt);
            }
        });
        pnlAksiMahasiswa.add(btnBersihkan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanmahasiswa.add(pnlAksiMahasiswa, gridBagConstraints);

        lblDaftarMahasiswa.setText("Daftar Mahasiswa");
        lblDaftarMahasiswa.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarMahasiswa.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanmahasiswa.add(lblDaftarMahasiswa, gridBagConstraints);

        spDaftarMahasiswa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarMahasiswa.setPreferredSize(new java.awt.Dimension(100, 220));

        tblDaftarMahasiswa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarMahasiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Prodi", "Angkatan", "Dosen Wali", "Status"
            }
        ));
        tblDaftarMahasiswa.setRowHeight(30);
        tblDaftarMahasiswa.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarMahasiswa.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarMahasiswa.setFillsViewportHeight(true);
        spDaftarMahasiswa.setViewportView(tblDaftarMahasiswa);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanmahasiswa.add(spDaftarMahasiswa, gridBagConstraints);

        scrMahasiswa.setViewportView(pnlHalamanmahasiswa);

        tabUser.addTab("Mahasiswa", scrMahasiswa);

        scrDosen.setBorder(null);

        pnlHalamandosen.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamandosen.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlHalamandosen.setLayout(new java.awt.GridBagLayout());

        pnlDosenform.setOpaque(false);
        pnlDosenform.setLayout(new java.awt.GridBagLayout());

        lblCariDosen.setText("Cari Dosen");
        lblCariDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCariDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDosenform.add(lblCariDosen, gridBagConstraints);

        txtCariDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCariDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDosenform.add(txtCariDosen, gridBagConstraints);

        lblKosongDosen.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDosenform.add(lblKosongDosen, gridBagConstraints);

        lblKosongDosen2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDosenform.add(lblKosongDosen2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamandosen.add(pnlDosenform, gridBagConstraints);

        pnlIdentitasDosen.setBackground(new java.awt.Color(244, 247, 252));
        pnlIdentitasDosen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlIdentitasDosen.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasDosenisi.setOpaque(false);
        pnlIdentitasDosenisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlIdentitasDosenisi.setLayout(new java.awt.GridBagLayout());

        lblIdentitasAkun2.setText("Identitas & Akun");
        lblIdentitasAkun2.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblIdentitasAkun2.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlIdentitasDosenisi.add(lblIdentitasAkun2, gridBagConstraints);

        pnlIdentitasDosenform.setOpaque(false);
        pnlIdentitasDosenform.setLayout(new java.awt.GridBagLayout());

        lblNidnJadiUsername.setText("NIDN (jadi username)");
        lblNidnJadiUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNidnJadiUsername.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasDosenform.add(lblNidnJadiUsername, gridBagConstraints);

        txtNidnJadiUsername.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNidnJadiUsername.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasDosenform.add(txtNidnJadiUsername, gridBagConstraints);

        lblNamaDosen.setText("Nama Dosen");
        lblNamaDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasDosenform.add(lblNamaDosen, gridBagConstraints);

        txtNamaDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNamaDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasDosenform.add(txtNamaDosen, gridBagConstraints);

        lblPasswordDosen.setText("Password Dosen");
        lblPasswordDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPasswordDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlIdentitasDosenform.add(lblPasswordDosen, gridBagConstraints);

        pwdPasswordDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pwdPasswordDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlIdentitasDosenform.add(pwdPasswordDosen, gridBagConstraints);

        lblProdiDosen.setText("Prodi Dosen");
        lblProdiDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdiDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasDosenform.add(lblProdiDosen, gridBagConstraints);

        cmbProdiDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbProdiDosen.setBackground(new java.awt.Color(255, 255, 255));
        cmbProdiDosen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbProdiDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasDosenform.add(cmbProdiDosen, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlIdentitasDosenisi.add(pnlIdentitasDosenform, gridBagConstraints);

        lblPengisiIdentitasDosen.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasDosenisi.add(lblPengisiIdentitasDosen, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasDosen.add(pnlIdentitasDosenisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamandosen.add(pnlIdentitasDosen, gridBagConstraints);

        pnlKontakJabatan.setBackground(new java.awt.Color(244, 247, 252));
        pnlKontakJabatan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlKontakJabatan.setLayout(new java.awt.GridBagLayout());

        pnlKontakJabatanisi.setOpaque(false);
        pnlKontakJabatanisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlKontakJabatanisi.setLayout(new java.awt.GridBagLayout());

        lblKontakJabatan.setText("Kontak & Jabatan");
        lblKontakJabatan.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblKontakJabatan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlKontakJabatanisi.add(lblKontakJabatan, gridBagConstraints);

        pnlKontakJabatanform.setOpaque(false);
        pnlKontakJabatanform.setLayout(new java.awt.GridBagLayout());

        lblEmailDosen.setText("Email Dosen");
        lblEmailDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmailDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlKontakJabatanform.add(lblEmailDosen, gridBagConstraints);

        txtEmailDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmailDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlKontakJabatanform.add(txtEmailDosen, gridBagConstraints);

        lblNoHpDosen.setText("No HP Dosen");
        lblNoHpDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNoHpDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlKontakJabatanform.add(lblNoHpDosen, gridBagConstraints);

        txtNoHpDosen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNoHpDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlKontakJabatanform.add(txtNoHpDosen, gridBagConstraints);

        lblJabatan.setText("Jabatan");
        lblJabatan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJabatan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlKontakJabatanform.add(lblJabatan, gridBagConstraints);

        txtJabatan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtJabatan.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlKontakJabatanform.add(txtJabatan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlKontakJabatanisi.add(pnlKontakJabatanform, gridBagConstraints);

        lblPengisiKontakJabatan.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlKontakJabatanisi.add(lblPengisiKontakJabatan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlKontakJabatan.add(pnlKontakJabatanisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamandosen.add(pnlKontakJabatan, gridBagConstraints);

        pnlAksiDosen.setOpaque(false);
        pnlAksiDosen.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpanDosen.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpanDosen.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanDosen.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanDosen.setText("Simpan Dosen");
        btnSimpanDosen.setFocusPainted(false);
        btnSimpanDosen.setPreferredSize(new java.awt.Dimension(144, 36));
        btnSimpanDosen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanDosenActionPerformed(evt);
            }
        });
        pnlAksiDosen.add(btnSimpanDosen);

        btnResetPasswordDosen.setBackground(new java.awt.Color(220, 229, 242));
        btnResetPasswordDosen.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnResetPasswordDosen.setForeground(new java.awt.Color(15, 32, 65));
        btnResetPasswordDosen.setText("Reset Password Dosen");
        btnResetPasswordDosen.setFocusPainted(false);
        btnResetPasswordDosen.setPreferredSize(new java.awt.Dimension(216, 36));
        btnResetPasswordDosen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPasswordDosenActionPerformed(evt);
            }
        });
        pnlAksiDosen.add(btnResetPasswordDosen);

        btnNonaktifkanDosen.setBackground(new java.awt.Color(248, 215, 218));
        btnNonaktifkanDosen.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnNonaktifkanDosen.setForeground(new java.awt.Color(155, 28, 28));
        btnNonaktifkanDosen.setText("Nonaktifkan Dosen");
        btnNonaktifkanDosen.setFocusPainted(false);
        btnNonaktifkanDosen.setPreferredSize(new java.awt.Dimension(189, 36));
        btnNonaktifkanDosen.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNonaktifkanDosenActionPerformed(evt);
            }
        });
        pnlAksiDosen.add(btnNonaktifkanDosen);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamandosen.add(pnlAksiDosen, gridBagConstraints);

        lblDaftarDosen.setText("Daftar Dosen");
        lblDaftarDosen.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarDosen.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandosen.add(lblDaftarDosen, gridBagConstraints);

        spDaftarDosen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarDosen.setPreferredSize(new java.awt.Dimension(100, 260));

        tblDaftarDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarDosen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIDN", "Nama", "Prodi", "Jabatan", "Status"
            }
        ));
        tblDaftarDosen.setRowHeight(30);
        tblDaftarDosen.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarDosen.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarDosen.setFillsViewportHeight(true);
        spDaftarDosen.setViewportView(tblDaftarDosen);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandosen.add(spDaftarDosen, gridBagConstraints);

        scrDosen.setViewportView(pnlHalamandosen);

        tabUser.addTab("Dosen", scrDosen);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 10.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamankelolaUser.add(tabUser, gridBagConstraints);

        scrKelolaUser.setViewportView(pnlHalamankelolaUser);

        tabMenu.addTab("Kelola User", scrKelolaUser);

        scrMatakuliah.setBorder(null);

        pnlHalamanmatakuliah.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanmatakuliah.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanmatakuliah.setLayout(new java.awt.GridBagLayout());

        lblMatakuliah.setText("Matakuliah");
        lblMatakuliah.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblMatakuliah.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanmatakuliah.add(lblMatakuliah, gridBagConstraints);

        pnlInformasiMatakuliah.setBackground(new java.awt.Color(244, 247, 252));
        pnlInformasiMatakuliah.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlInformasiMatakuliah.setLayout(new java.awt.GridBagLayout());

        pnlInformasiMatakuliahisi.setOpaque(false);
        pnlInformasiMatakuliahisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlInformasiMatakuliahisi.setLayout(new java.awt.GridBagLayout());

        lblInformasiMatakuliah.setText("Informasi Matakuliah");
        lblInformasiMatakuliah.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblInformasiMatakuliah.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlInformasiMatakuliahisi.add(lblInformasiMatakuliah, gridBagConstraints);

        pnlInformasiMatakuliahform.setOpaque(false);
        pnlInformasiMatakuliahform.setLayout(new java.awt.GridBagLayout());

        lblProdi2.setText("Prodi");
        lblProdi2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdi2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlInformasiMatakuliahform.add(lblProdi2, gridBagConstraints);

        cmbProdi2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbProdi2.setBackground(new java.awt.Color(255, 255, 255));
        cmbProdi2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbProdi2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlInformasiMatakuliahform.add(cmbProdi2, gridBagConstraints);

        lblKodeMk.setText("Kode MK");
        lblKodeMk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKodeMk.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlInformasiMatakuliahform.add(lblKodeMk, gridBagConstraints);

        txtKodeMk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtKodeMk.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlInformasiMatakuliahform.add(txtKodeMk, gridBagConstraints);

        lblNamaMatakuliah.setText("Nama Matakuliah");
        lblNamaMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaMatakuliah.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlInformasiMatakuliahform.add(lblNamaMatakuliah, gridBagConstraints);

        txtNamaMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNamaMatakuliah.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlInformasiMatakuliahform.add(txtNamaMatakuliah, gridBagConstraints);

        lblSks.setText("SKS");
        lblSks.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSks.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlInformasiMatakuliahform.add(lblSks, gridBagConstraints);

        txtSks.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSks.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlInformasiMatakuliahform.add(txtSks, gridBagConstraints);

        lblSemesterKurikulum.setText("Semester Kurikulum");
        lblSemesterKurikulum.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSemesterKurikulum.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlInformasiMatakuliahform.add(lblSemesterKurikulum, gridBagConstraints);

        txtSemesterKurikulum.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSemesterKurikulum.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlInformasiMatakuliahform.add(txtSemesterKurikulum, gridBagConstraints);

        lblPrasyarat.setText("Prasyarat");
        lblPrasyarat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPrasyarat.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlInformasiMatakuliahform.add(lblPrasyarat, gridBagConstraints);

        cmbPrasyarat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPrasyarat.setBackground(new java.awt.Color(255, 255, 255));
        cmbPrasyarat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "— Tidak ada prasyarat —" }));
        cmbPrasyarat.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlInformasiMatakuliahform.add(cmbPrasyarat, gridBagConstraints);

        lblStatus.setText("Status");
        lblStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlInformasiMatakuliahform.add(lblStatus, gridBagConstraints);

        chkStatus.setText("Aktif");
        chkStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkStatus.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlInformasiMatakuliahform.add(chkStatus, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlInformasiMatakuliahisi.add(pnlInformasiMatakuliahform, gridBagConstraints);

        lblPengisiInformasiMatakuliah.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlInformasiMatakuliahisi.add(lblPengisiInformasiMatakuliah, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlInformasiMatakuliah.add(pnlInformasiMatakuliahisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanmatakuliah.add(pnlInformasiMatakuliah, gridBagConstraints);

        pnlAksiMatakuliah.setOpaque(false);
        pnlAksiMatakuliah.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan5.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan5.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan5.setText("Simpan");
        btnSimpan5.setFocusPainted(false);
        btnSimpan5.setPreferredSize(new java.awt.Dimension(110, 36));
        btnSimpan5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpan5ActionPerformed(evt);
            }
        });
        pnlAksiMatakuliah.add(btnSimpan5);

        btnHapus4.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus4.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus4.setText("Hapus");
        btnHapus4.setFocusPainted(false);
        btnHapus4.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapus4ActionPerformed(evt);
            }
        });
        pnlAksiMatakuliah.add(btnHapus4);

        btnBersihkan2.setBackground(new java.awt.Color(220, 229, 242));
        btnBersihkan2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBersihkan2.setForeground(new java.awt.Color(15, 32, 65));
        btnBersihkan2.setText("Bersihkan");
        btnBersihkan2.setFocusPainted(false);
        btnBersihkan2.setPreferredSize(new java.awt.Dimension(117, 36));
        btnBersihkan2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBersihkan2ActionPerformed(evt);
            }
        });
        pnlAksiMatakuliah.add(btnBersihkan2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanmatakuliah.add(pnlAksiMatakuliah, gridBagConstraints);

        lblDaftarMatakuliah.setText("Daftar Matakuliah");
        lblDaftarMatakuliah.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarMatakuliah.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanmatakuliah.add(lblDaftarMatakuliah, gridBagConstraints);

        spDaftarMatakuliah.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarMatakuliah.setPreferredSize(new java.awt.Dimension(100, 300));

        tblDaftarMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarMatakuliah.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama", "Prodi", "SKS", "Smt", "Prasyarat", "Status"
            }
        ));
        tblDaftarMatakuliah.setRowHeight(30);
        tblDaftarMatakuliah.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarMatakuliah.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarMatakuliah.setFillsViewportHeight(true);
        spDaftarMatakuliah.setViewportView(tblDaftarMatakuliah);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanmatakuliah.add(spDaftarMatakuliah, gridBagConstraints);

        scrMatakuliah.setViewportView(pnlHalamanmatakuliah);

        tabMenu.addTab("Matakuliah", scrMatakuliah);

        scrKelasDibuka.setBorder(null);

        pnlHalamankelasDibuka.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamankelasDibuka.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamankelasDibuka.setLayout(new java.awt.GridBagLayout());

        lblKelasDibuka2.setText("Kelas Dibuka");
        lblKelasDibuka2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKelasDibuka2.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankelasDibuka.add(lblKelasDibuka2, gridBagConstraints);

        pnlKelasDibukaform.setOpaque(false);
        pnlKelasDibukaform.setLayout(new java.awt.GridBagLayout());

        lblFilterPeriode.setText("Filter Periode");
        lblFilterPeriode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFilterPeriode.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlKelasDibukaform.add(lblFilterPeriode, gridBagConstraints);

        cmbFilterPeriode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbFilterPeriode.setBackground(new java.awt.Color(255, 255, 255));
        cmbFilterPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua" }));
        cmbFilterPeriode.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlKelasDibukaform.add(cmbFilterPeriode, gridBagConstraints);

        lblKosongKelasDibuka.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKelasDibukaform.add(lblKosongKelasDibuka, gridBagConstraints);

        lblKosongKelasDibuka2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlKelasDibukaform.add(lblKosongKelasDibuka2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamankelasDibuka.add(pnlKelasDibukaform, gridBagConstraints);

        pnlKelasDibukakolom.setOpaque(false);
        pnlKelasDibukakolom.setLayout(new java.awt.GridBagLayout());

        pnlKelasDibukakol1.setOpaque(false);
        pnlKelasDibukakol1.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasKelas.setBackground(new java.awt.Color(244, 247, 252));
        pnlIdentitasKelas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlIdentitasKelas.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasKelasisi.setOpaque(false);
        pnlIdentitasKelasisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlIdentitasKelasisi.setLayout(new java.awt.GridBagLayout());

        lblIdentitasKelas.setText("Identitas Kelas");
        lblIdentitasKelas.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblIdentitasKelas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlIdentitasKelasisi.add(lblIdentitasKelas, gridBagConstraints);

        pnlIdentitasKelasform.setOpaque(false);
        pnlIdentitasKelasform.setLayout(new java.awt.GridBagLayout());

        lblPeriode.setText("Periode");
        lblPeriode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriode.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasKelasform.add(lblPeriode, gridBagConstraints);

        cmbPeriode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPeriode.setBackground(new java.awt.Color(255, 255, 255));
        cmbPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbPeriode.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasKelasform.add(cmbPeriode, gridBagConstraints);

        lblMatakuliah2.setText("Matakuliah");
        lblMatakuliah2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMatakuliah2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasKelasform.add(lblMatakuliah2, gridBagConstraints);

        cmbMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbMatakuliah.setBackground(new java.awt.Color(255, 255, 255));
        cmbMatakuliah.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbMatakuliah.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasKelasform.add(cmbMatakuliah, gridBagConstraints);

        lblNamaKelas.setText("Nama Kelas");
        lblNamaKelas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaKelas.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasKelasform.add(lblNamaKelas, gridBagConstraints);

        txtNamaKelas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNamaKelas.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasKelasform.add(txtNamaKelas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlIdentitasKelasisi.add(pnlIdentitasKelasform, gridBagConstraints);

        lblPengisiIdentitasKelas.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasKelasisi.add(lblPengisiIdentitasKelas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasKelas.add(pnlIdentitasKelasisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlKelasDibukakol1.add(pnlIdentitasKelas, gridBagConstraints);

        lblPengisiKelasDibuka1.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlKelasDibukakol1.add(lblPengisiKelasDibuka1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlKelasDibukakolom.add(pnlKelasDibukakol1, gridBagConstraints);

        pnlKelasDibukakol2.setOpaque(false);
        pnlKelasDibukakol2.setLayout(new java.awt.GridBagLayout());

        pnlDosenRuang.setBackground(new java.awt.Color(244, 247, 252));
        pnlDosenRuang.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlDosenRuang.setLayout(new java.awt.GridBagLayout());

        pnlDosenRuangisi.setOpaque(false);
        pnlDosenRuangisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlDosenRuangisi.setLayout(new java.awt.GridBagLayout());

        lblDosenRuang.setText("Dosen & Ruang");
        lblDosenRuang.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblDosenRuang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlDosenRuangisi.add(lblDosenRuang, gridBagConstraints);

        pnlDosenRuangform.setOpaque(false);
        pnlDosenRuangform.setLayout(new java.awt.GridBagLayout());

        lblDosenPengampu.setText("Dosen Pengampu");
        lblDosenPengampu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosenPengampu.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDosenRuangform.add(lblDosenPengampu, gridBagConstraints);

        cmbDosenPengampu.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbDosenPengampu.setBackground(new java.awt.Color(255, 255, 255));
        cmbDosenPengampu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbDosenPengampu.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDosenRuangform.add(cmbDosenPengampu, gridBagConstraints);

        lblRuang.setText("Ruang");
        lblRuang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblRuang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDosenRuangform.add(lblRuang, gridBagConstraints);

        cmbRuang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbRuang.setBackground(new java.awt.Color(255, 255, 255));
        cmbRuang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbRuang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDosenRuangform.add(cmbRuang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlDosenRuangisi.add(pnlDosenRuangform, gridBagConstraints);

        lblPengisiDosenRuang.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDosenRuangisi.add(lblPengisiDosenRuang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDosenRuang.add(pnlDosenRuangisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlKelasDibukakol2.add(pnlDosenRuang, gridBagConstraints);

        lblPengisiKelasDibuka2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlKelasDibukakol2.add(lblPengisiKelasDibuka2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlKelasDibukakolom.add(pnlKelasDibukakol2, gridBagConstraints);

        pnlKelasDibukakol3.setOpaque(false);
        pnlKelasDibukakol3.setLayout(new java.awt.GridBagLayout());

        pnlJadwalKapasitas.setBackground(new java.awt.Color(244, 247, 252));
        pnlJadwalKapasitas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlJadwalKapasitas.setLayout(new java.awt.GridBagLayout());

        pnlJadwalKapasitasisi.setOpaque(false);
        pnlJadwalKapasitasisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlJadwalKapasitasisi.setLayout(new java.awt.GridBagLayout());

        lblJadwalKapasitas.setText("Jadwal & Kapasitas");
        lblJadwalKapasitas.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblJadwalKapasitas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlJadwalKapasitasisi.add(lblJadwalKapasitas, gridBagConstraints);

        pnlJadwalKapasitasform.setOpaque(false);
        pnlJadwalKapasitasform.setLayout(new java.awt.GridBagLayout());

        lblHari.setText("Hari");
        lblHari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblHari.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlJadwalKapasitasform.add(lblHari, gridBagConstraints);

        cmbHari.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbHari.setBackground(new java.awt.Color(255, 255, 255));
        cmbHari.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" }));
        cmbHari.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlJadwalKapasitasform.add(cmbHari, gridBagConstraints);

        lblJamMulaiHhMm.setText("Jam Mulai (HH:mm)");
        lblJamMulaiHhMm.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJamMulaiHhMm.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalKapasitasform.add(lblJamMulaiHhMm, gridBagConstraints);

        txtJamMulaiHhMm.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtJamMulaiHhMm.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalKapasitasform.add(txtJamMulaiHhMm, gridBagConstraints);

        lblJamSelesaiHhMm.setText("Jam Selesai (HH:mm)");
        lblJamSelesaiHhMm.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJamSelesaiHhMm.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlJadwalKapasitasform.add(lblJamSelesaiHhMm, gridBagConstraints);

        txtJamSelesaiHhMm.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtJamSelesaiHhMm.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlJadwalKapasitasform.add(txtJamSelesaiHhMm, gridBagConstraints);

        lblKapasitas2.setText("Kapasitas");
        lblKapasitas2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKapasitas2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalKapasitasform.add(lblKapasitas2, gridBagConstraints);

        txtKapasitas2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtKapasitas2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalKapasitasform.add(txtKapasitas2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlJadwalKapasitasisi.add(pnlJadwalKapasitasform, gridBagConstraints);

        lblPengisiJadwalKapasitas.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalKapasitasisi.add(lblPengisiJadwalKapasitas, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalKapasitas.add(pnlJadwalKapasitasisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlKelasDibukakol3.add(pnlJadwalKapasitas, gridBagConstraints);

        lblPengisiKelasDibuka3.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlKelasDibukakol3.add(lblPengisiKelasDibuka3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKelasDibukakolom.add(pnlKelasDibukakol3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHalamankelasDibuka.add(pnlKelasDibukakolom, gridBagConstraints);

        pnlAksiKelasDibuka.setOpaque(false);
        pnlAksiKelasDibuka.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpanKelas.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpanKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanKelas.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanKelas.setText("Simpan Kelas");
        btnSimpanKelas.setFocusPainted(false);
        btnSimpanKelas.setPreferredSize(new java.awt.Dimension(144, 36));
        btnSimpanKelas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanKelasActionPerformed(evt);
            }
        });
        pnlAksiKelasDibuka.add(btnSimpanKelas);

        btnHapus5.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus5.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus5.setText("Hapus");
        btnHapus5.setFocusPainted(false);
        btnHapus5.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapus5ActionPerformed(evt);
            }
        });
        pnlAksiKelasDibuka.add(btnHapus5);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamankelasDibuka.add(pnlAksiKelasDibuka, gridBagConstraints);

        lblDaftarKelas.setText("Daftar Kelas");
        lblDaftarKelas.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarKelas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankelasDibuka.add(lblDaftarKelas, gridBagConstraints);

        spDaftarKelas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarKelas.setPreferredSize(new java.awt.Dimension(100, 260));

        tblDaftarKelas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarKelas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Periode", "Matakuliah", "Kelas", "Dosen", "Ruang", "Jadwal", "Terisi"
            }
        ));
        tblDaftarKelas.setRowHeight(30);
        tblDaftarKelas.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarKelas.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarKelas.setFillsViewportHeight(true);
        spDaftarKelas.setViewportView(tblDaftarKelas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankelasDibuka.add(spDaftarKelas, gridBagConstraints);

        scrKelasDibuka.setViewportView(pnlHalamankelasDibuka);

        tabMenu.addTab("Kelas Dibuka", scrKelasDibuka);

        scrPeriodeAkademik.setBorder(null);

        pnlHalamanperiodeAkademik.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanperiodeAkademik.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanperiodeAkademik.setLayout(new java.awt.GridBagLayout());

        lblPeriodeAkademik.setText("Periode Akademik");
        lblPeriodeAkademik.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblPeriodeAkademik.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanperiodeAkademik.add(lblPeriodeAkademik, gridBagConstraints);

        pnlPeriodeAkademikkolom.setOpaque(false);
        pnlPeriodeAkademikkolom.setLayout(new java.awt.GridBagLayout());

        pnlPeriodeAkademikkol1.setOpaque(false);
        pnlPeriodeAkademikkol1.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasPeriode.setBackground(new java.awt.Color(244, 247, 252));
        pnlIdentitasPeriode.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlIdentitasPeriode.setLayout(new java.awt.GridBagLayout());

        pnlIdentitasPeriodeisi.setOpaque(false);
        pnlIdentitasPeriodeisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlIdentitasPeriodeisi.setLayout(new java.awt.GridBagLayout());

        lblIdentitasPeriode.setText("Identitas Periode");
        lblIdentitasPeriode.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblIdentitasPeriode.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlIdentitasPeriodeisi.add(lblIdentitasPeriode, gridBagConstraints);

        pnlIdentitasPeriodeform.setOpaque(false);
        pnlIdentitasPeriodeform.setLayout(new java.awt.GridBagLayout());

        lblTahunAjaran20262027.setText("Tahun Ajaran (2026/2027)");
        lblTahunAjaran20262027.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTahunAjaran20262027.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasPeriodeform.add(lblTahunAjaran20262027, gridBagConstraints);

        txtTahunAjaran20262027.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTahunAjaran20262027.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasPeriodeform.add(txtTahunAjaran20262027, gridBagConstraints);

        lblSemester.setText("Semester");
        lblSemester.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSemester.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlIdentitasPeriodeform.add(lblSemester, gridBagConstraints);

        cmbSemester.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbSemester.setBackground(new java.awt.Color(255, 255, 255));
        cmbSemester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ganjil", "Genap" }));
        cmbSemester.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlIdentitasPeriodeform.add(cmbSemester, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlIdentitasPeriodeisi.add(pnlIdentitasPeriodeform, gridBagConstraints);

        lblPengisiIdentitasPeriode.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasPeriodeisi.add(lblPengisiIdentitasPeriode, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlIdentitasPeriode.add(pnlIdentitasPeriodeisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlPeriodeAkademikkol1.add(pnlIdentitasPeriode, gridBagConstraints);

        lblPengisiPeriodeAkademik1.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlPeriodeAkademikkol1.add(lblPengisiPeriodeAkademik1, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlPeriodeAkademikkolom.add(pnlPeriodeAkademikkol1, gridBagConstraints);

        pnlPeriodeAkademikkol2.setOpaque(false);
        pnlPeriodeAkademikkol2.setLayout(new java.awt.GridBagLayout());

        pnlJadwalRegistrasiUlang.setBackground(new java.awt.Color(244, 247, 252));
        pnlJadwalRegistrasiUlang.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlJadwalRegistrasiUlang.setLayout(new java.awt.GridBagLayout());

        pnlJadwalRegistrasiUlangisi.setOpaque(false);
        pnlJadwalRegistrasiUlangisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlJadwalRegistrasiUlangisi.setLayout(new java.awt.GridBagLayout());

        lblJadwalRegistrasiUlang.setText("Jadwal Registrasi Ulang");
        lblJadwalRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblJadwalRegistrasiUlang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlJadwalRegistrasiUlangisi.add(lblJadwalRegistrasiUlang, gridBagConstraints);

        pnlJadwalRegistrasiUlangform.setOpaque(false);
        pnlJadwalRegistrasiUlangform.setLayout(new java.awt.GridBagLayout());

        lblBukaRegistrasiUlang.setText("Buka Registrasi Ulang");
        lblBukaRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBukaRegistrasiUlang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalRegistrasiUlangform.add(lblBukaRegistrasiUlang, gridBagConstraints);

        txtBukaRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBukaRegistrasiUlang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalRegistrasiUlangform.add(txtBukaRegistrasiUlang, gridBagConstraints);

        lblTutupRegistrasiUlang.setText("Tutup Registrasi Ulang");
        lblTutupRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTutupRegistrasiUlang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalRegistrasiUlangform.add(lblTutupRegistrasiUlang, gridBagConstraints);

        txtTutupRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTutupRegistrasiUlang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalRegistrasiUlangform.add(txtTutupRegistrasiUlang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlJadwalRegistrasiUlangisi.add(pnlJadwalRegistrasiUlangform, gridBagConstraints);

        lblPengisiJadwalRegistrasiUlang.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalRegistrasiUlangisi.add(lblPengisiJadwalRegistrasiUlang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalRegistrasiUlang.add(pnlJadwalRegistrasiUlangisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlPeriodeAkademikkol2.add(pnlJadwalRegistrasiUlang, gridBagConstraints);

        lblPengisiPeriodeAkademik2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlPeriodeAkademikkol2.add(lblPengisiPeriodeAkademik2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlPeriodeAkademikkolom.add(pnlPeriodeAkademikkol2, gridBagConstraints);

        pnlPeriodeAkademikkol3.setOpaque(false);
        pnlPeriodeAkademikkol3.setLayout(new java.awt.GridBagLayout());

        pnlJadwalRmk.setBackground(new java.awt.Color(244, 247, 252));
        pnlJadwalRmk.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlJadwalRmk.setLayout(new java.awt.GridBagLayout());

        pnlJadwalRmkisi.setOpaque(false);
        pnlJadwalRmkisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlJadwalRmkisi.setLayout(new java.awt.GridBagLayout());

        lblJadwalRmk.setText("Jadwal RMK");
        lblJadwalRmk.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblJadwalRmk.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlJadwalRmkisi.add(lblJadwalRmk, gridBagConstraints);

        pnlJadwalRmkform.setOpaque(false);
        pnlJadwalRmkform.setLayout(new java.awt.GridBagLayout());

        lblBukaRmk.setText("Buka RMK");
        lblBukaRmk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBukaRmk.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalRmkform.add(lblBukaRmk, gridBagConstraints);

        txtBukaRmk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBukaRmk.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalRmkform.add(txtBukaRmk, gridBagConstraints);

        lblTutupRmk.setText("Tutup RMK");
        lblTutupRmk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTutupRmk.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalRmkform.add(lblTutupRmk, gridBagConstraints);

        txtTutupRmk.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTutupRmk.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalRmkform.add(txtTutupRmk, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlJadwalRmkisi.add(pnlJadwalRmkform, gridBagConstraints);

        lblPengisiJadwalRmk.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalRmkisi.add(lblPengisiJadwalRmk, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalRmk.add(pnlJadwalRmkisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlPeriodeAkademikkol3.add(pnlJadwalRmk, gridBagConstraints);

        lblPengisiPeriodeAkademik3.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlPeriodeAkademikkol3.add(lblPengisiPeriodeAkademik3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlPeriodeAkademikkolom.add(pnlPeriodeAkademikkol3, gridBagConstraints);

        pnlPeriodeAkademikkol4.setOpaque(false);
        pnlPeriodeAkademikkol4.setLayout(new java.awt.GridBagLayout());

        pnlJadwalAdjustment.setBackground(new java.awt.Color(244, 247, 252));
        pnlJadwalAdjustment.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlJadwalAdjustment.setLayout(new java.awt.GridBagLayout());

        pnlJadwalAdjustmentisi.setOpaque(false);
        pnlJadwalAdjustmentisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlJadwalAdjustmentisi.setLayout(new java.awt.GridBagLayout());

        lblJadwalAdjustment.setText("Jadwal Adjustment");
        lblJadwalAdjustment.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblJadwalAdjustment.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlJadwalAdjustmentisi.add(lblJadwalAdjustment, gridBagConstraints);

        pnlJadwalAdjustmentform.setOpaque(false);
        pnlJadwalAdjustmentform.setLayout(new java.awt.GridBagLayout());

        lblBukaAdjustment.setText("Buka Adjustment");
        lblBukaAdjustment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBukaAdjustment.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalAdjustmentform.add(lblBukaAdjustment, gridBagConstraints);

        txtBukaAdjustment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBukaAdjustment.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalAdjustmentform.add(txtBukaAdjustment, gridBagConstraints);

        lblTutupAdjustment.setText("Tutup Adjustment");
        lblTutupAdjustment.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTutupAdjustment.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlJadwalAdjustmentform.add(lblTutupAdjustment, gridBagConstraints);

        txtTutupAdjustment.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTutupAdjustment.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlJadwalAdjustmentform.add(txtTutupAdjustment, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlJadwalAdjustmentisi.add(pnlJadwalAdjustmentform, gridBagConstraints);

        lblPengisiJadwalAdjustment.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalAdjustmentisi.add(lblPengisiJadwalAdjustment, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlJadwalAdjustment.add(pnlJadwalAdjustmentisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlPeriodeAkademikkol4.add(pnlJadwalAdjustment, gridBagConstraints);

        lblPengisiPeriodeAkademik4.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlPeriodeAkademikkol4.add(lblPengisiPeriodeAkademik4, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlPeriodeAkademikkolom.add(pnlPeriodeAkademikkol4, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlHalamanperiodeAkademik.add(pnlPeriodeAkademikkolom, gridBagConstraints);

        lblFormatTanggalYyyyMmDd.setText("Format tanggal: yyyy-mm-dd");
        lblFormatTanggalYyyyMmDd.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblFormatTanggalYyyyMmDd.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlHalamanperiodeAkademik.add(lblFormatTanggalYyyyMmDd, gridBagConstraints);

        pnlAksiPeriodeAkademik.setOpaque(false);
        pnlAksiPeriodeAkademik.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpanPeriode.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpanPeriode.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanPeriode.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanPeriode.setText("Simpan Periode");
        btnSimpanPeriode.setFocusPainted(false);
        btnSimpanPeriode.setPreferredSize(new java.awt.Dimension(162, 36));
        btnSimpanPeriode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanPeriodeActionPerformed(evt);
            }
        });
        pnlAksiPeriodeAkademik.add(btnSimpanPeriode);

        btnAktifkan.setBackground(new java.awt.Color(209, 231, 221));
        btnAktifkan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAktifkan.setForeground(new java.awt.Color(15, 81, 50));
        btnAktifkan.setText("Aktifkan");
        btnAktifkan.setFocusPainted(false);
        btnAktifkan.setPreferredSize(new java.awt.Dimension(110, 36));
        btnAktifkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAktifkanActionPerformed(evt);
            }
        });
        pnlAksiPeriodeAkademik.add(btnAktifkan);

        btnHapus6.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus6.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus6.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus6.setText("Hapus");
        btnHapus6.setFocusPainted(false);
        btnHapus6.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapus6ActionPerformed(evt);
            }
        });
        pnlAksiPeriodeAkademik.add(btnHapus6);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanperiodeAkademik.add(pnlAksiPeriodeAkademik, gridBagConstraints);

        lblDaftarPeriode.setText("Daftar Periode");
        lblDaftarPeriode.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarPeriode.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanperiodeAkademik.add(lblDaftarPeriode, gridBagConstraints);

        spDaftarPeriode.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarPeriode.setPreferredSize(new java.awt.Dimension(100, 280));

        tblDaftarPeriode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarPeriode.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tahun Ajaran", "Semester", "Reg Ulang", "RMK", "Adjustment", "Status"
            }
        ));
        tblDaftarPeriode.setRowHeight(30);
        tblDaftarPeriode.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarPeriode.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarPeriode.setFillsViewportHeight(true);
        spDaftarPeriode.setViewportView(tblDaftarPeriode);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanperiodeAkademik.add(spDaftarPeriode, gridBagConstraints);

        scrPeriodeAkademik.setViewportView(pnlHalamanperiodeAkademik);

        tabMenu.addTab("Periode Akademik", scrPeriodeAkademik);

        scrDosenWali.setBorder(null);

        pnlHalamandosenWali.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamandosenWali.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamandosenWali.setLayout(new java.awt.GridBagLayout());

        lblDosenWali2.setText("Dosen Wali");
        lblDosenWali2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblDosenWali2.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamandosenWali.add(lblDosenWali2, gridBagConstraints);

        pnlFilter.setBackground(new java.awt.Color(244, 247, 252));
        pnlFilter.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlFilter.setLayout(new java.awt.GridBagLayout());

        pnlFilterisi.setOpaque(false);
        pnlFilterisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlFilterisi.setLayout(new java.awt.GridBagLayout());

        pnlFilterform.setOpaque(false);
        pnlFilterform.setLayout(new java.awt.GridBagLayout());

        lblProdi3.setText("Prodi");
        lblProdi3.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdi3.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlFilterform.add(lblProdi3, gridBagConstraints);

        cmbProdi3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbProdi3.setBackground(new java.awt.Color(255, 255, 255));
        cmbProdi3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua" }));
        cmbProdi3.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlFilterform.add(cmbProdi3, gridBagConstraints);

        lblAngkatan2.setText("Angkatan");
        lblAngkatan2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAngkatan2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlFilterform.add(lblAngkatan2, gridBagConstraints);

        txtAngkatan2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAngkatan2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlFilterform.add(txtAngkatan2, gridBagConstraints);

        lblStatusDosenWali.setText("Status Dosen Wali");
        lblStatusDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatusDosenWali.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlFilterform.add(lblStatusDosenWali, gridBagConstraints);

        cmbStatusDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbStatusDosenWali.setBackground(new java.awt.Color(255, 255, 255));
        cmbStatusDosenWali.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Sudah ada", "Belum ada" }));
        cmbStatusDosenWali.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlFilterform.add(cmbStatusDosenWali, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlFilterisi.add(pnlFilterform, gridBagConstraints);

        pnlAksiFilter.setOpaque(false);
        pnlAksiFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnTerapkanFilter.setText("Terapkan Filter");
        btnTerapkanFilter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTerapkanFilter.setBackground(new java.awt.Color(220, 229, 242));
        btnTerapkanFilter.setForeground(new java.awt.Color(15, 32, 65));
        btnTerapkanFilter.setFocusPainted(false);
        btnTerapkanFilter.setPreferredSize(new java.awt.Dimension(171, 36));
        pnlAksiFilter.add(btnTerapkanFilter);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlFilterisi.add(pnlAksiFilter, gridBagConstraints);

        lblPengisiFilter.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlFilterisi.add(lblPengisiFilter, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlFilter.add(pnlFilterisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamandosenWali.add(pnlFilter, gridBagConstraints);

        lblTetapkanDosenWaliUntukMahasi.setText("Tetapkan dosen wali untuk mahasiswa yang dipilih pada tabel.");
        lblTetapkanDosenWaliUntukMahasi.setFont(new java.awt.Font("Segoe UI", 2, 13)); // NOI18N
        lblTetapkanDosenWaliUntukMahasi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlHalamandosenWali.add(lblTetapkanDosenWaliUntukMahasi, gridBagConstraints);

        pnlDosenWaliform.setOpaque(false);
        pnlDosenWaliform.setLayout(new java.awt.GridBagLayout());

        lblDosenWali3.setText("Dosen Wali");
        lblDosenWali3.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosenWali3.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDosenWaliform.add(lblDosenWali3, gridBagConstraints);

        cmbDosenWali2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbDosenWali2.setBackground(new java.awt.Color(255, 255, 255));
        cmbDosenWali2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih dosen --" }));
        cmbDosenWali2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDosenWaliform.add(cmbDosenWali2, gridBagConstraints);

        lblKosongDosenWali.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDosenWaliform.add(lblKosongDosenWali, gridBagConstraints);

        lblKosongDosenWali2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDosenWaliform.add(lblKosongDosenWali2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamandosenWali.add(pnlDosenWaliform, gridBagConstraints);

        pnlAksiDosenWali.setOpaque(false);
        pnlAksiDosenWali.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnTetapkanDosenWali.setText("Tetapkan Dosen Wali");
        btnTetapkanDosenWali.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTetapkanDosenWali.setBackground(new java.awt.Color(30, 58, 110));
        btnTetapkanDosenWali.setForeground(new java.awt.Color(255, 255, 255));
        btnTetapkanDosenWali.setFocusPainted(false);
        btnTetapkanDosenWali.setPreferredSize(new java.awt.Dimension(207, 36));
        pnlAksiDosenWali.add(btnTetapkanDosenWali);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamandosenWali.add(pnlAksiDosenWali, gridBagConstraints);

        lblDaftarMahasiswa2.setText("Daftar Mahasiswa");
        lblDaftarMahasiswa2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarMahasiswa2.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandosenWali.add(lblDaftarMahasiswa2, gridBagConstraints);

        spDaftarMahasiswa2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarMahasiswa2.setPreferredSize(new java.awt.Dimension(100, 320));

        tblDaftarMahasiswa2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarMahasiswa2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Pilih", "NIM", "Nama", "Prodi", "Angkatan", "Dosen Wali"
            }
        ));
        tblDaftarMahasiswa2.setRowHeight(30);
        tblDaftarMahasiswa2.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarMahasiswa2.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarMahasiswa2.setFillsViewportHeight(true);
        spDaftarMahasiswa2.setViewportView(tblDaftarMahasiswa2);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandosenWali.add(spDaftarMahasiswa2, gridBagConstraints);

        scrDosenWali.setViewportView(pnlHalamandosenWali);

        tabMenu.addTab("Dosen Wali", scrDosenWali);

        scrPengaturanBiaya.setBorder(null);

        pnlHalamanpengaturanBiaya.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanpengaturanBiaya.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanpengaturanBiaya.setLayout(new java.awt.GridBagLayout());

        lblPengaturanBiaya.setText("Pengaturan Biaya");
        lblPengaturanBiaya.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblPengaturanBiaya.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanpengaturanBiaya.add(lblPengaturanBiaya, gridBagConstraints);

        pnlAturanBiaya.setBackground(new java.awt.Color(244, 247, 252));
        pnlAturanBiaya.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlAturanBiaya.setLayout(new java.awt.GridBagLayout());

        pnlAturanBiayaisi.setOpaque(false);
        pnlAturanBiayaisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlAturanBiayaisi.setLayout(new java.awt.GridBagLayout());

        pnlAturanBiayaform.setOpaque(false);
        pnlAturanBiayaform.setLayout(new java.awt.GridBagLayout());

        lblPeriode2.setText("Periode");
        lblPeriode2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriode2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlAturanBiayaform.add(lblPeriode2, gridBagConstraints);

        cmbPeriode2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPeriode2.setBackground(new java.awt.Color(255, 255, 255));
        cmbPeriode2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbPeriode2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlAturanBiayaform.add(cmbPeriode2, gridBagConstraints);

        lblProdi4.setText("Prodi");
        lblProdi4.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdi4.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlAturanBiayaform.add(lblProdi4, gridBagConstraints);

        cmbProdi4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbProdi4.setBackground(new java.awt.Color(255, 255, 255));
        cmbProdi4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua prodi" }));
        cmbProdi4.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlAturanBiayaform.add(cmbProdi4, gridBagConstraints);

        lblAngkatanKosongSemua.setText("Angkatan (kosong = semua)");
        lblAngkatanKosongSemua.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAngkatanKosongSemua.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlAturanBiayaform.add(lblAngkatanKosongSemua, gridBagConstraints);

        txtAngkatanKosongSemua.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAngkatanKosongSemua.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlAturanBiayaform.add(txtAngkatanKosongSemua, gridBagConstraints);

        lblBiayaRegistrasiUlang.setText("Biaya Registrasi Ulang");
        lblBiayaRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBiayaRegistrasiUlang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlAturanBiayaform.add(lblBiayaRegistrasiUlang, gridBagConstraints);

        txtBiayaRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBiayaRegistrasiUlang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlAturanBiayaform.add(txtBiayaRegistrasiUlang, gridBagConstraints);

        lblBiayaPerSks.setText("Biaya per SKS");
        lblBiayaPerSks.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBiayaPerSks.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlAturanBiayaform.add(lblBiayaPerSks, gridBagConstraints);

        txtBiayaPerSks.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBiayaPerSks.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlAturanBiayaform.add(txtBiayaPerSks, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlAturanBiayaisi.add(pnlAturanBiayaform, gridBagConstraints);

        lblPengisiAturanBiaya.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlAturanBiayaisi.add(lblPengisiAturanBiaya, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlAturanBiaya.add(pnlAturanBiayaisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanpengaturanBiaya.add(pnlAturanBiaya, gridBagConstraints);

        pnlAksiPengaturanBiaya.setOpaque(false);
        pnlAksiPengaturanBiaya.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnSimpan6.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpan6.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan6.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan6.setText("Simpan");
        btnSimpan6.setFocusPainted(false);
        btnSimpan6.setPreferredSize(new java.awt.Dimension(110, 36));
        btnSimpan6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpan6ActionPerformed(evt);
            }
        });
        pnlAksiPengaturanBiaya.add(btnSimpan6);

        btnHapus7.setBackground(new java.awt.Color(248, 215, 218));
        btnHapus7.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus7.setForeground(new java.awt.Color(155, 28, 28));
        btnHapus7.setText("Hapus");
        btnHapus7.setFocusPainted(false);
        btnHapus7.setPreferredSize(new java.awt.Dimension(110, 36));
        btnHapus7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapus7ActionPerformed(evt);
            }
        });
        pnlAksiPengaturanBiaya.add(btnHapus7);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanpengaturanBiaya.add(pnlAksiPengaturanBiaya, gridBagConstraints);

        lblDaftarAturanBiaya.setText("Daftar Aturan Biaya");
        lblDaftarAturanBiaya.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarAturanBiaya.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanpengaturanBiaya.add(lblDaftarAturanBiaya, gridBagConstraints);

        spDaftarAturanBiaya.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarAturanBiaya.setPreferredSize(new java.awt.Dimension(100, 320));

        tblDaftarAturanBiaya.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarAturanBiaya.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Periode", "Prodi", "Angkatan", "Reg Ulang", "Per SKS"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblDaftarAturanBiaya.setFillsViewportHeight(true);
        tblDaftarAturanBiaya.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarAturanBiaya.setRowHeight(30);
        tblDaftarAturanBiaya.setSelectionBackground(new java.awt.Color(122, 150, 199));
        spDaftarAturanBiaya.setViewportView(tblDaftarAturanBiaya);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanpengaturanBiaya.add(spDaftarAturanBiaya, gridBagConstraints);

        scrPengaturanBiaya.setViewportView(pnlHalamanpengaturanBiaya);

        tabMenu.addTab("Pengaturan Biaya", scrPengaturanBiaya);

        scrKeuangan.setBorder(null);

        pnlHalamankeuangan.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamankeuangan.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamankeuangan.setLayout(new java.awt.GridBagLayout());

        lblKeuangan.setText("Keuangan");
        lblKeuangan.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKeuangan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankeuangan.add(lblKeuangan, gridBagConstraints);

        pnlFilter2.setBackground(new java.awt.Color(244, 247, 252));
        pnlFilter2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlFilter2.setLayout(new java.awt.GridBagLayout());

        pnlFilterisi2.setOpaque(false);
        pnlFilterisi2.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlFilterisi2.setLayout(new java.awt.GridBagLayout());

        pnlFilterform2.setOpaque(false);
        pnlFilterform2.setLayout(new java.awt.GridBagLayout());

        lblStatus2.setText("Status");
        lblStatus2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatus2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlFilterform2.add(lblStatus2, gridBagConstraints);

        cmbStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbStatus.setBackground(new java.awt.Color(255, 255, 255));
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "belum", "lunas" }));
        cmbStatus.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlFilterform2.add(cmbStatus, gridBagConstraints);

        lblPeriode3.setText("Periode");
        lblPeriode3.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriode3.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlFilterform2.add(lblPeriode3, gridBagConstraints);

        cmbPeriode3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPeriode3.setBackground(new java.awt.Color(255, 255, 255));
        cmbPeriode3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua" }));
        cmbPeriode3.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlFilterform2.add(cmbPeriode3, gridBagConstraints);

        lblCariMahasiswa.setText("Cari Mahasiswa");
        lblCariMahasiswa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCariMahasiswa.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlFilterform2.add(lblCariMahasiswa, gridBagConstraints);

        txtCariMahasiswa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCariMahasiswa.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlFilterform2.add(txtCariMahasiswa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlFilterisi2.add(pnlFilterform2, gridBagConstraints);

        pnlAksiFilter2.setOpaque(false);
        pnlAksiFilter2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnFilter.setText("Filter");
        btnFilter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnFilter.setBackground(new java.awt.Color(220, 229, 242));
        btnFilter.setForeground(new java.awt.Color(15, 32, 65));
        btnFilter.setFocusPainted(false);
        btnFilter.setPreferredSize(new java.awt.Dimension(110, 36));
        pnlAksiFilter2.add(btnFilter);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlFilterisi2.add(pnlAksiFilter2, gridBagConstraints);

        lblPengisiFilter2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlFilterisi2.add(lblPengisiFilter2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlFilter2.add(pnlFilterisi2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamankeuangan.add(pnlFilter2, gridBagConstraints);

        lblDaftarTagihan.setText("Daftar Tagihan");
        lblDaftarTagihan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarTagihan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankeuangan.add(lblDaftarTagihan, gridBagConstraints);

        spDaftarTagihan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarTagihan.setPreferredSize(new java.awt.Dimension(100, 200));

        tblDaftarTagihan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarTagihan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Periode", "Jenis", "Jumlah", "Dibayar", "Sisa", "Status"
            }
        ));
        tblDaftarTagihan.setFillsViewportHeight(true);
        tblDaftarTagihan.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarTagihan.setRowHeight(30);
        tblDaftarTagihan.setSelectionBackground(new java.awt.Color(122, 150, 199));
        spDaftarTagihan.setViewportView(tblDaftarTagihan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankeuangan.add(spDaftarTagihan, gridBagConstraints);

        pnlValidasiPembayaran.setBackground(new java.awt.Color(244, 247, 252));
        pnlValidasiPembayaran.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlValidasiPembayaran.setLayout(new java.awt.GridBagLayout());

        pnlValidasiPembayaranisi.setOpaque(false);
        pnlValidasiPembayaranisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlValidasiPembayaranisi.setLayout(new java.awt.GridBagLayout());

        lblValidasiPembayaran.setText("Validasi Pembayaran");
        lblValidasiPembayaran.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblValidasiPembayaran.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlValidasiPembayaranisi.add(lblValidasiPembayaran, gridBagConstraints);

        pnlValidasiPembayaranform.setOpaque(false);
        pnlValidasiPembayaranform.setLayout(new java.awt.GridBagLayout());

        lblTagihanDipilih.setText("Tagihan Dipilih");
        lblTagihanDipilih.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTagihanDipilih.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlValidasiPembayaranform.add(lblTagihanDipilih, gridBagConstraints);

        lblValTagihanDipilih.setText("-");
        lblValTagihanDipilih.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValTagihanDipilih.setForeground(new java.awt.Color(15, 32, 65));
        lblValTagihanDipilih.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlValidasiPembayaranform.add(lblValTagihanDipilih, gridBagConstraints);

        lblJumlahBayar.setText("Jumlah Bayar");
        lblJumlahBayar.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJumlahBayar.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlValidasiPembayaranform.add(lblJumlahBayar, gridBagConstraints);

        txtJumlahBayar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtJumlahBayar.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlValidasiPembayaranform.add(txtJumlahBayar, gridBagConstraints);

        lblMetode.setText("Metode");
        lblMetode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMetode.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlValidasiPembayaranform.add(lblMetode, gridBagConstraints);

        cmbMetode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbMetode.setBackground(new java.awt.Color(255, 255, 255));
        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "manual", "bank" }));
        cmbMetode.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlValidasiPembayaranform.add(cmbMetode, gridBagConstraints);

        lblReferensi.setText("Referensi");
        lblReferensi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblReferensi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlValidasiPembayaranform.add(lblReferensi, gridBagConstraints);

        txtReferensi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtReferensi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlValidasiPembayaranform.add(txtReferensi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlValidasiPembayaranisi.add(pnlValidasiPembayaranform, gridBagConstraints);

        pnlAksiValidasiPembayaran.setOpaque(false);
        pnlAksiValidasiPembayaran.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnValidasi.setText("Validasi");
        btnValidasi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnValidasi.setBackground(new java.awt.Color(209, 231, 221));
        btnValidasi.setForeground(new java.awt.Color(15, 81, 50));
        btnValidasi.setFocusPainted(false);
        btnValidasi.setPreferredSize(new java.awt.Dimension(110, 36));
        pnlAksiValidasiPembayaran.add(btnValidasi);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlValidasiPembayaranisi.add(pnlAksiValidasiPembayaran, gridBagConstraints);

        lblPengisiValidasiPembayaran.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlValidasiPembayaranisi.add(lblPengisiValidasiPembayaran, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlValidasiPembayaran.add(pnlValidasiPembayaranisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamankeuangan.add(pnlValidasiPembayaran, gridBagConstraints);

        lblRiwayatPembayaran30Terakhir.setText("Riwayat Pembayaran (30 Terakhir)");
        lblRiwayatPembayaran30Terakhir.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblRiwayatPembayaran30Terakhir.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankeuangan.add(lblRiwayatPembayaran30Terakhir, gridBagConstraints);

        spRiwayatPembayaran30Terakhir.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spRiwayatPembayaran30Terakhir.setPreferredSize(new java.awt.Dimension(100, 200));

        tblRiwayatPembayaran30Terakhir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRiwayatPembayaran30Terakhir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tanggal", "NIM", "Nama", "Jenis", "Jumlah", "Metode", "Referensi", "Divalidasi"
            }
        ));
        tblRiwayatPembayaran30Terakhir.setRowHeight(30);
        tblRiwayatPembayaran30Terakhir.setGridColor(new java.awt.Color(220, 229, 242));
        tblRiwayatPembayaran30Terakhir.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblRiwayatPembayaran30Terakhir.setFillsViewportHeight(true);
        spRiwayatPembayaran30Terakhir.setViewportView(tblRiwayatPembayaran30Terakhir);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankeuangan.add(spRiwayatPembayaran30Terakhir, gridBagConstraints);

        scrKeuangan.setViewportView(pnlHalamankeuangan);

        tabMenu.addTab("Keuangan", scrKeuangan);

        getContentPane().add(tabMenu, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents
    
    private void muatComboPengaturanBiaya() {
    try {
        // periode
        listPeriodeBiaya = periodeVM.daftar();
        cmbPeriode2.removeAllItems();
        cmbPeriode2.addItem("-- pilih periode --");
        for (model.Periode p : listPeriodeBiaya) {
            cmbPeriode2.addItem(p.getTahunAjaran() + " " + p.getSemester());
        }

        // prodi
        listProdiBiaya = prodiVM.daftar();
        cmbProdi4.removeAllItems();
        cmbProdi4.addItem("Semua Prodi");
        for (model.Prodi p : listProdiBiaya) cmbProdi4.addItem(p.getNama());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat combo biaya.");
        e.printStackTrace();
    }
}

private void muatTabelPengaturanBiaya() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarAturanBiaya.getModel();
    t.setRowCount(0);
    try {
        listBiaya = biayaVM.daftar();
        for (model.PengaturanBiaya b : listBiaya) {
            t.addRow(new Object[]{
                b.getId(),
                b.getNamaPeriode(),
                b.getNamaProdi() == null ? "Semua" : b.getNamaProdi(),
                b.getAngkatan() == null ? "Semua" : b.getAngkatan(),
                b.getBiayaRegUlang(),
                b.getBiayaPerSks()
            });
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat tabel biaya.");
        e.printStackTrace();
    }
}
    
    private void muatComboKelas() {
    sedangMuatComboKelas = true;
    try {
        listPeriodeKls = kelasVM.daftarPeriode();
        listMkKls = kelasVM.daftarMkAktif();
        listDosenKls = kelasVM.daftarDosenAktif();
        listRuang = kelasVM.daftarRuang();

        cmbFilterPeriode.removeAllItems();
        cmbFilterPeriode.addItem("Semua");
        cmbPeriode.removeAllItems();
        cmbPeriode.addItem("-- pilih --");
        for (model.Periode p : listPeriodeKls) {
            String label = p.getTahunAjaran() + " " + p.getSemester() + (p.isAktif() ? " (aktif)" : "");
            cmbFilterPeriode.addItem(label);
            cmbPeriode.addItem(label);
        }
        cmbMatakuliah.removeAllItems();
        cmbMatakuliah.addItem("-- pilih --");
        for (model.MataKuliah m : listMkKls) cmbMatakuliah.addItem(m.getKodeMk() + " - " + m.getNama());

        cmbDosenPengampu.removeAllItems();
        cmbDosenPengampu.addItem("-- pilih --");
        for (model.Dosen d : listDosenKls) cmbDosenPengampu.addItem(d.getNama());

        cmbRuang.removeAllItems();
        cmbRuang.addItem("-- pilih --");
        for (model.Ruang r : listRuang) {
            cmbRuang.addItem(r.getKode() + " - " + r.getNama() + " (kap. " + r.getKapasitas() + ")");
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat pilihan kelas.");
        e.printStackTrace();
    } finally {
        sedangMuatComboKelas = false;
    }
}

private void muatKelas() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarKelas.getModel();
    t.setRowCount(0);
    try {
        int fi = cmbFilterPeriode.getSelectedIndex();
        Integer filterId = (fi > 0 && fi - 1 < listPeriodeKls.size()) ? listPeriodeKls.get(fi - 1).getId() : null;
        listKelas = new java.util.ArrayList<>();
        for (model.Kelas k : kelasVM.daftarKelas()) {
            if (filterId == null || k.getPeriodeId() == filterId) listKelas.add(k);
        }
        for (model.Kelas k : listKelas) {
            t.addRow(new Object[]{k.getLabelPeriode(), k.getLabelMk(), k.getNamaKelas(),
                k.getNamaDosen(), k.getKodeRuang(),
                k.getHari() + " " + k.getJamMulai() + "-" + k.getJamSelesai(),
                k.getJumlahTerisi() + "/" + k.getKapasitas()});
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data kelas.");
        e.printStackTrace();
    }
}

private void bersihKelas() {
    txtNamaKelas.setText("");
    txtJamMulaiHhMm.setText("");
    txtJamSelesaiHhMm.setText("");
    txtKapasitas2.setText("");
    cmbHari.setSelectedIndex(0);
    cmbMatakuliah.setSelectedIndex(0);
    cmbDosenPengampu.setSelectedIndex(0);
    cmbRuang.setSelectedIndex(0);
    cmbPeriode.setSelectedIndex(0);
    for (int i = 0; i < listPeriodeKls.size(); i++) {      // pilih periode aktif otomatis
        if (listPeriodeKls.get(i).isAktif()) { cmbPeriode.setSelectedIndex(i + 1); break; }
    }
    kelasIdTerpilih = null;
    tblDaftarKelas.clearSelection();
}
    
    private void muatComboMahasiswa() {
    try {
        listProdiMhs = prodiVM.daftar();
        cmbProdi.removeAllItems();
        cmbProdi.addItem("-- pilih --");
        for (model.Prodi p : listProdiMhs) cmbProdi.addItem(p.getNama());

        listWali = dosenVM.daftar();
        cmbDosenWali.removeAllItems();
        cmbDosenWali.addItem("-- belum ditentukan --");
        for (model.Dosen d : listWali) cmbDosenWali.addItem(d.getNama());
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void muatMahasiswa() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarMahasiswa.getModel();
    t.setRowCount(0);
    try {
        String kw = txtCari.getText().trim().toLowerCase();
        listMhs = new java.util.ArrayList<>();
        for (model.Mahasiswa m : mhsVM.daftar()) {
            if (kw.isEmpty() || m.getNim().toLowerCase().contains(kw)
                             || m.getNama().toLowerCase().contains(kw)) {
                listMhs.add(m);
            }
        }
        for (model.Mahasiswa m : listMhs) {
            t.addRow(new Object[]{m.getNim(), m.getNama(), m.getNamaProdi(), m.getAngkatan(),
                m.getNamaDosenWali() == null ? "-" : m.getNamaDosenWali(),
                m.isAktif() ? "Aktif" : "Nonaktif"});
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data mahasiswa.");
        e.printStackTrace();
    }
}

private void bersihMahasiswa() {
    txtNimJadiUsername.setText("");
    txtNama2.setText("");
    pwdPassword.setText("");
    txtAngkatan.setText("");
    cmbProdi.setSelectedIndex(0);
    cmbDosenWali.setSelectedIndex(0);
    txtBatasAkhirStudiYyyyMmDd.setText("");
    txtTempatLahir.setText("");
    txtTanggalLahirYyyyMmDd.setText("");
    txtNik.setText("");
    txtNoHp.setText("");
    txtEmail.setText("");
    txaAlamat.setText("");
    mhsTerpilih = null;
    btnNonaktifkan.setText("Nonaktifkan");
    tblDaftarMahasiswa.clearSelection();
}
    
    private void muatComboProdiDosen() {
    try {
        listProdiDosen = prodiVM.daftar();
        cmbProdiDosen.removeAllItems();
        cmbProdiDosen.addItem("-- pilih --");
        for (model.Prodi p : listProdiDosen) cmbProdiDosen.addItem(p.getNama());
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void muatDosen() {
    javax.swing.table.DefaultTableModel t =
        (javax.swing.table.DefaultTableModel) tblDaftarDosen.getModel();
    t.setRowCount(0);
    try {
        String kw = txtCariDosen.getText().trim().toLowerCase();
        listDosen = new java.util.ArrayList<>();
        for (model.Dosen d : dosenVM.daftar()) {
            if (kw.isEmpty() || d.getNidn().toLowerCase().contains(kw)
                             || d.getNama().toLowerCase().contains(kw)) {
                listDosen.add(d);
            }
        }
        for (model.Dosen d : listDosen) {
            t.addRow(new Object[]{d.getNidn(), d.getNama(), d.getNamaProdi(),
                d.getJabatan() == null ? "-" : d.getJabatan(),
                d.isAktif() ? "Aktif" : "Nonaktif"});
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data dosen.");
        e.printStackTrace();
    }
}

private void bersihDosen() {
    txtNidnJadiUsername.setText("");
    txtNamaDosen.setText("");
    pwdPasswordDosen.setText("");
    cmbProdiDosen.setSelectedIndex(0);
    txtEmailDosen.setText("");
    txtNoHpDosen.setText("");
    txtJabatan.setText("");
    dosenTerpilih = null;
    btnNonaktifkanDosen.setText("Nonaktifkan");
    tblDaftarDosen.clearSelection();
}
    
    private void muatMk() {
    try {
        listMk = mkVM.daftar();
        listProdiMk = prodiVM.daftar();

        cmbProdi2.removeAllItems();
        cmbProdi2.addItem("-- pilih --");
        for (model.Prodi p : listProdiMk) cmbProdi2.addItem(p.getNama());

        cmbPrasyarat.removeAllItems();
        cmbPrasyarat.addItem("— Tidak ada prasyarat —");
        for (model.MataKuliah m : listMk) cmbPrasyarat.addItem(m.getKodeMk() + " - " + m.getNama());

        javax.swing.table.DefaultTableModel t =
            (javax.swing.table.DefaultTableModel) tblDaftarMatakuliah.getModel();
        t.setRowCount(0);
        for (model.MataKuliah m : listMk) {
            t.addRow(new Object[]{
                m.getKodeMk(), m.getNama(), m.getNamaProdi(), m.getSks(),
                m.getSemesterKurikulum(),
                m.getKodePrasyarat() == null ? "-" : m.getKodePrasyarat(),
                m.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data mata kuliah.");
        e.printStackTrace();
    }
}

private void bersihMk() {
    cmbProdi2.setSelectedIndex(0);
    txtKodeMk.setText("");
    txtNamaMatakuliah.setText("");
    txtSks.setText("");
    txtSemesterKurikulum.setText("");
    cmbPrasyarat.setSelectedIndex(0);
    chkStatus.setSelected(true);
    mkIdTerpilih = null;
    tblDaftarMatakuliah.clearSelection();
}
    
    private void muatPeriode() {
    javax.swing.table.DefaultTableModel m =
        (javax.swing.table.DefaultTableModel) tblDaftarPeriode.getModel();
    m.setRowCount(0);
    try {
        listPeriode = periodeVM.daftar();
        for (model.Periode p : listPeriode) {
            String sem = p.getSemester().substring(0, 1).toUpperCase() + p.getSemester().substring(1);
            m.addRow(new Object[]{
                p.getTahunAjaran(), sem,
                p.getBukaReg() + " s/d " + p.getTutupReg(),
                p.getBukaRmk() + " s/d " + p.getTutupRmk(),
                p.getBukaAdj() + " s/d " + p.getTutupAdj(),
                p.isAktif() ? "Aktif" : "-"
            });
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data periode.");
        e.printStackTrace();
    }
}

private void bersihPeriode() {
    txtTahunAjaran20262027.setText("");
    cmbSemester.setSelectedIndex(0);
    txtBukaRegistrasiUlang.setText("");
    txtTutupRegistrasiUlang.setText("");
    txtBukaRmk.setText("");
    txtTutupRmk.setText("");
    txtBukaAdjustment.setText("");
    txtTutupAdjustment.setText("");
    periodeIdTerpilih = null;
    tblDaftarPeriode.clearSelection();
    btnAktifkan.setText("Aktifkan");
}
    
    private void muatComboFakultas() {
    try {
        listFakultasCombo = fakultasVM.daftar();
        cmbFakultas.removeAllItems();
        cmbFakultas.addItem("-- pilih --");
        for (model.Fakultas f : listFakultasCombo) cmbFakultas.addItem(f.getNama());
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void muatProdi() {
    javax.swing.table.DefaultTableModel m =
        (javax.swing.table.DefaultTableModel) tblDaftarProdi.getModel();
    m.setRowCount(0);
    try {
        listProdi = prodiVM.daftar();
        for (model.Prodi p : listProdi) {
            m.addRow(new Object[]{p.getId(), p.getNamaFakultas(), p.getNama(), p.getJenjang()});
        }
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data prodi.");
        e.printStackTrace();
    }
    muatMk();
}



    
    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        try {
        fakultasVM.simpan(fakultasIdTerpilih, txtNamaFakultas.getText());
        txtNamaFakultas.setText("");
        fakultasIdTerpilih = null;
        tblDaftarFakultas.clearSelection();
        muatFakultas();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
        if (fakultasIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih fakultas di tabel dulu.");
        return;
    }
    try {
        fakultasVM.hapus(fakultasIdTerpilih);
        txtNamaFakultas.setText("");
        fakultasIdTerpilih = null;
        muatFakultas();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnSimpan2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpan2ActionPerformed
        // TODO add your handling code here:
        try {
        int idx = cmbFakultas.getSelectedIndex();
        Integer fakultasId = idx > 0 ? listFakultasCombo.get(idx - 1).getId() : null;
        prodiVM.simpan(prodiIdTerpilih, fakultasId, txtNamaProdi.getText(),
                       cmbJenjang.getSelectedItem().toString());
        txtNamaProdi.setText("");
        cmbFakultas.setSelectedIndex(0);
        prodiIdTerpilih = null;
        tblDaftarProdi.clearSelection();
        muatProdi();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnSimpan2ActionPerformed

    private void btnHapus2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapus2ActionPerformed
        // TODO add your handling code here:
         if (prodiIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih prodi di tabel dulu.");
        return;
    }
    try {
        prodiVM.hapus(prodiIdTerpilih);
        txtNamaProdi.setText("");
        cmbFakultas.setSelectedIndex(0);
        prodiIdTerpilih = null;
        muatProdi();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnHapus2ActionPerformed

    private void btnSimpanPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanPeriodeActionPerformed
        // TODO add your handling code here:
         try {
        periodeVM.simpan(periodeIdTerpilih,
            txtTahunAjaran20262027.getText(),
            cmbSemester.getSelectedItem().toString(),
            txtBukaRegistrasiUlang.getText(), txtTutupRegistrasiUlang.getText(),
            txtBukaRmk.getText(), txtTutupRmk.getText(),
            txtBukaAdjustment.getText(), txtTutupAdjustment.getText());
        bersihPeriode();
        muatPeriode();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnSimpanPeriodeActionPerformed

    private void btnAktifkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAktifkanActionPerformed
        // TODO add your handling code here:
           if (periodeIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih periode di tabel dulu.");
        return;
    }
    try {
        boolean sedangAktif = false;
        for (model.Periode p : listPeriode) {
            if (p.getId() == periodeIdTerpilih) {
                sedangAktif = p.isAktif();
                break;
            }
        }
        if (sedangAktif) periodeVM.nonaktifkan(periodeIdTerpilih);
        else periodeVM.aktifkan(periodeIdTerpilih);
        bersihPeriode();
        muatPeriode();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal mengubah status periode.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnAktifkanActionPerformed

    private void btnHapus6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapus6ActionPerformed
        // TODO add your handling code here:
        if (periodeIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih periode di tabel dulu.");
        return;
    }
    try {
        periodeVM.hapus(periodeIdTerpilih);
        bersihPeriode();
        muatPeriode();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnHapus6ActionPerformed

    private void btnSimpan5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpan5ActionPerformed
        // TODO add your handling code here:
        try {
        int ip = cmbProdi2.getSelectedIndex();
        Integer prodiId = ip > 0 ? listProdiMk.get(ip - 1).getId() : null;
        int iq = cmbPrasyarat.getSelectedIndex();
        Integer prasyaratId = iq > 0 ? listMk.get(iq - 1).getId() : null;

        mkVM.simpan(mkIdTerpilih, prodiId, txtKodeMk.getText(), txtNamaMatakuliah.getText(),
                    txtSks.getText(), txtSemesterKurikulum.getText(),
                    chkStatus.isSelected(), prasyaratId);
        bersihMk();
        muatMk();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnSimpan5ActionPerformed

    private void btnHapus4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapus4ActionPerformed
        // TODO add your handling code here:
        if (mkIdTerpilih == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih mata kuliah di tabel dulu.");
            return;
        }
        try {
            mkVM.hapus(mkIdTerpilih);
            bersihMk();
            muatMk();
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnHapus4ActionPerformed

    private void btnBersihkan2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBersihkan2ActionPerformed
        // TODO add your handling code here:
        bersihMk();
    }//GEN-LAST:event_btnBersihkan2ActionPerformed

    private void btnSimpanDosenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanDosenActionPerformed
        // TODO add your handling code here:
        try {
            int ip = cmbProdiDosen.getSelectedIndex();
            Integer prodiId = ip > 0 ? listProdiDosen.get(ip - 1).getId() : null;
            dosenVM.simpan(dosenTerpilih, prodiId, txtNidnJadiUsername.getText(),
                txtNamaDosen.getText(), new String(pwdPasswordDosen.getPassword()),
                txtEmailDosen.getText(), txtNoHpDosen.getText(), txtJabatan.getText());
            bersihDosen();
            muatDosen();
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnSimpanDosenActionPerformed

    private void btnResetPasswordDosenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPasswordDosenActionPerformed
        // TODO add your handling code here:
        if (dosenTerpilih == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih dosen di tabel dulu.");
            return;
        }
        try {
            dosenVM.resetPassword(dosenTerpilih.getUserId(), new String(pwdPasswordDosen.getPassword()));
            pwdPasswordDosen.setText("");
            javax.swing.JOptionPane.showMessageDialog(this, "Password berhasil diubah.");
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mereset password.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnResetPasswordDosenActionPerformed

    private void btnSimpan4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpan4ActionPerformed
        // TODO add your handling code here:
        try {
            int ip = cmbProdi.getSelectedIndex();
            Integer prodiId = ip > 0 ? listProdiMhs.get(ip - 1).getId() : null;
            int iw = cmbDosenWali.getSelectedIndex();
            Integer waliId = iw > 0 ? listWali.get(iw - 1).getId() : null;

            mhsVM.simpan(mhsTerpilih, prodiId, waliId, txtNimJadiUsername.getText(),
                txtNama2.getText(), new String(pwdPassword.getPassword()),
                txtAngkatan.getText(), txtBatasAkhirStudiYyyyMmDd.getText(),
                txtTempatLahir.getText(), txtTanggalLahirYyyyMmDd.getText(),
                txtNik.getText(), txtNoHp.getText(), txtEmail.getText(), txaAlamat.getText());
            bersihMahasiswa();
            muatMahasiswa();
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnSimpan4ActionPerformed

    private void btnResetPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPasswordActionPerformed
        // TODO add your handling code here:
        if (mhsTerpilih == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih mahasiswa di tabel dulu.");
            return;
        }
        try {
            mhsVM.resetPassword(mhsTerpilih.getUserId(), new String(pwdPassword.getPassword()));
            pwdPassword.setText("");
            javax.swing.JOptionPane.showMessageDialog(this, "Password berhasil diubah.");
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mereset password.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnResetPasswordActionPerformed

    private void btnNonaktifkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNonaktifkanActionPerformed
        // TODO add your handling code here:
        if (mhsTerpilih == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih mahasiswa di tabel dulu.");
            return;
        }
        try {
            mhsVM.setAktif(mhsTerpilih.getUserId(), !mhsTerpilih.isAktif());
            bersihMahasiswa();
            muatMahasiswa();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mengubah status.");
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnNonaktifkanActionPerformed

    private void btnBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBersihkanActionPerformed
        // TODO add your handling code here:
        bersihMahasiswa();
    }//GEN-LAST:event_btnBersihkanActionPerformed

    private void btnNonaktifkanDosenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNonaktifkanDosenActionPerformed
        // TODO add your handling code here:
           if (dosenTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih dosen di tabel dulu.");
        return;
    }
    try {
        dosenVM.setAktif(dosenTerpilih.getUserId(), !dosenTerpilih.isAktif());
        bersihDosen();
        muatDosen();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal mengubah status.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnNonaktifkanDosenActionPerformed

    private void btnSimpanKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanKelasActionPerformed
        // TODO add your handling code here:
         try {
        int ip = cmbPeriode.getSelectedIndex();
        int im = cmbMatakuliah.getSelectedIndex();
        int id = cmbDosenPengampu.getSelectedIndex();
        int ir = cmbRuang.getSelectedIndex();
        kelasVM.simpan(kelasIdTerpilih,
            ip > 0 ? listPeriodeKls.get(ip - 1).getId() : null,
            im > 0 ? listMkKls.get(im - 1).getId() : null,
            id > 0 ? listDosenKls.get(id - 1).getId() : null,
            ir > 0 ? listRuang.get(ir - 1).getId() : null,
            txtNamaKelas.getText(), cmbHari.getSelectedItem().toString(),
            txtJamMulaiHhMm.getText(), txtJamSelesaiHhMm.getText(), txtKapasitas2.getText());
        muatKelas();
        bersihKelas();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnSimpanKelasActionPerformed

    private void btnHapus5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapus5ActionPerformed
        // TODO add your handling code here:
        if (kelasIdTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih kelas di tabel dulu.");
        return;
    }
    try {
        kelasVM.hapus(kelasIdTerpilih);
        muatKelas();
        bersihKelas();
    } catch (IllegalArgumentException e) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal menghapus.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnHapus5ActionPerformed

    private void btnSimpan6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpan6ActionPerformed
        // TODO add your handling code here:
        simpanPengaturanBiaya();
    }//GEN-LAST:event_btnSimpan6ActionPerformed

    private void btnHapus7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapus7ActionPerformed
        // TODO add your handling code here:
        hapusPengaturanBiaya();
    }//GEN-LAST:event_btnHapus7ActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
            // 1. Tampilkan konfirmasi (opsional, biar user gak sengaja klik)
    int jawab = javax.swing.JOptionPane.showConfirmDialog(this, 
        "Apakah Anda yakin ingin logout?", "Konfirmasi Logout", 
        javax.swing.JOptionPane.YES_NO_OPTION);
        
    if (jawab == javax.swing.JOptionPane.YES_OPTION) {
        try {
            // 2. Hapus session user yang sedang login (jika kamu punya class Session)
            // Session.setCurrentUser(null); // Uncomment jika method ini ada
            
            // 3. Buka kembali Form Login
            LoginForm login = new LoginForm();
            login.setLocationRelativeTo(null); // Munculkan di tengah layar
            login.setVisible(true);
            
            // 4. Tutup jendela AdminFrame saat ini
            this.dispose(); 
            
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal logout: " + e.getMessage());
        }
    }
    }//GEN-LAST:event_btnLogoutActionPerformed

    public static void main(String args[]) {
        Tema.pasang();
        java.awt.EventQueue.invokeLater(() -> new AdminFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAktifkan;
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnBersihkan2;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnHapus2;
    private javax.swing.JButton btnHapus3;
    private javax.swing.JButton btnHapus4;
    private javax.swing.JButton btnHapus5;
    private javax.swing.JButton btnHapus6;
    private javax.swing.JButton btnHapus7;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNonaktifkan;
    private javax.swing.JButton btnNonaktifkanDosen;
    private javax.swing.JButton btnResetPassword;
    private javax.swing.JButton btnResetPasswordDosen;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnSimpan2;
    private javax.swing.JButton btnSimpan3;
    private javax.swing.JButton btnSimpan4;
    private javax.swing.JButton btnSimpan5;
    private javax.swing.JButton btnSimpan6;
    private javax.swing.JButton btnSimpanDosen;
    private javax.swing.JButton btnSimpanKelas;
    private javax.swing.JButton btnSimpanPeriode;
    private javax.swing.JButton btnTerapkanFilter;
    private javax.swing.JButton btnTetapkanDosenWali;
    private javax.swing.JButton btnValidasi;
    private javax.swing.JCheckBox chkStatus;
    private javax.swing.JComboBox<String> cmbDosenPengampu;
    private javax.swing.JComboBox<String> cmbDosenWali;
    private javax.swing.JComboBox<String> cmbDosenWali2;
    private javax.swing.JComboBox<String> cmbFakultas;
    private javax.swing.JComboBox<String> cmbFilterPeriode;
    private javax.swing.JComboBox<String> cmbHari;
    private javax.swing.JComboBox<String> cmbJenjang;
    private javax.swing.JComboBox<String> cmbMatakuliah;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JComboBox<String> cmbPeriode2;
    private javax.swing.JComboBox<String> cmbPeriode3;
    private javax.swing.JComboBox<String> cmbPrasyarat;
    private javax.swing.JComboBox<String> cmbProdi;
    private javax.swing.JComboBox<String> cmbProdi2;
    private javax.swing.JComboBox<String> cmbProdi3;
    private javax.swing.JComboBox<String> cmbProdi4;
    private javax.swing.JComboBox<String> cmbProdiDosen;
    private javax.swing.JComboBox<String> cmbRuang;
    private javax.swing.JComboBox<String> cmbSemester;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbStatusDosenWali;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblAngkatan;
    private javax.swing.JLabel lblAngkatan2;
    private javax.swing.JLabel lblAngkatanKosongSemua;
    private javax.swing.JLabel lblBatasAkhirStudiYyyyMmDd;
    private javax.swing.JLabel lblBelumRegistrasiUlang;
    private javax.swing.JLabel lblBiayaPerSks;
    private javax.swing.JLabel lblBiayaRegistrasiUlang;
    private javax.swing.JLabel lblBukaAdjustment;
    private javax.swing.JLabel lblBukaRegistrasiUlang;
    private javax.swing.JLabel lblBukaRmk;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblCariDosen;
    private javax.swing.JLabel lblCariMahasiswa;
    private javax.swing.JLabel lblDaftarAturanBiaya;
    private javax.swing.JLabel lblDaftarDosen;
    private javax.swing.JLabel lblDaftarFakultas;
    private javax.swing.JLabel lblDaftarKelas;
    private javax.swing.JLabel lblDaftarMahasiswa;
    private javax.swing.JLabel lblDaftarMahasiswa2;
    private javax.swing.JLabel lblDaftarMatakuliah;
    private javax.swing.JLabel lblDaftarPeriode;
    private javax.swing.JLabel lblDaftarProdi;
    private javax.swing.JLabel lblDaftarRuang;
    private javax.swing.JLabel lblDaftarTagihan;
    private javax.swing.JLabel lblDashboard;
    private javax.swing.JLabel lblDataAkademik;
    private javax.swing.JLabel lblDataPribadiKontak;
    private javax.swing.JLabel lblDosen;
    private javax.swing.JLabel lblDosenPengampu;
    private javax.swing.JLabel lblDosenRuang;
    private javax.swing.JLabel lblDosenWali;
    private javax.swing.JLabel lblDosenWali2;
    private javax.swing.JLabel lblDosenWali3;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblEmailDosen;
    private javax.swing.JLabel lblFakultas;
    private javax.swing.JLabel lblFilterPeriode;
    private javax.swing.JLabel lblFormatTanggalYyyyMmDd;
    private javax.swing.JLabel lblGedung;
    private javax.swing.JLabel lblHari;
    private javax.swing.JLabel lblIdentitasAkun;
    private javax.swing.JLabel lblIdentitasAkun2;
    private javax.swing.JLabel lblIdentitasKelas;
    private javax.swing.JLabel lblIdentitasPeriode;
    private javax.swing.JLabel lblInformasiMatakuliah;
    private javax.swing.JLabel lblJabatan;
    private javax.swing.JLabel lblJadwalAdjustment;
    private javax.swing.JLabel lblJadwalKapasitas;
    private javax.swing.JLabel lblJadwalRegistrasiUlang;
    private javax.swing.JLabel lblJadwalRmk;
    private javax.swing.JLabel lblJamMulaiHhMm;
    private javax.swing.JLabel lblJamSelesaiHhMm;
    private javax.swing.JLabel lblJenjang;
    private javax.swing.JLabel lblJumlahBayar;
    private javax.swing.JLabel lblKapasitas;
    private javax.swing.JLabel lblKapasitas2;
    private javax.swing.JLabel lblKelasDibuka;
    private javax.swing.JLabel lblKelasDibuka2;
    private javax.swing.JLabel lblKelasPenuh;
    private javax.swing.JLabel lblKelolaUser;
    private javax.swing.JLabel lblKeuangan;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblKodeMk;
    private javax.swing.JLabel lblKontakJabatan;
    private javax.swing.JLabel lblKosongDosen;
    private javax.swing.JLabel lblKosongDosen2;
    private javax.swing.JLabel lblKosongDosenWali;
    private javax.swing.JLabel lblKosongDosenWali2;
    private javax.swing.JLabel lblKosongFakultas;
    private javax.swing.JLabel lblKosongKelasDibuka;
    private javax.swing.JLabel lblKosongKelasDibuka2;
    private javax.swing.JLabel lblKosongMahasiswa;
    private javax.swing.JLabel lblKosongMahasiswa2;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMahasiswa;
    private javax.swing.JLabel lblMasterData;
    private javax.swing.JLabel lblMatakuliah;
    private javax.swing.JLabel lblMatakuliah2;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNama2;
    private javax.swing.JLabel lblNamaDosen;
    private javax.swing.JLabel lblNamaFakultas;
    private javax.swing.JLabel lblNamaKelas;
    private javax.swing.JLabel lblNamaMatakuliah;
    private javax.swing.JLabel lblNamaProdi;
    private javax.swing.JLabel lblNidnJadiUsername;
    private javax.swing.JLabel lblNik;
    private javax.swing.JLabel lblNimJadiUsername;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblNoHpDosen;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPasswordDosen;
    private javax.swing.JLabel lblPengaturanBiaya;
    private javax.swing.JLabel lblPengisiAturanBiaya;
    private javax.swing.JLabel lblPengisiDataAkademik;
    private javax.swing.JLabel lblPengisiDataPribadiKontak;
    private javax.swing.JLabel lblPengisiDosenRuang;
    private javax.swing.JLabel lblPengisiFilter;
    private javax.swing.JLabel lblPengisiFilter2;
    private javax.swing.JLabel lblPengisiIdentitasAkun;
    private javax.swing.JLabel lblPengisiIdentitasDosen;
    private javax.swing.JLabel lblPengisiIdentitasKelas;
    private javax.swing.JLabel lblPengisiIdentitasPeriode;
    private javax.swing.JLabel lblPengisiInformasiMatakuliah;
    private javax.swing.JLabel lblPengisiJadwalAdjustment;
    private javax.swing.JLabel lblPengisiJadwalKapasitas;
    private javax.swing.JLabel lblPengisiJadwalRegistrasiUlang;
    private javax.swing.JLabel lblPengisiJadwalRmk;
    private javax.swing.JLabel lblPengisiKelasDibuka1;
    private javax.swing.JLabel lblPengisiKelasDibuka2;
    private javax.swing.JLabel lblPengisiKelasDibuka3;
    private javax.swing.JLabel lblPengisiKontakJabatan;
    private javax.swing.JLabel lblPengisiPeriodeAkademik1;
    private javax.swing.JLabel lblPengisiPeriodeAkademik2;
    private javax.swing.JLabel lblPengisiPeriodeAkademik3;
    private javax.swing.JLabel lblPengisiPeriodeAkademik4;
    private javax.swing.JLabel lblPengisiValidasiPembayaran;
    private javax.swing.JLabel lblPeriode;
    private javax.swing.JLabel lblPeriode2;
    private javax.swing.JLabel lblPeriode3;
    private javax.swing.JLabel lblPeriodeAkademik;
    private javax.swing.JLabel lblPeriodeAktif;
    private javax.swing.JLabel lblPrasyarat;
    private javax.swing.JLabel lblProdi;
    private javax.swing.JLabel lblProdi2;
    private javax.swing.JLabel lblProdi3;
    private javax.swing.JLabel lblProdi4;
    private javax.swing.JLabel lblProdiDosen;
    private javax.swing.JLabel lblReferensi;
    private javax.swing.JLabel lblRiwayatPembayaran30Terakhir;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblRuang;
    private javax.swing.JLabel lblSemester;
    private javax.swing.JLabel lblSemesterKurikulum;
    private javax.swing.JLabel lblSks;
    private javax.swing.JLabel lblStatDosen;
    private javax.swing.JLabel lblStatKelasDibuka;
    private javax.swing.JLabel lblStatMahasiswa;
    private javax.swing.JLabel lblStatPeriodeAktif;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatus2;
    private javax.swing.JLabel lblStatusDosenWali;
    private javax.swing.JLabel lblSudahRegUlangBelumRmk;
    private javax.swing.JLabel lblTagihanDipilih;
    private javax.swing.JLabel lblTahunAjaran20262027;
    private javax.swing.JLabel lblTanggalLahirYyyyMmDd;
    private javax.swing.JLabel lblTempatLahir;
    private javax.swing.JLabel lblTetapkanDosenWaliUntukMahasi;
    private javax.swing.JLabel lblTutupAdjustment;
    private javax.swing.JLabel lblTutupRegistrasiUlang;
    private javax.swing.JLabel lblTutupRmk;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblValTagihanDipilih;
    private javax.swing.JLabel lblValidasiPembayaran;
    private javax.swing.JPanel pnlAksiDosen;
    private javax.swing.JPanel pnlAksiDosenWali;
    private javax.swing.JPanel pnlAksiFakultas;
    private javax.swing.JPanel pnlAksiFilter;
    private javax.swing.JPanel pnlAksiFilter2;
    private javax.swing.JPanel pnlAksiKelasDibuka;
    private javax.swing.JPanel pnlAksiMahasiswa;
    private javax.swing.JPanel pnlAksiMatakuliah;
    private javax.swing.JPanel pnlAksiPengaturanBiaya;
    private javax.swing.JPanel pnlAksiPeriodeAkademik;
    private javax.swing.JPanel pnlAksiProgramStudi;
    private javax.swing.JPanel pnlAksiRuangKuliah;
    private javax.swing.JPanel pnlAksiValidasiPembayaran;
    private javax.swing.JPanel pnlAturanBiaya;
    private javax.swing.JPanel pnlAturanBiayaform;
    private javax.swing.JPanel pnlAturanBiayaisi;
    private javax.swing.JPanel pnlDashboardstatistik;
    private javax.swing.JPanel pnlDataAkademik;
    private javax.swing.JPanel pnlDataAkademikform;
    private javax.swing.JPanel pnlDataAkademikisi;
    private javax.swing.JPanel pnlDataPribadiKontak;
    private javax.swing.JPanel pnlDataPribadiKontakform;
    private javax.swing.JPanel pnlDataPribadiKontakisi;
    private javax.swing.JPanel pnlDosenRuang;
    private javax.swing.JPanel pnlDosenRuangform;
    private javax.swing.JPanel pnlDosenRuangisi;
    private javax.swing.JPanel pnlDosenWaliform;
    private javax.swing.JPanel pnlDosenform;
    private javax.swing.JPanel pnlFakultasform;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlFilter2;
    private javax.swing.JPanel pnlFilterform;
    private javax.swing.JPanel pnlFilterform2;
    private javax.swing.JPanel pnlFilterisi;
    private javax.swing.JPanel pnlFilterisi2;
    private javax.swing.JPanel pnlHalamandashboard;
    private javax.swing.JPanel pnlHalamandosen;
    private javax.swing.JPanel pnlHalamandosenWali;
    private javax.swing.JPanel pnlHalamanfakultas;
    private javax.swing.JPanel pnlHalamankelasDibuka;
    private javax.swing.JPanel pnlHalamankelolaUser;
    private javax.swing.JPanel pnlHalamankeuangan;
    private javax.swing.JPanel pnlHalamanmahasiswa;
    private javax.swing.JPanel pnlHalamanmasterData;
    private javax.swing.JPanel pnlHalamanmatakuliah;
    private javax.swing.JPanel pnlHalamanpengaturanBiaya;
    private javax.swing.JPanel pnlHalamanperiodeAkademik;
    private javax.swing.JPanel pnlHalamanprogramStudi;
    private javax.swing.JPanel pnlHalamanruangKuliah;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlIdentitasAkun;
    private javax.swing.JPanel pnlIdentitasAkunform;
    private javax.swing.JPanel pnlIdentitasAkunisi;
    private javax.swing.JPanel pnlIdentitasDosen;
    private javax.swing.JPanel pnlIdentitasDosenform;
    private javax.swing.JPanel pnlIdentitasDosenisi;
    private javax.swing.JPanel pnlIdentitasKelas;
    private javax.swing.JPanel pnlIdentitasKelasform;
    private javax.swing.JPanel pnlIdentitasKelasisi;
    private javax.swing.JPanel pnlIdentitasPeriode;
    private javax.swing.JPanel pnlIdentitasPeriodeform;
    private javax.swing.JPanel pnlIdentitasPeriodeisi;
    private javax.swing.JPanel pnlInformasiMatakuliah;
    private javax.swing.JPanel pnlInformasiMatakuliahform;
    private javax.swing.JPanel pnlInformasiMatakuliahisi;
    private javax.swing.JPanel pnlJadwalAdjustment;
    private javax.swing.JPanel pnlJadwalAdjustmentform;
    private javax.swing.JPanel pnlJadwalAdjustmentisi;
    private javax.swing.JPanel pnlJadwalKapasitas;
    private javax.swing.JPanel pnlJadwalKapasitasform;
    private javax.swing.JPanel pnlJadwalKapasitasisi;
    private javax.swing.JPanel pnlJadwalRegistrasiUlang;
    private javax.swing.JPanel pnlJadwalRegistrasiUlangform;
    private javax.swing.JPanel pnlJadwalRegistrasiUlangisi;
    private javax.swing.JPanel pnlJadwalRmk;
    private javax.swing.JPanel pnlJadwalRmkform;
    private javax.swing.JPanel pnlJadwalRmkisi;
    private javax.swing.JPanel pnlKartudosen;
    private javax.swing.JPanel pnlKartukelasDibuka;
    private javax.swing.JPanel pnlKartumahasiswa;
    private javax.swing.JPanel pnlKartuperiodeAktif;
    private javax.swing.JPanel pnlKelasDibukaform;
    private javax.swing.JPanel pnlKelasDibukakol1;
    private javax.swing.JPanel pnlKelasDibukakol2;
    private javax.swing.JPanel pnlKelasDibukakol3;
    private javax.swing.JPanel pnlKelasDibukakolom;
    private javax.swing.JPanel pnlKontakJabatan;
    private javax.swing.JPanel pnlKontakJabatanform;
    private javax.swing.JPanel pnlKontakJabatanisi;
    private javax.swing.JPanel pnlMahasiswaform;
    private javax.swing.JPanel pnlPeriodeAkademikkol1;
    private javax.swing.JPanel pnlPeriodeAkademikkol2;
    private javax.swing.JPanel pnlPeriodeAkademikkol3;
    private javax.swing.JPanel pnlPeriodeAkademikkol4;
    private javax.swing.JPanel pnlPeriodeAkademikkolom;
    private javax.swing.JPanel pnlProgramStudiform;
    private javax.swing.JPanel pnlRuangKuliahform;
    private javax.swing.JPanel pnlValidasiPembayaran;
    private javax.swing.JPanel pnlValidasiPembayaranform;
    private javax.swing.JPanel pnlValidasiPembayaranisi;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JPasswordField pwdPasswordDosen;
    private javax.swing.JScrollPane scrDashboard;
    private javax.swing.JScrollPane scrDosen;
    private javax.swing.JScrollPane scrDosenWali;
    private javax.swing.JScrollPane scrFakultas;
    private javax.swing.JScrollPane scrKelasDibuka;
    private javax.swing.JScrollPane scrKelolaUser;
    private javax.swing.JScrollPane scrKeuangan;
    private javax.swing.JScrollPane scrMahasiswa;
    private javax.swing.JScrollPane scrMasterData;
    private javax.swing.JScrollPane scrMatakuliah;
    private javax.swing.JScrollPane scrPengaturanBiaya;
    private javax.swing.JScrollPane scrPeriodeAkademik;
    private javax.swing.JScrollPane scrProgramStudi;
    private javax.swing.JScrollPane scrRuangKuliah;
    private javax.swing.JScrollPane spAlamat;
    private javax.swing.JScrollPane spBelumRegistrasiUlang;
    private javax.swing.JScrollPane spDaftarAturanBiaya;
    private javax.swing.JScrollPane spDaftarDosen;
    private javax.swing.JScrollPane spDaftarFakultas;
    private javax.swing.JScrollPane spDaftarKelas;
    private javax.swing.JScrollPane spDaftarMahasiswa;
    private javax.swing.JScrollPane spDaftarMahasiswa2;
    private javax.swing.JScrollPane spDaftarMatakuliah;
    private javax.swing.JScrollPane spDaftarPeriode;
    private javax.swing.JScrollPane spDaftarProdi;
    private javax.swing.JScrollPane spDaftarRuang;
    private javax.swing.JScrollPane spDaftarTagihan;
    private javax.swing.JScrollPane spKelasPenuh;
    private javax.swing.JScrollPane spRiwayatPembayaran30Terakhir;
    private javax.swing.JScrollPane spSudahRegUlangBelumRmk;
    private javax.swing.JTabbedPane tabMaster;
    private javax.swing.JTabbedPane tabMenu;
    private javax.swing.JTabbedPane tabUser;
    private javax.swing.JTable tblBelumRegistrasiUlang;
    private javax.swing.JTable tblDaftarAturanBiaya;
    private javax.swing.JTable tblDaftarDosen;
    private javax.swing.JTable tblDaftarFakultas;
    private javax.swing.JTable tblDaftarKelas;
    private javax.swing.JTable tblDaftarMahasiswa;
    private javax.swing.JTable tblDaftarMahasiswa2;
    private javax.swing.JTable tblDaftarMatakuliah;
    private javax.swing.JTable tblDaftarPeriode;
    private javax.swing.JTable tblDaftarProdi;
    private javax.swing.JTable tblDaftarRuang;
    private javax.swing.JTable tblDaftarTagihan;
    private javax.swing.JTable tblKelasPenuh;
    private javax.swing.JTable tblRiwayatPembayaran30Terakhir;
    private javax.swing.JTable tblSudahRegUlangBelumRmk;
    private javax.swing.JTextArea txaAlamat;
    private javax.swing.JTextField txtAngkatan;
    private javax.swing.JTextField txtAngkatan2;
    private javax.swing.JTextField txtAngkatanKosongSemua;
    private javax.swing.JTextField txtBatasAkhirStudiYyyyMmDd;
    private javax.swing.JTextField txtBiayaPerSks;
    private javax.swing.JTextField txtBiayaRegistrasiUlang;
    private javax.swing.JTextField txtBukaAdjustment;
    private javax.swing.JTextField txtBukaRegistrasiUlang;
    private javax.swing.JTextField txtBukaRmk;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtCariDosen;
    private javax.swing.JTextField txtCariMahasiswa;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtEmailDosen;
    private javax.swing.JTextField txtGedung;
    private javax.swing.JTextField txtJabatan;
    private javax.swing.JTextField txtJamMulaiHhMm;
    private javax.swing.JTextField txtJamSelesaiHhMm;
    private javax.swing.JTextField txtJumlahBayar;
    private javax.swing.JTextField txtKapasitas;
    private javax.swing.JTextField txtKapasitas2;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtKodeMk;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNama2;
    private javax.swing.JTextField txtNamaDosen;
    private javax.swing.JTextField txtNamaFakultas;
    private javax.swing.JTextField txtNamaKelas;
    private javax.swing.JTextField txtNamaMatakuliah;
    private javax.swing.JTextField txtNamaProdi;
    private javax.swing.JTextField txtNidnJadiUsername;
    private javax.swing.JTextField txtNik;
    private javax.swing.JTextField txtNimJadiUsername;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JTextField txtNoHpDosen;
    private javax.swing.JTextField txtReferensi;
    private javax.swing.JTextField txtSemesterKurikulum;
    private javax.swing.JTextField txtSks;
    private javax.swing.JTextField txtTahunAjaran20262027;
    private javax.swing.JTextField txtTanggalLahirYyyyMmDd;
    private javax.swing.JTextField txtTempatLahir;
    private javax.swing.JTextField txtTutupAdjustment;
    private javax.swing.JTextField txtTutupRegistrasiUlang;
    private javax.swing.JTextField txtTutupRmk;
    // End of variables declaration//GEN-END:variables
}
