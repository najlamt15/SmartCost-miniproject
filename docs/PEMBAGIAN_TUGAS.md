# Panduan kerja tim

## Branch
- `main`: selalu bisa dijalankan; hanya diisi lewat Pull Request.
- Satu branch per tugas: `fitur/login`, `fitur/hitung-hpp`, `fitur/dashboard`, `db/skema`, `docs/laporan-bab3`.
- Alur: buat branch -> commit kecil -> push -> Pull Request -> anggota lain review -> merge.

## Pesan commit
`feat: tambah BiayaTetap dan BiayaVariabel`, `fix: tolak volume 0 pada HPP`, `docs: isi Bab III`, `db: tambah tabel simulasi_harga`.

## Pembagian peran (usulan)
| Bagian | Anggota A | Anggota B |
| --- | --- | --- |
| Database | skema, data dummy | review, uji query |
| OOP | model, DAO, exception | interface, strategi, service |
| Fitur | login, CRUD master, Excel | transaksi, HPP/BEP, Smart Feature |
| GUI | Login, Master, Laporan | Dashboard, Transaksi, Smart Feature |
| Dokumen | Bab I-II, ERD | Bab III-IV, pengujian |

Kedua anggota wajib menguasai seluruh sistem (aturan UAS).

## Aturan
- Jangan commit `db.properties` (sudah di .gitignore).
- Perubahan tabel: ubah `02_Database/database.sql` di PR yang sama.
- Jadikan repo **Private** dan tambahkan anggota lain sebagai Collaborator.
