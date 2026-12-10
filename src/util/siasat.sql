-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Dec 09, 2026 at 03:37 PM
-- Server version: 13.0.2-MariaDB
-- PHP Version: 8.5.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `siasat`
--

-- --------------------------------------------------------

--
-- Table structure for table `dosen`
--

CREATE TABLE `dosen` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `prodi_id` int(11) NOT NULL,
  `nidn` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `jabatan` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `dosen`
--

INSERT INTO `dosen` (`id`, `user_id`, `prodi_id`, `nidn`, `nama`, `email`, `no_hp`, `jabatan`) VALUES
(1, 3, 1, '670002', 'Dr. Budi Santoso, M.Kom.', 'budi@example.ac.id', '081234567890', 'Lektor'),
(2, 4, 1, '67001', 'Prof. Deni', 'dosen1@gmail.com', '0812000001', 'Dosen'),
(3, 6, 1, '602025', 'Satmoko', 'satmoko@uksw.edu', '091212121212', 'Dosen'),
(4, 13, 1, '670003', 'Mas Rusdi', NULL, NULL, 'Dosen');

-- --------------------------------------------------------

--
-- Table structure for table `fakultas`
--

CREATE TABLE `fakultas` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `fakultas`
--

INSERT INTO `fakultas` (`id`, `nama`) VALUES
(1, 'Fakultas Teknologi Informasi');

-- --------------------------------------------------------

--
-- Table structure for table `keaktifan_mahasiswa`
--

