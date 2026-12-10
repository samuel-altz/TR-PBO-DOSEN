package view;

/**
 * SIAKAD - Mahasiswa
 * Form GUI NetBeans (drag & drop) - responsive (GridBagLayout/BorderLayout), ukuran awal 1920 x 1080.
 * Tanpa logika: tambahkan event & DAO sendiri.
 */
public class MahasiswaFrame extends javax.swing.JFrame {

<<<<<<< HEAD
   
    public MahasiswaFrame() {
        initComponents();
        siapkanPortalMahasiswa();
        Tema.pasangScroll(this);
    }


// ===================================== BAGIAN 2 =====================================

private final viewmodel.MahasiswaPortalViewModel portalVM = new viewmodel.MahasiswaPortalViewModel();
private model.Mahasiswa mhs = null;                 // mahasiswa yang sedang login
private model.Periode periodeAktif = null;
private Object[] kstSaya = null;                    // baris KST periode aktif (null = belum ada)
private boolean sedangMuatCombo = false;
private java.util.List<model.Periode> listPeriodeCombo = new java.util.ArrayList<>();
private java.util.List<model.Kelas> listKelasSaya = new java.util.ArrayList<>();
private java.util.List<viewmodel.MahasiswaPortalViewModel.KelasPilihan> listKelasTersedia = new java.util.ArrayList<>();
private java.util.List<Object[]> listKstDetail = new java.util.ArrayList<>();
private java.util.List<Object[]> listPertemuan = new java.util.ArrayList<>();
private java.util.List<Object[]> listTugas = new java.util.ArrayList<>();
private Object[] tugasTerpilih = null;
private java.io.File fileTugas = null;

// ---------- persiapan: dipanggil sekali dari constructor ----------

private void siapkanPortalMahasiswa() {
    try {
        mhs = portalVM.cariMahasiswa(util.Session.getCurrentUser());
        periodeAktif = portalVM.periodeAktif();
        listPeriodeCombo = portalVM.daftarPeriode();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data mahasiswa: " + e.getMessage());
        e.printStackTrace();
        return;
    }
    lblUser.setText(mhs.getNama() + " (" + mhs.getNim() + ")");
    txaDeskripsi.setEditable(false);
    txtFile.setEditable(false);

    // ===== Registrasi Ulang =====
    btnBayar.addActionListener(ev -> bayarRegistrasiUlang());
    btnRegistrasiUlang.addActionListener(ev -> prosesRegistrasiUlang());

    // ===== RMK / KST =====
    txtCariMatakuliah.addKeyListener(new java.awt.event.KeyAdapter() {
        @Override public void keyReleased(java.awt.event.KeyEvent e) { muatRmkKst(); }
    });

    // ===== Tugas =====
    tblDaftarTugas.getSelectionModel().addListSelectionListener(ev -> {
        if (ev.getValueIsAdjusting()) return;
        int r = tblDaftarTugas.getSelectedRow();
        if (r < 0 || r >= listTugas.size()) { bersihDetailTugas(); return; }
        tampilkanDetailTugas(listTugas.get(r));
    });

    // ===== muat data tiap tab saat dibuka =====
    tabMenu.addChangeListener(ev -> {
        java.awt.Component tab = tabMenu.getSelectedComponent();
        if (tab == scrDashboard) muatDashboard();
        else if (tab == scrRegistrasiUlang) muatRegistrasiUlang();
        else if (tab == scrRmkKst) muatRmkKst();
        else if (tab == scrJadwalKuliah) { isiComboPeriode(cmbPeriode); muatJadwal(); }
        else if (tab == scrPresensi) { muatKelasSaya(); isiComboKelas(cmbKelas); muatPresensi(); }
        else if (tab == scrTugas) { muatKelasSaya(); isiComboKelas(cmbKelas2); muatTugas(); }
        else if (tab == scrKhsNilai) { isiComboPeriode(cmbPeriode2); muatKhs(); }
        else if (tab == scrKeuangan) muatKeuangan();
        else if (tab == scrKeaktifan) muatKeaktifan();
        else if (tab == scrProfil) muatProfil();
    });

    muatDashboard();
}

// ---------- helper umum ----------

private void tampilkanError(String judul, Exception e) {
    if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
        javax.swing.JOptionPane.showMessageDialog(this, e.getMessage());
    } else {
        javax.swing.JOptionPane.showMessageDialog(this, judul + ": " + e.getMessage());
        e.printStackTrace();
    }
}

private javax.swing.table.DefaultTableModel kosongkanTabel(javax.swing.JTable t) {
    javax.swing.table.DefaultTableModel m = (javax.swing.table.DefaultTableModel) t.getModel();
    m.setRowCount(0);
    return m;
}

private String rupiah(java.math.BigDecimal v) {
    if (v == null) v = java.math.BigDecimal.ZERO;
    return "Rp " + String.format(new java.util.Locale("id", "ID"), "%,.0f", v);
}

private String teksWaktu(java.util.Date d) {
    return d == null ? "-" : new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(d);
}

private String teksTanggal(java.util.Date d) {
    return d == null ? "-" : new java.text.SimpleDateFormat("dd-MM-yyyy").format(d);
}

private String nilaiAtauStrip(String s) {
    return (s == null || s.isBlank()) ? "-" : s;
}

private String labelStatusSemester(String s) {
    if (s == null) return "-";
    switch (s) {
        case "belum_reg_ulang": return "Belum registrasi ulang";
        case "sudah_reg_ulang": return "Sudah registrasi ulang";
        case "perwalian_disetujui": return "Perwalian disetujui";
        case "rmk_selesai": return "RMK selesai";
        default: return s;
    }
}

private String labelStatusPerwalian(Object[] kst) {
    if (kst == null) return "-";
    String statusPerwalian = (String) kst[3];
    switch (statusPerwalian) {
        case "menunggu": return "Menunggu persetujuan";
        case "disetujui": return "Disetujui";
        case "ditolak": return "Ditolak";
        default: return statusPerwalian;
    }
}

private String labelJenisTagihan(String jenis) {
    return "reg_ulang".equals(jenis) ? "Registrasi ulang" : "pelunasan".equals(jenis) ? "Pelunasan SKS" : jenis;
}

private String labelStatusKirim(String s) {
    if (s == null) return "Belum dikumpulkan";
    return "terlambat".equals(s) ? "Terlambat" : "Tepat waktu";
}

private String labelStatusAbsen(String s) {
    if (s == null) return "-";
    switch (s) {
        case "belum_dibuka": return "Belum dibuka";
        case "dibuka": return "Dibuka";
        case "ditutup": return "Ditutup";
        default: return s;
    }
}

private String labelStatusHadir(String s) {
    return s == null ? "-" : s.substring(0, 1).toUpperCase() + s.substring(1);
}

private String formatCetak(String s) {          // MessageFormat: tanda ' dan { harus di-escape
    return s.replace("'", "''").replace("{", "'{'");
}

private void muatPeriodeAktif() throws Exception {
    periodeAktif = portalVM.periodeAktif();
}

// ---------- combo ----------

private void isiComboPeriode(javax.swing.JComboBox<String> cmb) {
    try {
        listPeriodeCombo = portalVM.daftarPeriode();
    } catch (Exception e) {
        tampilkanError("Gagal memuat periode", e);
        return;
    }
    sedangMuatCombo = true;
    cmb.removeAllItems();
    cmb.addItem("-- pilih --");
    int pilih = 0;
    for (int i = 0; i < listPeriodeCombo.size(); i++) {
        model.Periode p = listPeriodeCombo.get(i);
        cmb.addItem(p.getTahunAjaran() + " " + p.getSemester());
        if (p.isAktif()) pilih = i + 1;
    }
    cmb.setSelectedIndex(pilih);
    sedangMuatCombo = false;
}

private model.Periode periodeTerpilih(javax.swing.JComboBox<String> cmb) {
    int i = cmb.getSelectedIndex();
    return (i > 0 && i - 1 < listPeriodeCombo.size()) ? listPeriodeCombo.get(i - 1) : null;
}

private void muatKelasSaya() {
    listKelasSaya = new java.util.ArrayList<>();
    try {
        muatPeriodeAktif();
        if (periodeAktif != null) listKelasSaya = portalVM.kelasSaya(mhs.getId(), periodeAktif.getId());
    } catch (Exception e) {
        tampilkanError("Gagal memuat kelas", e);
    }
}

private void isiComboKelas(javax.swing.JComboBox<String> cmb) {
    sedangMuatCombo = true;
    cmb.removeAllItems();
    cmb.addItem("-- pilih --");
    for (model.Kelas k : listKelasSaya) cmb.addItem(k.getLabelMk() + " (" + k.getNamaKelas() + ")");
    cmb.setSelectedIndex(listKelasSaya.isEmpty() ? 0 : 1);
    sedangMuatCombo = false;
}

private model.Kelas kelasTerpilih(javax.swing.JComboBox<String> cmb) {
    int i = cmb.getSelectedIndex();
    return (i > 0 && i - 1 < listKelasSaya.size()) ? listKelasSaya.get(i - 1) : null;
}

// ---------- Dashboard ----------

private void muatDashboard() {
    try {
        muatPeriodeAktif();
        lblValNim.setText(mhs.getNim());
        lblValNama.setText(mhs.getNama());
        lblValProdi.setText(mhs.getNamaProdi());
        lblValAngkatan.setText(String.valueOf(mhs.getAngkatan()));
        lblValDosenWali.setText(nilaiAtauStrip(mhs.getNamaDosenWali()));
        lblValBatasAkhirStudi.setText(mhs.getBatasAkhirStudi() == null ? "-" : mhs.getBatasAkhirStudi().toString());

        viewmodel.MahasiswaPortalViewModel.Khs khs = portalVM.hitungKhs(mhs.getId(), null);
        lblStatIpk.setText(String.format(java.util.Locale.US, "%.2f", khs.ipk));
        lblStatSksLulus.setText(String.valueOf(khs.sksLulus));
        lblStatPoinKeaktifan.setText(String.valueOf(portalVM.totalPoinKeaktifan(mhs.getId())));

        javax.swing.table.DefaultTableModel t = kosongkanTabel(tblJadwalHariIni);
        if (periodeAktif == null) {
            lblStatStatusSemester.setText("Belum ada periode aktif");
            return;
        }
        Object[] kst = portalVM.kst(mhs.getId(), periodeAktif.getId());
        lblStatStatusSemester.setText(kst == null ? "Belum registrasi ulang" : labelStatusSemester((String) kst[5]));

        String hari = viewmodel.MahasiswaPortalViewModel.hariIni();
        for (model.Kelas k : portalVM.kelasSaya(mhs.getId(), periodeAktif.getId())) {
            if (!k.getHari().equals(hari)) continue;
            t.addRow(new Object[]{k.getJamMulai() + "-" + k.getJamSelesai(), k.getLabelMk(),
                k.getNamaKelas(), k.getKodeRuang(), k.getNamaDosen()});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat dashboard", e);
    }
}

// ---------- Registrasi Ulang ----------

private void muatRegistrasiUlang() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblTagihanRegistrasiUlang);
    try {
        muatPeriodeAktif();
        if (periodeAktif == null) {
            lblValPeriodeAktif.setText("-");
            lblValJadwalRegUlang.setText("-");
            lblValStatusRegistrasi.setText("-");
            return;
        }
        portalVM.siapkanTagihanRegUlang(mhs, periodeAktif);
        lblValPeriodeAktif.setText(periodeAktif.getTahunAjaran() + " " + periodeAktif.getSemester());
        lblValJadwalRegUlang.setText(periodeAktif.getBukaReg() + " s/d " + periodeAktif.getTutupReg());
        lblValStatusRegistrasi.setText(portalVM.sudahRegistrasiUlang(mhs.getId(), periodeAktif.getId())
                ? "Sudah registrasi ulang" : "Belum registrasi ulang");

        for (Object[] r : portalVM.tagihan(mhs.getId())) {
            if ((Integer) r[1] != periodeAktif.getId()) continue;
            t.addRow(new Object[]{r[2], labelJenisTagihan((String) r[3]), rupiah((java.math.BigDecimal) r[5]),
                rupiah((java.math.BigDecimal) r[6]), "lunas".equals(r[7]) ? "Lunas" : "Belum lunas"});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat registrasi ulang", e);
    }
}

private void bayarRegistrasiUlang() {
    try {
        int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
            "Bayar sisa tagihan registrasi ulang sekarang?", "Konfirmasi Pembayaran",
            javax.swing.JOptionPane.YES_NO_OPTION);
        if (jawab != javax.swing.JOptionPane.YES_OPTION) return;
        muatPeriodeAktif();
        portalVM.bayarRegUlang(mhs, periodeAktif, String.valueOf(cmbMetodeBayar.getSelectedItem()),
                txtReferensi.getText());
        txtReferensi.setText("");
        javax.swing.JOptionPane.showMessageDialog(this, "Pembayaran berhasil dicatat.");
        muatRegistrasiUlang();
    } catch (Exception e) {
        tampilkanError("Gagal membayar", e);
    }
}

private void prosesRegistrasiUlang() {
    try {
        muatPeriodeAktif();
        portalVM.registrasiUlang(mhs, periodeAktif);
        javax.swing.JOptionPane.showMessageDialog(this, "Registrasi ulang berhasil. Silakan lanjut ke RMK / KST.");
        muatRegistrasiUlang();
    } catch (Exception e) {
        tampilkanError("Gagal registrasi ulang", e);
    }
}

// ---------- RMK / KST ----------

private void muatRmkKst() {
    javax.swing.table.DefaultTableModel tersedia = kosongkanTabel(tblKelasTersedia);
    javax.swing.table.DefaultTableModel diambil = kosongkanTabel(tblKelasDiambilKst);
    listKelasTersedia = new java.util.ArrayList<>();
    listKstDetail = new java.util.ArrayList<>();
    btnAmbilKelas.setEnabled(false);
    btnHapusKelas.setEnabled(false);
    
    try {
        muatPeriodeAktif();
        lblStatDosenWali.setText(nilaiAtauStrip(mhs.getNamaDosenWali()));
        if (periodeAktif == null) {
            kstSaya = null;
            lblStatTotalSks.setText("0");
            lblStatBatasSks.setText("-");
            lblStatStatusPerwalian.setText("-");
            return;
        }
        kstSaya = portalVM.kst(mhs.getId(), periodeAktif.getId());
        boolean bisaUbah = viewmodel.MahasiswaPortalViewModel.kstBisaDiubah(kstSaya);
        btnAmbilKelas.setEnabled(bisaUbah);
        btnHapusKelas.setEnabled(bisaUbah);
        if (kstSaya == null) {
            lblStatTotalSks.setText("0");
            lblStatBatasSks.setText("21");
            lblStatStatusPerwalian.setText("Belum registrasi ulang");
        } else {
            lblStatTotalSks.setText(String.valueOf(kstSaya[1]));
            lblStatBatasSks.setText(String.valueOf(kstSaya[2]));
            lblStatStatusPerwalian.setText(labelStatusPerwalian(kstSaya));
            listKstDetail = portalVM.kstDetail((Integer) kstSaya[0]);
        }

        listKelasTersedia = portalVM.kelasTersedia(mhs, periodeAktif, txtCariMatakuliah.getText());
        for (viewmodel.MahasiswaPortalViewModel.KelasPilihan p : listKelasTersedia) {
            model.Kelas k = p.kelas;
            tersedia.addRow(new Object[]{p.mk.getKodeMk(), p.mk.getNama(), p.mk.getSks(), k.getNamaKelas(),
                k.getHari(), k.getJamMulai() + "-" + k.getJamSelesai(), k.getKodeRuang(), k.getNamaDosen(),
                k.getJumlahTerisi() + "/" + k.getKapasitas()});
        }
        for (Object[] r : listKstDetail) {
            diambil.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5], teksWaktu((java.util.Date) r[6])});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat RMK / KST", e);
    }
}

