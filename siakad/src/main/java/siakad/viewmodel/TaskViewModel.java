package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import siakad.dao.CourseClassDAO;
import siakad.dao.TaskDAO;
import siakad.model.CourseClass;
import siakad.model.Task;

public class TaskViewModel {
    private final TaskDAO taskDAO = new TaskDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public List<CourseClass> findCourseClasses() throws SQLException {
        return courseClassDAO.findAll();
    }

    public List<Task> findAll() throws SQLException {
        return taskDAO.findAll();
    }

    public List<Task> findByCourseClassId(int courseClassId) throws SQLException {
        return taskDAO.findByCourseClassId(courseClassId);
    }

    public Optional<Task> findById(int id) throws SQLException {
        return taskDAO.findById(id);
    }

    public boolean insert(Task task) throws SQLException {
        validate(task);
        return taskDAO.insert(task);
    }

    public boolean update(Task task) throws SQLException {
        validate(task);
        return taskDAO.update(task);
    }

    public boolean delete(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid task.");
        try {
            return taskDAO.delete(id);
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
        if (task.getCourseClassId() <= 0
                || courseClassDAO.findById(task.getCourseClassId()).isEmpty()) {
            throw new IllegalArgumentException("Select an existing course class.");
        }
        if (task.getTitle() == null || task.getTitle().isBlank() || task.getTitle().length() > 150) {
            throw new IllegalArgumentException("Task title is required and must be at most 150 characters.");
        }
        if (task.getDeadline() == null) {
            throw new IllegalArgumentException("A task deadline is required.");
        }
    }
}
