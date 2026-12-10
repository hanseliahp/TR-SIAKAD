-- =====================================================================
-- SIAKAD (Tugas Rancang PBO 2026) - skema + data contoh
-- DBMS   : MySQL 8 / MariaDB (InnoDB, utf8mb4)
-- Tabel  : 14 (sesuai ERD final)
-- Catatan: ID diisi manual (tanpa AUTO_INCREMENT), sama seperti perilaku DAO saat ini.
-- Akun contoh (password disimpan sebagai SHA-256 hex, bukan teks biasa):
--   admin / admin123   | dosen1 / dosen123   | mhs1 / mhs123
-- =====================================================================

DROP DATABASE IF EXISTS `siakad_db`;
CREATE DATABASE `siakad_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `siakad_db`;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- 1. STRUKTUR TABEL
-- ---------------------------------------------------------------------

CREATE TABLE `fakultas` (
  `id_fakultas`   INT          NOT NULL,
  `kode_fakultas` VARCHAR(10)  NOT NULL,
  `nama_fakultas` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`id_fakultas`),
  UNIQUE KEY `uk_fakultas_kode` (`kode_fakultas`)
) ENGINE=InnoDB;

CREATE TABLE `program_studi` (
  `id_program_studi`   INT          NOT NULL,
  `kode_program_studi` VARCHAR(10)  NOT NULL,
  `program_studi`      VARCHAR(100) NOT NULL,
  `id_fakultas`        INT          NOT NULL,
  `biaya_sks`          INT          NOT NULL,
  PRIMARY KEY (`id_program_studi`),
  UNIQUE KEY `uk_prodi_kode` (`kode_program_studi`),
  CONSTRAINT `Program_Studi_Fakultas_FK` FOREIGN KEY (`id_fakultas`) REFERENCES `fakultas` (`id_fakultas`),
  CONSTRAINT `ck_prodi_biaya` CHECK (`biaya_sks` >= 0)
) ENGINE=InnoDB;

CREATE TABLE `mahasiswa` (
  `id_mahasiswa`     INT          NOT NULL,
  `nim`              VARCHAR(15)  NOT NULL,
  `nama_mahasiswa`   VARCHAR(255) NOT NULL,
  `id_program_studi` INT          NOT NULL,
  PRIMARY KEY (`id_mahasiswa`),
  UNIQUE KEY `uk_mahasiswa_nim` (`nim`),
  CONSTRAINT `Mahasiswa_Program_Studi_FK` FOREIGN KEY (`id_program_studi`) REFERENCES `program_studi` (`id_program_studi`)
) ENGINE=InnoDB;

CREATE TABLE `dosen` (
  `id_dosen`   INT          NOT NULL,
  `nip`        VARCHAR(20)  NOT NULL,
  `nama_dosen` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`id_dosen`),
  UNIQUE KEY `uk_dosen_nip` (`nip`)
) ENGINE=InnoDB;

CREATE TABLE `mata_kuliah` (
  `id_mata_kuliah`   INT          NOT NULL,
  `id_program_studi` INT          NOT NULL,
  `kode_mata_kuliah` VARCHAR(10)  NOT NULL,
  `nama_mata_kuliah` VARCHAR(100) NOT NULL,
  `jumlah_sks`       INT          NOT NULL,
  PRIMARY KEY (`id_mata_kuliah`),
  UNIQUE KEY `uk_matkul_kode` (`kode_mata_kuliah`),
  CONSTRAINT `Mata_Kuliah_Program_Studi_FK` FOREIGN KEY (`id_program_studi`) REFERENCES `program_studi` (`id_program_studi`),
  CONSTRAINT `ck_matkul_sks` CHECK (`jumlah_sks` BETWEEN 1 AND 6)
) ENGINE=InnoDB;

CREATE TABLE `periode_akademik` (
  `id_periode_akademik` INT         NOT NULL,
  `tahun_ajar`          VARCHAR(9)  NOT NULL,
  `semester`            VARCHAR(10) NOT NULL,
  `status_aktif`        TINYINT(1)  NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_periode_akademik`),
  UNIQUE KEY `uk_periode` (`tahun_ajar`, `semester`)
) ENGINE=InnoDB;

CREATE TABLE `ruang_kelas` (
  `id_ruang_kelas`   INT          NOT NULL,
  `kode_ruang_kelas` VARCHAR(10)  NOT NULL,
  `gedung`           VARCHAR(100) NOT NULL,
  PRIMARY KEY (`id_ruang_kelas`),
  UNIQUE KEY `uk_ruang_kode` (`kode_ruang_kelas`)
) ENGINE=InnoDB;

