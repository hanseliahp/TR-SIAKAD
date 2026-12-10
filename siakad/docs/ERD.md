# SIAKAD database ERD

This diagram and summary are based on read-only `SHOW TABLES`, `SHOW CREATE TABLE`, and `INFORMATION_SCHEMA` inspection of the connected `siakad_db` schema on 2026-12-08. All table primary keys are manually assigned; none uses `AUTO_INCREMENT`.

```mermaid
erDiagram
    fakultas ||--o{ program_studi : contains
    program_studi ||--o{ mahasiswa : has
    program_studi ||--o{ mata_kuliah : offers
    dosen ||--o{ kelas_mata_kuliah : teaches
    mata_kuliah ||--o{ kelas_mata_kuliah : scheduled_as
    ruang_kelas ||--o{ kelas_mata_kuliah : hosts
    periode_akademik ||--o{ kelas_mata_kuliah : groups
    kelas_mata_kuliah ||--o{ jadwal_kelas : has
    waktu ||--o{ jadwal_kelas : assigned_to
    mahasiswa ||--o{ registrasi : enrolls
    kelas_mata_kuliah ||--o{ registrasi : receives
    kelas_mata_kuliah ||--o{ tugas : assigns
    tugas ||--o{ nilai_tugas : records
    registrasi ||--o{ nilai_tugas : receives
    dosen o|--o| user : account
    mahasiswa o|--o| user : account

    fakultas {
        int id_fakultas PK
        varchar kode_fakultas UK
        varchar nama_fakultas
    }
    program_studi {
        int id_program_studi PK
        varchar kode_program_studi UK
        varchar program_studi
        int id_fakultas FK
        int biaya_sks
    }
    mahasiswa {
        int id_mahasiswa PK
        varchar nim UK
        varchar nama_mahasiswa
        int id_program_studi FK
    }
    dosen {
        int id_dosen PK
        varchar nip UK
        varchar nama_dosen
    }
    mata_kuliah {
        int id_mata_kuliah PK
        int id_program_studi FK
        varchar kode_mata_kuliah UK
        varchar nama_mata_kuliah
        int jumlah_sks
    }
    periode_akademik {
        int id_periode_akademik PK
        varchar tahun_ajar
        varchar semester
        boolean status_aktif
    }
    ruang_kelas {
        int id_ruang_kelas PK
        varchar kode_ruang_kelas UK
        varchar gedung
    }
    waktu {
        int id_waktu PK
        varchar hari
        time pukul_mulai
        time pukul_selesai
    }
    kelas_mata_kuliah {
        int id_kelas_mata_kuliah PK
        int id_mata_kuliah FK
        int id_dosen FK
        int id_ruang_kelas FK
        int id_periode_akademik FK
    }
    jadwal_kelas {
        int id_kelas_mata_kuliah PK, FK
        int id_waktu PK, FK
    }
    registrasi {
        int id_registrasi PK
        int id_mahasiswa FK
        int id_kelas_mata_kuliah FK
        varchar nilai
    }
    tugas {
        int id_tugas PK
        int id_kelas_mata_kuliah FK
        varchar judul_tugas
        text deskripsi
        datetime batas_pengumpulan
    }
    nilai_tugas {
        int id_nilai_tugas PK
        int id_tugas FK
        int id_registrasi FK
        datetime tanggal_kumpul
        decimal nilai_tugas
    }
    user {
        int id_user PK
        varchar username UK
        varchar password_hash
        varchar role
        int id_dosen FK, UK
        int id_mahasiswa FK, UK
    }
```

## Export diagram

Diagram di atas dapat dirender menjadi SVG atau PNG tanpa mengubah skema: salin isi blok `mermaid` ke editor Mermaid (https://mermaid.live), pilih **Actions → PNG** atau **Actions → SVG**, lalu simpan hasilnya sebagai `docs/ERD.png` atau `docs/ERD.svg`. Pastikan seluruh 14 tabel terlihat sebelum menyertakan gambar pada presentasi.

## Integrity observed

- Primary and foreign keys are present across the 14 tables. `jadwal_kelas` has a composite primary key `(id_kelas_mata_kuliah, id_waktu)`.
- Unique keys cover faculty/program/course/student/lecturer/room codes, usernames, period year-semester, student-class registrations, and task-registration grade pairs.
- Check constraints cover nonnegative study-program SKS fees, course SKS 1-6, ordered time ranges, final grades `A/AB/B/BC/C/D/E` or `NULL`, task scores 0-100 or `NULL`, and the supported user roles.
- `trg_nilai_tugas_bi` and `trg_nilai_tugas_bu` reject grade rows whose task and registration belong to different classes. Required foreign keys reject missing parents.

## Schema limitations

- No database constraint enforces exactly one active academic period; the application switches periods transactionally, but external writers can still create multiple active rows.
- `user` constrains the role to the supported values and keeps optional lecturer/student references unique, but does not require the references to correspond to the role (or require them to be null for `ADMIN`).
- Grade triggers run on `nilai_tugas` insert/update only. They do not prevent an external update to a task's or registration's class from invalidating existing grade records. The application rejects those reassignments when grade records exist; database-level enforcement would require additional constraints/triggers.
- The two grade triggers compare class IDs with `<>`; missing parents evaluate to `NULL` in the trigger expression, while the `NOT NULL` foreign keys subsequently reject those rows.