private void ambilKelasTerpilih() {
    int r = tblKelasTersedia.getSelectedRow();
    if (r < 0 || r >= listKelasTersedia.size()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih kelas di tabel Kelas Tersedia dulu.");
        return;
    }
    try {
        portalVM.ambilKelas(mhs, periodeAktif, listKelasTersedia.get(r));
        muatRmkKst();
    } catch (Exception e) {
        tampilkanError("Gagal mengambil kelas", e);
        muatRmkKst(); // kapasitas bisa berubah, segarkan tabel
    }
}

private void hapusKelasTerpilih() {
    int r = tblKelasDiambilKst.getSelectedRow();
    if (r < 0 || r >= listKstDetail.size()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih kelas di tabel Kelas Diambil dulu.");
        return;
    }
    int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
        "Hapus kelas \"" + listKstDetail.get(r)[2] + "\" dari KST?", "Konfirmasi",
        javax.swing.JOptionPane.YES_NO_OPTION);
    if (jawab != javax.swing.JOptionPane.YES_OPTION) return;
    try {
        portalVM.hapusKelas(mhs, periodeAktif, (Integer) listKstDetail.get(r)[0]);
        muatRmkKst();
    } catch (Exception e) {
        tampilkanError("Gagal menghapus kelas", e);
    }
}

private void ajukanKst() {
    int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
        "Ajukan KST ke dosen wali? Setelah diajukan KST tidak bisa diubah.", "Konfirmasi",
        javax.swing.JOptionPane.YES_NO_OPTION);
    if (jawab != javax.swing.JOptionPane.YES_OPTION) return;
    try {
        portalVM.ajukanKeDosenWali(mhs, periodeAktif);
        javax.swing.JOptionPane.showMessageDialog(this, "KST berhasil diajukan ke dosen wali.");
        muatRmkKst();
    } catch (Exception e) {
        tampilkanError("Gagal mengajukan KST", e);
    }
}

private void cetakTabel(javax.swing.JTable tabel, String judul) {
    try {
        if (tabel.getRowCount() == 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
            return;
        }
        tabel.print(javax.swing.JTable.PrintMode.FIT_WIDTH,
            new java.text.MessageFormat(formatCetak(judul)), new java.text.MessageFormat("Halaman {0}"));
    } catch (java.awt.print.PrinterException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal mencetak: " + e.getMessage());
    }
}

// ---------- Jadwal Kuliah ----------

private void muatJadwal() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblJadwal);
    model.Periode p = periodeTerpilih(cmbPeriode);
    if (p == null) return;
    try {
        for (model.Kelas k : portalVM.kelasSaya(mhs.getId(), p.getId())) {
            t.addRow(new Object[]{k.getHari(), k.getJamMulai() + "-" + k.getJamSelesai(),
                viewmodel.MahasiswaPortalViewModel.kodeMk(k), viewmodel.MahasiswaPortalViewModel.namaMk(k),
                k.getNamaKelas(), k.getKodeRuang(), k.getNamaDosen()});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat jadwal", e);
    }
}

// ---------- Presensi ----------

private void muatPresensi() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblRiwayatPresensi);
    listPertemuan = new java.util.ArrayList<>();
    model.Kelas k = kelasTerpilih(cmbKelas);
    if (k != null) {
        try {
            listPertemuan = portalVM.riwayatPresensi(mhs.getId(), k.getId());
            for (Object[] r : listPertemuan) {
                t.addRow(new Object[]{r[1], teksTanggal((java.util.Date) r[2]), nilaiAtauStrip((String) r[3]),
                    labelStatusAbsen((String) r[4]), labelStatusHadir((String) r[5]),
                    teksWaktu((java.util.Date) r[6])});
            }
        } catch (Exception e) {
            tampilkanError("Gagal memuat presensi", e);
        }
    }
    int[] n = viewmodel.MahasiswaPortalViewModel.ringkasPresensi(listPertemuan);
    lblStatHadir.setText(String.valueOf(n[0]));
    lblStatIzin.setText(String.valueOf(n[1]));
    lblStatSakit.setText(String.valueOf(n[2]));
    lblStatAlpa.setText(String.valueOf(n[3]));
}

private void absenSekarang() {
    if (kelasTerpilih(cmbKelas) == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih kelas dulu.");
        return;
    }
    try {
        portalVM.absenSekarang(mhs, listPertemuan);
        javax.swing.JOptionPane.showMessageDialog(this, "Absensi berhasil dicatat (hadir).");
    } catch (Exception e) {
        tampilkanError("Gagal absen", e);
    }
    muatPresensi();
}

// ---------- Tugas ----------

private void muatTugas() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblDaftarTugas);
    listTugas = new java.util.ArrayList<>();
    bersihDetailTugas();
    model.Kelas k = kelasTerpilih(cmbKelas2);
    if (k == null) return;
    try {
        listTugas = portalVM.daftarTugas(mhs.getId(), k.getId());
        for (Object[] r : listTugas) {
            t.addRow(new Object[]{r[1], teksWaktu((java.util.Date) r[2]), "file".equals(r[3]) ? "File" : "Teks",
                nilaiAtauStrip((String) r[4]), labelStatusKirim((String) r[7]),
                r[8] == null ? "-" : r[8].toString()});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat tugas", e);
    }
}

private void bersihDetailTugas() {
    tugasTerpilih = null;
    fileTugas = null;
    lblValJudul.setText("-");
    txaDeskripsi.setText("");
    lblValDeadline.setText("-");
    lblValTipePengumpulan.setText("-");
    lblValNilai.setText("-");
    lblValKomentarDosen.setText("-");
    txaJawabanTeks.setText("");
    txtFile.setText("");
}

private void tampilkanDetailTugas(Object[] r) {
    tugasTerpilih = r;
    fileTugas = null;
    lblValJudul.setText((String) r[1]);
    txaDeskripsi.setText(r[6] == null ? "" : (String) r[6]);
    lblValDeadline.setText(teksWaktu((java.util.Date) r[2]));
    lblValTipePengumpulan.setText("file".equals(r[3])
        ? "File" + (r[4] == null ? "" : " (" + r[4] + ", maks " + r[5] + " MB)") : "Teks");
    lblValNilai.setText(r[8] == null ? "-" : r[8].toString());
    lblValKomentarDosen.setText(nilaiAtauStrip((String) r[9]));
    txaJawabanTeks.setText(r[10] == null ? "" : (String) r[10]);
    txtFile.setText(r[11] == null ? "" : (String) r[11]);
}

private void pilihFileTugas() {
    if (tugasTerpilih == null) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih tugas di tabel dulu.");
        return;
    }
    javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
    if (fc.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
        fileTugas = fc.getSelectedFile();
        txtFile.setText(fileTugas.getAbsolutePath());
    }
}

private void kirimTugasTerpilih() {
    try {
        portalVM.kirimTugas(mhs, tugasTerpilih, fileTugas, txaJawabanTeks.getText());
        javax.swing.JOptionPane.showMessageDialog(this, "Tugas berhasil dikirim.");
        muatTugas();
    } catch (Exception e) {
        tampilkanError("Gagal mengirim tugas", e);
    }
}

// ---------- KHS / Nilai ----------

private void muatKhs() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblKartuHasilStudi);
    model.Periode p = periodeTerpilih(cmbPeriode2);
    try {
        viewmodel.MahasiswaPortalViewModel.Khs khs = portalVM.hitungKhs(mhs.getId(), p == null ? null : p.getId());
        for (Object[] r : khs.baris) {
            t.addRow(new Object[]{r[0], r[1], r[2], r[3] == null ? "-" : r[3], nilaiAtauStrip((String) r[4]),
                r[5] == null ? "-" : r[5]});
        }
        lblStatIpSemester.setText(String.format(java.util.Locale.US, "%.2f", khs.ipSemester));
        lblStatIpk2.setText(String.format(java.util.Locale.US, "%.2f", khs.ipk));
        lblStatSksSemester.setText(String.valueOf(khs.sksSemester));
    } catch (Exception e) {
        tampilkanError("Gagal memuat KHS", e);
    }
}

// ---------- Keuangan ----------

private void muatKeuangan() {
    javax.swing.table.DefaultTableModel tg = kosongkanTabel(tblTagihan);
    javax.swing.table.DefaultTableModel rw = kosongkanTabel(tblRiwayatPembayaran);
    try {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO, dibayar = java.math.BigDecimal.ZERO;
        for (Object[] r : portalVM.tagihan(mhs.getId())) {
            java.math.BigDecimal jumlah = (java.math.BigDecimal) r[5], sudah = (java.math.BigDecimal) r[6];
            total = total.add(jumlah);
            dibayar = dibayar.add(sudah);
            tg.addRow(new Object[]{r[2], labelJenisTagihan((String) r[3]), r[4] == null ? "-" : r[4],
                rupiah(jumlah), rupiah(sudah), "lunas".equals(r[7]) ? "Lunas" : "Belum lunas",
                teksWaktu((java.util.Date) r[8])});
        }
        lblStatTotalTagihan.setText(rupiah(total));
        lblStatSudahDibayar.setText(rupiah(dibayar));
        lblStatSisa.setText(rupiah(total.subtract(dibayar)));

        for (Object[] r : portalVM.riwayatPembayaran(mhs.getId())) {
            rw.addRow(new Object[]{teksWaktu((java.util.Date) r[0]), rupiah((java.math.BigDecimal) r[1]),
                r[2], nilaiAtauStrip((String) r[3])});
        }
    } catch (Exception e) {
        tampilkanError("Gagal memuat keuangan", e);
    }
}

// ---------- Keaktifan ----------

private void muatKeaktifan() {
    javax.swing.table.DefaultTableModel t = kosongkanTabel(tblDaftarKeaktifan);
    try {
        int total = 0;
        for (Object[] r : portalVM.keaktifan(mhs.getId())) {
            t.addRow(new Object[]{r[0], r[1], nilaiAtauStrip((String) r[2]), r[3]});
            total += (Integer) r[3];
        }
        lblStatTotalPoin.setText(String.valueOf(total));
    } catch (Exception e) {
        tampilkanError("Gagal memuat keaktifan", e);
    }
}

// ---------- Profil ----------

private void muatProfil() {
    lblValNim2.setText(mhs.getNim());
    lblValNama2.setText(mhs.getNama());
    lblValNik.setText(nilaiAtauStrip(mhs.getNik()));
    lblValTempatLahir.setText(nilaiAtauStrip(mhs.getTempatLahir()));
    lblValTanggalLahir.setText(mhs.getTglLahir() == null ? "-" : mhs.getTglLahir().toString());
    lblValAngkatan2.setText(String.valueOf(mhs.getAngkatan()));
    txtNoHp.setText(mhs.getNoHp() == null ? "" : mhs.getNoHp());
    txtEmail.setText(mhs.getEmail() == null ? "" : mhs.getEmail());
    txaAlamat.setText(mhs.getAlamat() == null ? "" : mhs.getAlamat());
    pwdPasswordLama.setText("");
    pwdPasswordBaru.setText("");
    pwdKonfirmasiPassword.setText("");
}

private void simpanProfil() {
    try {
        portalVM.simpanProfil(mhs, txtNoHp.getText(), txtEmail.getText(), txaAlamat.getText());
        mhs = portalVM.cariMahasiswa(util.Session.getCurrentUser());
        javax.swing.JOptionPane.showMessageDialog(this, "Profil berhasil disimpan.");
        muatProfil();
    } catch (Exception e) {
        tampilkanError("Gagal menyimpan profil", e);
    }
}

private void gantiPassword() {
    try {
        model.User baru = portalVM.gantiPassword(util.Session.getCurrentUser(),
            new String(pwdPasswordLama.getPassword()), new String(pwdPasswordBaru.getPassword()),
            new String(pwdKonfirmasiPassword.getPassword()));
        util.Session.setCurrentUser(baru);
        javax.swing.JOptionPane.showMessageDialog(this, "Password berhasil diganti.");
        pwdPasswordLama.setText("");
        pwdPasswordBaru.setText("");
        pwdKonfirmasiPassword.setText("");
    } catch (Exception e) {
        tampilkanError("Gagal mengganti password", e);
    }
}

=======
    public MahasiswaFrame() {
        initComponents();
        Tema.pasangScroll(this);
    }

