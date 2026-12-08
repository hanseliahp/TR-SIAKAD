package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.CourseClassDAO;
import siakad.dao.EnrollmentDAO;
import siakad.dao.StudentDAO;
import siakad.model.AcademicPeriod;
import siakad.model.CourseClass;
import siakad.model.Enrollment;
import siakad.model.Student;
import siakad.util.ValidationHelper;

public class EnrollmentViewModel {
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();
    private final AcademicPeriodDAO academicPeriodDAO = new AcademicPeriodDAO();

    public EnrollmentDAO getEnrollmentDAO() { return enrollmentDAO; }
    public List<Enrollment> findAll() throws SQLException { return enrollmentDAO.findAll(); }
    public Optional<Enrollment> findById(int id) throws SQLException { return enrollmentDAO.findById(id); }
    public List<Enrollment> findByStudentId(int studentId) throws SQLException { return enrollmentDAO.findByStudentId(studentId); }
    public List<Enrollment> findByCourseClassId(int courseClassId) throws SQLException {
        return enrollmentDAO.findByCourseClassId(courseClassId);
    }
    public List<Student> findStudents() throws SQLException { return studentDAO.findAll(); }
    public List<CourseClass> findCourseClasses() throws SQLException { return courseClassDAO.findAll(); }
    public List<AcademicPeriod> findAcademicPeriods() throws SQLException { return academicPeriodDAO.findAll(); }
    public List<Enrollment> findByAcademicPeriodId(int periodId) throws SQLException {
        if (periodId <= 0) throw new IllegalArgumentException("Select a valid academic period.");
        return enrollmentDAO.findByAcademicPeriodId(periodId);
    }

    public boolean insert(Enrollment value) throws SQLException {
        validate(value);
        if (value.getId() <= 0) throw new IllegalArgumentException("Registration ID must be positive.");
        if (enrollmentDAO.existsForStudentAndClass(value.getStudentId(), value.getCourseClassId(), 0)) {
            throw new IllegalArgumentException("This student is already registered in the selected course class.");
        }
        return enrollmentDAO.insert(value);
    }

    public boolean update(Enrollment value) throws SQLException {
        validate(value);
        if (value.getId() <= 0) throw new IllegalArgumentException("Registration ID must be positive.");
        if (enrollmentDAO.existsForStudentAndClass(value.getStudentId(), value.getCourseClassId(), value.getId())) {
            throw new IllegalArgumentException("This student is already registered in the selected course class.");
        }
        return enrollmentDAO.update(value);
    }

    public boolean delete(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid registration.");
        try {
            return enrollmentDAO.delete(id);
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                throw new IllegalStateException("This registration has task records and cannot be removed.", exception);
            }
            throw exception;
        }
    }

    private void validate(Enrollment value) throws SQLException {
        if (value == null || value.getStudentId() == null || value.getCourseClassId() == null
                || value.getStudentId() <= 0 || value.getCourseClassId() <= 0) {
            throw new IllegalArgumentException("A valid student and course class are required for an enrollment.");
        }
        if (studentDAO.findById(value.getStudentId()).isEmpty()) {
            throw new IllegalArgumentException("The selected student does not exist.");
        }
        if (courseClassDAO.findById(value.getCourseClassId()).isEmpty()) {
            throw new IllegalArgumentException("The selected course class does not exist.");
        }
        if (!ValidationHelper.isValidGrade(value.getGrade())) {
            throw new IllegalArgumentException("Grade must be one of A, AB, B, BC, C, D, or E.");
        }
    }
}
