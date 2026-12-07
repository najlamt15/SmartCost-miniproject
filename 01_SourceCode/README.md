# 01_SourceCode (STATUS: DRAFT)
Project Maven aplikasi SmartCost (Java 17, NetBeans, Swing).

## Yang harus ada di folder ini
- `pom.xml` - dependensi: mysql-connector-j, poi-ooxml, jfreechart, jbcrypt. Jelaskan tiap library di laporan Bab IV.
- `src/main/java/com/smartcost/` - 7 package: model, strategi, dao, service, util, exception, view (isi tiap package ada di `package-info.java`).
- `src/main/resources/` - `images/` (logo, gambar), `icons/` (ikon tombol), `db.properties.example`.
- `src/test/java/` - opsional: uji unit untuk HitungService (data contoh keripik di panduan bagian 7).

## Urutan pengerjaan yang disarankan
1. Koneksi + database.sql jalan.
2. Model (Biaya dan turunannya, Produk, dll).
3. HitungService, uji dengan contoh manual (HPP 12.000, BEP 455).
4. DAO dan login.
5. GUI satu per satu: Login, Master, Transaksi, Smart Feature, Dashboard, Laporan.
6. Excel + SwingWorker, lalu pengujian.

## Cek sebelum commit
Clean and Build berhasil, tidak ada password di kode, file `.form` ikut di-commit bersama `.java`.