>>>>>>> origin/dosen
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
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
        pnlKartuipk = new javax.swing.JPanel();
        lblIpk = new javax.swing.JLabel();
        lblStatIpk = new javax.swing.JLabel();
        pnlKartusksLulus = new javax.swing.JPanel();
        lblSksLulus = new javax.swing.JLabel();
        lblStatSksLulus = new javax.swing.JLabel();
        pnlKartustatusSemester = new javax.swing.JPanel();
        lblStatusSemester = new javax.swing.JLabel();
        lblStatStatusSemester = new javax.swing.JLabel();
        pnlKartupoinKeaktifan = new javax.swing.JPanel();
        lblPoinKeaktifan = new javax.swing.JLabel();
        lblStatPoinKeaktifan = new javax.swing.JLabel();
        pnlProfil = new javax.swing.JPanel();
        pnlProfilisi = new javax.swing.JPanel();
        lblProfilMahasiswa = new javax.swing.JLabel();
        pnlProfilform = new javax.swing.JPanel();
        lblNim = new javax.swing.JLabel();
        lblValNim = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        lblValNama = new javax.swing.JLabel();
        lblProdi = new javax.swing.JLabel();
        lblValProdi = new javax.swing.JLabel();
        lblAngkatan = new javax.swing.JLabel();
        lblValAngkatan = new javax.swing.JLabel();
        lblDosenWali = new javax.swing.JLabel();
        lblValDosenWali = new javax.swing.JLabel();
        lblBatasAkhirStudi = new javax.swing.JLabel();
        lblValBatasAkhirStudi = new javax.swing.JLabel();
        lblPengisiProfil = new javax.swing.JLabel();
        lblJadwalHariIni = new javax.swing.JLabel();
        spJadwalHariIni = new javax.swing.JScrollPane();
        tblJadwalHariIni = new javax.swing.JTable();
        scrRegistrasiUlang = new javax.swing.JScrollPane();
        pnlHalamanregistrasiUlang = new javax.swing.JPanel();
        lblRegistrasiUlang = new javax.swing.JLabel();
        pnlStatus = new javax.swing.JPanel();
        pnlStatusisi = new javax.swing.JPanel();
        pnlStatusform = new javax.swing.JPanel();
        lblPeriodeAktif = new javax.swing.JLabel();
        lblValPeriodeAktif = new javax.swing.JLabel();
        lblJadwalRegUlang = new javax.swing.JLabel();
        lblValJadwalRegUlang = new javax.swing.JLabel();
        lblStatusRegistrasi = new javax.swing.JLabel();
        lblValStatusRegistrasi = new javax.swing.JLabel();
        lblPengisiStatus = new javax.swing.JLabel();
        lblTagihanRegistrasiUlang = new javax.swing.JLabel();
        spTagihanRegistrasiUlang = new javax.swing.JScrollPane();
        tblTagihanRegistrasiUlang = new javax.swing.JTable();
        pnlRegistrasiUlangform = new javax.swing.JPanel();
        lblMetodeBayar = new javax.swing.JLabel();
        cmbMetodeBayar = new javax.swing.JComboBox<>();
        lblReferensi = new javax.swing.JLabel();
        txtReferensi = new javax.swing.JTextField();
        lblKosongRegistrasiUlang = new javax.swing.JLabel();
        pnlAksiRegistrasiUlang = new javax.swing.JPanel();
        btnBayar = new javax.swing.JButton();
        btnRegistrasiUlang = new javax.swing.JButton();
        scrRmkKst = new javax.swing.JScrollPane();
        pnlHalamanrmkKst = new javax.swing.JPanel();
        lblRmkKst = new javax.swing.JLabel();
        pnlRmkKststatistik = new javax.swing.JPanel();
        pnlKartutotalSks = new javax.swing.JPanel();
        lblTotalSks = new javax.swing.JLabel();
        lblStatTotalSks = new javax.swing.JLabel();
        pnlKartubatasSks = new javax.swing.JPanel();
        lblBatasSks = new javax.swing.JLabel();
        lblStatBatasSks = new javax.swing.JLabel();
        pnlKartustatusPerwalian = new javax.swing.JPanel();
        lblStatusPerwalian = new javax.swing.JLabel();
        lblStatStatusPerwalian = new javax.swing.JLabel();
        pnlKartudosenWali = new javax.swing.JPanel();
        lblDosenWali2 = new javax.swing.JLabel();
        lblStatDosenWali = new javax.swing.JLabel();
        pnlRmkKstform = new javax.swing.JPanel();
        lblCariMatakuliah = new javax.swing.JLabel();
        txtCariMatakuliah = new javax.swing.JTextField();
        lblKosongRmkKst = new javax.swing.JLabel();
        lblKosongRmkKst2 = new javax.swing.JLabel();
        lblKelasTersedia = new javax.swing.JLabel();
        spKelasTersedia = new javax.swing.JScrollPane();
        tblKelasTersedia = new javax.swing.JTable();
        pnlAksiRmkKst = new javax.swing.JPanel();
        btnAmbilKelas = new javax.swing.JButton();
        lblKelasDiambilKst = new javax.swing.JLabel();
        spKelasDiambilKst = new javax.swing.JScrollPane();
        tblKelasDiambilKst = new javax.swing.JTable();
        pnlAksiRmkKst2 = new javax.swing.JPanel();
        btnHapusKelas = new javax.swing.JButton();
<<<<<<< HEAD
        btnCetakKst = new javax.swing.JButton();
=======
        btnAjukanKeDosenWali = new javax.swing.JButton();
        btnCetakKst = new javax.swing.JButton();
        lblCatatanDosenWali = new javax.swing.JLabel();
        spCatatanDosenWali = new javax.swing.JScrollPane();
        txaCatatanDosenWali = new javax.swing.JTextArea();
>>>>>>> origin/dosen
        scrJadwalKuliah = new javax.swing.JScrollPane();
        pnlHalamanjadwalKuliah = new javax.swing.JPanel();
        lblJadwalKuliah = new javax.swing.JLabel();
        pnlJadwalKuliahform = new javax.swing.JPanel();
        lblPeriode = new javax.swing.JLabel();
        cmbPeriode = new javax.swing.JComboBox<>();
        lblKosongJadwalKuliah = new javax.swing.JLabel();
        lblKosongJadwalKuliah2 = new javax.swing.JLabel();
        lblJadwal = new javax.swing.JLabel();
        spJadwal = new javax.swing.JScrollPane();
        tblJadwal = new javax.swing.JTable();
        scrPresensi = new javax.swing.JScrollPane();
        pnlHalamanpresensi = new javax.swing.JPanel();
        lblPresensi = new javax.swing.JLabel();
        pnlPresensiform = new javax.swing.JPanel();
        lblKelas = new javax.swing.JLabel();
        cmbKelas = new javax.swing.JComboBox<>();
        lblKosongPresensi = new javax.swing.JLabel();
        lblKosongPresensi2 = new javax.swing.JLabel();
        pnlPresensistatistik = new javax.swing.JPanel();
        pnlKartuhadir = new javax.swing.JPanel();
        lblHadir = new javax.swing.JLabel();
        lblStatHadir = new javax.swing.JLabel();
        pnlKartuizin = new javax.swing.JPanel();
        lblIzin = new javax.swing.JLabel();
        lblStatIzin = new javax.swing.JLabel();
        pnlKartusakit = new javax.swing.JPanel();
        lblSakit = new javax.swing.JLabel();
        lblStatSakit = new javax.swing.JLabel();
        pnlKartualpa = new javax.swing.JPanel();
        lblAlpa = new javax.swing.JLabel();
        lblStatAlpa = new javax.swing.JLabel();
        lblRiwayatPresensi = new javax.swing.JLabel();
        spRiwayatPresensi = new javax.swing.JScrollPane();
        tblRiwayatPresensi = new javax.swing.JTable();
        pnlAksiPresensi = new javax.swing.JPanel();
        btnAbsenSekarang = new javax.swing.JButton();
        scrTugas = new javax.swing.JScrollPane();
        pnlHalamantugas = new javax.swing.JPanel();
        lblTugas = new javax.swing.JLabel();
        pnlTugasform = new javax.swing.JPanel();
        lblKelas2 = new javax.swing.JLabel();
        cmbKelas2 = new javax.swing.JComboBox<>();
        lblKosongTugas = new javax.swing.JLabel();
        lblKosongTugas2 = new javax.swing.JLabel();
        lblDaftarTugas = new javax.swing.JLabel();
        spDaftarTugas = new javax.swing.JScrollPane();
        tblDaftarTugas = new javax.swing.JTable();
        pnlDetail = new javax.swing.JPanel();
        pnlDetailisi = new javax.swing.JPanel();
        pnlDetailform = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblValJudul = new javax.swing.JLabel();
        lblDeadline = new javax.swing.JLabel();
        lblValDeadline = new javax.swing.JLabel();
        lblTipePengumpulan = new javax.swing.JLabel();
        lblValTipePengumpulan = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        spDeskripsi = new javax.swing.JScrollPane();
        txaDeskripsi = new javax.swing.JTextArea();
        lblPengisiDetail = new javax.swing.JLabel();
        pnlTugasform2 = new javax.swing.JPanel();
        lblFile = new javax.swing.JLabel();
        txtFile = new javax.swing.JTextField();
        lblKosongTugas3 = new javax.swing.JLabel();
        pnlAksiTugas = new javax.swing.JPanel();
        btnPilihFile = new javax.swing.JButton();
        lblJawabanTeks = new javax.swing.JLabel();
        spJawabanTeks = new javax.swing.JScrollPane();
        txaJawabanTeks = new javax.swing.JTextArea();
        pnlAksiTugas2 = new javax.swing.JPanel();
        btnKirimTugas = new javax.swing.JButton();
        pnlTugasform3 = new javax.swing.JPanel();
        lblNilai = new javax.swing.JLabel();
        lblValNilai = new javax.swing.JLabel();
        lblKomentarDosen = new javax.swing.JLabel();
        lblValKomentarDosen = new javax.swing.JLabel();
        scrKhsNilai = new javax.swing.JScrollPane();
        pnlHalamankhsNilai = new javax.swing.JPanel();
        lblKhsNilai = new javax.swing.JLabel();
        pnlKhsNilaiform = new javax.swing.JPanel();
        lblPeriode2 = new javax.swing.JLabel();
        cmbPeriode2 = new javax.swing.JComboBox<>();
        lblKosongKhsNilai = new javax.swing.JLabel();
        lblKosongKhsNilai2 = new javax.swing.JLabel();
        pnlKhsNilaistatistik = new javax.swing.JPanel();
        pnlKartuipSemester = new javax.swing.JPanel();
        lblIpSemester = new javax.swing.JLabel();
        lblStatIpSemester = new javax.swing.JLabel();
        pnlKartuipk2 = new javax.swing.JPanel();
        lblIpk2 = new javax.swing.JLabel();
        lblStatIpk2 = new javax.swing.JLabel();
        pnlKartusksSemester = new javax.swing.JPanel();
        lblSksSemester = new javax.swing.JLabel();
        lblStatSksSemester = new javax.swing.JLabel();
        lblKartuHasilStudi = new javax.swing.JLabel();
        spKartuHasilStudi = new javax.swing.JScrollPane();
        tblKartuHasilStudi = new javax.swing.JTable();
        pnlAksiKhsNilai = new javax.swing.JPanel();
        btnCetakKhs = new javax.swing.JButton();
        scrKeuangan = new javax.swing.JScrollPane();
        pnlHalamankeuangan = new javax.swing.JPanel();
        lblKeuangan = new javax.swing.JLabel();
        pnlKeuanganstatistik = new javax.swing.JPanel();
        pnlKartutotalTagihan = new javax.swing.JPanel();
        lblTotalTagihan = new javax.swing.JLabel();
        lblStatTotalTagihan = new javax.swing.JLabel();
        pnlKartusudahDibayar = new javax.swing.JPanel();
        lblSudahDibayar = new javax.swing.JLabel();
        lblStatSudahDibayar = new javax.swing.JLabel();
        pnlKartusisa = new javax.swing.JPanel();
        lblSisa = new javax.swing.JLabel();
        lblStatSisa = new javax.swing.JLabel();
        lblTagihan = new javax.swing.JLabel();
        spTagihan = new javax.swing.JScrollPane();
        tblTagihan = new javax.swing.JTable();
        lblRiwayatPembayaran = new javax.swing.JLabel();
        spRiwayatPembayaran = new javax.swing.JScrollPane();
        tblRiwayatPembayaran = new javax.swing.JTable();
        scrKeaktifan = new javax.swing.JScrollPane();
        pnlHalamankeaktifan = new javax.swing.JPanel();
        lblKeaktifan = new javax.swing.JLabel();
        pnlKeaktifanstatistik = new javax.swing.JPanel();
        pnlKartutotalPoin = new javax.swing.JPanel();
        lblTotalPoin = new javax.swing.JLabel();
        lblStatTotalPoin = new javax.swing.JLabel();
        lblDaftarKeaktifan = new javax.swing.JLabel();
        spDaftarKeaktifan = new javax.swing.JScrollPane();
        tblDaftarKeaktifan = new javax.swing.JTable();
        scrProfil = new javax.swing.JScrollPane();
        pnlHalamanprofil = new javax.swing.JPanel();
        lblProfil = new javax.swing.JLabel();
        pnlProfilform2 = new javax.swing.JPanel();
        lblNim2 = new javax.swing.JLabel();
        lblValNim2 = new javax.swing.JLabel();
        lblNama2 = new javax.swing.JLabel();
        lblValNama2 = new javax.swing.JLabel();
        lblNik = new javax.swing.JLabel();
        lblValNik = new javax.swing.JLabel();
        lblTempatLahir = new javax.swing.JLabel();
        lblValTempatLahir = new javax.swing.JLabel();
        lblTanggalLahir = new javax.swing.JLabel();
        lblValTanggalLahir = new javax.swing.JLabel();
        lblAngkatan2 = new javax.swing.JLabel();
        lblValAngkatan2 = new javax.swing.JLabel();
        pnlProfilform3 = new javax.swing.JPanel();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        spAlamat = new javax.swing.JScrollPane();
        txaAlamat = new javax.swing.JTextArea();
        pnlAksiProfil = new javax.swing.JPanel();
        btnSimpanProfil = new javax.swing.JButton();
        pnlGantiPassword = new javax.swing.JPanel();
        pnlGantiPasswordisi = new javax.swing.JPanel();
        lblGantiPassword = new javax.swing.JLabel();
        pnlGantiPasswordform = new javax.swing.JPanel();
        lblPasswordLama = new javax.swing.JLabel();
        pwdPasswordLama = new javax.swing.JPasswordField();
        lblPasswordBaru = new javax.swing.JLabel();
        pwdPasswordBaru = new javax.swing.JPasswordField();
        lblKonfirmasiPassword = new javax.swing.JLabel();
        pwdKonfirmasiPassword = new javax.swing.JPasswordField();
        pnlAksiGantiPassword = new javax.swing.JPanel();
        btnGantiPassword = new javax.swing.JButton();
        lblPengisiGantiPassword = new javax.swing.JLabel();
        lblPengisiProfil2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIAKAD - Mahasiswa");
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

        lblRole.setText("Sistem Informasi Akademik — Mahasiswa");
        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblRole.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlHeader.add(lblRole, gridBagConstraints);

        lblUser.setText("Nama Mahasiswa");
        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUser.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 20);
        pnlHeader.add(lblUser, gridBagConstraints);

