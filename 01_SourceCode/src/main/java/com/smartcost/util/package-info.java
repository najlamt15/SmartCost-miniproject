/**
 * STATUS: DRAFT (isi sesuai panduan, lalu hapus tanda DRAFT)
 *
 * PACKAGE UTIL - alat bantu yang dipakai ulang
 *
 * Yang harus diisi di package ini:
 *   - ExcelUtil: eksporLaporan(), imporData() dengan Apache POI + validasi per baris
 *   - PasswordUtil: hash dan verifikasi password (BCrypt atau SHA-256 + salt)
 *   - Validator: tidak kosong, angka positif, kode unik, rentang persen
 *   - FormatUtil: format Rupiah dan persen
 *   - ExcelWorker / SwingWorker: proses ekspor/impor di thread terpisah
 *
 * Kaitan dengan syarat UAS: casting dan wrapper (parse angka, nilai sel Excel), multithreading (SwingWorker), keamanan, file I/O
 */
package com.smartcost.util;
