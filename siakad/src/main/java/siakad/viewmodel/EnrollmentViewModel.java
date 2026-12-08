package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import siakad.dao.CourseClassDAO;
import siakad.dao.EnrollmentDAO;
import siakad.dao.StudentDAO;
import siakad.model.CourseClass;
import siakad.model.Enrollment;
import siakad.model.Student;
import siakad.util.ValidationHelper;

public class EnrollmentViewModel {
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public EnrollmentDAO getEnrollmentDAO() { return enrollmentDAO; }
    public List<Enrollment> findAll() throws SQLException { return enrollmentDAO.findAll(); }
    public Optional<Enrollment> findById(int id) throws SQLException { return enrollmentDAO.findById(id); }
    public List<Enrollment> findByStudentId(int studentId) throws SQLException { return enrollmentDAO.findByStudentId(studentId); }
    public List<Enrollment> findByCourseClassId(int courseClassId) throws SQLException {
        return enrollmentDAO.findByCourseClassId(courseClassId);
    }
    public List<Student> findStudents() throws SQLException { return studentDAO.findAll(); }
    public List<CourseClass> findCourseClasses() throws SQLException { return courseClassDAO.findAll(); }

    public boolean insert(Enrollment value) throws SQLException {
        validate(value);
        return enrollmentDAO.insert(value);
    }

    public boolean update(Enrollment value) throws SQLException {
        validate(value);
        return enrollmentDAO.update(value);
    }

    public boolean delete(int id) throws SQLException { return enrollmentDAO.delete(id); }

    private static void validate(Enrollment value) {
        if (value == null || value.getStudentId() == null || value.getCourseClassId() == null) {
            throw new IllegalArgumentException("A student and course class are required for an enrollment.");
        }
        if (!ValidationHelper.isValidGrade(value.getGrade())) {
            throw new IllegalArgumentException("Grade must be at most 2 characters.");
        }
    }
}
