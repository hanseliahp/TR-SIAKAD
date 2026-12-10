package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import siakad.dao.CourseClassDAO;
import siakad.dao.TaskDAO;
import siakad.dao.TaskGradeDAO;
import siakad.model.CourseClass;
import siakad.model.Role;
import siakad.model.Task;
import siakad.model.TaskGrade;
import siakad.security.SessionContext;

public class TaskGradeViewModel {
    private final TaskGradeDAO taskGradeDAO = new TaskGradeDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public List<CourseClass> findCourseClasses() throws SQLException {
        Role role = SessionContext.requireSession().getRole();
        return switch (role) {
            case ADMIN -> courseClassDAO.findAll();
            case DOSEN -> courseClassDAO.findClassesForCurrentLecturer();
            case MAHASISWA -> courseClassDAO.findClassesForCurrentStudent();
        };
    }

    public List<Task> findTasksForClass(int courseClassId) throws SQLException {
        if (courseClassId <= 0) throw new IllegalArgumentException("Select a valid course class.");
        Role role = SessionContext.requireSession().getRole();
        return switch (role) {
            case ADMIN -> taskDAO.findByCourseClassId(courseClassId);
            case DOSEN -> taskDAO.findTasksForCurrentLecturerInClass(courseClassId);
            case MAHASISWA -> taskDAO.findTasksForCurrentStudentInClass(courseClassId);
        };
    }

    public List<TaskGrade> findForClassAndTask(int courseClassId, int taskId) throws SQLException {
        if (courseClassId <= 0 || taskId <= 0) {
            throw new IllegalArgumentException("Select a course class and task.");
        }
        Role role = SessionContext.requireSession().getRole();
        return switch (role) {
            case ADMIN -> taskGradeDAO.findForClassAndTask(courseClassId, taskId);
            case DOSEN -> taskGradeDAO.findForCurrentLecturerClassAndTask(courseClassId, taskId);
            case MAHASISWA -> taskGradeDAO.findForCurrentStudentClassAndTask(courseClassId, taskId);
        };
    }

    public boolean save(int courseClassId, TaskGrade taskGrade) throws SQLException {
        if (taskGrade == null || taskGrade.getRegistrationId() <= 0) {
            throw new IllegalArgumentException("Select a registered student.");
        }
        if (taskGrade.getScore() != null
                && (!Double.isFinite(taskGrade.getScore()) || taskGrade.getScore() < 0 || taskGrade.getScore() > 100)) {
            throw new IllegalArgumentException("Task score must be a number from 0 to 100, or left blank.");
        }
        if (taskGrade.getSubmissionDate() == null && taskGrade.getScore() == null && taskGrade.getId() == null) {
            throw new IllegalArgumentException("Enter a submission date or score, or leave both blank for an existing record.");
        }
        return switch (SessionContext.requireSession().getRole()) {
            case ADMIN -> taskGradeDAO.saveForClass(courseClassId, taskGrade);
            case DOSEN -> taskGradeDAO.saveForCurrentLecturerClass(courseClassId, taskGrade);
            case MAHASISWA -> throw new SecurityException("Mahasiswa tidak dapat mengubah nilai tugas.");
        };
    }
}