CREATE TABLE `waktu` (
  `id_waktu`      INT         NOT NULL,
  `hari`          VARCHAR(10) NOT NULL,
  `pukul_mulai`   TIME        NOT NULL,
  `pukul_selesai` TIME        NOT NULL,
  PRIMARY KEY (`id_waktu`),
  CONSTRAINT `ck_waktu_urut` CHECK (`pukul_selesai` > `pukul_mulai`)
) ENGINE=InnoDB;

CREATE TABLE `kelas_mata_kuliah` (
  `id_kelas_mata_kuliah` INT NOT NULL,
  `id_mata_kuliah`       INT NOT NULL,
  `id_dosen`             INT NOT NULL,
  `id_ruang_kelas`       INT NOT NULL,
  `id_periode_akademik`  INT NOT NULL,
  PRIMARY KEY (`id_kelas_mata_kuliah`),
  KEY `Kelas_Mata_Kuliah_Dosen_FK` (`id_dosen`),
  KEY `Kelas_Mata_Kuliah_Mata_Kuliah_FK` (`id_mata_kuliah`),
  KEY `Kelas_Mata_Kuliah_Periode_Akademik_FK` (`id_periode_akademik`),
  KEY `Kelas_Mata_Kuliah_Ruang_Kelas_FK` (`id_ruang_kelas`),
  CONSTRAINT `Kelas_Mata_Kuliah_Dosen_FK` FOREIGN KEY (`id_dosen`) REFERENCES `dosen` (`id_dosen`),
  CONSTRAINT `Kelas_Mata_Kuliah_Mata_Kuliah_FK` FOREIGN KEY (`id_mata_kuliah`) REFERENCES `mata_kuliah` (`id_mata_kuliah`),
  CONSTRAINT `Kelas_Mata_Kuliah_Periode_Akademik_FK` FOREIGN KEY (`id_periode_akademik`) REFERENCES `periode_akademik` (`id_periode_akademik`),
  CONSTRAINT `Kelas_Mata_Kuliah_Ruang_Kelas_FK` FOREIGN KEY (`id_ruang_kelas`) REFERENCES `ruang_kelas` (`id_ruang_kelas`)
) ENGINE=InnoDB;

CREATE TABLE `jadwal_kelas` (
  `id_kelas_mata_kuliah` INT NOT NULL,
  `id_waktu`             INT NOT NULL,
  PRIMARY KEY (`id_kelas_mata_kuliah`, `id_waktu`),
  KEY `Jadwal_Kelas_Waktu_FK` (`id_waktu`),
  CONSTRAINT `Jadwal_Kelas_Kelas_Mata_Kuliah_FK` FOREIGN KEY (`id_kelas_mata_kuliah`) REFERENCES `kelas_mata_kuliah` (`id_kelas_mata_kuliah`),
  CONSTRAINT `Jadwal_Kelas_Waktu_FK` FOREIGN KEY (`id_waktu`) REFERENCES `waktu` (`id_waktu`)
) ENGINE=InnoDB;

CREATE TABLE `registrasi` (
  `id_registrasi`        INT        NOT NULL,
  `id_mahasiswa`         INT        NOT NULL,
  `id_kelas_mata_kuliah` INT        NOT NULL,
  `nilai`                VARCHAR(2) DEFAULT NULL,
  PRIMARY KEY (`id_registrasi`),
  UNIQUE KEY `uk_registrasi_mhs_kelas` (`id_mahasiswa`, `id_kelas_mata_kuliah`),
  KEY `Registrasi_Kelas_Mata_Kuliah_FK` (`id_kelas_mata_kuliah`),
  CONSTRAINT `Registrasi_Mahasiswa_FK` FOREIGN KEY (`id_mahasiswa`) REFERENCES `mahasiswa` (`id_mahasiswa`),
  CONSTRAINT `Registrasi_Kelas_Mata_Kuliah_FK` FOREIGN KEY (`id_kelas_mata_kuliah`) REFERENCES `kelas_mata_kuliah` (`id_kelas_mata_kuliah`),
  CONSTRAINT `ck_registrasi_nilai` CHECK (`nilai` IS NULL OR `nilai` IN ('A','AB','B','BC','C','D','E'))
) ENGINE=InnoDB;

CREATE TABLE `tugas` (
  `id_tugas`             INT          NOT NULL,
  `id_kelas_mata_kuliah` INT          NOT NULL,
  `judul_tugas`          VARCHAR(150) NOT NULL,
  `deskripsi`            TEXT         DEFAULT NULL,
  `batas_pengumpulan`    DATETIME     NOT NULL,
  PRIMARY KEY (`id_tugas`),
  KEY `Tugas_Kelas_Mata_Kuliah_FK` (`id_kelas_mata_kuliah`),
  CONSTRAINT `Tugas_Kelas_Mata_Kuliah_FK` FOREIGN KEY (`id_kelas_mata_kuliah`) REFERENCES `kelas_mata_kuliah` (`id_kelas_mata_kuliah`)
) ENGINE=InnoDB;

