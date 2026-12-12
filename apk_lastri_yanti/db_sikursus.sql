-- =====================================================================
-- SIKURSUS Desktop - Skema + data contoh database (lengkap)
-- Database  : db_sikursus3  (sesuai config/Database.java)
-- Termasuk  : kolom profil users untuk UAS I (nama_lengkap, email, no_hp, foto)
--             tabel kehadiran untuk UAS III
--
-- Cara pakai (phpMyAdmin / MySQL):
--   mysql -u root < db_sikursus.sql
-- PERHATIAN: skrip ini MENGHAPUS database db_sikursus3 lama lalu membuatnya ulang.
--
-- Akun contoh (password disimpan sebagai hash PBKDF2, bukan teks biasa):
--   admin    / admin12345   (ADMIN)
--   operator / operator123  (OPERATOR)
-- =====================================================================

DROP DATABASE IF EXISTS db_sikursus3;
CREATE DATABASE db_sikursus3
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_sikursus3;

-- ---------------------------------------------------------------------
-- users : akun login (+ kolom profil UAS I)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id_user       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN','OPERATOR') NOT NULL,
    aktif         TINYINT(1)   NOT NULL DEFAULT 1,
    nama_lengkap  VARCHAR(100) NULL,
    email         VARCHAR(100) NULL,
    no_hp         VARCHAR(20)  NULL,
    foto          VARCHAR(255) NULL,
    UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- peserta
