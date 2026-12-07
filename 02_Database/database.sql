-- =====================================================================
-- STATUS: DRAFT - SmartCost (db_smartcost), MySQL/MariaDB, InnoDB
-- Isi file ini: struktur tabel + data dummy. Harus bisa di-import dari nol.
-- Urutan: DROP/CREATE database -> tabel induk -> tabel anak (FK) -> data dummy
-- =====================================================================
CREATE DATABASE IF NOT EXISTS db_smartcost CHARACTER SET utf8mb4;
USE db_smartcost;

-- 1. TABEL (kerjakan sesuai urutan karena ada FK)
-- users            : id PK, username UNIQUE, password_hash, nama, role ENUM('ADMIN','PEMILIK')
-- produk           : id PK, kode UNIQUE, nama, satuan, volume_bulanan INT
-- bahan_baku       : id PK, kode UNIQUE, nama, satuan, harga_satuan DECIMAL(12,2)
-- resep_produk     : id PK, produk_id FK, bahan_id FK, jumlah_per_unit DECIMAL(10,3)
-- tenaga_kerja     : id PK, nama, posisi, jenis ENUM('LANGSUNG','TIDAK_LANGSUNG'), upah_per_bulan
-- komponen_biaya   : id PK, nama, jenis ENUM('TETAP','VARIABEL'), keterangan
-- pencatatan_biaya : id PK, tanggal, periode (YYYY-MM), produk_id FK, komponen_id FK,
--                    tenaga_kerja_id FK NULL, nominal, user_id FK
-- simulasi_harga   : id PK, tanggal, produk_id FK, volume, biaya_variabel_per_unit, biaya_tetap,
--                    hpp, strategi, parameter_persen, harga_jual, margin_persen, bep_unit,
--                    bep_rupiah, target_penjualan_min, user_id FK
-- TODO: tulis CREATE TABLE ... ENGINE=InnoDB untuk kedelapan tabel.

-- 2. DATA DUMMY (syarat: min. 20 data master, 30 transaksi)
-- Master  : 3 users (1 admin, 2 pemilik; password di-hash, bukan teks biasa), 5 produk,
--           8 bahan, 4 tenaga kerja, 6 komponen biaya
-- Transaksi: 30 baris pencatatan_biaya + beberapa simulasi_harga
-- Wajib ada contoh: produk keripik (VC 9.000, FC 3.000.000, Q 1.000) untuk uji manual,
--                   dan satu produk yang rugi (harga di bawah HPP) untuk TC-14.

-- 3. QUERY YANG HARUS BISA DIJALANKAN (bukti SQL: SELECT, INSERT, UPDATE, DELETE, JOIN, agregasi)
-- JOIN     : biaya per produk (pencatatan_biaya JOIN produk JOIN komponen_biaya)
-- Agregasi : SUM biaya tetap dan variabel per periode, GROUP BY jenis