<<<<<<< HEAD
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
=======
        btnLogout.setText("Logout");
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLogout.setBackground(new java.awt.Color(248, 215, 218));
        btnLogout.setForeground(new java.awt.Color(155, 28, 28));
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new java.awt.Dimension(110, 36));
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        pnlHeader.add(btnLogout, gridBagConstraints);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);

        tabMenu.setBackground(new java.awt.Color(255, 255, 255));
        tabMenu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tabMenu.setTabPlacement(javax.swing.JTabbedPane.LEFT);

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

        pnlKartuipk.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuipk.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuipk.setLayout(new java.awt.GridBagLayout());

        lblIpk.setText("IPK");
        lblIpk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblIpk.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuipk.add(lblIpk, gridBagConstraints);

        lblStatIpk.setText("0.00");
        lblStatIpk.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatIpk.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuipk.add(lblStatIpk, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartuipk, gridBagConstraints);

        pnlKartusksLulus.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartusksLulus.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartusksLulus.setLayout(new java.awt.GridBagLayout());

        lblSksLulus.setText("SKS Lulus");
        lblSksLulus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSksLulus.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartusksLulus.add(lblSksLulus, gridBagConstraints);

        lblStatSksLulus.setText("0");
        lblStatSksLulus.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatSksLulus.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartusksLulus.add(lblStatSksLulus, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartusksLulus, gridBagConstraints);

        pnlKartustatusSemester.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartustatusSemester.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartustatusSemester.setLayout(new java.awt.GridBagLayout());

        lblStatusSemester.setText("Status Semester");
        lblStatusSemester.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatusSemester.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartustatusSemester.add(lblStatusSemester, gridBagConstraints);

        lblStatStatusSemester.setText("-");
        lblStatStatusSemester.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatStatusSemester.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartustatusSemester.add(lblStatStatusSemester, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlDashboardstatistik.add(pnlKartustatusSemester, gridBagConstraints);

        pnlKartupoinKeaktifan.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartupoinKeaktifan.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartupoinKeaktifan.setLayout(new java.awt.GridBagLayout());

        lblPoinKeaktifan.setText("Poin Keaktifan");
        lblPoinKeaktifan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPoinKeaktifan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartupoinKeaktifan.add(lblPoinKeaktifan, gridBagConstraints);

        lblStatPoinKeaktifan.setText("0");
        lblStatPoinKeaktifan.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatPoinKeaktifan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartupoinKeaktifan.add(lblStatPoinKeaktifan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlDashboardstatistik.add(pnlKartupoinKeaktifan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamandashboard.add(pnlDashboardstatistik, gridBagConstraints);

        pnlProfil.setBackground(new java.awt.Color(244, 247, 252));
        pnlProfil.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlProfil.setLayout(new java.awt.GridBagLayout());

        pnlProfilisi.setOpaque(false);
        pnlProfilisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlProfilisi.setLayout(new java.awt.GridBagLayout());

        lblProfilMahasiswa.setText("Profil Mahasiswa");
        lblProfilMahasiswa.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblProfilMahasiswa.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlProfilisi.add(lblProfilMahasiswa, gridBagConstraints);

        pnlProfilform.setOpaque(false);
        pnlProfilform.setLayout(new java.awt.GridBagLayout());

        lblNim.setText("NIM");
        lblNim.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNim.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform.add(lblNim, gridBagConstraints);

        lblValNim.setText("-");
        lblValNim.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNim.setForeground(new java.awt.Color(15, 32, 65));
        lblValNim.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform.add(lblValNim, gridBagConstraints);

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
        pnlProfilform.add(lblNama, gridBagConstraints);

        lblValNama.setText("-");
        lblValNama.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNama.setForeground(new java.awt.Color(15, 32, 65));
        lblValNama.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform.add(lblValNama, gridBagConstraints);

        lblProdi.setText("Prodi");
        lblProdi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblProdi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlProfilform.add(lblProdi, gridBagConstraints);

        lblValProdi.setText("-");
        lblValProdi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValProdi.setForeground(new java.awt.Color(15, 32, 65));
        lblValProdi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProfilform.add(lblValProdi, gridBagConstraints);

        lblAngkatan.setText("Angkatan");
        lblAngkatan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAngkatan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform.add(lblAngkatan, gridBagConstraints);

        lblValAngkatan.setText("-");
        lblValAngkatan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValAngkatan.setForeground(new java.awt.Color(15, 32, 65));
        lblValAngkatan.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform.add(lblValAngkatan, gridBagConstraints);

        lblDosenWali.setText("Dosen Wali");
        lblDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosenWali.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform.add(lblDosenWali, gridBagConstraints);

        lblValDosenWali.setText("-");
        lblValDosenWali.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValDosenWali.setForeground(new java.awt.Color(15, 32, 65));
        lblValDosenWali.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform.add(lblValDosenWali, gridBagConstraints);

        lblBatasAkhirStudi.setText("Batas Akhir Studi");
        lblBatasAkhirStudi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBatasAkhirStudi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlProfilform.add(lblBatasAkhirStudi, gridBagConstraints);

        lblValBatasAkhirStudi.setText("-");
        lblValBatasAkhirStudi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValBatasAkhirStudi.setForeground(new java.awt.Color(15, 32, 65));
        lblValBatasAkhirStudi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProfilform.add(lblValBatasAkhirStudi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlProfilisi.add(pnlProfilform, gridBagConstraints);

        lblPengisiProfil.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlProfilisi.add(lblPengisiProfil, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlProfil.add(pnlProfilisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamandashboard.add(pnlProfil, gridBagConstraints);

        lblJadwalHariIni.setText("Jadwal Hari Ini");
        lblJadwalHariIni.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblJadwalHariIni.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamandashboard.add(lblJadwalHariIni, gridBagConstraints);

        spJadwalHariIni.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spJadwalHariIni.setPreferredSize(new java.awt.Dimension(100, 180));

        tblJadwalHariIni.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblJadwalHariIni.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Jam", "Matakuliah", "Kelas", "Ruang", "Dosen"
            }
        ));
        tblJadwalHariIni.setRowHeight(30);
        tblJadwalHariIni.setGridColor(new java.awt.Color(220, 229, 242));
        tblJadwalHariIni.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblJadwalHariIni.setFillsViewportHeight(true);
        spJadwalHariIni.setViewportView(tblJadwalHariIni);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamandashboard.add(spJadwalHariIni, gridBagConstraints);

        scrDashboard.setViewportView(pnlHalamandashboard);

        tabMenu.addTab("Dashboard", scrDashboard);

        scrRegistrasiUlang.setBorder(null);

        pnlHalamanregistrasiUlang.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanregistrasiUlang.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanregistrasiUlang.setLayout(new java.awt.GridBagLayout());

        lblRegistrasiUlang.setText("Registrasi Ulang");
        lblRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblRegistrasiUlang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanregistrasiUlang.add(lblRegistrasiUlang, gridBagConstraints);

        pnlStatus.setBackground(new java.awt.Color(244, 247, 252));
        pnlStatus.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlStatus.setLayout(new java.awt.GridBagLayout());

        pnlStatusisi.setOpaque(false);
        pnlStatusisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlStatusisi.setLayout(new java.awt.GridBagLayout());

        pnlStatusform.setOpaque(false);
        pnlStatusform.setLayout(new java.awt.GridBagLayout());

        lblPeriodeAktif.setText("Periode Aktif");
        lblPeriodeAktif.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriodeAktif.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlStatusform.add(lblPeriodeAktif, gridBagConstraints);

        lblValPeriodeAktif.setText("-");
        lblValPeriodeAktif.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValPeriodeAktif.setForeground(new java.awt.Color(15, 32, 65));
        lblValPeriodeAktif.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlStatusform.add(lblValPeriodeAktif, gridBagConstraints);

        lblJadwalRegUlang.setText("Jadwal Reg Ulang");
        lblJadwalRegUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJadwalRegUlang.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlStatusform.add(lblJadwalRegUlang, gridBagConstraints);

        lblValJadwalRegUlang.setText("-");
        lblValJadwalRegUlang.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValJadwalRegUlang.setForeground(new java.awt.Color(15, 32, 65));
        lblValJadwalRegUlang.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlStatusform.add(lblValJadwalRegUlang, gridBagConstraints);

        lblStatusRegistrasi.setText("Status Registrasi");
        lblStatusRegistrasi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatusRegistrasi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlStatusform.add(lblStatusRegistrasi, gridBagConstraints);

        lblValStatusRegistrasi.setText("-");
        lblValStatusRegistrasi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValStatusRegistrasi.setForeground(new java.awt.Color(15, 32, 65));
        lblValStatusRegistrasi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlStatusform.add(lblValStatusRegistrasi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlStatusisi.add(pnlStatusform, gridBagConstraints);

        lblPengisiStatus.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlStatusisi.add(lblPengisiStatus, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlStatus.add(pnlStatusisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanregistrasiUlang.add(pnlStatus, gridBagConstraints);

        lblTagihanRegistrasiUlang.setText("Tagihan Registrasi Ulang");
        lblTagihanRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTagihanRegistrasiUlang.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanregistrasiUlang.add(lblTagihanRegistrasiUlang, gridBagConstraints);

        spTagihanRegistrasiUlang.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spTagihanRegistrasiUlang.setPreferredSize(new java.awt.Dimension(100, 200));

        tblTagihanRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblTagihanRegistrasiUlang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Periode", "Jenis", "Jumlah", "Sudah Dibayar", "Status"
            }
        ));
        tblTagihanRegistrasiUlang.setRowHeight(30);
        tblTagihanRegistrasiUlang.setGridColor(new java.awt.Color(220, 229, 242));
        tblTagihanRegistrasiUlang.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblTagihanRegistrasiUlang.setFillsViewportHeight(true);
        spTagihanRegistrasiUlang.setViewportView(tblTagihanRegistrasiUlang);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanregistrasiUlang.add(spTagihanRegistrasiUlang, gridBagConstraints);

        pnlRegistrasiUlangform.setOpaque(false);
        pnlRegistrasiUlangform.setLayout(new java.awt.GridBagLayout());

        lblMetodeBayar.setText("Metode Bayar");
        lblMetodeBayar.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMetodeBayar.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRegistrasiUlangform.add(lblMetodeBayar, gridBagConstraints);

        cmbMetodeBayar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbMetodeBayar.setBackground(new java.awt.Color(255, 255, 255));
        cmbMetodeBayar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "online", "bank" }));
        cmbMetodeBayar.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRegistrasiUlangform.add(cmbMetodeBayar, gridBagConstraints);

        lblReferensi.setText("Referensi");
        lblReferensi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblReferensi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRegistrasiUlangform.add(lblReferensi, gridBagConstraints);

        txtReferensi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtReferensi.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRegistrasiUlangform.add(txtReferensi, gridBagConstraints);

        lblKosongRegistrasiUlang.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlRegistrasiUlangform.add(lblKosongRegistrasiUlang, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanregistrasiUlang.add(pnlRegistrasiUlangform, gridBagConstraints);

        pnlAksiRegistrasiUlang.setOpaque(false);
        pnlAksiRegistrasiUlang.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnBayar.setText("Bayar");
        btnBayar.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBayar.setBackground(new java.awt.Color(209, 231, 221));
        btnBayar.setForeground(new java.awt.Color(15, 81, 50));
        btnBayar.setFocusPainted(false);
        btnBayar.setPreferredSize(new java.awt.Dimension(110, 36));
        pnlAksiRegistrasiUlang.add(btnBayar);

        btnRegistrasiUlang.setText("Registrasi Ulang");
        btnRegistrasiUlang.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRegistrasiUlang.setBackground(new java.awt.Color(15, 32, 65));
        btnRegistrasiUlang.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrasiUlang.setFocusPainted(false);
        btnRegistrasiUlang.setPreferredSize(new java.awt.Dimension(180, 36));
        pnlAksiRegistrasiUlang.add(btnRegistrasiUlang);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanregistrasiUlang.add(pnlAksiRegistrasiUlang, gridBagConstraints);

        scrRegistrasiUlang.setViewportView(pnlHalamanregistrasiUlang);

        tabMenu.addTab("Registrasi Ulang", scrRegistrasiUlang);

        scrRmkKst.setBorder(null);

        pnlHalamanrmkKst.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanrmkKst.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanrmkKst.setLayout(new java.awt.GridBagLayout());

        lblRmkKst.setText("RMK / KST");
        lblRmkKst.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblRmkKst.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanrmkKst.add(lblRmkKst, gridBagConstraints);

        pnlRmkKststatistik.setOpaque(false);
        pnlRmkKststatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartutotalSks.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartutotalSks.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartutotalSks.setLayout(new java.awt.GridBagLayout());

        lblTotalSks.setText("Total SKS");
        lblTotalSks.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTotalSks.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartutotalSks.add(lblTotalSks, gridBagConstraints);

        lblStatTotalSks.setText("0");
        lblStatTotalSks.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatTotalSks.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartutotalSks.add(lblStatTotalSks, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlRmkKststatistik.add(pnlKartutotalSks, gridBagConstraints);

        pnlKartubatasSks.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartubatasSks.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartubatasSks.setLayout(new java.awt.GridBagLayout());

        lblBatasSks.setText("Batas SKS");
        lblBatasSks.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBatasSks.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartubatasSks.add(lblBatasSks, gridBagConstraints);

        lblStatBatasSks.setText("21");
        lblStatBatasSks.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatBatasSks.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartubatasSks.add(lblStatBatasSks, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlRmkKststatistik.add(pnlKartubatasSks, gridBagConstraints);

        pnlKartustatusPerwalian.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartustatusPerwalian.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartustatusPerwalian.setLayout(new java.awt.GridBagLayout());

        lblStatusPerwalian.setText("Status Perwalian");
        lblStatusPerwalian.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblStatusPerwalian.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartustatusPerwalian.add(lblStatusPerwalian, gridBagConstraints);

        lblStatStatusPerwalian.setText("-");
        lblStatStatusPerwalian.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatStatusPerwalian.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartustatusPerwalian.add(lblStatStatusPerwalian, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlRmkKststatistik.add(pnlKartustatusPerwalian, gridBagConstraints);

        pnlKartudosenWali.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartudosenWali.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartudosenWali.setLayout(new java.awt.GridBagLayout());

        lblDosenWali2.setText("Dosen Wali");
        lblDosenWali2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDosenWali2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartudosenWali.add(lblDosenWali2, gridBagConstraints);

        lblStatDosenWali.setText("-");
        lblStatDosenWali.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatDosenWali.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartudosenWali.add(lblStatDosenWali, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlRmkKststatistik.add(pnlKartudosenWali, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanrmkKst.add(pnlRmkKststatistik, gridBagConstraints);

        pnlRmkKstform.setOpaque(false);
        pnlRmkKstform.setLayout(new java.awt.GridBagLayout());

        lblCariMatakuliah.setText("Cari Matakuliah");
        lblCariMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCariMatakuliah.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlRmkKstform.add(lblCariMatakuliah, gridBagConstraints);

        txtCariMatakuliah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtCariMatakuliah.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        txtCariMatakuliah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCariMatakuliahActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlRmkKstform.add(txtCariMatakuliah, gridBagConstraints);

        lblKosongRmkKst.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlRmkKstform.add(lblKosongRmkKst, gridBagConstraints);

        lblKosongRmkKst2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlRmkKstform.add(lblKosongRmkKst2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanrmkKst.add(pnlRmkKstform, gridBagConstraints);

        lblKelasTersedia.setText("Kelas Tersedia");
        lblKelasTersedia.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblKelasTersedia.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanrmkKst.add(lblKelasTersedia, gridBagConstraints);

        spKelasTersedia.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spKelasTersedia.setPreferredSize(new java.awt.Dimension(100, 180));

        tblKelasTersedia.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKelasTersedia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Matakuliah", "SKS", "Kelas", "Hari", "Jam", "Ruang", "Dosen", "Terisi"
            }
        ));
        tblKelasTersedia.setRowHeight(30);
        tblKelasTersedia.setGridColor(new java.awt.Color(220, 229, 242));
        tblKelasTersedia.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblKelasTersedia.setFillsViewportHeight(true);
        spKelasTersedia.setViewportView(tblKelasTersedia);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanrmkKst.add(spKelasTersedia, gridBagConstraints);

        pnlAksiRmkKst.setOpaque(false);
        pnlAksiRmkKst.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnAmbilKelas.setBackground(new java.awt.Color(30, 58, 110));
        btnAmbilKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAmbilKelas.setForeground(new java.awt.Color(255, 255, 255));
        btnAmbilKelas.setText("Ambil Kelas");
        btnAmbilKelas.setFocusPainted(false);
        btnAmbilKelas.setPreferredSize(new java.awt.Dimension(135, 36));
        btnAmbilKelas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAmbilKelasActionPerformed(evt);
            }
        });
=======
        btnAmbilKelas.setText("Ambil Kelas");
        btnAmbilKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAmbilKelas.setBackground(new java.awt.Color(30, 58, 110));
        btnAmbilKelas.setForeground(new java.awt.Color(255, 255, 255));
        btnAmbilKelas.setFocusPainted(false);
        btnAmbilKelas.setPreferredSize(new java.awt.Dimension(135, 36));
>>>>>>> origin/dosen
        pnlAksiRmkKst.add(btnAmbilKelas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanrmkKst.add(pnlAksiRmkKst, gridBagConstraints);

        lblKelasDiambilKst.setText("Kelas Diambil (KST)");
        lblKelasDiambilKst.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblKelasDiambilKst.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanrmkKst.add(lblKelasDiambilKst, gridBagConstraints);

        spKelasDiambilKst.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spKelasDiambilKst.setPreferredSize(new java.awt.Dimension(100, 160));

        tblKelasDiambilKst.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKelasDiambilKst.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Matakuliah", "SKS", "Kelas", "Jadwal", "Tgl Ambil"
            }
        ));
        tblKelasDiambilKst.setRowHeight(30);
        tblKelasDiambilKst.setGridColor(new java.awt.Color(220, 229, 242));
        tblKelasDiambilKst.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblKelasDiambilKst.setFillsViewportHeight(true);
        spKelasDiambilKst.setViewportView(tblKelasDiambilKst);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanrmkKst.add(spKelasDiambilKst, gridBagConstraints);

        pnlAksiRmkKst2.setOpaque(false);
        pnlAksiRmkKst2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnHapusKelas.setBackground(new java.awt.Color(248, 215, 218));
        btnHapusKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapusKelas.setForeground(new java.awt.Color(155, 28, 28));
        btnHapusKelas.setText("Hapus Kelas");
        btnHapusKelas.setFocusPainted(false);
        btnHapusKelas.setPreferredSize(new java.awt.Dimension(135, 36));
        btnHapusKelas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusKelasActionPerformed(evt);
            }
        });
        pnlAksiRmkKst2.add(btnHapusKelas);

        btnCetakKst.setBackground(new java.awt.Color(220, 229, 242));
        btnCetakKst.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCetakKst.setForeground(new java.awt.Color(15, 32, 65));
        btnCetakKst.setText("Cetak KST");
        btnCetakKst.setFocusPainted(false);
        btnCetakKst.setPreferredSize(new java.awt.Dimension(117, 36));
        btnCetakKst.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKstActionPerformed(evt);
            }
        });
