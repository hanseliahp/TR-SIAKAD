package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import siakad.dao.ClassScheduleDAO;
import siakad.dao.StudentDAO;
import siakad.dao.StudyProgramDAO;
import siakad.model.ClassSchedule;
import siakad.model.Role;
import siakad.model.Student;
import siakad.model.StudentProfile;
import siakad.security.SessionContext;
import siakad.util.ValidationHelper;

public class StudentViewModel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final StudyProgramDAO studyProgramDAO = new StudyProgramDAO();
    private final ClassScheduleDAO classScheduleDAO = new ClassScheduleDAO();

    public List<Student> findAll() throws SQLException {
        SessionContext.requireAdmin();
        return studentDAO.findAll();
    }

    public Optional<Student> findById(int id) throws SQLException {
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) return studentDAO.findById(id);
        if (role == Role.MAHASISWA && id == SessionContext.requireStudentId()) {
            return studentDAO.findOwnProfile();
        }
        throw new SecurityException("Akses profil mahasiswa ditolak.");
    }

    public Optional<Student> findOwnProfile() throws SQLException {
        SessionContext.requireStudentId();
        return studentDAO.findOwnProfile();
    }

    public Optional<StudentProfile> findOwnProfileDetails() throws SQLException {
        SessionContext.requireStudentId();
        return studentDAO.findOwnProfileDetails();
    }

    public List<ClassSchedule> findOwnSchedules() throws SQLException {
        SessionContext.requireStudentId();
        return classScheduleDAO.findSchedulesForCurrentStudent();
    }

    public List<Student> search(String keyword) throws SQLException {
        SessionContext.requireAdmin();
        return studentDAO.search(keyword);
    }

    public boolean insert(Student student) throws SQLException {
        SessionContext.requireAdmin();
        validate(student);
        return studentDAO.insert(student);
    }

    public boolean update(Student student) throws SQLException {
        SessionContext.requireAdmin();
        validate(student);
        return studentDAO.update(student);
    }

    public boolean delete(int id) throws SQLException {
        SessionContext.requireAdmin();
        return studentDAO.delete(id);
    }

    private void validate(Student student) throws SQLException {
        if (student == null) throw new IllegalArgumentException("Student is required.");
        if (!ValidationHelper.isValidNim(student.getNim())) {
            throw new IllegalArgumentException("NIM is required and must be at most 15 characters.");
        }
        if (!ValidationHelper.isNotBlank(student.getName()) || student.getName().length() > 255) {
            throw new IllegalArgumentException("Student name is required and must be at most 255 characters.");
        }
        Integer programId = student.getStudyProgramId();
        if (programId == null || programId <= 0) {
            throw new IllegalArgumentException("Select a study program for the student.");
        }
        if (studyProgramDAO.findById(programId).isEmpty()) {
            throw new IllegalArgumentException("The selected study program does not exist.");
        }
    }
}