-- ---------------------------------------------------------------------
CREATE TABLE peserta (
    id_peserta    INT AUTO_INCREMENT PRIMARY KEY,
    nim           VARCHAR(20)  NOT NULL,
    nama          VARCHAR(100) NOT NULL,
    jenis_kelamin CHAR(1)      NOT NULL,           -- 'L' / 'P'
    prodi         VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(20)  NULL,
    email         VARCHAR(100) NULL,
    UNIQUE KEY uq_peserta_nim (nim),
    CONSTRAINT ck_peserta_jk CHECK (jenis_kelamin IN ('L','P'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- instruktur
-- ---------------------------------------------------------------------
CREATE TABLE instruktur (
    id_instruktur INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    keahlian      VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(20)  NOT NULL,
    email         VARCHAR(100) NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- kursus
-- ---------------------------------------------------------------------
CREATE TABLE kursus (
    id_kursus   INT AUTO_INCREMENT PRIMARY KEY,
    kode_kursus VARCHAR(20)  NOT NULL,
    nama_kursus VARCHAR(100) NOT NULL,
    level       ENUM('BASIC','INTERMEDIATE','ADVANCED') NOT NULL DEFAULT 'BASIC',
    biaya       DECIMAL(12,2) NOT NULL DEFAULT 0,
    UNIQUE KEY uq_kursus_kode (kode_kursus)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- kelas : satu kursus + satu instruktur
-- ---------------------------------------------------------------------
CREATE TABLE kelas (
    id_kelas      INT AUTO_INCREMENT PRIMARY KEY,
    id_kursus     INT          NOT NULL,
    id_instruktur INT          NOT NULL,
    nama_kelas    VARCHAR(100) NOT NULL,
    tanggal_mulai DATE         NOT NULL,
    kapasitas     INT          NOT NULL DEFAULT 20,
    CONSTRAINT fk_kelas_kursus     FOREIGN KEY (id_kursus)
        REFERENCES kursus (id_kursus)         ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_kelas_instruktur FOREIGN KEY (id_instruktur)
        REFERENCES instruktur (id_instruktur) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- pendaftaran : peserta mendaftar ke kelas
-- ---------------------------------------------------------------------
CREATE TABLE pendaftaran (
    id_pendaftaran INT AUTO_INCREMENT PRIMARY KEY,
    id_peserta     INT  NOT NULL,
    id_kelas       INT  NOT NULL,
    tanggal_daftar DATE NOT NULL,
    status         ENUM('AKTIF','SELESAI','BATAL') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_daftar_peserta FOREIGN KEY (id_peserta)
        REFERENCES peserta (id_peserta) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_daftar_kelas   FOREIGN KEY (id_kelas)
        REFERENCES kelas (id_kelas)     ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- pembayaran : pembayaran atas satu pendaftaran
-- ---------------------------------------------------------------------
CREATE TABLE pembayaran (
    id_pembayaran  INT AUTO_INCREMENT PRIMARY KEY,
    id_pendaftaran INT           NOT NULL,
    tanggal_bayar  DATE          NOT NULL,
    nominal        DECIMAL(12,2) NOT NULL,
    metode         ENUM('TUNAI','TRANSFER','QRIS') NOT NULL DEFAULT 'TUNAI',
    status         ENUM('LUNAS','PENDING')         NOT NULL DEFAULT 'LUNAS',
    CONSTRAINT fk_bayar_daftar FOREIGN KEY (id_pendaftaran)
        REFERENCES pendaftaran (id_pendaftaran) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- kehadiran : kehadiran peserta pada tiap pertemuan kelas (UAS III)
-- ---------------------------------------------------------------------
CREATE TABLE kehadiran (
    id_kehadiran   INT AUTO_INCREMENT PRIMARY KEY,
    id_pendaftaran INT          NOT NULL,
    pertemuan      INT          NOT NULL,
    tanggal        DATE         NOT NULL,
    status         ENUM('HADIR','IZIN','SAKIT','ALPHA') NOT NULL DEFAULT 'HADIR',
    keterangan     VARCHAR(255) NULL,
    UNIQUE KEY uq_kehadiran_pertemuan (id_pendaftaran, pertemuan),
    CONSTRAINT fk_kehadiran_pendaftaran FOREIGN KEY (id_pendaftaran)
        REFERENCES pendaftaran (id_pendaftaran)
) ENGINE=InnoDB;

-- =====================================================================
-- DATA CONTOH
-- =====================================================================
INSERT INTO users (username, password_hash, role, aktif, nama_lengkap, email, no_hp) VALUES
('admin',
 '600000:EQvRvjgbsNB70Js7fBfbug==:x0hphg9zPWxeQNEUFug/WAO73JBpgEovWCA7pAjKxZY=',
 'ADMIN', 1, 'Administrator SIKURSUS', 'admin@gmail.com', '08111111111'),
('operator',
 '600000:XKfsrKDROCKBNYrmGQHexQ==:/yk05pXzJ9q4pBMkpcSElJUV9PD5GyLyvFVLduutyAo=',
 'OPERATOR', 1, 'Operator SIKURSUS', 'operator@gmail.com', '08123456789');

INSERT INTO instruktur (nama, keahlian, no_hp, email) VALUES
('Budi Santoso',  'Pemrograman Java',      '081234560001', 'budi@sikursus.id'),
('Siti Rahmawati','Desain Grafis',         '081234560002', 'siti@sikursus.id'),
('Andi Pratama',  'Jaringan Komputer',     '081234560003', 'andi@sikursus.id');

INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES
('JV-01', 'Dasar Pemrograman Java', 'BASIC',        750000),
('JV-02', 'Java Desktop dan MySQL', 'INTERMEDIATE', 1200000),
('DG-01', 'Desain Grafis Dasar',    'BASIC',        650000),
('NW-01', 'Administrasi Jaringan',  'ADVANCED',     1500000);

INSERT INTO kelas (id_kursus, id_instruktur, nama_kelas, tanggal_mulai, kapasitas) VALUES
(1, 1, 'Java Dasar Pagi',   '2026-12-07', 20),
(2, 1, 'Java Desktop Sore', '2026-12-14', 15),
(3, 2, 'Desain Grafis A',   '2026-12-10', 25),
(4, 3, 'Jaringan Lanjut',   '2027-01-05', 12);

INSERT INTO peserta (nim, nama, jenis_kelamin, prodi, no_hp, email) VALUES
('2924001', 'Rina Marlina',   'P', 'Informatika',        '081300000001', 'rina@gmail.com'),
('2924002', 'Dimas Aditya',   'L', 'Informatika',        '081300000002', 'dimas@gmail.com'),
('2924003', 'Fitri Handayani','P', 'Sistem Informasi',   '081300000003', 'fitri@gmail.com'),
('2924004', 'Rizki Ramadhan', 'L', 'Teknik Elektro',     '081300000004', 'rizki@gmail.com'),
('2924005', 'Nadia Putri',    'P', 'Informatika',        '081300000005', 'nadia@gmail.com');

INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status) VALUES
(1, 1, '2026-11-20', 'AKTIF'),
(2, 2, '2026-11-21', 'AKTIF'),
(3, 3, '2026-11-22', 'AKTIF'),
(4, 4, '2026-11-25', 'BATAL'),
(5, 1, '2026-11-26', 'AKTIF');

INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES
(1, '2026-11-20', 750000,  'TRANSFER', 'LUNAS'),
(2, '2026-11-21', 600000,  'TUNAI',    'PENDING'),
(2, '2026-11-28', 600000,  'QRIS',     'LUNAS'),
(3, '2026-11-22', 650000,  'TUNAI',    'LUNAS');

INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) VALUES
(1, 1, '2026-12-07', 'HADIR', NULL),
(5, 1, '2026-12-07', 'HADIR', NULL),
(1, 2, '2026-12-09', 'IZIN',  'Kegiatan kampus'),
(5, 2, '2026-12-09', 'ALPHA', NULL),
(3, 1, '2026-12-10', 'SAKIT', 'Surat dokter menyusul');