=======
        btnHapusKelas.setText("Hapus Kelas");
        btnHapusKelas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapusKelas.setBackground(new java.awt.Color(248, 215, 218));
        btnHapusKelas.setForeground(new java.awt.Color(155, 28, 28));
        btnHapusKelas.setFocusPainted(false);
        btnHapusKelas.setPreferredSize(new java.awt.Dimension(135, 36));
        pnlAksiRmkKst2.add(btnHapusKelas);

        btnAjukanKeDosenWali.setText("Ajukan ke Dosen Wali");
        btnAjukanKeDosenWali.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAjukanKeDosenWali.setBackground(new java.awt.Color(15, 32, 65));
        btnAjukanKeDosenWali.setForeground(new java.awt.Color(255, 255, 255));
        btnAjukanKeDosenWali.setFocusPainted(false);
        btnAjukanKeDosenWali.setPreferredSize(new java.awt.Dimension(216, 36));
        pnlAksiRmkKst2.add(btnAjukanKeDosenWali);

        btnCetakKst.setText("Cetak KST");
        btnCetakKst.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCetakKst.setBackground(new java.awt.Color(220, 229, 242));
        btnCetakKst.setForeground(new java.awt.Color(15, 32, 65));
        btnCetakKst.setFocusPainted(false);
        btnCetakKst.setPreferredSize(new java.awt.Dimension(117, 36));
>>>>>>> origin/dosen
        pnlAksiRmkKst2.add(btnCetakKst);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanrmkKst.add(pnlAksiRmkKst2, gridBagConstraints);

<<<<<<< HEAD
=======
        lblCatatanDosenWali.setText("Catatan Dosen Wali");
        lblCatatanDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblCatatanDosenWali.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlHalamanrmkKst.add(lblCatatanDosenWali, gridBagConstraints);

        spCatatanDosenWali.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(122, 150, 199)));
        spCatatanDosenWali.setPreferredSize(new java.awt.Dimension(100, 60));

        txaCatatanDosenWali.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaCatatanDosenWali.setColumns(20);
        txaCatatanDosenWali.setRows(3);
        txaCatatanDosenWali.setLineWrap(true);
        txaCatatanDosenWali.setWrapStyleWord(true);
        spCatatanDosenWali.setViewportView(txaCatatanDosenWali);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanrmkKst.add(spCatatanDosenWali, gridBagConstraints);

>>>>>>> origin/dosen
        scrRmkKst.setViewportView(pnlHalamanrmkKst);

        tabMenu.addTab("RMK / KST", scrRmkKst);

        scrJadwalKuliah.setBorder(null);

        pnlHalamanjadwalKuliah.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanjadwalKuliah.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanjadwalKuliah.setLayout(new java.awt.GridBagLayout());

        lblJadwalKuliah.setText("Jadwal Kuliah");
        lblJadwalKuliah.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJadwalKuliah.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanjadwalKuliah.add(lblJadwalKuliah, gridBagConstraints);

        pnlJadwalKuliahform.setOpaque(false);
        pnlJadwalKuliahform.setLayout(new java.awt.GridBagLayout());

        lblPeriode.setText("Periode");
        lblPeriode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPeriode.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlJadwalKuliahform.add(lblPeriode, gridBagConstraints);

        cmbPeriode.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPeriode.setBackground(new java.awt.Color(255, 255, 255));
        cmbPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbPeriode.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        cmbPeriode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPeriodeActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlJadwalKuliahform.add(cmbPeriode, gridBagConstraints);

        lblKosongJadwalKuliah.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlJadwalKuliahform.add(lblKosongJadwalKuliah, gridBagConstraints);

        lblKosongJadwalKuliah2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlJadwalKuliahform.add(lblKosongJadwalKuliah2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanjadwalKuliah.add(pnlJadwalKuliahform, gridBagConstraints);

        lblJadwal.setText("Jadwal");
        lblJadwal.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblJadwal.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanjadwalKuliah.add(lblJadwal, gridBagConstraints);

        spJadwal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spJadwal.setPreferredSize(new java.awt.Dimension(100, 420));

        tblJadwal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblJadwal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Hari", "Jam", "Kode MK", "Matakuliah", "Kelas", "Ruang", "Dosen"
            }
        ));
        tblJadwal.setRowHeight(30);
        tblJadwal.setGridColor(new java.awt.Color(220, 229, 242));
        tblJadwal.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblJadwal.setFillsViewportHeight(true);
        spJadwal.setViewportView(tblJadwal);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 4.2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanjadwalKuliah.add(spJadwal, gridBagConstraints);

        scrJadwalKuliah.setViewportView(pnlHalamanjadwalKuliah);

        tabMenu.addTab("Jadwal Kuliah", scrJadwalKuliah);

        scrPresensi.setBorder(null);

        pnlHalamanpresensi.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanpresensi.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanpresensi.setLayout(new java.awt.GridBagLayout());

        lblPresensi.setText("Presensi");
        lblPresensi.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblPresensi.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanpresensi.add(lblPresensi, gridBagConstraints);

        pnlPresensiform.setOpaque(false);
        pnlPresensiform.setLayout(new java.awt.GridBagLayout());

        lblKelas.setText("Kelas");
        lblKelas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKelas.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlPresensiform.add(lblKelas, gridBagConstraints);

        cmbKelas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbKelas.setBackground(new java.awt.Color(255, 255, 255));
        cmbKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbKelas.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        cmbKelas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbKelasActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlPresensiform.add(cmbKelas, gridBagConstraints);

        lblKosongPresensi.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlPresensiform.add(lblKosongPresensi, gridBagConstraints);

        lblKosongPresensi2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlPresensiform.add(lblKosongPresensi2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanpresensi.add(pnlPresensiform, gridBagConstraints);

        pnlPresensistatistik.setOpaque(false);
        pnlPresensistatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartuhadir.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuhadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuhadir.setLayout(new java.awt.GridBagLayout());

        lblHadir.setText("Hadir");
        lblHadir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblHadir.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuhadir.add(lblHadir, gridBagConstraints);

        lblStatHadir.setText("0");
        lblStatHadir.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatHadir.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuhadir.add(lblStatHadir, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlPresensistatistik.add(pnlKartuhadir, gridBagConstraints);

        pnlKartuizin.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuizin.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuizin.setLayout(new java.awt.GridBagLayout());

        lblIzin.setText("Izin");
        lblIzin.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblIzin.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuizin.add(lblIzin, gridBagConstraints);

        lblStatIzin.setText("0");
        lblStatIzin.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatIzin.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuizin.add(lblStatIzin, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlPresensistatistik.add(pnlKartuizin, gridBagConstraints);

        pnlKartusakit.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartusakit.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartusakit.setLayout(new java.awt.GridBagLayout());

        lblSakit.setText("Sakit");
        lblSakit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSakit.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartusakit.add(lblSakit, gridBagConstraints);

        lblStatSakit.setText("0");
        lblStatSakit.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatSakit.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartusakit.add(lblStatSakit, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlPresensistatistik.add(pnlKartusakit, gridBagConstraints);

        pnlKartualpa.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartualpa.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartualpa.setLayout(new java.awt.GridBagLayout());

        lblAlpa.setText("Alpa");
        lblAlpa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAlpa.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartualpa.add(lblAlpa, gridBagConstraints);

        lblStatAlpa.setText("0");
        lblStatAlpa.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatAlpa.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartualpa.add(lblStatAlpa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlPresensistatistik.add(pnlKartualpa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanpresensi.add(pnlPresensistatistik, gridBagConstraints);

        lblRiwayatPresensi.setText("Riwayat Presensi");
        lblRiwayatPresensi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblRiwayatPresensi.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamanpresensi.add(lblRiwayatPresensi, gridBagConstraints);

        spRiwayatPresensi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spRiwayatPresensi.setPreferredSize(new java.awt.Dimension(100, 260));

        tblRiwayatPresensi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRiwayatPresensi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ke", "Tanggal", "Materi", "Status Absen", "Status Saya", "Waktu Absen"
            }
        ));
        tblRiwayatPresensi.setRowHeight(30);
        tblRiwayatPresensi.setGridColor(new java.awt.Color(220, 229, 242));
        tblRiwayatPresensi.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblRiwayatPresensi.setFillsViewportHeight(true);
        spRiwayatPresensi.setViewportView(tblRiwayatPresensi);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamanpresensi.add(spRiwayatPresensi, gridBagConstraints);

        pnlAksiPresensi.setOpaque(false);
        pnlAksiPresensi.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnAbsenSekarang.setBackground(new java.awt.Color(209, 231, 221));
        btnAbsenSekarang.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAbsenSekarang.setForeground(new java.awt.Color(15, 81, 50));
        btnAbsenSekarang.setText("Absen Sekarang");
        btnAbsenSekarang.setFocusPainted(false);
        btnAbsenSekarang.setPreferredSize(new java.awt.Dimension(162, 36));
        btnAbsenSekarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbsenSekarangActionPerformed(evt);
            }
        });
=======
        btnAbsenSekarang.setText("Absen Sekarang");
        btnAbsenSekarang.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAbsenSekarang.setBackground(new java.awt.Color(209, 231, 221));
        btnAbsenSekarang.setForeground(new java.awt.Color(15, 81, 50));
        btnAbsenSekarang.setFocusPainted(false);
        btnAbsenSekarang.setPreferredSize(new java.awt.Dimension(162, 36));
