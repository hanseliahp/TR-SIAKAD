package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import siakad.dao.CourseClassDAO;
import siakad.dao.TaskDAO;
import siakad.model.CourseClass;
import siakad.model.Role;
import siakad.model.Task;
import siakad.security.SessionContext;

public class TaskViewModel {
    private final TaskDAO taskDAO = new TaskDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public List<CourseClass> findCourseClasses() throws SQLException {
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> courseClassDAO.findAll();
            case DOSEN -> courseClassDAO.findClassesForCurrentLecturer();
            case MAHASISWA -> courseClassDAO.findClassesForCurrentStudent();
        };
    }

    public List<Task> findAll() throws SQLException {
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> taskDAO.findAll();
            case DOSEN -> taskDAO.findTasksForCurrentLecturer();
            case MAHASISWA -> taskDAO.findTasksForCurrentStudent();
        };
    }

    public List<Task> findByCourseClassId(int courseClassId) throws SQLException {
        if (courseClassId <= 0) throw new IllegalArgumentException("Pilih kelas mata kuliah yang valid.");
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> taskDAO.findByCourseClassId(courseClassId);
            case DOSEN -> taskDAO.findTasksForCurrentLecturerInClass(courseClassId);
            case MAHASISWA -> taskDAO.findTasksForCurrentStudentInClass(courseClassId);
        };
    }

    public Optional<Task> findById(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Pilih tugas yang valid.");
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) return taskDAO.findById(id);
        List<Task> visibleTasks = role == Role.DOSEN
                ? taskDAO.findTasksForCurrentLecturer()
                : taskDAO.findTasksForCurrentStudent();
        return visibleTasks.stream().filter(task -> task.getId() == id).findFirst();
    }

    public boolean insert(Task task) throws SQLException {
        validate(task);
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> taskDAO.insert(task);
            case DOSEN -> taskDAO.insertForCurrentLecturer(task);
            case MAHASISWA -> throw new SecurityException("Mahasiswa tidak dapat mengelola tugas.");
        };
    }

    public boolean update(Task task) throws SQLException {
        validate(task);
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> taskDAO.update(task);
            case DOSEN -> taskDAO.updateForCurrentLecturer(task);
            case MAHASISWA -> throw new SecurityException("Mahasiswa tidak dapat mengelola tugas.");
        };
    }

    public boolean delete(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid task.");
        try {
            return switch (SessionContext.requireSession().getRole()) {
                case ADMIN -> taskDAO.delete(id);
                case DOSEN -> taskDAO.deleteForCurrentLecturer(id);
                case MAHASISWA -> throw new SecurityException("Mahasiswa tidak dapat mengelola tugas.");
            };
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                throw new IllegalStateException("This task has submission or grade records and cannot be deleted.", exception);
            }
            throw exception;
        }
    }

    private void validate(Task task) throws SQLException {
        if (task == null || task.getId() <= 0) {
            throw new IllegalArgumentException("Enter a positive task ID.");
        }
        if (task.getCourseClassId() <= 0) {
            throw new IllegalArgumentException("Select an existing course class.");
        }
        Role role = SessionContext.requireSession().getRole();
        if (role == Role.ADMIN) {
            if (courseClassDAO.findById(task.getCourseClassId()).isEmpty()) {
                throw new IllegalArgumentException("Select an existing course class.");
            }
        } else if (role == Role.DOSEN) {
            if (!taskDAO.isClassAssignedToCurrentLecturer(task.getCourseClassId())) {
                throw new SecurityException("Dosen tidak ditugaskan pada kelas tugas ini.");
            }
        } else {
            throw new SecurityException("Mahasiswa tidak dapat mengelola tugas.");
        }
        if (task.getTitle() == null || task.getTitle().isBlank() || task.getTitle().length() > 150) {
            throw new IllegalArgumentException("Task title is required and must be at most 150 characters.");
        }
        if (task.getDeadline() == null) {
            throw new IllegalArgumentException("A task deadline is required.");
        }
    }
}