CREATE TABLE `nilai_tugas` (
  `id_nilai_tugas` INT          NOT NULL,
  `id_tugas`       INT          NOT NULL,
  `id_registrasi`  INT          NOT NULL,
  `tanggal_kumpul` DATETIME     DEFAULT NULL,
  `nilai_tugas`    DECIMAL(5,2) DEFAULT NULL,
  PRIMARY KEY (`id_nilai_tugas`),
  UNIQUE KEY `uk_nilai_tugas_tugas_reg` (`id_tugas`, `id_registrasi`),
  KEY `Nilai_Tugas_Registrasi_FK` (`id_registrasi`),
  CONSTRAINT `Nilai_Tugas_Tugas_FK` FOREIGN KEY (`id_tugas`) REFERENCES `tugas` (`id_tugas`),
  CONSTRAINT `Nilai_Tugas_Registrasi_FK` FOREIGN KEY (`id_registrasi`) REFERENCES `registrasi` (`id_registrasi`),
  CONSTRAINT `ck_nilai_tugas_range` CHECK (`nilai_tugas` IS NULL OR `nilai_tugas` BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE `user` (
  `id_user`       INT          NOT NULL,
  `username`      VARCHAR(50)  NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `role`          VARCHAR(20)  NOT NULL,
  `id_dosen`      INT          DEFAULT NULL,
  `id_mahasiswa`  INT          DEFAULT NULL,
  PRIMARY KEY (`id_user`),
  UNIQUE KEY `uk_user_username` (`username`),
  UNIQUE KEY `uk_user_dosen` (`id_dosen`),
  UNIQUE KEY `uk_user_mahasiswa` (`id_mahasiswa`),
  CONSTRAINT `User_Dosen_FK` FOREIGN KEY (`id_dosen`) REFERENCES `dosen` (`id_dosen`),
  CONSTRAINT `User_Mahasiswa_FK` FOREIGN KEY (`id_mahasiswa`) REFERENCES `mahasiswa` (`id_mahasiswa`),
  CONSTRAINT `ck_user_role` CHECK (`role` IN ('ADMIN','DOSEN','MAHASISWA'))
) ENGINE=InnoDB;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 2. DATA CONTOH (urutan: induk dulu, anak kemudian)
-- ---------------------------------------------------------------------

INSERT INTO `fakultas` VALUES
(1, 'FTI', 'Fakultas Teknologi Informasi'),
(2, 'FEB', 'Fakultas Ekonomi dan Bisnis');

INSERT INTO `program_studi` VALUES
(1, 'TI', 'Teknik Informatika', 1, 150000),
(2, 'SI', 'Sistem Informasi',   1, 145000),
(3, 'MJ', 'Manajemen',         2, 130000);

INSERT INTO `dosen` VALUES
(1, '198001012005011001', 'Dr. Budi Santoso'),
(2, '198203152006042002', 'Siti Rahmawati, M.Kom.'),
(3, '197905202004031003', 'Agus Prasetyo, M.T.'),
(4, '198511102010122004', 'Dewi Lestari, M.Cs.');

INSERT INTO `mahasiswa` VALUES
(1, '672024001', 'Andi Pratama',    1),
(2, '672024002', 'Bella Safitri',   1),
(3, '672024003', 'Candra Wijaya',   1),
(4, '672024004', 'Dina Maharani',   2),
(5, '672024005', 'Eko Nugroho',     2),
(6, '672024006', 'Fitri Handayani', 3);

INSERT INTO `mata_kuliah` VALUES
(1, 1, 'TI201', 'Sistem Operasi',                3),
(2, 1, 'TI202', 'Pemrograman Berorientasi Objek', 3),
(3, 1, 'TI203', 'Basis Data',                    3),
(4, 1, 'TI204', 'Jaringan Komputer',             3),
(5, 1, 'TI101', 'Algoritma dan Pemrograman',     3),
(6, 2, 'SI101', 'Pengantar Sistem Informasi',    2);

INSERT INTO `periode_akademik` VALUES
(1, '2025/2026', 'Genap', 0),
(2, '2026/2027', 'Ganjil', 1);

INSERT INTO `ruang_kelas` VALUES
(1, 'R101', 'Gedung A'),
(2, 'R102', 'Gedung A'),
(3, 'LAB1', 'Gedung B');

INSERT INTO `waktu` VALUES
(1, 'Senin',  '08:00:00', '10:30:00'),
(2, 'Senin',  '10:30:00', '13:00:00'),
(3, 'Selasa', '08:00:00', '10:30:00'),
(4, 'Selasa', '10:30:00', '13:00:00'),
(5, 'Rabu',   '08:00:00', '10:30:00'),
(6, 'Rabu',   '10:30:00', '13:00:00');

-- Kelas 1-4: periode aktif (2026/2027 Ganjil). Kelas 5-6: periode lalu (sudah bernilai).
INSERT INTO `kelas_mata_kuliah` VALUES
(1, 1, 1, 1, 2),
(2, 2, 2, 2, 2),
(3, 3, 3, 1, 2),
(4, 4, 4, 3, 2),
(5, 5, 1, 2, 1),
(6, 6, 2, 3, 1);

INSERT INTO `jadwal_kelas` VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6);

INSERT INTO `registrasi` VALUES
(1,  1, 1, NULL),
(2,  1, 2, NULL),
(3,  1, 3, NULL),
(4,  2, 1, NULL),
(5,  2, 2, NULL),
(6,  3, 1, NULL),
(7,  3, 4, NULL),
(8,  1, 5, 'A'),
(9,  2, 5, 'AB'),
(10, 4, 6, 'B'),
(11, 5, 6, 'BC');

INSERT INTO `tugas` VALUES
(1, 1, 'Tugas 1 - Penjadwalan CPU',     'Simulasikan algoritma FCFS dan Round Robin.',        '2026-12-15 23:59:00'),
(2, 1, 'Tugas 2 - Sinkronisasi Proses', 'Selesaikan kasus producer-consumer dengan semaphore.', '2026-12-22 23:59:00'),
(3, 2, 'Tugas 1 - Class Diagram',       'Buat class diagram untuk studi kasus perpustakaan.', '2026-12-14 23:59:00'),
(4, 3, 'Tugas 1 - Normalisasi',         'Normalisasikan tabel sampai 3NF.',                   '2026-12-16 23:59:00'),
(5, 5, 'Tugas 1 - Flowchart',           'Buat flowchart program bilangan prima.',             '2026-05-10 23:59:00');

INSERT INTO `nilai_tugas` VALUES
(1, 1, 1, '2026-12-05 10:15:00', 85.00),
(2, 1, 4, '2026-12-06 09:00:00', 90.50),
(3, 1, 6, '2026-12-07 20:30:00', NULL),
(4, 2, 1, NULL, NULL),
(5, 3, 2, '2026-12-04 14:00:00', 88.00),
(6, 3, 5, '2026-12-05 16:45:00', 78.00),
(7, 4, 3, NULL, NULL),
(8, 5, 8, '2026-05-09 22:10:00', 95.00),
(9, 5, 9, '2026-05-10 08:30:00', 87.50);

INSERT INTO `user` VALUES
(1, 'admin',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN',     NULL, NULL),
(2, 'dosen1', '6a43336baf50915c0042ba1ccecc7c75072763569bf8ad735bd7f6b4419ceb67', 'DOSEN',     1,    NULL),
(3, 'mhs1',   'eb67db6839be4d7309b3a070101dc9756e443291a945df9d0b8afa433678cb44',   'MAHASISWA', NULL, 1);

-- ---------------------------------------------------------------------
-- 3. TRIGGER INTEGRITAS: tugas dan registrasi pada Nilai_Tugas harus
--    berasal dari kelas_mata_kuliah yang sama.
-- ---------------------------------------------------------------------

DELIMITER $$

CREATE TRIGGER `trg_nilai_tugas_bi` BEFORE INSERT ON `nilai_tugas`
FOR EACH ROW
BEGIN
  IF (SELECT `id_kelas_mata_kuliah` FROM `tugas` WHERE `id_tugas` = NEW.`id_tugas`)
     <> (SELECT `id_kelas_mata_kuliah` FROM `registrasi` WHERE `id_registrasi` = NEW.`id_registrasi`) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Tugas dan registrasi berasal dari kelas mata kuliah yang berbeda';
  END IF;
END$$

CREATE TRIGGER `trg_nilai_tugas_bu` BEFORE UPDATE ON `nilai_tugas`
FOR EACH ROW
BEGIN
  IF (SELECT `id_kelas_mata_kuliah` FROM `tugas` WHERE `id_tugas` = NEW.`id_tugas`)
     <> (SELECT `id_kelas_mata_kuliah` FROM `registrasi` WHERE `id_registrasi` = NEW.`id_registrasi`) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Tugas dan registrasi berasal dari kelas mata kuliah yang berbeda';
  END IF;
END$$

DELIMITER ;
