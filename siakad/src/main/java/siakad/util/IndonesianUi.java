package siakad.util;

import java.awt.Component;
import java.awt.Container;
import java.sql.SQLException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.TableColumn;

public final class IndonesianUi {
    private static final Map<String, String> TEXT = Map.ofEntries(
            Map.entry("Academic period", "Periode Akademik"),
            Map.entry("Academic periods", "Periode Akademik"),
            Map.entry("Academic year", "Tahun Ajaran"),
            Map.entry("Active", "Aktif"),
            Map.entry("Active period", "Periode Aktif"),
            Map.entry("Add", "Tambah"),
            Map.entry("Add class", "Tambah Kelas"),
            Map.entry("Add schedule", "Tambah Jadwal"),
            Map.entry("All course classes", "Semua Kelas Mata Kuliah"),
            Map.entry("Building", "Gedung"),
            Map.entry("Class schedules", "Jadwal Kelas"),
            Map.entry("Classroom", "Ruang Kelas"),
            Map.entry("Classrooms", "Ruang Kelas"),
            Map.entry("Code", "Kode"),
            Map.entry("Code/name:", "Kode/Nama:"),
            Map.entry("Course", "Mata Kuliah"),
            Map.entry("Course class", "Kelas Mata Kuliah"),
            Map.entry("Course class ID (manual)", "ID Kelas Mata Kuliah (diisi manual)"),
            Map.entry("Course class ID", "ID Kelas Mata Kuliah"),
            Map.entry("Course classes", "Kelas Mata Kuliah"),
            Map.entry("Course code", "Kode Mata Kuliah"),
            Map.entry("Course ID", "ID Mata Kuliah"),
            Map.entry("Course name", "Nama Mata Kuliah"),
            Map.entry("Cost per SKS", "Biaya per SKS"),
            Map.entry("Dashboard", "Dasbor"),
            Map.entry("Delete", "Hapus"),
            Map.entry("Description", "Deskripsi"),
            Map.entry("End", "Waktu Selesai"),
            Map.entry("End (HH:mm:ss)", "Waktu Selesai (HH:mm:ss)"),
            Map.entry("Enrollment", "KST"),
            Map.entry("Faculty code", "Kode Fakultas"),
            Map.entry("Faculty code (integer)", "Kode Fakultas"),
            Map.entry("Faculty ID", "ID Fakultas"),
            Map.entry("Faculty ID (optional)", "ID Fakultas (opsional)"),
            Map.entry("Faculties", "Fakultas"),
            Map.entry("Filter list", "Saring Daftar"),
            Map.entry("Grade", "Nilai Akhir"),
            Map.entry("Grade (optional, max 2 characters)", "Nilai Akhir (opsional, maksimal 2 karakter)"),
            Map.entry("ID", "ID"),
            Map.entry("ID (manual)", "ID (diisi manual)"),
            Map.entry("ID (optional)", "ID (opsional)"),
            Map.entry("ID Academic Period", "ID Periode Akademik"),
            Map.entry("ID Faculty", "ID Fakultas"),
            Map.entry("ID Program", "ID Program Studi"),
            Map.entry("ID (diisi manual)", "ID (diisi manual)"),
            Map.entry("Lecturer", "Dosen"),
            Map.entry("Lecturers", "Dosen"),
            Map.entry("Lecturer ID", "ID Dosen"),
            Map.entry("Logout", "Keluar"),
            Map.entry("Mahasiswa", "Mahasiswa"),
            Map.entry("Master Data", "Data Master"),
            Map.entry("Name", "Nama"),
            Map.entry("NIP/name:", "NIP/Nama:"),
            Map.entry("NIM", "NIM"),
            Map.entry("NIM/name:", "NIM/Nama:"),
            Map.entry("No", "No."),
            Map.entry("Period ID", "ID Periode Akademik"),
            Map.entry("Panel will load when selected.", "Panel akan dimuat saat dipilih."),
            Map.entry("Program code", "Kode Program Studi"),
            Map.entry("Program code (integer)", "Kode Program Studi"),
            Map.entry("Program ID", "ID Program Studi"),
            Map.entry("Program ID (optional)", "ID Program Studi (opsional)"),
            Map.entry("Refresh", "Muat Ulang"),
            Map.entry("Refresh dashboard", "Muat Ulang Dasbor"),
            Map.entry("Room code", "Kode Ruang"),
            Map.entry("Room ID", "ID Ruang"),
            Map.entry("Schedule", "Jadwal"),
            Map.entry("Search", "Cari"),
            Map.entry("Search:", "Cari:"),
            Map.entry("Search NIM/name:", "Cari NIM/Nama:"),
            Map.entry("Semester", "Semester"),
            Map.entry("Show all", "Tampilkan Semua"),
            Map.entry("SKS", "SKS"),
            Map.entry("Start", "Waktu Mulai"),
            Map.entry("Start (HH:mm:ss)", "Waktu Mulai (HH:mm:ss)"),
            Map.entry("Study program ID", "ID Program Studi"),
            Map.entry("Study program ID (optional)", "ID Program Studi (opsional)"),
            Map.entry("Study programs", "Program Studi"),
            Map.entry("Student", "Mahasiswa"),
            Map.entry("Student ID", "ID Mahasiswa"),
            Map.entry("Student name", "Nama Mahasiswa"),
            Map.entry("Students", "Mahasiswa"),
            Map.entry("Time slot", "Waktu Kuliah"),
            Map.entry("Time Slot ID", "ID Waktu"),
            Map.entry("Time slots", "Waktu Kuliah"),
            Map.entry("Update", "Ubah"),
            Map.entry("Update class", "Ubah Kelas"),
            Map.entry("Update selected schedule", "Ubah Jadwal Terpilih"),
            Map.entry("Year", "Tahun Ajaran"),
            Map.entry("Title (required, max 150)", "Judul (wajib, maksimal 150 karakter)"),
            Map.entry("Deadline (yyyy-MM-dd HH:mm:ss)", "Batas Pengumpulan (yyyy-MM-dd HH:mm:ss)"),
            Map.entry("Task ID (manual)", "ID Tugas (diisi manual)"),
            Map.entry("Task ID", "ID Tugas"),
            Map.entry("Class ID", "ID Kelas Mata Kuliah"),
            Map.entry("Title", "Judul"),
            Map.entry("Deadline", "Batas Pengumpulan"),
            Map.entry("Task for selected class", "Tugas pada kelas terpilih"),
            Map.entry("Grade record ID (required for a new record)", "ID Nilai Tugas (wajib untuk data baru)"),
            Map.entry("Submission date (optional, yyyy-MM-dd HH:mm:ss)", "Tanggal Pengumpulan (opsional, yyyy-MM-dd HH:mm:ss)"),
            Map.entry("Task score (optional, 0-100)", "Nilai Tugas (opsional, 0-100)"),
            Map.entry("Save submission / score", "Simpan Pengumpulan/Nilai"),
            Map.entry("Record ID", "ID Nilai Tugas"),
            Map.entry("Registration ID", "ID Registrasi"),
            Map.entry("Submission", "Status Pengumpulan"),
            Map.entry("Submitted at", "Waktu Pengumpulan"),
            Map.entry("Score", "Nilai Tugas"),
            Map.entry("Grading status", "Status Penilaian"),
            Map.entry("Submitted", "Sudah Dikumpulkan"),
            Map.entry("Not submitted", "Belum Dikumpulkan"),
            Map.entry("Not graded", "Belum Dinilai"),
            Map.entry("Graded", "Sudah Dinilai"),
            Map.entry("Sign in", "Masuk"),
            Map.entry("Exit", "Keluar"),
            Map.entry("Username", "Nama Pengguna"),
            Map.entry("Password", "Kata Sandi"),
            Map.entry("Admin Sign In", "Masuk Admin"),
            Map.entry("Tasks", "Tugas"),
            Map.entry("Task Grading", "Penilaian Tugas"),
            Map.entry("Task Submission and Grading", "Pengumpulan dan Penilaian Tugas"),
            Map.entry("All academic periods", "Semua Periode Akademik"),
            Map.entry("Status", "Status"),
            Map.entry("Final grade", "Nilai Akhir"),
            Map.entry("Registration ID (manual)", "ID Registrasi (diisi manual)"),
            Map.entry("Course class ID (required)", "ID Kelas Mata Kuliah (wajib)"),
            Map.entry("Study Program ID", "ID Program Studi"),
            Map.entry("Classroom ID", "ID Ruang Kelas"),
            Map.entry("Academic Period ID", "ID Periode Akademik"),
            Map.entry("Period", "Periode Akademik"),
            Map.entry("Room", "Ruang Kelas"),
            Map.entry("Time", "Waktu"),
            Map.entry("Date", "Tanggal"),
            Map.entry("All periods", "Semua Periode"),
            Map.entry("Active status", "Status Aktif"),
            Map.entry("Faculty code (alphanumeric)", "Kode Fakultas"),
            Map.entry("Program code (alphanumeric)", "Kode Program Studi"),
            Map.entry("Select a course class", "Pilih kelas mata kuliah"),
            Map.entry("Select a task", "Pilih tugas"),
            Map.entry("Select a course class and one of its tasks.", "Pilih kelas mata kuliah dan salah satu tugasnya."),
            Map.entry("Select a registered student to record or update.", "Pilih mahasiswa terdaftar untuk mencatat atau mengubah data."),
            Map.entry("Enter both username and password.", "Masukkan nama pengguna dan kata sandi."),
            Map.entry("Invalid username or password, or this account is not an administrator.", "Nama pengguna atau kata sandi salah, atau akun ini bukan Administrator."),
            Map.entry("A valid study program is required.", "Program studi yang valid wajib dipilih."),
            Map.entry("All course-class relationships are required.", "Semua relasi pada kelas mata kuliah wajib diisi."),
            Map.entry("A registration with task records cannot be reassigned to another student or class.", "Registrasi yang memiliki data tugas tidak dapat dipindahkan ke mahasiswa atau kelas lain."),
            Map.entry("Student and course class are required for an enrollment.", "Mahasiswa dan kelas mata kuliah wajib diisi untuk registrasi."),
            Map.entry("A task with submission/grade records cannot be moved to another course class.", "Tugas yang memiliki data pengumpulan atau penilaian tidak dapat dipindahkan ke kelas mata kuliah lain."),
            Map.entry("Select a valid class, task, and student registration.", "Pilih kelas, tugas, dan registrasi mahasiswa yang valid."),
            Map.entry("Task score must be between 0 and 100.", "Nilai tugas harus berada antara 0 dan 100."),
            Map.entry("Enter a positive ID for this new task submission/grade record.", "Masukkan ID positif untuk data pengumpulan atau penilaian tugas baru."),
            Map.entry("This task record changed. Refresh the list and try again.", "Data tugas ini telah berubah. Muat ulang daftar, lalu coba lagi."),
            Map.entry("The selected task does not belong to the selected course class.", "Tugas yang dipilih bukan milik kelas mata kuliah tersebut."),
            Map.entry("The student registration does not belong to the selected course class.", "Registrasi mahasiswa tidak terdaftar pada kelas mata kuliah tersebut."),
            Map.entry("Duplicate records exist for this task and registration; resolve them before grading.", "Terdapat data ganda untuk tugas dan registrasi ini. Selesaikan duplikasi sebelum melakukan penilaian."),
            Map.entry("Select a faculty for the study program.", "Pilih fakultas untuk program studi."),
            Map.entry("The selected faculty does not exist.", "Fakultas yang dipilih tidak ditemukan."),
            Map.entry("Select a valid academic period.", "Pilih periode akademik yang valid."),
            Map.entry("Select a study program for the course.", "Pilih program studi untuk mata kuliah."),
            Map.entry("The selected study program does not exist.", "Program studi yang dipilih tidak ditemukan."),
            Map.entry("Start time must be before end time.", "Waktu mulai harus lebih awal daripada waktu selesai."),
            Map.entry("Registration ID must be positive.", "ID registrasi harus lebih dari nol."),
            Map.entry("This student is already registered in the selected course class.", "Mahasiswa ini sudah terdaftar pada kelas mata kuliah yang dipilih."),
            Map.entry("Select a valid registration.", "Pilih registrasi yang valid."),
            Map.entry("This registration has task records and cannot be removed.", "Registrasi ini memiliki data tugas sehingga tidak dapat dihapus."),
            Map.entry("A valid student and course class are required for an enrollment.", "Mahasiswa dan kelas mata kuliah yang valid wajib dipilih untuk registrasi."),
            Map.entry("The selected student does not exist.", "Mahasiswa yang dipilih tidak ditemukan."),
            Map.entry("The selected course class does not exist.", "Kelas mata kuliah yang dipilih tidak ditemukan."),
            Map.entry("Grade must be one of A, AB, B, BC, C, D, or E.", "Nilai akhir harus salah satu dari A, AB, B, BC, C, D, atau E."),
            Map.entry("The selected time slot does not exist.", "Waktu kuliah yang dipilih tidak ditemukan."),
            Map.entry("The schedule conflicts with an existing class, room, or lecturer.", "Jadwal berbenturan dengan kelas, ruang, atau dosen lain."),
            Map.entry("Course, lecturer, classroom, and academic period are required.", "Mata kuliah, dosen, ruang kelas, dan periode akademik wajib dipilih."),
            Map.entry("Select existing course, lecturer, classroom, and academic period records.", "Pilih data mata kuliah, dosen, ruang kelas, dan periode akademik yang tersedia."),
            Map.entry("Schedule is required.", "Jadwal wajib diisi."),
            Map.entry("Student is required.", "Data mahasiswa wajib diisi."),
            Map.entry("NIM is required and must be at most 15 characters.", "NIM wajib diisi dan maksimal 15 karakter."),
            Map.entry("Student name is required and must be at most 255 characters.", "Nama mahasiswa wajib diisi dan maksimal 255 karakter."),
            Map.entry("Select a study program for the student.", "Pilih program studi untuk mahasiswa."),
            Map.entry("Task has submission or grade records and cannot be deleted.", "Tugas memiliki data pengumpulan atau penilaian sehingga tidak dapat dihapus."),
            Map.entry("Enter a positive task ID.", "Masukkan ID tugas yang lebih dari nol."),
            Map.entry("Select an existing course class.", "Pilih kelas mata kuliah yang tersedia."),
            Map.entry("Task title is required and must be at most 150 characters.", "Judul tugas wajib diisi dan maksimal 150 karakter."),
            Map.entry("A task deadline is required.", "Batas pengumpulan tugas wajib diisi."),
            Map.entry("ID must be an integer.", "ID harus berupa bilangan bulat."),
            Map.entry("ID must be an integer or blank.", "ID harus berupa bilangan bulat atau dikosongkan."),
            Map.entry("Faculty ID must be an integer.", "ID fakultas harus berupa bilangan bulat."),
            Map.entry("Faculty ID must be an integer or blank.", "ID fakultas harus berupa bilangan bulat atau dikosongkan."),
            Map.entry("Study program ID must be an integer.", "ID program studi harus berupa bilangan bulat."),
            Map.entry("Study program ID must be an integer or blank.", "ID program studi harus berupa bilangan bulat atau dikosongkan."),
            Map.entry("Registration ID must be an integer.", "ID registrasi harus berupa bilangan bulat."),
            Map.entry("Enter a positive task ID and deadline in yyyy-MM-dd HH:mm:ss format.", "Masukkan ID tugas positif dan batas pengumpulan dengan format yyyy-MM-dd HH:mm:ss."),
            Map.entry("Task ID must be a positive integer.", "ID tugas harus berupa bilangan bulat positif."),
            Map.entry("Select a task to delete.", "Pilih tugas yang akan dihapus."),
            Map.entry("Record ID must be a positive integer.", "ID data harus berupa bilangan bulat positif."),
            Map.entry("Enter a positive record ID, valid optional score, and date in yyyy-MM-dd HH:mm:ss format.", "Masukkan ID data positif, nilai opsional yang valid, dan tanggal dengan format yyyy-MM-dd HH:mm:ss."),
            Map.entry("Start time must use HH:mm or HH:mm:ss format.", "Waktu mulai harus menggunakan format HH:mm atau HH:mm:ss."),
            Map.entry("End time must use HH:mm or HH:mm:ss format.", "Waktu selesai harus menggunakan format HH:mm atau HH:mm:ss."),
            Map.entry("Select an existing schedule row before updating.", "Pilih baris jadwal yang akan diubah."),
            Map.entry("Select a schedule row before deleting.", "Pilih baris jadwal yang akan dihapus."),
            Map.entry("This study program is referenced by other records and cannot be deleted.", "Program studi ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This faculty is referenced by other records and cannot be deleted.", "Fakultas ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This course is referenced by other records and cannot be deleted.", "Mata kuliah ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This lecturer is referenced by other records and cannot be deleted.", "Dosen ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This classroom is referenced by other records and cannot be deleted.", "Ruang kelas ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This academic period is referenced by other records and cannot be deleted.", "Periode akademik ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("This time slot is referenced by other records and cannot be deleted.", "Waktu kuliah ini masih digunakan oleh data lain sehingga tidak dapat dihapus."),
            Map.entry("The selected study program is required.", "Program studi wajib dipilih."),
            Map.entry("No row changed (record not found or unchanged).", "Tidak ada perubahan (data tidak ditemukan atau nilainya sama)."),
            Map.entry("No task changed (record not found or unchanged).", "Tidak ada perubahan tugas (data tidak ditemukan atau nilainya sama)."),
            Map.entry("Operation failed", "Operasi Gagal"),
            Map.entry("Dashboard load failed", "Gagal Memuat Dasbor"),
            Map.entry("Task operation failed.", "Operasi tugas tidak dapat diselesaikan."),
            Map.entry("Sign in required", "Data Masuk Belum Lengkap"),
            Map.entry("Sign in failed", "Gagal Masuk"),
            Map.entry("Sign-in error", "Kesalahan Masuk"),
            Map.entry("Window failed to open", "Jendela Gagal Dibuka"),
            Map.entry("Panel initialization failed", "Gagal Membuka Panel"),
            Map.entry("Failed to load data", "Gagal memuat data"),
            Map.entry("Data not found", "Data tidak ditemukan"),
            Map.entry("Academic period filter", "Filter Periode Akademik"),
            Map.entry("Day", "Hari"),
            Map.entry("Delete class", "Hapus Kelas"),
            Map.entry("Delete selected class schedule", "Hapus Jadwal Kelas Terpilih"),
            Map.entry("Delete selected schedule", "Hapus Jadwal Terpilih"),
            Map.entry("Registration", "Registrasi"),
            Map.entry("Register", "Daftarkan"),
            Map.entry("Update grade/details", "Ubah Nilai/Detail"),
            Map.entry("Remove registration", "Hapus Registrasi"),
            Map.entry("Confirm delete", "Konfirmasi Penghapusan"),
            Map.entry("Confirm removal", "Konfirmasi Penghapusan"),
            Map.entry("Confirm", "Konfirmasi"),
            Map.entry("OK", "Oke"),
            Map.entry("Cancel", "Batal"),
            Map.entry("Yes", "Ya"),
            Map.entry("Select a valid course class.", "Pilih kelas mata kuliah yang valid."),
            Map.entry("Select a course class.", "Pilih kelas mata kuliah."),
            Map.entry("Select a course class and task.", "Pilih kelas mata kuliah dan tugas."),
            Map.entry("Select a registered student.", "Pilih mahasiswa yang terdaftar."),
            Map.entry("Task score must be a number from 0 to 100, or left blank.", "Nilai tugas harus berupa angka antara 0 dan 100, atau dikosongkan."),
            Map.entry("Enter a submission date or score, or leave both blank for an existing record.", "Masukkan tanggal pengumpulan atau nilai, atau kosongkan keduanya untuk mempertahankan data yang ada."),
            Map.entry("Enter a task score for this student.", "Masukkan nilai tugas untuk mahasiswa ini."),
            Map.entry("Enter a valid optional score (0-100).", "Masukkan nilai opsional yang valid (0-100)."),
            Map.entry("Select a valid task.", "Pilih tugas yang valid."),
            Map.entry("A valid faculty is required.", "Fakultas yang valid wajib dipilih."),
            Map.entry("This task has submission or grade records and cannot be deleted.", "Tugas ini memiliki data pengumpulan atau penilaian sehingga tidak dapat dihapus."),
            Map.entry("Select an existing student and course class.", "Pilih mahasiswa dan kelas mata kuliah yang tersedia."),
            Map.entry("An authenticated Admin account is required.", "Akun Administrator yang sudah terautentikasi wajib digunakan."),
            Map.entry("Logout action is required.", "Tindakan keluar wajib tersedia."),
            Map.entry("Sign-in is unavailable. Check the database connection settings and try again.", "Layanan masuk tidak tersedia. Periksa pengaturan koneksi basis data, lalu coba lagi."),
            Map.entry("Task submission / score saved.", "Data pengumpulan/nilai tugas berhasil disimpan."),
            Map.entry("No academic periods found.", "Tidak ada periode akademik."),
            Map.entry("Delete the selected class schedule?", "Hapus jadwal kelas yang dipilih?"),
            Map.entry("Course Class ID", "ID Kelas Mata Kuliah"),
            Map.entry("Academic Period", "Periode Akademik"),
            Map.entry("Study program", "Program Studi"),
            Map.entry("Faculty name", "Nama Fakultas"),
            Map.entry("Lecturer name", "Nama Dosen"),
            Map.entry("Classroom code", "Kode Ruang Kelas"),
            Map.entry("Time Slot", "Waktu Kuliah"),
            Map.entry("Task Grade", "Nilai Tugas"),
            Map.entry("Operation could not be completed.", "Operasi tidak dapat diselesaikan."),
            Map.entry("Could not start SIAKAD.", "SIAKAD tidak dapat dimulai."),
            Map.entry("Startup failed", "Gagal Memulai Aplikasi"),
            Map.entry("Record updated.", "Data berhasil diubah."),
            Map.entry("Record added.", "Data berhasil ditambahkan."),
            Map.entry("Record deleted.", "Data berhasil dihapus."),
            Map.entry("Course class updated.", "Kelas mata kuliah berhasil diubah."),
            Map.entry("Course class added.", "Kelas mata kuliah berhasil ditambahkan."),
            Map.entry("Course class deleted.", "Kelas mata kuliah berhasil dihapus."),
            Map.entry("Schedule updated.", "Jadwal berhasil diubah."),
            Map.entry("Schedule added.", "Jadwal berhasil ditambahkan."),
            Map.entry("Schedule deleted.", "Jadwal berhasil dihapus."),
            Map.entry("Course updated.", "Mata kuliah berhasil diubah."),
            Map.entry("Course added.", "Mata kuliah berhasil ditambahkan."),
            Map.entry("Course deleted.", "Mata kuliah berhasil dihapus."),
            Map.entry("Registration updated.", "Registrasi berhasil diubah."),
            Map.entry("Student registered.", "Mahasiswa berhasil didaftarkan."),
            Map.entry("Registration removed.", "Registrasi berhasil dihapus."),
            Map.entry("Lecturer updated.", "Data dosen berhasil diubah."),
            Map.entry("Lecturer added.", "Data dosen berhasil ditambahkan."),
            Map.entry("Lecturer deleted.", "Data dosen berhasil dihapus."),
            Map.entry("Student updated.", "Data mahasiswa berhasil diubah."),
            Map.entry("Student added.", "Data mahasiswa berhasil ditambahkan."),
            Map.entry("Student deleted.", "Data mahasiswa berhasil dihapus."),
            Map.entry("Task updated.", "Tugas berhasil diubah."),
            Map.entry("Task added.", "Tugas berhasil ditambahkan."),
            Map.entry("Task deleted.", "Tugas berhasil dihapus.")
    );

    private IndonesianUi() { }

    public static String translate(String text) {
        if (text == null) return null;
        String translated = TEXT.get(text);
        if (translated != null) return translated;
        if (text.startsWith("Course class ")) return "Kelas Mata Kuliah " + text.substring("Course class ".length());
        if (text.startsWith("Logout (")) return "Keluar (" + text.substring("Logout (".length());
        if (text.startsWith("SIAKAD - ")) return "SIAKAD - " + translate(text.substring("SIAKAD - ".length()));
        if (text.startsWith("Select a valid ") && text.endsWith(".")) {
            String item = text.substring("Select a valid ".length(), text.length() - 1);
            String translatedItem = switch (item) {
                case "course class" -> "kelas mata kuliah";
                case "course" -> "mata kuliah";
                case "lecturer" -> "dosen";
                case "classroom" -> "ruang kelas";
                case "academic period" -> "periode akademik";
                case "time slot" -> "waktu kuliah";
                case "faculty" -> "fakultas";
                case "study program" -> "program studi";
                case "student" -> "mahasiswa";
                case "task" -> "tugas";
                case "registration" -> "registrasi";
                case "class" -> "kelas";
                default -> translate(item).toLowerCase(java.util.Locale.ROOT);
            };
            return "Pilih " + translatedItem + " yang valid.";
        }
        if (text.startsWith("Delete record ID ")) return "Hapus data dengan ID " + text.substring("Delete record ID ".length());
        if (text.startsWith("Delete student ID ")) return "Hapus data mahasiswa dengan ID " + text.substring("Delete student ID ".length());
        if (text.startsWith("Delete lecturer ID ")) return "Hapus data dosen dengan ID " + text.substring("Delete lecturer ID ".length());
        if (text.startsWith("Delete course ID ")) return "Hapus data mata kuliah dengan ID " + text.substring("Delete course ID ".length());
        if (text.startsWith("Delete course class ID ")) return "Hapus kelas mata kuliah dengan ID " + text.substring("Delete course class ID ".length());
        if (text.startsWith("Remove registration ID ")) return "Hapus registrasi dengan ID " + text.substring("Remove registration ID ".length());
        if (text.startsWith("Delete task ")) return "Hapus tugas " + text.substring("Delete task ".length());
        String integerSuffix = " must be an integer.";
        if (text.endsWith(integerSuffix)) return translate(text.substring(0, text.length() - integerSuffix.length())) + " harus berupa bilangan bulat.";
        String optionalIntegerSuffix = " must be an integer or blank.";
        if (text.endsWith(optionalIntegerSuffix)) return translate(text.substring(0, text.length() - optionalIntegerSuffix.length())) + " harus berupa bilangan bulat atau dikosongkan.";
        String timeSuffix = " must use HH:mm or HH:mm:ss format.";
        if (text.endsWith(timeSuffix)) return translate(text.substring(0, text.length() - timeSuffix.length())) + " harus menggunakan format HH:mm atau HH:mm:ss.";
        String requiredSuffix = " is required and must be at most ";
        int requiredIndex = text.indexOf(requiredSuffix);
        if (requiredIndex >= 0 && text.endsWith(" characters.")) {
            String limit = text.substring(requiredIndex + requiredSuffix.length(), text.length() - " characters.".length());
            return translate(text.substring(0, requiredIndex)) + " wajib diisi dan maksimal " + limit + " karakter.";
        }
        return text;
    }

    public static void localize(Component component) {
        if (component instanceof JLabel label) label.setText(translate(label.getText()));
        if (component instanceof AbstractButton button) button.setText(translate(button.getText()));
        if (component instanceof JFrame frame) frame.setTitle(translate(frame.getTitle()));
        if (component instanceof JTabbedPane tabs) {
            for (int index = 0; index < tabs.getTabCount(); index++) {
                tabs.setTitleAt(index, translate(tabs.getTitleAt(index)));
            }
        }
        if (component instanceof JTable table) {
            for (int index = 0; index < table.getColumnModel().getColumnCount(); index++) {
                TableColumn column = table.getColumnModel().getColumn(index);
                Object header = column.getHeaderValue();
                if (header != null) column.setHeaderValue(translate(header.toString()));
            }
            table.getTableHeader().repaint();
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) localize(child);
        }
    }

    public static String errorMessage(Throwable exception, String fallback) {
        Throwable cause = exception;
        while (cause instanceof ExecutionException && cause.getCause() != null) cause = cause.getCause();
        if (cause instanceof SQLException) {
            return "Operasi basis data gagal. Periksa koneksi serta data yang dipilih.";
        }
        String message = cause == null ? null : translate(cause.getMessage());
        if (message == null || message.isBlank()) return Objects.requireNonNullElse(fallback, "Operasi tidak dapat diselesaikan.");
        return Objects.equals(message, cause.getMessage())
                ? Objects.requireNonNullElse(fallback, "Operasi tidak dapat diselesaikan.") : message;
    }
}
