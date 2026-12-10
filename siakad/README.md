# SIAKAD

SIAKAD adalah aplikasi desktop Sistem Informasi Akademik berbasis Java 25, Swing, Maven, dan JDBC MariaDB/MySQL. Arsitektur yang digunakan adalah Model → DAO → ViewModel → View, dengan titik masuk `siakad.app.Main`.

## Fitur

- Login admin dan pengelolaan akun pengguna; kata sandi disimpan sebagai hash PBKDF2.
- Pengelolaan data akademik, jadwal kelas, tugas, dan KST.
- Validasi periode aktif, bentrok jadwal, batas 24 SKS, serta perlindungan penghapusan registrasi yang sudah bernilai.
- Penilaian tugas dan nilai huruf akhir melalui panel Penilaian.
- KHS/transkrip dengan IP semester dan IPK untuk mata kuliah yang telah bernilai.
- Bahasa utama antarmuka adalah Bahasa Indonesia. Portal dosen dan mahasiswa belum tersedia.

## Persyaratan dan menjalankan aplikasi

Gunakan JDK 25 dan Maven. Di direktori proyek jalankan:

```text
mvn clean package
```

Berkas JAR dengan dependensi dan kelas utama akan dibuat di `target/siakad-1.0-SNAPSHOT.jar`. Untuk menjalankan di Windows gunakan `run.bat`; pada sistem POSIX gunakan `sh run.sh`.

## Koneksi basis data

Basis data yang diharapkan bernama `siakad_db`. Nilai koneksi dapat diatur lewat properti JVM atau variabel lingkungan berikut:

| Properti JVM | Variabel lingkungan |
| --- | --- |
| `siakad.db.url` | `SIAKAD_DB_URL` |
| `siakad.db.user` | `SIAKAD_DB_USER` |
| `siakad.db.password` | `SIAKAD_DB_PASSWORD` |

Nilai bawaan proyek menggunakan `jdbc:mariadb://localhost:3306/siakad_db`. Jangan menyimpan kata sandi koneksi di source control.

## Basis data dan akun contoh

Skema yang diharapkan berisi 14 tabel sebagaimana dirinci di [`docs/ERD.md`](docs/ERD.md). Skrip instalasi `db/siakad_db.sql` belum tersedia di proyek ini. Skrip otoritatif beserta data sampel yang disebutkan dalam permintaan tidak ditemukan pada berkas proyek yang dapat diakses, sehingga skrip tersebut tidak direkonstruksi atau diganti dengan skema buatan. Jangan menjalankan skrip instalasi penuh pada basis data yang sudah berisi data. Setelah skrip sumber yang disetujui tersedia, impor ke basis data baru `siakad_db` dan gunakan akun contoh yang tercantum di dalamnya.

## Verifikasi yang diketahui

`mvn clean package` berhasil dijalankan dengan JDK 25.0.4; Maven melaporkan tidak ada tes otomatis. Perubahan alur KST, penilaian, dan KHS belum diuji terhadap basis data. Jangan menganggap login atau alur CRUD berhasil sebelum diverifikasi secara manual pada basis data uji yang disetujui.

## Pembagian Kerja Anggota

| Nama Anggota | Bagian Kode |
| --- | --- |
| [Nama anggota] | [Bagian kode] |
| [Nama anggota] | [Bagian kode] |
| [Nama anggota] | [Bagian kode] |

## Tangkapan layar presentasi

Checklist tangkapan layar login, data utama, jadwal, KST, tugas, penilaian, dan KHS tersedia di [`docs/screenshots/README.md`](docs/screenshots/README.md).
