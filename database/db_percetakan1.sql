-- ============================================================================
-- Database: db_percetakan1
-- Sistem Informasi Manajemen Percetakan (7 Tabel Saling Berelasi)
-- Dapat langsung di-import ke phpMyAdmin untuk melihat relasi di Designer
-- ============================================================================

CREATE DATABASE IF NOT EXISTS db_percetakan1
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_percetakan1;

-- Hapus tabel jika sudah ada (urutan anak ke induk agar aman terhadap FK)
DROP TABLE IF EXISTS pembayaran;
DROP TABLE IF EXISTS pesanan;
DROP TABLE IF EXISTS cetak;
DROP TABLE IF EXISTS desain;
DROP TABLE IF EXISTS layanan;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS users;

-- 1. Tabel users (Admin & Pelanggan)
CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Tabel pelanggan (berelasi 1-to-1 opsional ke users)
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(25) NOT NULL,
    alamat VARCHAR(255) NULL,
    CONSTRAINT fk_pelanggan_user
        FOREIGN KEY (id_user) REFERENCES users(id_user)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 3. Tabel layanan (Parent Inheritance JOINED)
CREATE TABLE layanan (
    id_layanan INT AUTO_INCREMENT PRIMARY KEY,
    nama_layanan VARCHAR(150) NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    deskripsi VARCHAR(255) NULL
) ENGINE=InnoDB;