>>>>>>> origin/dosen
        pnlAksiPresensi.add(btnAbsenSekarang);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanpresensi.add(pnlAksiPresensi, gridBagConstraints);

        scrPresensi.setViewportView(pnlHalamanpresensi);

        tabMenu.addTab("Presensi", scrPresensi);

        scrTugas.setBorder(null);

        pnlHalamantugas.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamantugas.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamantugas.setLayout(new java.awt.GridBagLayout());

        lblTugas.setText("Tugas");
        lblTugas.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTugas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamantugas.add(lblTugas, gridBagConstraints);

        pnlTugasform.setOpaque(false);
        pnlTugasform.setLayout(new java.awt.GridBagLayout());

        lblKelas2.setText("Kelas");
        lblKelas2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKelas2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlTugasform.add(lblKelas2, gridBagConstraints);

        cmbKelas2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbKelas2.setBackground(new java.awt.Color(255, 255, 255));
        cmbKelas2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbKelas2.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        cmbKelas2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbKelas2ActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlTugasform.add(cmbKelas2, gridBagConstraints);

        lblKosongTugas.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlTugasform.add(lblKosongTugas, gridBagConstraints);

        lblKosongTugas2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlTugasform.add(lblKosongTugas2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamantugas.add(pnlTugasform, gridBagConstraints);

        lblDaftarTugas.setText("Daftar Tugas");
        lblDaftarTugas.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarTugas.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamantugas.add(lblDaftarTugas, gridBagConstraints);

        spDaftarTugas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarTugas.setPreferredSize(new java.awt.Dimension(100, 180));

        tblDaftarTugas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Judul", "Deadline", "Tipe", "Format", "Status", "Nilai"
            }
        ));
        tblDaftarTugas.setRowHeight(30);
        tblDaftarTugas.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarTugas.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarTugas.setFillsViewportHeight(true);
        spDaftarTugas.setViewportView(tblDaftarTugas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamantugas.add(spDaftarTugas, gridBagConstraints);

        pnlDetail.setBackground(new java.awt.Color(244, 247, 252));
        pnlDetail.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlDetail.setLayout(new java.awt.GridBagLayout());

        pnlDetailisi.setOpaque(false);
        pnlDetailisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlDetailisi.setLayout(new java.awt.GridBagLayout());

        pnlDetailform.setOpaque(false);
        pnlDetailform.setLayout(new java.awt.GridBagLayout());

        lblJudul.setText("Judul");
        lblJudul.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJudul.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDetailform.add(lblJudul, gridBagConstraints);

        lblValJudul.setText("-");
        lblValJudul.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValJudul.setForeground(new java.awt.Color(15, 32, 65));
        lblValJudul.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDetailform.add(lblValJudul, gridBagConstraints);

        lblDeadline.setText("Deadline");
        lblDeadline.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDeadline.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlDetailform.add(lblDeadline, gridBagConstraints);

        lblValDeadline.setText("-");
        lblValDeadline.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValDeadline.setForeground(new java.awt.Color(15, 32, 65));
        lblValDeadline.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlDetailform.add(lblValDeadline, gridBagConstraints);

        lblTipePengumpulan.setText("Tipe Pengumpulan");
        lblTipePengumpulan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTipePengumpulan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetailform.add(lblTipePengumpulan, gridBagConstraints);

        lblValTipePengumpulan.setText("-");
        lblValTipePengumpulan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValTipePengumpulan.setForeground(new java.awt.Color(15, 32, 65));
        lblValTipePengumpulan.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDetailform.add(lblValTipePengumpulan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlDetailisi.add(pnlDetailform, gridBagConstraints);

        lblDeskripsi.setText("Deskripsi");
        lblDeskripsi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDeskripsi.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetailisi.add(lblDeskripsi, gridBagConstraints);

        spDeskripsi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(122, 150, 199)));
        spDeskripsi.setPreferredSize(new java.awt.Dimension(100, 60));

        txaDeskripsi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaDeskripsi.setColumns(20);
        txaDeskripsi.setRows(3);
        txaDeskripsi.setLineWrap(true);
        txaDeskripsi.setWrapStyleWord(true);
        spDeskripsi.setViewportView(txaDeskripsi);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlDetailisi.add(spDeskripsi, gridBagConstraints);

        lblPengisiDetail.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetailisi.add(lblPengisiDetail, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetail.add(pnlDetailisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamantugas.add(pnlDetail, gridBagConstraints);

        pnlTugasform2.setOpaque(false);
        pnlTugasform2.setLayout(new java.awt.GridBagLayout());

        lblFile.setText("File");
        lblFile.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFile.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlTugasform2.add(lblFile, gridBagConstraints);

        txtFile.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFile.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlTugasform2.add(txtFile, gridBagConstraints);

        lblKosongTugas3.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlTugasform2.add(lblKosongTugas3, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamantugas.add(pnlTugasform2, gridBagConstraints);

        pnlAksiTugas.setOpaque(false);
        pnlAksiTugas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnPilihFile.setBackground(new java.awt.Color(220, 229, 242));
        btnPilihFile.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPilihFile.setForeground(new java.awt.Color(15, 32, 65));
        btnPilihFile.setText("Pilih File");
        btnPilihFile.setFocusPainted(false);
        btnPilihFile.setPreferredSize(new java.awt.Dimension(126, 36));
        btnPilihFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPilihFileActionPerformed(evt);
            }
        });
=======
        btnPilihFile.setText("Pilih File");
        btnPilihFile.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnPilihFile.setBackground(new java.awt.Color(220, 229, 242));
        btnPilihFile.setForeground(new java.awt.Color(15, 32, 65));
        btnPilihFile.setFocusPainted(false);
        btnPilihFile.setPreferredSize(new java.awt.Dimension(126, 36));
>>>>>>> origin/dosen
        pnlAksiTugas.add(btnPilihFile);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamantugas.add(pnlAksiTugas, gridBagConstraints);

        lblJawabanTeks.setText("Jawaban Teks");
        lblJawabanTeks.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJawabanTeks.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlHalamantugas.add(lblJawabanTeks, gridBagConstraints);

        spJawabanTeks.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(122, 150, 199)));
        spJawabanTeks.setPreferredSize(new java.awt.Dimension(100, 70));

        txaJawabanTeks.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaJawabanTeks.setColumns(20);
        txaJawabanTeks.setRows(3);
        txaJawabanTeks.setLineWrap(true);
        txaJawabanTeks.setWrapStyleWord(true);
        spJawabanTeks.setViewportView(txaJawabanTeks);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamantugas.add(spJawabanTeks, gridBagConstraints);

        pnlAksiTugas2.setOpaque(false);
        pnlAksiTugas2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnKirimTugas.setBackground(new java.awt.Color(30, 58, 110));
        btnKirimTugas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnKirimTugas.setForeground(new java.awt.Color(255, 255, 255));
        btnKirimTugas.setText("Kirim Tugas");
        btnKirimTugas.setFocusPainted(false);
        btnKirimTugas.setPreferredSize(new java.awt.Dimension(135, 36));
        btnKirimTugas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKirimTugasActionPerformed(evt);
            }
        });
=======
        btnKirimTugas.setText("Kirim Tugas");
        btnKirimTugas.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnKirimTugas.setBackground(new java.awt.Color(30, 58, 110));
        btnKirimTugas.setForeground(new java.awt.Color(255, 255, 255));
        btnKirimTugas.setFocusPainted(false);
        btnKirimTugas.setPreferredSize(new java.awt.Dimension(135, 36));
>>>>>>> origin/dosen
        pnlAksiTugas2.add(btnKirimTugas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamantugas.add(pnlAksiTugas2, gridBagConstraints);

        pnlTugasform3.setOpaque(false);
        pnlTugasform3.setLayout(new java.awt.GridBagLayout());

        lblNilai.setText("Nilai");
        lblNilai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNilai.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlTugasform3.add(lblNilai, gridBagConstraints);

        lblValNilai.setText("-");
        lblValNilai.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNilai.setForeground(new java.awt.Color(15, 32, 65));
        lblValNilai.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlTugasform3.add(lblValNilai, gridBagConstraints);

        lblKomentarDosen.setText("Komentar Dosen");
        lblKomentarDosen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKomentarDosen.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlTugasform3.add(lblKomentarDosen, gridBagConstraints);

        lblValKomentarDosen.setText("-");
        lblValKomentarDosen.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValKomentarDosen.setForeground(new java.awt.Color(15, 32, 65));
        lblValKomentarDosen.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlTugasform3.add(lblValKomentarDosen, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamantugas.add(pnlTugasform3, gridBagConstraints);

        scrTugas.setViewportView(pnlHalamantugas);

        tabMenu.addTab("Tugas", scrTugas);

        scrKhsNilai.setBorder(null);

        pnlHalamankhsNilai.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamankhsNilai.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamankhsNilai.setLayout(new java.awt.GridBagLayout());

        lblKhsNilai.setText("KHS / Nilai");
        lblKhsNilai.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKhsNilai.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankhsNilai.add(lblKhsNilai, gridBagConstraints);

        pnlKhsNilaiform.setOpaque(false);
        pnlKhsNilaiform.setLayout(new java.awt.GridBagLayout());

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
        pnlKhsNilaiform.add(lblPeriode2, gridBagConstraints);

        cmbPeriode2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbPeriode2.setBackground(new java.awt.Color(255, 255, 255));
        cmbPeriode2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- pilih --" }));
        cmbPeriode2.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        cmbPeriode2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbPeriode2ActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlKhsNilaiform.add(cmbPeriode2, gridBagConstraints);

        lblKosongKhsNilai.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKhsNilaiform.add(lblKosongKhsNilai, gridBagConstraints);

        lblKosongKhsNilai2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlKhsNilaiform.add(lblKosongKhsNilai2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamankhsNilai.add(pnlKhsNilaiform, gridBagConstraints);

        pnlKhsNilaistatistik.setOpaque(false);
        pnlKhsNilaistatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartuipSemester.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuipSemester.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuipSemester.setLayout(new java.awt.GridBagLayout());

        lblIpSemester.setText("IP Semester");
        lblIpSemester.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblIpSemester.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuipSemester.add(lblIpSemester, gridBagConstraints);

        lblStatIpSemester.setText("0.00");
        lblStatIpSemester.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatIpSemester.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuipSemester.add(lblStatIpSemester, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKhsNilaistatistik.add(pnlKartuipSemester, gridBagConstraints);

        pnlKartuipk2.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartuipk2.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartuipk2.setLayout(new java.awt.GridBagLayout());

        lblIpk2.setText("IPK");
        lblIpk2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblIpk2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartuipk2.add(lblIpk2, gridBagConstraints);

        lblStatIpk2.setText("0.00");
        lblStatIpk2.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatIpk2.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartuipk2.add(lblStatIpk2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKhsNilaistatistik.add(pnlKartuipk2, gridBagConstraints);

        pnlKartusksSemester.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartusksSemester.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartusksSemester.setLayout(new java.awt.GridBagLayout());

        lblSksSemester.setText("SKS Semester");
        lblSksSemester.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSksSemester.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartusksSemester.add(lblSksSemester, gridBagConstraints);

        lblStatSksSemester.setText("0");
        lblStatSksSemester.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatSksSemester.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartusksSemester.add(lblStatSksSemester, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlKhsNilaistatistik.add(pnlKartusksSemester, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankhsNilai.add(pnlKhsNilaistatistik, gridBagConstraints);

        lblKartuHasilStudi.setText("Kartu Hasil Studi");
        lblKartuHasilStudi.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblKartuHasilStudi.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankhsNilai.add(lblKartuHasilStudi, gridBagConstraints);

        spKartuHasilStudi.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spKartuHasilStudi.setPreferredSize(new java.awt.Dimension(100, 300));

        tblKartuHasilStudi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKartuHasilStudi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Matakuliah", "SKS", "Nilai Angka", "Grade", "Bobot"
            }
        ));
        tblKartuHasilStudi.setRowHeight(30);
        tblKartuHasilStudi.setGridColor(new java.awt.Color(220, 229, 242));
        tblKartuHasilStudi.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblKartuHasilStudi.setFillsViewportHeight(true);
        spKartuHasilStudi.setViewportView(tblKartuHasilStudi);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankhsNilai.add(spKartuHasilStudi, gridBagConstraints);

        pnlAksiKhsNilai.setOpaque(false);
        pnlAksiKhsNilai.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnCetakKhs.setBackground(new java.awt.Color(220, 229, 242));
        btnCetakKhs.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCetakKhs.setForeground(new java.awt.Color(15, 32, 65));
        btnCetakKhs.setText("Cetak KHS");
        btnCetakKhs.setFocusPainted(false);
        btnCetakKhs.setPreferredSize(new java.awt.Dimension(117, 36));
        btnCetakKhs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKhsActionPerformed(evt);
            }
        });
=======
        btnCetakKhs.setText("Cetak KHS");
        btnCetakKhs.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCetakKhs.setBackground(new java.awt.Color(220, 229, 242));
        btnCetakKhs.setForeground(new java.awt.Color(15, 32, 65));
        btnCetakKhs.setFocusPainted(false);
        btnCetakKhs.setPreferredSize(new java.awt.Dimension(117, 36));
>>>>>>> origin/dosen
        pnlAksiKhsNilai.add(btnCetakKhs);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamankhsNilai.add(pnlAksiKhsNilai, gridBagConstraints);

        scrKhsNilai.setViewportView(pnlHalamankhsNilai);

        tabMenu.addTab("KHS / Nilai", scrKhsNilai);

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

        pnlKeuanganstatistik.setOpaque(false);
        pnlKeuanganstatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartutotalTagihan.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartutotalTagihan.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartutotalTagihan.setLayout(new java.awt.GridBagLayout());

        lblTotalTagihan.setText("Total Tagihan");
        lblTotalTagihan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTotalTagihan.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartutotalTagihan.add(lblTotalTagihan, gridBagConstraints);

        lblStatTotalTagihan.setText("Rp 0");
        lblStatTotalTagihan.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatTotalTagihan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartutotalTagihan.add(lblStatTotalTagihan, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKeuanganstatistik.add(pnlKartutotalTagihan, gridBagConstraints);

        pnlKartusudahDibayar.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartusudahDibayar.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartusudahDibayar.setLayout(new java.awt.GridBagLayout());

        lblSudahDibayar.setText("Sudah Dibayar");
        lblSudahDibayar.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSudahDibayar.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartusudahDibayar.add(lblSudahDibayar, gridBagConstraints);

        lblStatSudahDibayar.setText("Rp 0");
        lblStatSudahDibayar.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatSudahDibayar.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartusudahDibayar.add(lblStatSudahDibayar, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 16);
        pnlKeuanganstatistik.add(pnlKartusudahDibayar, gridBagConstraints);

        pnlKartusisa.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartusisa.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartusisa.setLayout(new java.awt.GridBagLayout());

        lblSisa.setText("Sisa");
        lblSisa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSisa.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartusisa.add(lblSisa, gridBagConstraints);

        lblStatSisa.setText("Rp 0");
        lblStatSisa.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatSisa.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartusisa.add(lblStatSisa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlKeuanganstatistik.add(pnlKartusisa, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankeuangan.add(pnlKeuanganstatistik, gridBagConstraints);

        lblTagihan.setText("Tagihan");
        lblTagihan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTagihan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankeuangan.add(lblTagihan, gridBagConstraints);

        spTagihan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spTagihan.setPreferredSize(new java.awt.Dimension(100, 200));

        tblTagihan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblTagihan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Periode", "Jenis", "Total SKS", "Jumlah", "Dibayar", "Status", "Tgl Bayar"
            }
        ));
        tblTagihan.setRowHeight(30);
        tblTagihan.setGridColor(new java.awt.Color(220, 229, 242));
        tblTagihan.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblTagihan.setFillsViewportHeight(true);
        spTagihan.setViewportView(tblTagihan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 2.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankeuangan.add(spTagihan, gridBagConstraints);

        lblRiwayatPembayaran.setText("Riwayat Pembayaran");
        lblRiwayatPembayaran.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblRiwayatPembayaran.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankeuangan.add(lblRiwayatPembayaran, gridBagConstraints);

        spRiwayatPembayaran.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spRiwayatPembayaran.setPreferredSize(new java.awt.Dimension(100, 180));

        tblRiwayatPembayaran.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRiwayatPembayaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tanggal", "Jumlah", "Metode", "Referensi"
            }
        ));
        tblRiwayatPembayaran.setRowHeight(30);
        tblRiwayatPembayaran.setGridColor(new java.awt.Color(220, 229, 242));
        tblRiwayatPembayaran.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblRiwayatPembayaran.setFillsViewportHeight(true);
        spRiwayatPembayaran.setViewportView(tblRiwayatPembayaran);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankeuangan.add(spRiwayatPembayaran, gridBagConstraints);

        scrKeuangan.setViewportView(pnlHalamankeuangan);

        tabMenu.addTab("Keuangan", scrKeuangan);

        scrKeaktifan.setBorder(null);

        pnlHalamankeaktifan.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamankeaktifan.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamankeaktifan.setLayout(new java.awt.GridBagLayout());

        lblKeaktifan.setText("Keaktifan");
        lblKeaktifan.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblKeaktifan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankeaktifan.add(lblKeaktifan, gridBagConstraints);

        pnlKeaktifanstatistik.setOpaque(false);
        pnlKeaktifanstatistik.setLayout(new java.awt.GridBagLayout());

        pnlKartutotalPoin.setBackground(new java.awt.Color(220, 229, 242));
        pnlKartutotalPoin.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlKartutotalPoin.setLayout(new java.awt.GridBagLayout());

        lblTotalPoin.setText("Total Poin");
        lblTotalPoin.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTotalPoin.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        pnlKartutotalPoin.add(lblTotalPoin, gridBagConstraints);

        lblStatTotalPoin.setText("0");
        lblStatTotalPoin.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblStatTotalPoin.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        pnlKartutotalPoin.add(lblStatTotalPoin, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        pnlKeaktifanstatistik.add(pnlKartutotalPoin, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamankeaktifan.add(pnlKeaktifanstatistik, gridBagConstraints);

        lblDaftarKeaktifan.setText("Daftar Keaktifan");
        lblDaftarKeaktifan.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblDaftarKeaktifan.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlHalamankeaktifan.add(lblDaftarKeaktifan, gridBagConstraints);

        spDaftarKeaktifan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        spDaftarKeaktifan.setPreferredSize(new java.awt.Dimension(100, 320));

        tblDaftarKeaktifan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblDaftarKeaktifan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Periode", "Kegiatan", "Tingkat", "Poin"
            }
        ));
        tblDaftarKeaktifan.setRowHeight(30);
        tblDaftarKeaktifan.setGridColor(new java.awt.Color(220, 229, 242));
        tblDaftarKeaktifan.setSelectionBackground(new java.awt.Color(122, 150, 199));
        tblDaftarKeaktifan.setFillsViewportHeight(true);
        spDaftarKeaktifan.setViewportView(tblDaftarKeaktifan);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 3.2;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHalamankeaktifan.add(spDaftarKeaktifan, gridBagConstraints);

        scrKeaktifan.setViewportView(pnlHalamankeaktifan);

        tabMenu.addTab("Keaktifan", scrKeaktifan);

        scrProfil.setBorder(null);

        pnlHalamanprofil.setBackground(new java.awt.Color(255, 255, 255));
        pnlHalamanprofil.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 32, 24, 32));
        pnlHalamanprofil.setLayout(new java.awt.GridBagLayout());

        lblProfil.setText("Profil");
        lblProfil.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblProfil.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 20, 0);
        pnlHalamanprofil.add(lblProfil, gridBagConstraints);

        pnlProfilform2.setOpaque(false);
        pnlProfilform2.setLayout(new java.awt.GridBagLayout());

        lblNim2.setText("NIM");
        lblNim2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNim2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform2.add(lblNim2, gridBagConstraints);

        lblValNim2.setText("-");
        lblValNim2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNim2.setForeground(new java.awt.Color(15, 32, 65));
        lblValNim2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform2.add(lblValNim2, gridBagConstraints);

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
        pnlProfilform2.add(lblNama2, gridBagConstraints);

        lblValNama2.setText("-");
        lblValNama2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNama2.setForeground(new java.awt.Color(15, 32, 65));
        lblValNama2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform2.add(lblValNama2, gridBagConstraints);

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
        pnlProfilform2.add(lblNik, gridBagConstraints);

        lblValNik.setText("-");
        lblValNik.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValNik.setForeground(new java.awt.Color(15, 32, 65));
        lblValNik.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProfilform2.add(lblValNik, gridBagConstraints);

        lblTempatLahir.setText("Tempat Lahir");
        lblTempatLahir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTempatLahir.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform2.add(lblTempatLahir, gridBagConstraints);

        lblValTempatLahir.setText("-");
        lblValTempatLahir.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValTempatLahir.setForeground(new java.awt.Color(15, 32, 65));
        lblValTempatLahir.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform2.add(lblValTempatLahir, gridBagConstraints);

        lblTanggalLahir.setText("Tanggal Lahir");
        lblTanggalLahir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTanggalLahir.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform2.add(lblTanggalLahir, gridBagConstraints);

        lblValTanggalLahir.setText("-");
        lblValTanggalLahir.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValTanggalLahir.setForeground(new java.awt.Color(15, 32, 65));
        lblValTanggalLahir.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform2.add(lblValTanggalLahir, gridBagConstraints);

        lblAngkatan2.setText("Angkatan");
        lblAngkatan2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAngkatan2.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlProfilform2.add(lblAngkatan2, gridBagConstraints);

        lblValAngkatan2.setText("-");
        lblValAngkatan2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblValAngkatan2.setForeground(new java.awt.Color(15, 32, 65));
        lblValAngkatan2.setPreferredSize(new java.awt.Dimension(80, 34));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProfilform2.add(lblValAngkatan2, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanprofil.add(pnlProfilform2, gridBagConstraints);

        pnlProfilform3.setOpaque(false);
        pnlProfilform3.setLayout(new java.awt.GridBagLayout());

        lblNoHp.setText("No HP");
        lblNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlProfilform3.add(lblNoHp, gridBagConstraints);

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNoHp.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        txtNoHp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNoHpActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlProfilform3.add(txtNoHp, gridBagConstraints);

        lblEmail.setText("Email");
        lblEmail.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlProfilform3.add(lblEmail, gridBagConstraints);

        txtEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEmail.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        txtEmail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEmailActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlProfilform3.add(txtEmail, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlHalamanprofil.add(pnlProfilform3, gridBagConstraints);

        lblAlamat.setText("Alamat");
        lblAlamat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAlamat.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlHalamanprofil.add(lblAlamat, gridBagConstraints);

        spAlamat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(122, 150, 199)));
        spAlamat.setPreferredSize(new java.awt.Dimension(100, 60));

