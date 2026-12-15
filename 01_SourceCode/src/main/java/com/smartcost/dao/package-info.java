/**
 * STATUS: DRAFT (isi sesuai panduan, lalu hapus tanda DRAFT)
 *
 * PACKAGE DAO - semua akses database (JDBC)
 *
 * Yang harus diisi di package ini:
 *   - Koneksi (baca db.properties, getConnection())
 *   - ProdukDAO, BahanDAO, TenagaKerjaDAO, KomponenBiayaDAO: CRUD + cari + urut
 *   - BiayaDAO (pencatatan_biaya): simpan, daftar per produk/periode
 *   - SimulasiDAO: simpan dan ambil riwayat simulasi
 *   - UserDAO: cari user berdasarkan username
 *   - Aturan: PreparedStatement, try-with-resources, transaksi commit/rollback untuk simpan simulasi + pencatatan
 *
 * Kaitan dengan syarat UAS: JDBC, parameterized query, transaksi, modularitas, exception handling (SQLException)
 */
package com.smartcost.dao;