-- 4. Tabel cetak (Child dari layanan)
CREATE TABLE cetak (
    id_layanan INT PRIMARY KEY,
    jumlah INT NOT NULL,
    harga_per_lembar DOUBLE NOT NULL,
    jenis_kertas VARCHAR(100) NOT NULL,
    ukuran VARCHAR(50) NOT NULL,
    CONSTRAINT fk_cetak_layanan
        FOREIGN KEY (id_layanan) REFERENCES layanan(id_layanan)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Tabel desain (Child dari layanan)
CREATE TABLE desain (
    id_layanan INT PRIMARY KEY,
    harga_desain DOUBLE NOT NULL,
    jumlah_revisi INT NOT NULL DEFAULT 0,
    format_file VARCHAR(100) NOT NULL,
    CONSTRAINT fk_desain_layanan
        FOREIGN KEY (id_layanan) REFERENCES layanan(id_layanan)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. Tabel pesanan (berelasi ke pelanggan, layanan, dan admin/users)
CREATE TABLE pesanan (
    id_pesanan INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT NOT NULL,
    id_layanan INT NOT NULL,
    id_admin INT NULL,
    tanggal_pesan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_biaya DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Menunggu',
    catatan VARCHAR(255) NULL,
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pesanan_layanan
        FOREIGN KEY (id_layanan) REFERENCES layanan(id_layanan)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pesanan_admin
        FOREIGN KEY (id_admin) REFERENCES users(id_user)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 7. Tabel pembayaran (berelasi 1-to-1 ke pesanan)
CREATE TABLE pembayaran (
    id_pembayaran INT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan INT NOT NULL UNIQUE,
    metode_bayar VARCHAR(50) NOT NULL,
    jumlah_bayar DOUBLE NOT NULL,
    status_bayar VARCHAR(30) NOT NULL DEFAULT 'Belum Bayar',
    tanggal_bayar DATETIME NULL,
    CONSTRAINT fk_pembayaran_pesanan
        FOREIGN KEY (id_pesanan) REFERENCES pesanan(id_pesanan)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- DATA AWAL (SEEDER)
-- ============================================================================

INSERT INTO users (id_user, username, password, nama_lengkap, role, created_at) VALUES
(1, 'admin', 'admin123', 'Admin Percetakan', 'ADMIN', NOW()),
(2, 'budi', 'budi123', 'Budi Santoso', 'PELANGGAN', NOW());

INSERT INTO pelanggan (id_pelanggan, id_user, nama, no_hp, alamat) VALUES
(1, 2, 'Budi Santoso', '081234567890', 'Jl. Merdeka No. 10, Bandung');

-- Layanan 1: Cetak (100 pcs x Rp 1.500 = Rp 150.000)
INSERT INTO layanan (id_layanan, nama_layanan, kategori, deskripsi) VALUES
(1, 'Cetak Brosur Promosi Full Color', 'Cetak', 'Cetak brosur dua sisi laminasi glossy');

INSERT INTO cetak (id_layanan, jumlah, harga_per_lembar, jenis_kertas, ukuran) VALUES
(1, 100, 1500, 'Art Paper 150gr', 'A5');

-- Layanan 2: Desain (Rp 150.000 + 2 revisi tambahan x Rp 15.000 = Rp 180.000)
INSERT INTO layanan (id_layanan, nama_layanan, kategori, deskripsi) VALUES
(2, 'Desain Logo & Kemasan Produk', 'Desain', 'Desain identitas brand modern dan siap cetak');

INSERT INTO desain (id_layanan, harga_desain, jumlah_revisi, format_file) VALUES
(2, 150000, 4, 'AI, PNG, PDF');

-- Pesanan 1 & 2
INSERT INTO pesanan (id_pesanan, id_pelanggan, id_layanan, id_admin, tanggal_pesan, total_biaya, status, catatan) VALUES
(1, 1, 1, 1, NOW(), 150000, 'Diproses', 'Mohon warna sesuai file PDF yang dikirim'),
(2, 1, 2, 1, NOW(), 180000, 'Menunggu', 'Tema warna ungu dan emas, 4x revisi');

-- Pembayaran 1 & 2
INSERT INTO pembayaran (id_pembayaran, id_pesanan, metode_bayar, jumlah_bayar, status_bayar, tanggal_bayar) VALUES
(1, 1, 'Transfer Bank', 150000, 'Lunas', NOW()),
(2, 2, 'QRIS', 180000, 'Belum Bayar', NULL);
-- 8. Tabel daftar_harga (Master tarif produk yang dikelola Admin)
DROP TABLE IF EXISTS daftar_harga;
CREATE TABLE daftar_harga (
    id_harga INT AUTO_INCREMENT PRIMARY KEY,
    kategori VARCHAR(30) NOT NULL,
    nama_produk VARCHAR(120) NOT NULL UNIQUE,
    harga DOUBLE NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT INTO daftar_harga (kategori, nama_produk, harga, satuan, updated_at) VALUES
('Cetak', 'Cetak Brosur', 1500, 'lembar', NOW()),
('Cetak', 'Cetak Kartu Nama', 800, 'pcs', NOW()),
('Cetak', 'Cetak Flyer', 1200, 'lembar', NOW()),
('Cetak', 'Cetak Poster', 8000, 'lembar', NOW()),
('Cetak', 'Cetak Banner', 25000, 'pcs', NOW()),
('Cetak', 'Cetak Stiker', 12000, 'lembar', NOW()),
('Cetak', 'Cetak Undangan', 3500, 'pcs', NOW()),
('Cetak', 'Cetak Buku', 35000, 'pcs', NOW()),
('Cetak', 'Cetak Katalog', 15000, 'pcs', NOW()),
('Cetak', 'Cetak Nota', 18000, 'buku', NOW()),
('Desain', 'Desain Logo', 150000, 'paket', NOW()),
('Desain', 'Desain Feed Instagram', 75000, 'paket', NOW()),
('Desain', 'Desain Banner', 100000, 'paket', NOW()),
('Desain', 'Desain Brosur', 120000, 'paket', NOW()),
('Desain', 'Desain Kartu Nama', 60000, 'paket', NOW()),
('Desain', 'Desain Menu', 130000, 'paket', NOW()),
('Desain', 'Desain Poster', 110000, 'paket', NOW()),
('Desain', 'Desain Undangan', 125000, 'paket', NOW());