<<<<<<< HEAD
        txaAlamat.setColumns(20);
        txaAlamat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaAlamat.setLineWrap(true);
        txaAlamat.setRows(3);
=======
        txaAlamat.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txaAlamat.setColumns(20);
        txaAlamat.setRows(3);
        txaAlamat.setLineWrap(true);
>>>>>>> origin/dosen
        txaAlamat.setWrapStyleWord(true);
        spAlamat.setViewportView(txaAlamat);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanprofil.add(spAlamat, gridBagConstraints);

        pnlAksiProfil.setOpaque(false);
        pnlAksiProfil.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnSimpanProfil.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpanProfil.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanProfil.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanProfil.setText("Simpan Profil");
        btnSimpanProfil.setFocusPainted(false);
        btnSimpanProfil.setPreferredSize(new java.awt.Dimension(153, 36));
        btnSimpanProfil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanProfilActionPerformed(evt);
            }
        });
=======
        btnSimpanProfil.setText("Simpan Profil");
        btnSimpanProfil.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpanProfil.setBackground(new java.awt.Color(30, 58, 110));
        btnSimpanProfil.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanProfil.setFocusPainted(false);
        btnSimpanProfil.setPreferredSize(new java.awt.Dimension(153, 36));
>>>>>>> origin/dosen
        pnlAksiProfil.add(btnSimpanProfil);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlHalamanprofil.add(pnlAksiProfil, gridBagConstraints);

        pnlGantiPassword.setBackground(new java.awt.Color(244, 247, 252));
        pnlGantiPassword.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 229, 242)));
        pnlGantiPassword.setLayout(new java.awt.GridBagLayout());

        pnlGantiPasswordisi.setOpaque(false);
        pnlGantiPasswordisi.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 4, 18));
        pnlGantiPasswordisi.setLayout(new java.awt.GridBagLayout());

        lblGantiPassword.setText("Ganti Password");
        lblGantiPassword.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblGantiPassword.setForeground(new java.awt.Color(15, 32, 65));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlGantiPasswordisi.add(lblGantiPassword, gridBagConstraints);

        pnlGantiPasswordform.setOpaque(false);
        pnlGantiPasswordform.setLayout(new java.awt.GridBagLayout());

        lblPasswordLama.setText("Password Lama");
        lblPasswordLama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPasswordLama.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlGantiPasswordform.add(lblPasswordLama, gridBagConstraints);

        pwdPasswordLama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pwdPasswordLama.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        pwdPasswordLama.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwdPasswordLamaActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlGantiPasswordform.add(pwdPasswordLama, gridBagConstraints);

        lblPasswordBaru.setText("Password Baru");
        lblPasswordBaru.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPasswordBaru.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 16);
        pnlGantiPasswordform.add(lblPasswordBaru, gridBagConstraints);

        pwdPasswordBaru.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pwdPasswordBaru.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        pwdPasswordBaru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwdPasswordBaruActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 16);
        pnlGantiPasswordform.add(pwdPasswordBaru, gridBagConstraints);

        lblKonfirmasiPassword.setText("Konfirmasi Password");
        lblKonfirmasiPassword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblKonfirmasiPassword.setForeground(new java.awt.Color(30, 58, 110));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlGantiPasswordform.add(lblKonfirmasiPassword, gridBagConstraints);

        pwdKonfirmasiPassword.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        pwdKonfirmasiPassword.setPreferredSize(new java.awt.Dimension(80, 34));
<<<<<<< HEAD
        pwdKonfirmasiPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwdKonfirmasiPasswordActionPerformed(evt);
            }
        });
=======
>>>>>>> origin/dosen
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlGantiPasswordform.add(pwdKonfirmasiPassword, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlGantiPasswordisi.add(pnlGantiPasswordform, gridBagConstraints);

        pnlAksiGantiPassword.setOpaque(false);
        pnlAksiGantiPassword.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

<<<<<<< HEAD
        btnGantiPassword.setBackground(new java.awt.Color(30, 58, 110));
        btnGantiPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnGantiPassword.setForeground(new java.awt.Color(255, 255, 255));
        btnGantiPassword.setText("Ganti Password");
        btnGantiPassword.setFocusPainted(false);
        btnGantiPassword.setPreferredSize(new java.awt.Dimension(162, 36));
        btnGantiPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGantiPasswordActionPerformed(evt);
            }
        });
=======
        btnGantiPassword.setText("Ganti Password");
        btnGantiPassword.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnGantiPassword.setBackground(new java.awt.Color(30, 58, 110));
        btnGantiPassword.setForeground(new java.awt.Color(255, 255, 255));
        btnGantiPassword.setFocusPainted(false);
        btnGantiPassword.setPreferredSize(new java.awt.Dimension(162, 36));
>>>>>>> origin/dosen
        pnlAksiGantiPassword.add(btnGantiPassword);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlGantiPasswordisi.add(pnlAksiGantiPassword, gridBagConstraints);

        lblPengisiGantiPassword.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlGantiPasswordisi.add(lblPengisiGantiPassword, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlGantiPassword.add(pnlGantiPasswordisi, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlHalamanprofil.add(pnlGantiPassword, gridBagConstraints);

        lblPengisiProfil2.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlHalamanprofil.add(lblPengisiProfil2, gridBagConstraints);

        scrProfil.setViewportView(pnlHalamanprofil);

        tabMenu.addTab("Profil", scrProfil);

        getContentPane().add(tabMenu, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

<<<<<<< HEAD
    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        int jawab = javax.swing.JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin logout?", "Konfirmasi Logout",
            javax.swing.JOptionPane.YES_NO_OPTION);
        if (jawab == javax.swing.JOptionPane.YES_OPTION) {
            try {
                util.Session.clear();
                LoginForm login = new LoginForm();
                login.setLocationRelativeTo(null);
                login.setVisible(true);
                this.dispose();
            } catch (Exception e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal logout: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void txtCariMatakuliahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariMatakuliahActionPerformed
        // TODO add your handling code here:
        muatRmkKst();
    }//GEN-LAST:event_txtCariMatakuliahActionPerformed

    private void btnAmbilKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAmbilKelasActionPerformed
        // TODO add your handling code here:
        ambilKelasTerpilih();
    }//GEN-LAST:event_btnAmbilKelasActionPerformed

    private void btnHapusKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusKelasActionPerformed
        // TODO add your handling code here:
        hapusKelasTerpilih();
    }//GEN-LAST:event_btnHapusKelasActionPerformed

    private void btnCetakKstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakKstActionPerformed
        // TODO add your handling code here:
        cetakTabel(tblKelasDiambilKst, "KST - " + mhs.getNama() + " (" + mhs.getNim() + ")"
            + (periodeAktif == null ? "" : " - " + periodeAktif.getTahunAjaran() + " " + periodeAktif.getSemester()));
    }//GEN-LAST:event_btnCetakKstActionPerformed

    private void cmbPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodeActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatCombo) muatJadwal();
    }//GEN-LAST:event_cmbPeriodeActionPerformed

    private void cmbKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKelasActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatCombo) muatPresensi();
    }//GEN-LAST:event_cmbKelasActionPerformed

    private void btnAbsenSekarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbsenSekarangActionPerformed
        // TODO add your handling code here:
        absenSekarang();
    }//GEN-LAST:event_btnAbsenSekarangActionPerformed

    private void cmbKelas2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKelas2ActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatCombo) muatTugas();
    }//GEN-LAST:event_cmbKelas2ActionPerformed

    private void btnPilihFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihFileActionPerformed
        // TODO add your handling code here:
        pilihFileTugas();
    }//GEN-LAST:event_btnPilihFileActionPerformed

    private void btnKirimTugasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKirimTugasActionPerformed
        // TODO add your handling code here:
        kirimTugasTerpilih();
    }//GEN-LAST:event_btnKirimTugasActionPerformed

    private void cmbPeriode2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriode2ActionPerformed
        // TODO add your handling code here:
        if (!sedangMuatCombo) muatKhs();
    }//GEN-LAST:event_cmbPeriode2ActionPerformed

    private void btnCetakKhsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakKhsActionPerformed
        // TODO add your handling code here:
        model.Periode p = periodeTerpilih(cmbPeriode2);
        cetakTabel(tblKartuHasilStudi, "KHS - " + mhs.getNama() + " (" + mhs.getNim() + ")"
            + (p == null ? "" : " - " + p.getTahunAjaran() + " " + p.getSemester()));
    }//GEN-LAST:event_btnCetakKhsActionPerformed

    private void txtNoHpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNoHpActionPerformed
        // TODO add your handling code here:
        txtEmail.requestFocusInWindow();
    }//GEN-LAST:event_txtNoHpActionPerformed

    private void txtEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEmailActionPerformed
        // TODO add your handling code here:
        txaAlamat.requestFocusInWindow();
    }//GEN-LAST:event_txtEmailActionPerformed

    private void btnSimpanProfilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanProfilActionPerformed
        // TODO add your handling code here:
        simpanProfil();
    }//GEN-LAST:event_btnSimpanProfilActionPerformed

    private void pwdPasswordLamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwdPasswordLamaActionPerformed
        // TODO add your handling code here:
        pwdPasswordBaru.requestFocusInWindow();
    }//GEN-LAST:event_pwdPasswordLamaActionPerformed

    private void pwdPasswordBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwdPasswordBaruActionPerformed
        // TODO add your handling code here:
        pwdPasswordBaru.requestFocusInWindow();
    }//GEN-LAST:event_pwdPasswordBaruActionPerformed

    private void pwdKonfirmasiPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwdKonfirmasiPasswordActionPerformed
        // TODO add your handling code here:
        gantiPassword();
    }//GEN-LAST:event_pwdKonfirmasiPasswordActionPerformed

    private void btnGantiPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGantiPasswordActionPerformed
        // TODO add your handling code here:
        gantiPassword();
    }//GEN-LAST:event_btnGantiPasswordActionPerformed

