package siakad.viewmodel;

import java.sql.SQLException;
import java.util.List;
import siakad.dao.ClassScheduleDAO;
import siakad.dao.CourseClassDAO;
import siakad.dao.LecturerDAO;
import siakad.model.ClassSchedule;
import siakad.model.CourseClass;
import siakad.model.Lecturer;
import siakad.security.SessionContext;

public final class LecturerViewModel {
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();
    private final ClassScheduleDAO classScheduleDAO = new ClassScheduleDAO();

    public Lecturer findOwnProfile() throws SQLException {
        SessionContext.requireLecturerId();
        return lecturerDAO.findOwnProfile().orElseThrow(
                () -> new SecurityException("Profil dosen tidak tersedia untuk sesi ini."));
    }

    public List<CourseClass> findAssignedClasses() throws SQLException {
        SessionContext.requireLecturerId();
        return courseClassDAO.findClassesForCurrentLecturer();
    }

    public List<ClassSchedule> findTeachingSchedules() throws SQLException {
        SessionContext.requireLecturerId();
        return classScheduleDAO.findSchedulesForCurrentLecturer();
    }
}
