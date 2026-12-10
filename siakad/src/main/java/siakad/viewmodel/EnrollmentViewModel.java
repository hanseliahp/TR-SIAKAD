package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.CourseClassDAO;
import siakad.dao.CourseDAO;
import siakad.dao.EnrollmentDAO;
import siakad.dao.StudentDAO;
import siakad.model.AcademicPeriod;
import siakad.model.Course;
import siakad.model.CourseClass;
import siakad.model.Enrollment;
import siakad.model.EnrollmentRow;
import siakad.model.Grade;
import siakad.model.Role;
import siakad.model.Student;
import siakad.security.SessionContext;

public class EnrollmentViewModel {
    public static final int MAKS_SKS = 24;
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final AcademicPeriodDAO academicPeriodDAO = new AcademicPeriodDAO();

    public List<EnrollmentRow> findRosterForClass(int courseClassId) throws SQLException {
        if (SessionContext.requireSession().getRole() == Role.DOSEN) {
            return enrollmentDAO.findRosterForCurrentLecturer(courseClassId);
        }
        throw new SecurityException("Akses daftar peserta kelas ditolak.");
    }

    public List<Enrollment> findAll() throws SQLException {
        SessionContext.requireAdmin();
        return enrollmentDAO.findAll();
    }

    public Optional<Enrollment> findById(int id) throws SQLException {
        SessionContext.requireAdmin();
        return enrollmentDAO.findById(id);
    }

