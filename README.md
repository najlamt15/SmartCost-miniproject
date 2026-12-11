# SmartCost - Analisis HPP dan Profitabilitas UMKM

UAS Pemrograman Berorientasi Objek (PBO) 2026 - Studi Kasus 07 SmartCost
Program Studi Teknik Informatika, Universitas Negeri Padang
Dosen pengampu: Drs. Denny Kurniadi, M.Kom.

## Anggota
| Nama | NIM | Peran |
| --- | --- | --- |
| Najla Mutiara Thamrin | 25343024 | A |
| Hanifa Salsabila | 25343012 | B |

> STATUS: DRAFT - sebagian besar folder masih berisi panduan (README.md) tentang apa yang harus diisi.

## Ringkasan
Aplikasi desktop Java Swing untuk menghitung HPP, margin, dan titik impas (BEP),
serta merekomendasikan harga jual dan target penjualan minimum.

## Teknologi
Java 17, Maven, Swing (NetBeans), JDBC, MySQL/MariaDB, Apache POI, JFreeChart.

## Cara menjalankan
1. Import `02_Database/database.sql` ke MySQL/MariaDB.
2. Salin `01_SourceCode/src/main/resources/db.properties.example` menjadi `db.properties`, isi user dan password.
3. Buka folder `01_SourceCode` di NetBeans (Open Project), Clean and Build, lalu jalankan `LoginFrame`.

## Struktur repo
Folder bernomor mengikuti struktur pengumpulan UAS (01-05), sehingga ZIP akhir cukup dari isi repo (tanpa folder .git).

| Folder | Isi |
| --- | --- |
| 01_SourceCode | Project Maven (.java, .form, pom.xml, resources) |
| 02_Database | database.sql (struktur + data dummy) |
| 03_Laporan | Laporan_Project.docx dan .pdf |
| 04_Presentasi | Presentasi_UAS.pptx |
| 05_DataPengujian | Data_Import.xlsx, Hasil_Export.xlsx, Hasil_Pengujian.pdf |
| docs | Catatan desain, diagram (UML, ERD, flowchart), catatan penggunaan AI |

## Aturan repo
gunakan branch *wip* sebagai lokasi kerja, jangan push langsung di branch *main*.
Panduan kerja tim ada di `docs/PEMBAGIAN_TUGAS.md`.