=======
>>>>>>> origin/dosen
    public static void main(String args[]) {
        Tema.pasang();
        java.awt.EventQueue.invokeLater(() -> new MahasiswaFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbsenSekarang;
<<<<<<< HEAD
=======
    private javax.swing.JButton btnAjukanKeDosenWali;
>>>>>>> origin/dosen
    private javax.swing.JButton btnAmbilKelas;
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnCetakKhs;
    private javax.swing.JButton btnCetakKst;
    private javax.swing.JButton btnGantiPassword;
    private javax.swing.JButton btnHapusKelas;
    private javax.swing.JButton btnKirimTugas;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPilihFile;
    private javax.swing.JButton btnRegistrasiUlang;
    private javax.swing.JButton btnSimpanProfil;
    private javax.swing.JComboBox<String> cmbKelas;
    private javax.swing.JComboBox<String> cmbKelas2;
    private javax.swing.JComboBox<String> cmbMetodeBayar;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JComboBox<String> cmbPeriode2;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblAlpa;
    private javax.swing.JLabel lblAngkatan;
    private javax.swing.JLabel lblAngkatan2;
    private javax.swing.JLabel lblBatasAkhirStudi;
    private javax.swing.JLabel lblBatasSks;
    private javax.swing.JLabel lblCariMatakuliah;
<<<<<<< HEAD
=======
    private javax.swing.JLabel lblCatatanDosenWali;
>>>>>>> origin/dosen
    private javax.swing.JLabel lblDaftarKeaktifan;
    private javax.swing.JLabel lblDaftarTugas;
    private javax.swing.JLabel lblDashboard;
    private javax.swing.JLabel lblDeadline;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblDosenWali;
    private javax.swing.JLabel lblDosenWali2;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFile;
    private javax.swing.JLabel lblGantiPassword;
    private javax.swing.JLabel lblHadir;
    private javax.swing.JLabel lblIpSemester;
    private javax.swing.JLabel lblIpk;
    private javax.swing.JLabel lblIpk2;
    private javax.swing.JLabel lblIzin;
    private javax.swing.JLabel lblJadwal;
    private javax.swing.JLabel lblJadwalHariIni;
    private javax.swing.JLabel lblJadwalKuliah;
    private javax.swing.JLabel lblJadwalRegUlang;
    private javax.swing.JLabel lblJawabanTeks;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKartuHasilStudi;
    private javax.swing.JLabel lblKeaktifan;
    private javax.swing.JLabel lblKelas;
    private javax.swing.JLabel lblKelas2;
    private javax.swing.JLabel lblKelasDiambilKst;
    private javax.swing.JLabel lblKelasTersedia;
    private javax.swing.JLabel lblKeuangan;
    private javax.swing.JLabel lblKhsNilai;
    private javax.swing.JLabel lblKomentarDosen;
    private javax.swing.JLabel lblKonfirmasiPassword;
    private javax.swing.JLabel lblKosongJadwalKuliah;
    private javax.swing.JLabel lblKosongJadwalKuliah2;
    private javax.swing.JLabel lblKosongKhsNilai;
    private javax.swing.JLabel lblKosongKhsNilai2;
    private javax.swing.JLabel lblKosongPresensi;
    private javax.swing.JLabel lblKosongPresensi2;
    private javax.swing.JLabel lblKosongRegistrasiUlang;
    private javax.swing.JLabel lblKosongRmkKst;
    private javax.swing.JLabel lblKosongRmkKst2;
    private javax.swing.JLabel lblKosongTugas;
    private javax.swing.JLabel lblKosongTugas2;
    private javax.swing.JLabel lblKosongTugas3;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMetodeBayar;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNama2;
    private javax.swing.JLabel lblNik;
    private javax.swing.JLabel lblNilai;
    private javax.swing.JLabel lblNim;
    private javax.swing.JLabel lblNim2;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblPasswordBaru;
    private javax.swing.JLabel lblPasswordLama;
    private javax.swing.JLabel lblPengisiDetail;
    private javax.swing.JLabel lblPengisiGantiPassword;
    private javax.swing.JLabel lblPengisiProfil;
    private javax.swing.JLabel lblPengisiProfil2;
    private javax.swing.JLabel lblPengisiStatus;
    private javax.swing.JLabel lblPeriode;
    private javax.swing.JLabel lblPeriode2;
    private javax.swing.JLabel lblPeriodeAktif;
    private javax.swing.JLabel lblPoinKeaktifan;
    private javax.swing.JLabel lblPresensi;
    private javax.swing.JLabel lblProdi;
    private javax.swing.JLabel lblProfil;
    private javax.swing.JLabel lblProfilMahasiswa;
    private javax.swing.JLabel lblReferensi;
    private javax.swing.JLabel lblRegistrasiUlang;
    private javax.swing.JLabel lblRiwayatPembayaran;
    private javax.swing.JLabel lblRiwayatPresensi;
    private javax.swing.JLabel lblRmkKst;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSakit;
    private javax.swing.JLabel lblSisa;
    private javax.swing.JLabel lblSksLulus;
    private javax.swing.JLabel lblSksSemester;
    private javax.swing.JLabel lblStatAlpa;
    private javax.swing.JLabel lblStatBatasSks;
    private javax.swing.JLabel lblStatDosenWali;
    private javax.swing.JLabel lblStatHadir;
    private javax.swing.JLabel lblStatIpSemester;
    private javax.swing.JLabel lblStatIpk;
    private javax.swing.JLabel lblStatIpk2;
    private javax.swing.JLabel lblStatIzin;
    private javax.swing.JLabel lblStatPoinKeaktifan;
    private javax.swing.JLabel lblStatSakit;
    private javax.swing.JLabel lblStatSisa;
    private javax.swing.JLabel lblStatSksLulus;
    private javax.swing.JLabel lblStatSksSemester;
    private javax.swing.JLabel lblStatStatusPerwalian;
    private javax.swing.JLabel lblStatStatusSemester;
    private javax.swing.JLabel lblStatSudahDibayar;
    private javax.swing.JLabel lblStatTotalPoin;
    private javax.swing.JLabel lblStatTotalSks;
    private javax.swing.JLabel lblStatTotalTagihan;
    private javax.swing.JLabel lblStatusPerwalian;
    private javax.swing.JLabel lblStatusRegistrasi;
    private javax.swing.JLabel lblStatusSemester;
    private javax.swing.JLabel lblSudahDibayar;
    private javax.swing.JLabel lblTagihan;
    private javax.swing.JLabel lblTagihanRegistrasiUlang;
    private javax.swing.JLabel lblTanggalLahir;
    private javax.swing.JLabel lblTempatLahir;
    private javax.swing.JLabel lblTipePengumpulan;
    private javax.swing.JLabel lblTotalPoin;
    private javax.swing.JLabel lblTotalSks;
    private javax.swing.JLabel lblTotalTagihan;
    private javax.swing.JLabel lblTugas;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblValAngkatan;
    private javax.swing.JLabel lblValAngkatan2;
    private javax.swing.JLabel lblValBatasAkhirStudi;
    private javax.swing.JLabel lblValDeadline;
    private javax.swing.JLabel lblValDosenWali;
    private javax.swing.JLabel lblValJadwalRegUlang;
    private javax.swing.JLabel lblValJudul;
    private javax.swing.JLabel lblValKomentarDosen;
    private javax.swing.JLabel lblValNama;
    private javax.swing.JLabel lblValNama2;
    private javax.swing.JLabel lblValNik;
    private javax.swing.JLabel lblValNilai;
    private javax.swing.JLabel lblValNim;
    private javax.swing.JLabel lblValNim2;
    private javax.swing.JLabel lblValPeriodeAktif;
    private javax.swing.JLabel lblValProdi;
    private javax.swing.JLabel lblValStatusRegistrasi;
    private javax.swing.JLabel lblValTanggalLahir;
    private javax.swing.JLabel lblValTempatLahir;
    private javax.swing.JLabel lblValTipePengumpulan;
    private javax.swing.JPanel pnlAksiGantiPassword;
    private javax.swing.JPanel pnlAksiKhsNilai;
    private javax.swing.JPanel pnlAksiPresensi;
    private javax.swing.JPanel pnlAksiProfil;
    private javax.swing.JPanel pnlAksiRegistrasiUlang;
    private javax.swing.JPanel pnlAksiRmkKst;
    private javax.swing.JPanel pnlAksiRmkKst2;
    private javax.swing.JPanel pnlAksiTugas;
    private javax.swing.JPanel pnlAksiTugas2;
    private javax.swing.JPanel pnlDashboardstatistik;
    private javax.swing.JPanel pnlDetail;
    private javax.swing.JPanel pnlDetailform;
    private javax.swing.JPanel pnlDetailisi;
    private javax.swing.JPanel pnlGantiPassword;
    private javax.swing.JPanel pnlGantiPasswordform;
    private javax.swing.JPanel pnlGantiPasswordisi;
    private javax.swing.JPanel pnlHalamandashboard;
    private javax.swing.JPanel pnlHalamanjadwalKuliah;
    private javax.swing.JPanel pnlHalamankeaktifan;
    private javax.swing.JPanel pnlHalamankeuangan;
    private javax.swing.JPanel pnlHalamankhsNilai;
    private javax.swing.JPanel pnlHalamanpresensi;
    private javax.swing.JPanel pnlHalamanprofil;
    private javax.swing.JPanel pnlHalamanregistrasiUlang;
    private javax.swing.JPanel pnlHalamanrmkKst;
    private javax.swing.JPanel pnlHalamantugas;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlJadwalKuliahform;
    private javax.swing.JPanel pnlKartualpa;
    private javax.swing.JPanel pnlKartubatasSks;
    private javax.swing.JPanel pnlKartudosenWali;
    private javax.swing.JPanel pnlKartuhadir;
    private javax.swing.JPanel pnlKartuipSemester;
    private javax.swing.JPanel pnlKartuipk;
    private javax.swing.JPanel pnlKartuipk2;
    private javax.swing.JPanel pnlKartuizin;
    private javax.swing.JPanel pnlKartupoinKeaktifan;
    private javax.swing.JPanel pnlKartusakit;
    private javax.swing.JPanel pnlKartusisa;
    private javax.swing.JPanel pnlKartusksLulus;
    private javax.swing.JPanel pnlKartusksSemester;
    private javax.swing.JPanel pnlKartustatusPerwalian;
    private javax.swing.JPanel pnlKartustatusSemester;
    private javax.swing.JPanel pnlKartusudahDibayar;
    private javax.swing.JPanel pnlKartutotalPoin;
    private javax.swing.JPanel pnlKartutotalSks;
    private javax.swing.JPanel pnlKartutotalTagihan;
    private javax.swing.JPanel pnlKeaktifanstatistik;
    private javax.swing.JPanel pnlKeuanganstatistik;
    private javax.swing.JPanel pnlKhsNilaiform;
    private javax.swing.JPanel pnlKhsNilaistatistik;
    private javax.swing.JPanel pnlPresensiform;
    private javax.swing.JPanel pnlPresensistatistik;
    private javax.swing.JPanel pnlProfil;
    private javax.swing.JPanel pnlProfilform;
    private javax.swing.JPanel pnlProfilform2;
    private javax.swing.JPanel pnlProfilform3;
    private javax.swing.JPanel pnlProfilisi;
    private javax.swing.JPanel pnlRegistrasiUlangform;
    private javax.swing.JPanel pnlRmkKstform;
    private javax.swing.JPanel pnlRmkKststatistik;
    private javax.swing.JPanel pnlStatus;
    private javax.swing.JPanel pnlStatusform;
    private javax.swing.JPanel pnlStatusisi;
    private javax.swing.JPanel pnlTugasform;
    private javax.swing.JPanel pnlTugasform2;
    private javax.swing.JPanel pnlTugasform3;
    private javax.swing.JPasswordField pwdKonfirmasiPassword;
    private javax.swing.JPasswordField pwdPasswordBaru;
    private javax.swing.JPasswordField pwdPasswordLama;
    private javax.swing.JScrollPane scrDashboard;
    private javax.swing.JScrollPane scrJadwalKuliah;
    private javax.swing.JScrollPane scrKeaktifan;
    private javax.swing.JScrollPane scrKeuangan;
    private javax.swing.JScrollPane scrKhsNilai;
    private javax.swing.JScrollPane scrPresensi;
    private javax.swing.JScrollPane scrProfil;
    private javax.swing.JScrollPane scrRegistrasiUlang;
    private javax.swing.JScrollPane scrRmkKst;
    private javax.swing.JScrollPane scrTugas;
    private javax.swing.JScrollPane spAlamat;
<<<<<<< HEAD
=======
    private javax.swing.JScrollPane spCatatanDosenWali;
>>>>>>> origin/dosen
    private javax.swing.JScrollPane spDaftarKeaktifan;
    private javax.swing.JScrollPane spDaftarTugas;
    private javax.swing.JScrollPane spDeskripsi;
    private javax.swing.JScrollPane spJadwal;
    private javax.swing.JScrollPane spJadwalHariIni;
    private javax.swing.JScrollPane spJawabanTeks;
    private javax.swing.JScrollPane spKartuHasilStudi;
    private javax.swing.JScrollPane spKelasDiambilKst;
    private javax.swing.JScrollPane spKelasTersedia;
    private javax.swing.JScrollPane spRiwayatPembayaran;
    private javax.swing.JScrollPane spRiwayatPresensi;
    private javax.swing.JScrollPane spTagihan;
    private javax.swing.JScrollPane spTagihanRegistrasiUlang;
    private javax.swing.JTabbedPane tabMenu;
    private javax.swing.JTable tblDaftarKeaktifan;
    private javax.swing.JTable tblDaftarTugas;
    private javax.swing.JTable tblJadwal;
    private javax.swing.JTable tblJadwalHariIni;
    private javax.swing.JTable tblKartuHasilStudi;
    private javax.swing.JTable tblKelasDiambilKst;
    private javax.swing.JTable tblKelasTersedia;
    private javax.swing.JTable tblRiwayatPembayaran;
    private javax.swing.JTable tblRiwayatPresensi;
    private javax.swing.JTable tblTagihan;
    private javax.swing.JTable tblTagihanRegistrasiUlang;
    private javax.swing.JTextArea txaAlamat;
<<<<<<< HEAD
=======
    private javax.swing.JTextArea txaCatatanDosenWali;
>>>>>>> origin/dosen
    private javax.swing.JTextArea txaDeskripsi;
    private javax.swing.JTextArea txaJawabanTeks;
    private javax.swing.JTextField txtCariMatakuliah;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFile;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JTextField txtReferensi;
    // End of variables declaration//GEN-END:variables
}