    public List<Enrollment> findByStudentId(int studentId) throws SQLException {
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) return enrollmentDAO.findByStudentId(studentId);
        if (role == Role.MAHASISWA && studentId == SessionContext.requireStudentId()) {
            return enrollmentDAO.findOwnEnrollments();
        }
        throw new SecurityException("Akses KST ditolak.");
    }

    public List<Enrollment> findByCourseClassId(int courseClassId) throws SQLException {
        SessionContext.requireAdmin();
        return enrollmentDAO.findByCourseClassId(courseClassId);
    }

    public List<Student> findStudents() throws SQLException {
        SessionContext.requireAdmin();
        return studentDAO.findAll();
    }

    public List<CourseClass> findCourseClasses() throws SQLException {
        SessionContext.requireAdmin();
        List<CourseClass> activeClasses = new ArrayList<>();
        for (AcademicPeriod period : academicPeriodDAO.findAll()) {
            if (period.isActive()) activeClasses.addAll(courseClassDAO.findByAcademicPeriodId(period.getId()));
        }
        return activeClasses;
    }

    public List<AcademicPeriod> findAcademicPeriods() throws SQLException {
        SessionContext.requireAdmin();
        return academicPeriodDAO.findAll();
    }

    public List<Enrollment> findByAcademicPeriodId(int periodId) throws SQLException {
        SessionContext.requireAdmin();
        if (periodId <= 0) throw new IllegalArgumentException("Pilih periode akademik yang valid.");
        return enrollmentDAO.findByAcademicPeriodId(periodId);
    }

    public List<EnrollmentRow> findOwnDetailed() throws SQLException {
        SessionContext.requireStudentId();
        return enrollmentDAO.findOwnDetailed(null);
    }

    public List<EnrollmentRow> findDetailed(Integer periodId, Integer studentId) throws SQLException {
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) return enrollmentDAO.findDetailed(periodId, studentId);
        if (role == Role.MAHASISWA && studentId != null && studentId == SessionContext.requireStudentId()) {
            return enrollmentDAO.findOwnDetailed(periodId);
        }
        throw new SecurityException("Akses rincian KST ditolak.");
    }

    public int findTotalCredits(int studentId, int periodId) throws SQLException {
        if (studentId <= 0 || periodId <= 0) throw new IllegalArgumentException("Pilih mahasiswa dan periode yang valid.");
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) return enrollmentDAO.totalCreditsForPeriod(studentId, periodId, 0);
        if (role == Role.MAHASISWA && studentId == SessionContext.requireStudentId()) {
            return enrollmentDAO.ownTotalCreditsForPeriod(periodId);
        }
        throw new SecurityException("Akses total SKS ditolak.");
    }

    public boolean insert(Enrollment value) throws SQLException {
        SessionContext.requireAdmin();
        validate(value);
        if (value.getId() <= 0) throw new IllegalArgumentException("ID registrasi harus lebih dari nol.");
        validateRegistrationRules(value, 0);
        if (enrollmentDAO.existsForStudentAndClass(value.getStudentId(), value.getCourseClassId(), 0)) {
            throw new IllegalArgumentException("Mahasiswa sudah terdaftar pada kelas mata kuliah ini.");
        }
        return enrollmentDAO.insert(value);
    }

    public boolean update(Enrollment value) throws SQLException {
        SessionContext.requireAdmin();
        validate(value);
        if (value.getId() <= 0) throw new IllegalArgumentException("ID registrasi harus lebih dari nol.");
        validateRegistrationRules(value, value.getId());
        if (enrollmentDAO.existsForStudentAndClass(value.getStudentId(), value.getCourseClassId(), value.getId())) {
            throw new IllegalArgumentException("Mahasiswa sudah terdaftar pada kelas mata kuliah ini.");
        }
        return enrollmentDAO.update(value);
    }

    public boolean delete(int id) throws SQLException {
        SessionContext.requireAdmin();
        if (id <= 0) throw new IllegalArgumentException("Pilih registrasi yang valid.");
        return enrollmentDAO.deleteSafely(id);
    }

    private void validateRegistrationRules(Enrollment value, int excludedRegistrationId) throws SQLException {
        CourseClass courseClass = courseClassDAO.findById(value.getCourseClassId()).orElseThrow(
                () -> new IllegalArgumentException("Kelas mata kuliah tidak ditemukan."));
        Integer periodId = courseClass.getAcademicPeriodId();
        if (periodId == null) throw new IllegalArgumentException("Kelas belum memiliki periode akademik.");
        AcademicPeriod period = academicPeriodDAO.findById(periodId).orElseThrow(
                () -> new IllegalArgumentException("Periode akademik kelas tidak ditemukan."));
        if (!period.isActive()) throw new IllegalArgumentException("KST hanya dapat ditambahkan pada periode akademik yang aktif.");

        Course course = courseDAO.findById(courseClass.getCourseId()).orElseThrow(
                () -> new IllegalArgumentException("Mata kuliah pada kelas tidak ditemukan."));
        int currentCredits = enrollmentDAO.totalCreditsForPeriod(value.getStudentId(), periodId, excludedRegistrationId);
        if (currentCredits + course.getCredits() > MAKS_SKS) {
            throw new IllegalArgumentException("Total SKS melebihi batas " + MAKS_SKS + " SKS per periode.");
        }
        Optional<String> conflict = enrollmentDAO.findScheduleConflict(value.getStudentId(), courseClass.getId());
        if (conflict.isPresent()) {
            throw new IllegalArgumentException("Jadwal bentrok dengan mata kuliah " + conflict.get() + ".");
        }
    }

    private void validate(Enrollment value) throws SQLException {
        if (value == null || value.getStudentId() == null || value.getCourseClassId() == null
                || value.getStudentId() <= 0 || value.getCourseClassId() <= 0) {
            throw new IllegalArgumentException("Pilih mahasiswa dan kelas mata kuliah yang valid.");
        }
        if (studentDAO.findById(value.getStudentId()).isEmpty()) {
            throw new IllegalArgumentException("Mahasiswa yang dipilih tidak ditemukan.");
        }
        if (courseClassDAO.findById(value.getCourseClassId()).isEmpty()) {
            throw new IllegalArgumentException("Kelas mata kuliah yang dipilih tidak ditemukan.");
        }
        if (!Grade.isValid(value.getGrade())) {
            throw new IllegalArgumentException("Nilai harus kosong atau berupa A, AB, B, BC, C, D, atau E.");
        }
    }
}
