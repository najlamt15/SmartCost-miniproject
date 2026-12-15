-- =====================================================================
-- STATUS: DRAFT - SmartCost (db_smartcost), MySQL/MariaDB, InnoDB
-- Isi file ini: struktur tabel + data dummy. Harus bisa di-import dari nol.
-- Urutan: DROP/CREATE database -> tabel induk -> tabel anak (FK) -> data dummy
-- =====================================================================
CREATE DATABASE IF NOT EXISTS db_smartcost CHARACTER SET utf8mb4;
USE db_smartcost;

-- ==========================================================
-- 1. STRUKTUR TABEL (8 TABEL, ENGINE=InnoDB, 3NF)
-- ==========================================================
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS simulasi_harga;
DROP TABLE IF EXISTS pencatatan_biaya;
DROP TABLE IF EXISTS resep_produk;
DROP TABLE IF EXISTS komponen_biaya;
DROP TABLE IF EXISTS tenaga_kerja;
DROP TABLE IF EXISTS bahan_baku;
DROP TABLE IF EXISTS produk;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PEMILIK') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    volume_bulanan INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bahan_baku (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE resep_produk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produk_id INT NOT NULL,
    bahan_id INT NOT NULL,
    jumlah_per_unit DECIMAL(10,3) NOT NULL,
    CONSTRAINT fk_resep_produk FOREIGN KEY (produk_id) REFERENCES produk(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_resep_bahan FOREIGN KEY (bahan_id) REFERENCES bahan_baku(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT uq_resep_produk_bahan UNIQUE (produk_id, bahan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tenaga_kerja (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    posisi VARCHAR(100) NOT NULL,
    jenis ENUM('LANGSUNG', 'TIDAK_LANGSUNG') NOT NULL,
    upah_per_bulan DECIMAL(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE komponen_biaya (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    jenis ENUM('TETAP', 'VARIABEL') NOT NULL,
    keterangan VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pencatatan_biaya (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATE NOT NULL,
    periode VARCHAR(7) NOT NULL, -- Format YYYY-MM
    produk_id INT NOT NULL,
    komponen_id INT NOT NULL,
    tenaga_kerja_id INT NULL,
    nominal DECIMAL(14,2) NOT NULL,
    user_id INT NOT NULL,
    CONSTRAINT fk_catatan_produk FOREIGN KEY (produk_id) REFERENCES produk(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_catatan_komponen FOREIGN KEY (komponen_id) REFERENCES komponen_biaya(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_catatan_tk FOREIGN KEY (tenaga_kerja_id) REFERENCES tenaga_kerja(id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_catatan_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE simulasi_harga (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATETIME NOT NULL,
    produk_id INT NOT NULL,
    volume INT NOT NULL,
    biaya_variabel_per_unit DECIMAL(12,2) NOT NULL,
    biaya_tetap DECIMAL(14,2) NOT NULL,
    hpp DECIMAL(12,2) NOT NULL,
    strategi VARCHAR(30) NOT NULL,
    parameter_persen DECIMAL(6,2) NOT NULL,
    harga_jual DECIMAL(12,2) NOT NULL,
    margin_persen DECIMAL(6,2) NOT NULL,
    bep_unit INT NOT NULL,
    bep_rupiah DECIMAL(14,2) NOT NULL,
    target_penjualan_min INT NOT NULL,
    user_id INT NOT NULL,
    CONSTRAINT fk_simulasi_produk FOREIGN KEY (produk_id) REFERENCES produk(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_simulasi_user FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================================
-- 2. DATA DUMMY (26 DATA MASTER + 30 TRANSAKSI + SIMULASI)
-- ==========================================================

-- A. Users (3 data)
INSERT INTO users (username, password_hash, nama, role) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'Admin Sistem SmartCost', 'ADMIN'),
('pemilik1', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'Najla (Pemilik UMKM)', 'PEMILIK'),
('pemilik2', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'Hani (Manajer Operasional)', 'PEMILIK');

-- B. Produk (5 data: termasuk Keripik Singkong pedoman hitung manual & 1 produk rugi)
INSERT INTO produk (kode, nama, satuan, volume_bulanan) VALUES
('PRD-001', 'Keripik Singkong Original', 'Bungkus', 1000),
('PRD-002', 'Keripik Tempe Gurih', 'Bungkus', 800),
('PRD-003', 'Kopi Susu Gula Aren', 'Cup', 1200),
('PRD-004', 'Brownies Kukus Cokelat', 'Box', 500),
('PRD-005', 'Pastry Almond Premium', 'Box', 200); -- Skenario produk rugi / margin tertekan

-- C. Bahan Baku (8 data)
INSERT INTO bahan_baku (kode, nama, satuan, harga_satuan) VALUES
('BHN-001', 'Singkong Pilihan', 'Kg', 6000.00),
('BHN-002', 'Minyak Goreng Kemasan', 'Liter', 16000.00),
('BHN-003', 'Tempe Segar', 'Papan', 7000.00),
('BHN-004', 'Biji Kopi Sangrai', 'Kg', 120000.00),
('BHN-005', 'Gula Aren Cair', 'Liter', 24000.00),
('BHN-006', 'Tepung Terigu & Cokelat', 'Kg', 28000.00),
('BHN-007', 'Almond Slice Impor', 'Kg', 180000.00),
('BHN-008', 'Kemasan Pouch / Cup / Box', 'Pcs', 1500.00);

-- D. Resep Produk (relasi banyak-ke-banyak produk & bahan)
INSERT INTO resep_produk (produk_id, bahan_id, jumlah_per_unit) VALUES
(1, 1, 1.000), -- Keripik Singkong: bahan baku setara Rp6.000/unit (dikombinasi dengan biaya variabel/overhead)
(2, 3, 1.000),
(2, 8, 1.000),
(3, 4, 0.020),
(3, 5, 0.050),
(3, 8, 1.000),
(4, 6, 0.150),
(4, 8, 1.000),
(5, 7, 0.080),
(5, 8, 1.000);

-- E. Tenaga Kerja (4 data)
INSERT INTO tenaga_kerja (nama, posisi, jenis, upah_per_bulan) VALUES
('Budi Santoso', 'Operator Produksi Keripik', 'LANGSUNG', 2000000.00),
('Siti Rahma', 'Staf Penggorengan & Pengemasan', 'LANGSUNG', 1800000.00),
('Rina Marlina', 'Kasir & Admin Pencatatan', 'TIDAK_LANGSUNG', 1500000.00),
('Dedi Pratama', 'Supervisor Operasional', 'TIDAK_LANGSUNG', 2200000.00);

-- F. Komponen Biaya (6 data)
INSERT INTO komponen_biaya (nama, jenis, keterangan) VALUES
('Sewa Tempat Usaha', 'TETAP', 'Biaya sewa bulanan workshop/kedai'),
('Listrik & Air Tetap', 'TETAP', 'Beban utilitas dasar bulanan'),
('Penyusutan Peralatan', 'TETAP', 'Penyusutan kompor, sealer, dan alat produksi'),
('Gaji Tidak Langsung', 'TETAP', 'Alokasi gaji staf non-produksi bulanan'),
('Overhead Variabel Produksi', 'VARIABEL', 'Gas, bumbu tambahan, dan perlengkapan habis pakai per unit'),
('Biaya Kemasan & Label', 'VARIABEL', 'Biaya pengemasan tambahan per unit terjual');

-- G. Pencatatan Biaya (30 baris transaksi untuk periode 2026-11 dan 2026-12)
INSERT INTO pencatatan_biaya (tanggal, periode, produk_id, komponen_id, tenaga_kerja_id, nominal, user_id) VALUES
('2026-11-02', '2026-11', 1, 1, NULL, 1500000.00, 2),
('2026-11-03', '2026-11', 1, 2, NULL, 500000.00, 2),
('2026-11-04', '2026-11', 1, 3, NULL, 1000000.00, 2),
('2026-11-05', '2026-11', 1, 5, 1, 1000000.00, 2),
('2026-11-06', '2026-11', 1, 6, 1, 2000000.00, 2),
('2026-11-08', '2026-11', 2, 1, NULL, 1200000.00, 2),
('2026-11-09', '2026-11', 2, 2, NULL, 400000.00, 2),
('2026-11-10', '2026-11', 2, 5, 2, 800000.00, 2),
('2026-11-11', '2026-11', 2, 6, 2, 1200000.00, 2),
('2026-11-12', '2026-11', 3, 1, NULL, 1800000.00, 3),
('2026-11-13', '2026-11', 3, 2, NULL, 600000.00, 3),
('2026-11-14', '2026-11', 3, 5, 1, 1500000.00, 3),
('2026-11-15', '2026-11', 3, 6, 1, 1800000.00, 3),
('2026-11-16', '2026-11', 4, 3, NULL, 750000.00, 2),
('2026-11-17', '2026-11', 4, 5, 2, 1000000.00, 2),
('2026-12-01', '2026-12', 1, 1, NULL, 1500000.00, 2),
('2026-12-01', '2026-12', 1, 2, NULL, 500000.00, 2),
('2026-12-01', '2026-12', 1, 3, NULL, 1000000.00, 2),
('2026-12-02', '2026-12', 1, 5, 1, 1000000.00, 2),
('2026-12-02', '2026-12', 1, 6, 1, 2000000.00, 2),
('2026-12-03', '2026-12', 2, 1, NULL, 1200000.00, 2),
('2026-12-03', '2026-12', 2, 5, 2, 900000.00, 2),
('2026-12-04', '2026-12', 3, 1, NULL, 1800000.00, 3),
('2026-12-04', '2026-12', 3, 5, 1, 1650000.00, 3),
('2026-12-05', '2026-12', 4, 1, NULL, 1400000.00, 2),
('2026-12-05', '2026-12', 4, 2, NULL, 450000.00, 2),
('2026-12-06', '2026-12', 4, 5, 2, 1100000.00, 2),
('2026-12-06', '2026-12', 5, 1, NULL, 2000000.00, 3),
('2026-12-07', '2026-12', 5, 2, NULL, 1000000.00, 3),
('2026-12-07', '2026-12', 5, 5, 1, 2400000.00, 3);

-- H. Riwayat Simulasi Harga (mencakup normal, kenaikan bahan 15%, dan skenario rugi)
INSERT INTO simulasi_harga (
    tanggal, produk_id, volume, biaya_variabel_per_unit, biaya_tetap, hpp,
    strategi, parameter_persen, harga_jual, margin_persen,
    bep_unit, bep_rupiah, target_penjualan_min, user_id
) VALUES
('2026-12-07 10:00:00', 1, 1000, 9000.00, 3000000.00, 12000.00, 'MARKUP', 30.00, 15600.00, 23.08, 455, 7098000.00, 607, 2),
('2026-12-07 10:15:00', 1, 1000, 9900.00, 3000000.00, 12900.00, 'TARGET_MARGIN', 23.08, 16770.00, 23.08, 437, 7328490.00, 583, 2),
('2026-12-07 10:30:00', 5, 200, 15000.00, 3000000.00, 30000.00, 'MARKUP', 10.00, 22000.00, -36.36, 429, 9438000.00, 858, 3);


