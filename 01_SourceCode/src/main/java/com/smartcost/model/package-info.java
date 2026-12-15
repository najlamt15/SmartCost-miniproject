/**
 * STATUS: DRAFT (isi sesuai panduan, lalu hapus tanda DRAFT)
 *
 * PACKAGE MODEL - data dan perilaku objek (tanpa SQL, tanpa GUI)
 *
 * Yang harus diisi di package ini:
 *   - Biaya (abstract) - SUDAH ADA, BiayaTetap, BiayaVariabel - SUDAH ADA
 *   - Produk (kode, nama, satuan, volumeBulanan)
 *   - BahanBaku (kode, nama, satuan, hargaSatuan)
 *   - ResepBahan (produk, bahan, jumlahPerUnit)
 *   - TenagaKerja (nama, posisi, jenis, upahPerBulan)
 *   - User (username, passwordHash, nama, role)
 *   - HasilAnalisis (hpp, harga, margin, bepUnit, bepRupiah, qMin)
 *   - Semua atribut private + getter/setter + constructor
 *
 * Kaitan dengan syarat UAS: class/object min. 5, access modifier, constructor, inheritance + override + super, abstraction, encapsulation
 */
package com.smartcost.model;