CREATE TABLE `keaktifan_mahasiswa` (
  `id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `nama_kegiatan` varchar(150) NOT NULL,
  `tingkat` varchar(50) DEFAULT NULL,
  `poin` int(11) NOT NULL DEFAULT 0,
  `diinput_oleh` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `kelas`
--

CREATE TABLE `kelas` (
  `id` int(11) NOT NULL,
  `matakuliah_id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `dosen_id` int(11) NOT NULL,
  `ruang_id` int(11) NOT NULL,
  `nama_kelas` varchar(5) NOT NULL,
  `hari` enum('Senin','Selasa','Rabu','Kamis','Jumat','Sabtu') NOT NULL,
  `jam_mulai` time NOT NULL,
  `jam_selesai` time NOT NULL,
  `kapasitas` int(11) NOT NULL,
  `jumlah_terisi` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kelas`
--

INSERT INTO `kelas` (`id`, `matakuliah_id`, `periode_id`, `dosen_id`, `ruang_id`, `nama_kelas`, `hari`, `jam_mulai`, `jam_selesai`, `kapasitas`, `jumlah_terisi`) VALUES
(1, 1, 1, 3, 2, 'A', 'Senin', '11:00:00', '13:00:00', 35, 0),
(2, 2, 1, 3, 1, 'G INT', 'Selasa', '12:00:00', '14:00:00', 5, 0),
(3, 1, 2, 3, 2, 'A', 'Senin', '04:33:00', '09:33:00', 10, 10);

-- --------------------------------------------------------

--
-- Table structure for table `kst`
--

CREATE TABLE `kst` (
  `id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `dosen_wali_id` int(11) NOT NULL,
  `total_sks` int(11) NOT NULL DEFAULT 0,
  `batas_sks` int(11) NOT NULL DEFAULT 21,
  `status_perwalian` enum('menunggu','disetujui','ditolak') NOT NULL DEFAULT 'menunggu',
  `catatan_wali` text DEFAULT NULL,
  `tgl_disetujui` datetime DEFAULT NULL,
  `status_semester` enum('belum_reg_ulang','sudah_reg_ulang','perwalian_disetujui','rmk_selesai') NOT NULL DEFAULT 'belum_reg_ulang'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kst`
--

INSERT INTO `kst` (`id`, `mahasiswa_id`, `periode_id`, `dosen_wali_id`, `total_sks`, `batas_sks`, `status_perwalian`, `catatan_wali`, `tgl_disetujui`, `status_semester`) VALUES
(1, 3, 3, 3, 3, 21, 'disetujui', NULL, '2026-12-02 16:37:43', 'perwalian_disetujui'),
(2, 4, 2, 3, 3, 21, 'disetujui', NULL, '2026-12-02 23:24:09', 'rmk_selesai'),
(3, 2, 2, 2, 3, 21, 'menunggu', NULL, NULL, 'rmk_selesai'),
(4, 5, 2, 1, 3, 21, 'disetujui', NULL, '2026-12-02 23:38:38', 'rmk_selesai'),
(5, 1, 2, 1, 3, 21, 'disetujui', NULL, '2026-12-02 23:42:58', 'rmk_selesai'),
(6, 6, 2, 1, 3, 21, 'disetujui', NULL, '2026-12-03 00:01:16', 'rmk_selesai');

-- --------------------------------------------------------

--
-- Table structure for table `kst_detail`
--

CREATE TABLE `kst_detail` (
  `id` int(11) NOT NULL,
  `kst_id` int(11) NOT NULL,
  `kelas_id` int(11) NOT NULL,
  `tgl_ambil` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kst_detail`
--

INSERT INTO `kst_detail` (`id`, `kst_id`, `kelas_id`, `tgl_ambil`) VALUES
(1, 1, 3, '2026-12-02 16:34:59'),
(2, 2, 3, '2026-12-02 23:23:02'),
(3, 3, 3, '2026-12-02 23:25:30'),
(4, 4, 3, '2026-12-02 23:36:26'),
(5, 5, 3, '2026-12-02 23:42:24'),
(6, 6, 3, '2026-12-02 23:59:24');

-- --------------------------------------------------------

--
-- Table structure for table `mahasiswa`
--

CREATE TABLE `mahasiswa` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `prodi_id` int(11) NOT NULL,
  `dosen_wali_id` int(11) DEFAULT NULL,
  `nim` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `tempat_lahir` varchar(50) DEFAULT NULL,
  `tgl_lahir` date DEFAULT NULL,
  `nik` varchar(16) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `angkatan` year(4) NOT NULL,
  `batas_akhir_studi` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `mahasiswa`
--

INSERT INTO `mahasiswa` (`id`, `user_id`, `prodi_id`, `dosen_wali_id`, `nim`, `nama`, `tempat_lahir`, `tgl_lahir`, `nik`, `no_hp`, `email`, `alamat`, `angkatan`, `batas_akhir_studi`) VALUES
(1, 2, 1, 1, '672023', 'Andi Pratama', NULL, NULL, NULL, '081278000894', '672023001@student.uksw.edu', 'rumahku ya di rumahku', '2026', '2030-08-31'),
(2, 5, 1, 2, '672025001', 'Siti Kusmini', NULL, NULL, NULL, NULL, NULL, NULL, '2025', '2030-11-30'),
(3, 8, 1, 3, '672025000', 'Amba Rusdi', 'Ngawei', '2006-08-02', '0812345678901234', '08121212121121', 'amba@gmail.com', 'JL DIPO', '2026', '2031-12-03'),
(4, 10, 1, 3, '672025002', 'Imanuel Valen', 'Tangerang', '2007-11-02', '1234567891011111', '0123456789', NULL, NULL, '2026', '2032-12-03'),
(5, 11, 1, 1, '672025008', 'Vallen Malia', 'Lampung', '2007-11-02', '12345678', '12345678', NULL, NULL, '2026', '2037-12-17'),
(6, 12, 1, 1, '672025111', 'Cynthia', 'Salatiga', '2004-12-14', '0878787878', '089797897', NULL, NULL, '2026', '2036-12-10'),
(7, 15, 1, 1, '672025021', 'Valen', NULL, NULL, NULL, NULL, NULL, NULL, '2025', '2028-02-01'),
(8, 17, 1, NULL, '67202500', 'Amba', NULL, NULL, NULL, NULL, NULL, NULL, '2025', '2029-08-01');

-- --------------------------------------------------------

--
-- Table structure for table `matakuliah`
--

CREATE TABLE `matakuliah` (
  `id` int(11) NOT NULL,
  `prodi_id` int(11) NOT NULL,
  `kode_mk` varchar(15) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `sks` int(11) NOT NULL,
  `semester_kurikulum` int(11) NOT NULL,
  `status_aktif` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `matakuliah`
--

INSERT INTO `matakuliah` (`id`, `prodi_id`, `kode_mk`, `nama`, `sks`, `semester_kurikulum`, `status_aktif`) VALUES
(1, 1, 'TI001', 'DDP', 3, 1, 1),
(2, 1, 'TI002', 'PTI', 3, 1, 1),
(3, 1, 'TI003', 'SBD', 3, 1, 1),
(4, 1, 'TI004', 'ASD', 3, 2, 1);

-- --------------------------------------------------------

--
-- Table structure for table `nilai_akhir`
--

CREATE TABLE `nilai_akhir` (
  `id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `kelas_id` int(11) NOT NULL,
  `nilai_angka` decimal(5,2) DEFAULT NULL,
  `grade` varchar(2) DEFAULT NULL,
  `status` enum('draft','terkunci') NOT NULL DEFAULT 'draft',
  `tgl_dikunci` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pembayaran`
--

CREATE TABLE `pembayaran` (
  `id` int(11) NOT NULL,
  `tagihan_id` int(11) NOT NULL,
  `divalidasi_oleh` int(11) DEFAULT NULL,
  `jumlah_bayar` decimal(12,2) NOT NULL,
  `metode` enum('online','bank','manual') NOT NULL DEFAULT 'online',
  `referensi` varchar(50) DEFAULT NULL,
  `tgl_bayar` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pembayaran`
--

INSERT INTO `pembayaran` (`id`, `tagihan_id`, `divalidasi_oleh`, `jumlah_bayar`, `metode`, `referensi`, `tgl_bayar`) VALUES
(1, 1, NULL, 3000000.00, 'online', 'REG-20261202092929-3', '2026-12-02 16:29:29'),
(2, 2, NULL, 450000.00, 'online', 'PAY-20261202093527-2', '2026-12-02 16:35:27'),
(3, 3, NULL, 3000000.00, 'online', 'REG-20261202162254-4', '2026-12-02 23:22:54'),
(4, 4, NULL, 450000.00, 'online', 'PAY-20261202162313-4', '2026-12-02 23:23:13'),
(5, 5, NULL, 3000000.00, 'online', 'REG-20261202162526-2', '2026-12-02 23:25:26'),
(6, 6, NULL, 450000.00, 'online', 'PAY-20261202162547-6', '2026-12-02 23:25:47'),
(7, 7, NULL, 3000000.00, 'online', 'REG-20261202163624-5', '2026-12-02 23:36:24'),
(8, 8, NULL, 450000.00, 'online', 'PAY-20261202163634-8', '2026-12-02 23:36:34'),
(9, 9, NULL, 3000000.00, 'online', 'REG-20261202164221-1', '2026-12-02 23:42:21'),
(10, 11, NULL, 3000000.00, 'online', 'REG-20261202165921-6', '2026-12-02 23:59:21'),
(11, 12, NULL, 450000.00, 'manual', 'REG-202612023', '2026-12-09 22:13:12');

-- --------------------------------------------------------

--
-- Table structure for table `pengaturan_biaya`
--

CREATE TABLE `pengaturan_biaya` (
  `id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `prodi_id` int(11) DEFAULT NULL,
  `angkatan` year(4) DEFAULT NULL,
  `biaya_reg_ulang` decimal(12,2) NOT NULL,
  `biaya_per_sks` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pengaturan_biaya`
--

INSERT INTO `pengaturan_biaya` (`id`, `periode_id`, `prodi_id`, `angkatan`, `biaya_reg_ulang`, `biaya_per_sks`) VALUES
(1, 1, NULL, NULL, 1500000.00, 275000.00),
(3, 3, 1, NULL, 1000000.00, 150000.00);

-- --------------------------------------------------------

--
-- Table structure for table `pengumpulan_tugas`
--

CREATE TABLE `pengumpulan_tugas` (
  `id` int(11) NOT NULL,
  `tugas_id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `file_path` varchar(255) DEFAULT NULL,
  `jawaban_teks` text DEFAULT NULL,
  `waktu_kirim` datetime NOT NULL DEFAULT current_timestamp(),
  `status` enum('tepat_waktu','terlambat') NOT NULL DEFAULT 'tepat_waktu',
  `nilai` decimal(5,2) DEFAULT NULL,
  `komentar` text DEFAULT NULL,
  `waktu_dinilai` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `periode_akademik`
--

CREATE TABLE `periode_akademik` (
  `id` int(11) NOT NULL,
  `tahun_ajaran` varchar(9) NOT NULL,
  `semester` enum('ganjil','genap') NOT NULL,
  `tgl_buka_reg_ulang` date NOT NULL,
  `tgl_tutup_reg_ulang` date NOT NULL,
  `tgl_buka_rmk` date NOT NULL,
  `tgl_tutup_rmk` date NOT NULL,
  `tgl_buka_adjustment` date NOT NULL,
  `tgl_tutup_adjustment` date NOT NULL,
  `is_aktif` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `periode_akademik`
--

INSERT INTO `periode_akademik` (`id`, `tahun_ajaran`, `semester`, `tgl_buka_reg_ulang`, `tgl_tutup_reg_ulang`, `tgl_buka_rmk`, `tgl_tutup_rmk`, `tgl_buka_adjustment`, `tgl_tutup_adjustment`, `is_aktif`) VALUES
(2, '2026', 'ganjil', '2026-12-01', '2026-12-03', '2026-12-01', '2026-12-03', '2026-12-01', '2026-12-03', 0),
(3, '2026/2027', 'ganjil', '2028-12-01', '2028-12-03', '2028-12-01', '2028-12-03', '2028-12-01', '2028-12-03', 1);

-- --------------------------------------------------------

--
-- Table structure for table `pertemuan`
--

CREATE TABLE `pertemuan` (
  `id` int(11) NOT NULL,
  `kelas_id` int(11) NOT NULL,
  `pertemuan_ke` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `materi` varchar(200) DEFAULT NULL,
  `status_absen` enum('belum_dibuka','dibuka','ditutup') NOT NULL DEFAULT 'belum_dibuka',
  `waktu_buka` datetime DEFAULT NULL,
  `waktu_tutup` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pertemuan`
--

INSERT INTO `pertemuan` (`id`, `kelas_id`, `pertemuan_ke`, `tanggal`, `materi`, `status_absen`, `waktu_buka`, `waktu_tutup`) VALUES
(1, 3, 1, '2026-12-02', NULL, 'ditutup', '2026-12-02 16:46:50', '2026-12-02 16:48:06');

-- --------------------------------------------------------

--
-- Table structure for table `prasyarat_mk`
--

CREATE TABLE `prasyarat_mk` (
  `id` int(11) NOT NULL,
  `matakuliah_id` int(11) NOT NULL,
  `prasyarat_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `prasyarat_mk`
--

INSERT INTO `prasyarat_mk` (`id`, `matakuliah_id`, `prasyarat_id`) VALUES
(4, 4, 1);

-- --------------------------------------------------------

--
-- Table structure for table `presensi`
--

CREATE TABLE `presensi` (
  `id` int(11) NOT NULL,
  `pertemuan_id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `status` enum('hadir','izin','sakit','alpa') NOT NULL DEFAULT 'alpa',
  `waktu_absen` datetime DEFAULT NULL,
  `keterangan` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `presensi`
--

INSERT INTO `presensi` (`id`, `pertemuan_id`, `mahasiswa_id`, `status`, `waktu_absen`, `keterangan`) VALUES
(1, 1, 3, 'hadir', '2026-12-02 16:48:14', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `prodi`
--

CREATE TABLE `prodi` (
  `id` int(11) NOT NULL,
  `fakultas_id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `jenjang` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `prodi`
--

INSERT INTO `prodi` (`id`, `fakultas_id`, `nama`, `jenjang`) VALUES
(1, 1, 'Teknik Informatika', 'S1'),
(2, 1, 'Sistem Informasi', 'S1'),
(3, 1, 'Desain Komunikasi Visual', 'S1');

-- --------------------------------------------------------

--
-- Table structure for table `registrasi_ulang`
--

CREATE TABLE `registrasi_ulang` (
  `id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT current_timestamp(),
  `status` enum('belum','sudah') NOT NULL DEFAULT 'belum'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `registrasi_ulang`
--

INSERT INTO `registrasi_ulang` (`id`, `mahasiswa_id`, `periode_id`, `tanggal`, `status`) VALUES
(1, 3, 2, '2026-12-02 16:29:29', 'sudah'),
(2, 4, 2, '2026-12-02 23:22:54', 'sudah'),
(3, 2, 2, '2026-12-02 23:25:26', 'sudah'),
(4, 5, 2, '2026-12-02 23:36:24', 'sudah'),
(5, 1, 2, '2026-12-02 23:42:21', 'sudah'),
(6, 6, 2, '2026-12-02 23:59:21', 'sudah');

-- --------------------------------------------------------

--
-- Table structure for table `ruang`
--

CREATE TABLE `ruang` (
  `id` int(11) NOT NULL,
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `gedung` varchar(50) DEFAULT NULL,
  `kapasitas` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ruang`
--

INSERT INTO `ruang` (`id`, `kode`, `nama`, `gedung`, `kapasitas`) VALUES
(1, 'FTI001', 'Ruang Rapat', 'FTI', 10),
(2, 'FTI002', 'Kelas 002', 'FTI', 40);

-- --------------------------------------------------------

--
-- Table structure for table `skala_nilai`
--

CREATE TABLE `skala_nilai` (
  `grade` varchar(2) NOT NULL,
  `bobot` decimal(3,2) NOT NULL,
  `nilai_min` decimal(5,2) NOT NULL,
  `nilai_max` decimal(5,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `skala_nilai`
--

INSERT INTO `skala_nilai` (`grade`, `bobot`, `nilai_min`, `nilai_max`) VALUES
('A', 4.00, 85.00, 100.00),
('AB', 3.50, 80.00, 84.99),
('B', 3.00, 70.00, 79.99),
('BC', 2.50, 65.00, 69.99),
('C', 2.00, 55.00, 64.99),
('D', 1.00, 40.00, 54.99),
('E', 0.00, 0.00, 39.99);

-- --------------------------------------------------------

--
-- Table structure for table `tagihan`
--

CREATE TABLE `tagihan` (
  `id` int(11) NOT NULL,
  `mahasiswa_id` int(11) NOT NULL,
  `periode_id` int(11) NOT NULL,
  `jenis` enum('reg_ulang','pelunasan') NOT NULL,
  `total_sks` int(11) DEFAULT NULL,
  `jumlah` decimal(12,2) NOT NULL,
  `sudah_dibayar` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status` enum('belum','lunas') NOT NULL DEFAULT 'belum',
  `tgl_dibuat` datetime NOT NULL DEFAULT current_timestamp(),
  `tgl_bayar` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tagihan`
--

INSERT INTO `tagihan` (`id`, `mahasiswa_id`, `periode_id`, `jenis`, `total_sks`, `jumlah`, `sudah_dibayar`, `status`, `tgl_dibuat`, `tgl_bayar`) VALUES
(1, 3, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 16:29:29', '2026-12-02 16:29:29'),
(2, 3, 2, 'pelunasan', 3, 450000.00, 450000.00, 'lunas', '2026-12-02 16:35:25', '2026-12-02 16:35:27'),
(3, 4, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 23:22:54', '2026-12-02 23:22:54'),
(4, 4, 2, 'pelunasan', 3, 450000.00, 450000.00, 'lunas', '2026-12-02 23:23:12', '2026-12-02 23:23:13'),
(5, 2, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 23:25:26', '2026-12-02 23:25:26'),
(6, 2, 2, 'pelunasan', 3, 450000.00, 450000.00, 'lunas', '2026-12-02 23:25:45', '2026-12-02 23:25:47'),
(7, 5, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 23:36:24', '2026-12-02 23:36:24'),
(8, 5, 2, 'pelunasan', 3, 450000.00, 450000.00, 'lunas', '2026-12-02 23:36:32', '2026-12-02 23:36:34'),
(9, 1, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 23:42:21', '2026-12-02 23:42:21'),
(10, 1, 2, 'pelunasan', 3, 450000.00, 0.00, 'belum', '2026-12-02 23:42:37', NULL),
(11, 6, 2, 'reg_ulang', NULL, 3000000.00, 3000000.00, 'lunas', '2026-12-02 23:59:21', '2026-12-02 23:59:21'),
(12, 6, 2, 'pelunasan', 3, 450000.00, 450000.00, 'lunas', '2026-12-02 23:59:32', '2026-12-09 22:13:12');

-- --------------------------------------------------------

--
-- Table structure for table `tugas`
--

CREATE TABLE `tugas` (
  `id` int(11) NOT NULL,
  `kelas_id` int(11) NOT NULL,
  `judul` varchar(150) NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `deadline` datetime NOT NULL,
  `bobot` decimal(5,2) NOT NULL DEFAULT 0.00,
  `tipe_pengumpulan` enum('file','teks') NOT NULL DEFAULT 'file',
  `format_file` varchar(100) DEFAULT NULL,
  `max_size_mb` int(11) DEFAULT 5,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(30) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('mahasiswa','dosen','admin') NOT NULL,
  `status_aktif` tinyint(1) NOT NULL DEFAULT 1,
  `last_login` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `role`, `status_aktif`, `last_login`, `created_at`) VALUES
(1, 'admin', '$2y$10$RLz39E4ci0ageMIaOpR4yO4XceTHoZQGKA8HIdySvMsJ7rQqWhVTC', 'admin', 1, '2026-12-02 23:56:00', '2026-11-29 10:13:18'),
(2, '672023', '$2y$12$GC42ivdZ1IPv3hhav4/sM.XHIvnqiNjDLyVKbbbDnMjX6r2uYG8ke', 'mahasiswa', 1, '2026-12-02 23:42:11', '2026-11-29 10:15:54'),
(3, '670002', '$2y$12$W5Sr07KV9AS1Ckt.IFT0B.aW.igE5GjpGWVlq1fjkPjVkLw0U4jdS', 'dosen', 1, '2026-12-03 00:01:00', '2026-11-29 10:40:02'),
(4, '67001', '$2y$12$OtVBda3h7SNmlg31j4cdDujmhtpUEQFv.y0WFp/Nqv.43SIJcKkuO', 'dosen', 1, '2026-11-30 15:44:50', '2026-11-30 15:35:13'),
(5, '672025001', '$2y$12$Bwb7QVVP38ORGiunD/XaPOy8LsKUhjJa297oEp8j9rOFQi30Ru4wy', 'mahasiswa', 1, '2026-12-02 23:25:21', '2026-11-30 15:36:22'),
(6, '602025', '$2y$12$icqy/WVNYvl7PWNZUXmIJeVfOpaMc1RziBbF2xio0vLOUaiVtMtvO', 'dosen', 1, '2026-12-03 00:01:40', '2026-12-02 16:20:28'),
(8, '672025000', '$2y$12$JEJNk1j.sGMYLrVaborjnuxRBIiaBAmG.v.p8au1atEH3rq4J11xS', 'mahasiswa', 1, '2026-12-02 16:47:15', '2026-12-02 16:24:07'),
(10, '672025002', '$2y$12$C.s2n4mqT5Dnr.OyMehFYenL9lZzajbojKyAr8at33Xz2lVyEAwly', 'mahasiswa', 1, '2026-12-02 23:22:48', '2026-12-02 23:22:32'),
(11, '672025008', '$2y$12$zRE1FzMx9qbbli0xFuaAae04AYGLC9LHp2fBWvA5sQo9C3MU9w.yK', 'mahasiswa', 1, '2026-12-02 23:36:15', '2026-12-02 23:34:36'),
(12, '672025111', '$2y$12$R9CQxdrtb2acAXRsEr/jhuGXox3ouNoMQmmEe6udnqhwndMofQ2fq', 'mahasiswa', 1, '2026-12-02 23:59:12', '2026-12-02 23:58:18'),
(13, '670003', '$2a$12$8w5U7sGSznIYUzGdC0o.X.jaiwi6iO6brtEXL3CHUAj8Ao1UexUuK', 'dosen', 1, NULL, '2026-12-09 14:51:27'),
(15, '672025021', '$2a$12$IoFEu2zij4CPX6hR1.PstuhBF7FyN7/UBdMsKLDKdJtOZDfBJY7mG', 'mahasiswa', 1, NULL, '2026-12-09 15:06:16'),
(17, '67202500', '$2a$12$12bUWaCnjiAbQ8sk0GCPJeyAFIleI6LXxPxg/B6jjZufdLJPmmE5a', 'mahasiswa', 1, NULL, '2026-12-09 15:11:50');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `dosen`
--
ALTER TABLE `dosen`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`),
  ADD UNIQUE KEY `nidn` (`nidn`),
  ADD KEY `prodi_id` (`prodi_id`);

--
-- Indexes for table `fakultas`
--
ALTER TABLE `fakultas`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `keaktifan_mahasiswa`
--
ALTER TABLE `keaktifan_mahasiswa`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`),
  ADD KEY `periode_id` (`periode_id`),
  ADD KEY `diinput_oleh` (`diinput_oleh`);

--
-- Indexes for table `kelas`
--
ALTER TABLE `kelas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `matakuliah_id` (`matakuliah_id`),
  ADD KEY `periode_id` (`periode_id`),
  ADD KEY `dosen_id` (`dosen_id`),
  ADD KEY `ruang_id` (`ruang_id`);

--
-- Indexes for table `kst`
--
ALTER TABLE `kst`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`),
  ADD KEY `periode_id` (`periode_id`),
  ADD KEY `dosen_wali_id` (`dosen_wali_id`);

--
-- Indexes for table `kst_detail`
--
ALTER TABLE `kst_detail`
  ADD PRIMARY KEY (`id`),
  ADD KEY `kst_id` (`kst_id`),
  ADD KEY `kelas_id` (`kelas_id`);

--
-- Indexes for table `mahasiswa`
--
ALTER TABLE `mahasiswa`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`),
  ADD UNIQUE KEY `nim` (`nim`),
  ADD UNIQUE KEY `nik` (`nik`),
  ADD KEY `prodi_id` (`prodi_id`),
  ADD KEY `dosen_wali_id` (`dosen_wali_id`);

--
-- Indexes for table `matakuliah`
--
ALTER TABLE `matakuliah`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode_mk` (`kode_mk`),
  ADD KEY `prodi_id` (`prodi_id`);

--
-- Indexes for table `nilai_akhir`
--
ALTER TABLE `nilai_akhir`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`),
  ADD KEY `kelas_id` (`kelas_id`),
  ADD KEY `grade` (`grade`);

--
-- Indexes for table `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id`),
  ADD KEY `tagihan_id` (`tagihan_id`),
  ADD KEY `divalidasi_oleh` (`divalidasi_oleh`);

--
-- Indexes for table `pengaturan_biaya`
--
ALTER TABLE `pengaturan_biaya`
  ADD PRIMARY KEY (`id`),
  ADD KEY `periode_id` (`periode_id`),
  ADD KEY `prodi_id` (`prodi_id`);

--
-- Indexes for table `pengumpulan_tugas`
--
ALTER TABLE `pengumpulan_tugas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `tugas_id` (`tugas_id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`);

--
-- Indexes for table `periode_akademik`
--
ALTER TABLE `periode_akademik`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `pertemuan`
--
ALTER TABLE `pertemuan`
  ADD PRIMARY KEY (`id`),
  ADD KEY `kelas_id` (`kelas_id`);

--
-- Indexes for table `prasyarat_mk`
--
ALTER TABLE `prasyarat_mk`
  ADD PRIMARY KEY (`id`),
  ADD KEY `matakuliah_id` (`matakuliah_id`),
  ADD KEY `prasyarat_id` (`prasyarat_id`);

--
-- Indexes for table `presensi`
--
ALTER TABLE `presensi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `pertemuan_id` (`pertemuan_id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`);

--
-- Indexes for table `prodi`
--
ALTER TABLE `prodi`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fakultas_id` (`fakultas_id`);

--
-- Indexes for table `registrasi_ulang`
--
ALTER TABLE `registrasi_ulang`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`),
  ADD KEY `periode_id` (`periode_id`);

--
-- Indexes for table `ruang`
--
ALTER TABLE `ruang`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode` (`kode`);

--
-- Indexes for table `skala_nilai`
--
ALTER TABLE `skala_nilai`
  ADD PRIMARY KEY (`grade`);

--
-- Indexes for table `tagihan`
--
ALTER TABLE `tagihan`
  ADD PRIMARY KEY (`id`),
  ADD KEY `mahasiswa_id` (`mahasiswa_id`),
  ADD KEY `periode_id` (`periode_id`);

--
-- Indexes for table `tugas`
--
ALTER TABLE `tugas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `kelas_id` (`kelas_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `dosen`
--
ALTER TABLE `dosen`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `fakultas`
--
ALTER TABLE `fakultas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `keaktifan_mahasiswa`
--
ALTER TABLE `keaktifan_mahasiswa`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `kelas`
--
ALTER TABLE `kelas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `kst`
--
ALTER TABLE `kst`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `kst_detail`
--
ALTER TABLE `kst_detail`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `mahasiswa`
--
ALTER TABLE `mahasiswa`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `matakuliah`
--
ALTER TABLE `matakuliah`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `nilai_akhir`
--
ALTER TABLE `nilai_akhir`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pembayaran`
--
ALTER TABLE `pembayaran`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `pengaturan_biaya`
--
ALTER TABLE `pengaturan_biaya`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `pengumpulan_tugas`
--
ALTER TABLE `pengumpulan_tugas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `periode_akademik`
--
ALTER TABLE `periode_akademik`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `pertemuan`
--
ALTER TABLE `pertemuan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `prasyarat_mk`
--
ALTER TABLE `prasyarat_mk`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `presensi`
--
ALTER TABLE `presensi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `prodi`
--
ALTER TABLE `prodi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `registrasi_ulang`
--
ALTER TABLE `registrasi_ulang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `ruang`
--
ALTER TABLE `ruang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `tagihan`
--
ALTER TABLE `tagihan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `tugas`
--
ALTER TABLE `tugas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `dosen`
--
ALTER TABLE `dosen`
  ADD CONSTRAINT `1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  ADD CONSTRAINT `2` FOREIGN KEY (`prodi_id`) REFERENCES `prodi` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION;

--
-- Constraints for table `kelas`
--
ALTER TABLE `kelas`
  ADD CONSTRAINT `fk_kelas_mk` FOREIGN KEY (`matakuliah_id`) REFERENCES `matakuliah` (`id`);

--
-- Constraints for table `mahasiswa`
--
ALTER TABLE `mahasiswa`
  ADD CONSTRAINT `fk_mhs_prodi` FOREIGN KEY (`prodi_id`) REFERENCES `prodi` (`id`),
  ADD CONSTRAINT `fk_mhs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_mhs_wali` FOREIGN KEY (`dosen_wali_id`) REFERENCES `dosen` (`id`);

--
-- Constraints for table `matakuliah`
--
ALTER TABLE `matakuliah`
  ADD CONSTRAINT `fk_mk_prodi` FOREIGN KEY (`prodi_id`) REFERENCES `prodi` (`id`);

--
-- Constraints for table `prasyarat_mk`
--
ALTER TABLE `prasyarat_mk`
  ADD CONSTRAINT `fk_pra_mk` FOREIGN KEY (`matakuliah_id`) REFERENCES `matakuliah` (`id`),
  ADD CONSTRAINT `fk_pra_pra` FOREIGN KEY (`prasyarat_id`) REFERENCES `matakuliah` (`id`);

--
-- Constraints for table `prodi`
--
ALTER TABLE `prodi`
  ADD CONSTRAINT `fk_prodi_fakultas` FOREIGN KEY (`fakultas_id`) REFERENCES `fakultas` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
