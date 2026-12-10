package siakad.viewmodel;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.ClassScheduleDAO;
import siakad.dao.ClassroomDAO;
import siakad.dao.CourseClassDAO;
import siakad.dao.CourseDAO;
import siakad.dao.LecturerDAO;
import siakad.dao.TimeSlotDAO;
import siakad.model.AcademicPeriod;
import siakad.model.ClassSchedule;
import siakad.model.Classroom;
import siakad.model.Course;
import siakad.model.CourseClass;
import siakad.model.Lecturer;
import siakad.model.TimeSlot;
import siakad.security.SessionContext;
import siakad.util.ValidationHelper;

public class SchedulingViewModel {
    public SchedulingViewModel() { SessionContext.requireAdmin(); }
    private final AcademicPeriodDAO academicPeriodDAO = new AcademicPeriodDAO();
    private final ClassroomDAO classroomDAO = new ClassroomDAO();
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();
    private final ClassScheduleDAO classScheduleDAO = new ClassScheduleDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();

    public AcademicPeriodDAO getAcademicPeriodDAO() { return academicPeriodDAO; }
    public ClassroomDAO getClassroomDAO() { return classroomDAO; }
    public TimeSlotDAO getTimeSlotDAO() { return timeSlotDAO; }
    public CourseClassDAO getCourseClassDAO() { return courseClassDAO; }
    public ClassScheduleDAO getClassScheduleDAO() { return classScheduleDAO; }

    public List<Course> findCourses() throws SQLException { return courseDAO.findAll(); }
    public List<Lecturer> findLecturers() throws SQLException { return lecturerDAO.findAll(); }
    public List<Classroom> findClassrooms() throws SQLException { return classroomDAO.findAll(); }
    public List<AcademicPeriod> findAcademicPeriods() throws SQLException { return academicPeriodDAO.findAll(); }
    public List<TimeSlot> findTimeSlots() throws SQLException { return timeSlotDAO.findAll(); }
    public List<CourseClass> findCourseClasses() throws SQLException { return courseClassDAO.findAll(); }
    public Optional<CourseClass> findCourseClassById(int id) throws SQLException { return courseClassDAO.findById(id); }
    public List<CourseClass> findCourseClassesByPeriod(int periodId) throws SQLException {
        return courseClassDAO.findByAcademicPeriodId(periodId);
    }
    public List<ClassSchedule> findSchedules() throws SQLException { return classScheduleDAO.findAll(); }
    public List<ClassSchedule> findSchedulesByCourseClass(int courseClassId) throws SQLException {
        return classScheduleDAO.findByCourseClassId(courseClassId);
    }

    public boolean insertCourseClass(CourseClass value) throws SQLException {
        validateCourseClass(value);
        return courseClassDAO.insert(value);
    }

    public boolean updateCourseClass(CourseClass value) throws SQLException {
        validateCourseClass(value);
        return courseClassDAO.update(value);
    }

    public boolean deleteCourseClass(int id) throws SQLException { return courseClassDAO.delete(id); }

    public boolean insertSchedule(ClassSchedule value) throws SQLException {
        validateSchedule(value);
        if (courseClassDAO.findById(value.getCourseClassId()).isEmpty()) {
            throw new IllegalArgumentException("The selected course class does not exist.");
        }
        if (timeSlotDAO.findById(value.getTimeSlotId()).isEmpty()) {
            throw new IllegalArgumentException("The selected time slot does not exist.");
        }
        if (classScheduleDAO.hasConflict(value.getCourseClassId(), value.getTimeSlotId())) {
            throw new IllegalStateException("The schedule conflicts with an existing class, room, or lecturer.");
        }
        return classScheduleDAO.insert(value);
    }

    public boolean updateSchedule(int oldCourseClassId, int oldTimeSlotId, ClassSchedule replacement) throws SQLException {
        validateSchedule(replacement);
        if (hasConflictExcluding(oldCourseClassId, oldTimeSlotId, replacement)) {
            throw new IllegalStateException("The schedule conflicts with an existing class, room, or lecturer.");
        }
        return classScheduleDAO.update(oldCourseClassId, oldTimeSlotId, replacement);
    }

    public boolean deleteSchedule(int courseClassId, int timeSlotId) throws SQLException {
        return classScheduleDAO.delete(courseClassId, timeSlotId);
    }

    private void validateCourseClass(CourseClass value) throws SQLException {
        if (value == null || value.getCourseId() == null || value.getLecturerId() == null
                || value.getClassroomId() == null || value.getAcademicPeriodId() == null
                || value.getCourseId() <= 0 || value.getLecturerId() <= 0
                || value.getClassroomId() <= 0 || value.getAcademicPeriodId() <= 0) {
            throw new IllegalArgumentException("Course, lecturer, classroom, and academic period are required.");
        }
        if (courseDAO.findById(value.getCourseId()).isEmpty()
                || lecturerDAO.findById(value.getLecturerId()).isEmpty()
                || classroomDAO.findById(value.getClassroomId()).isEmpty()
                || academicPeriodDAO.findById(value.getAcademicPeriodId()).isEmpty()) {
            throw new IllegalArgumentException("Select existing course, lecturer, classroom, and academic period records.");
        }
    }

    private static void validateSchedule(ClassSchedule value) {
        if (value == null) throw new IllegalArgumentException("Schedule is required.");
    }

    private boolean hasConflictExcluding(int oldCourseClassId, int oldTimeSlotId, ClassSchedule replacement) throws SQLException {
        CourseClass candidate = courseClassDAO.findById(replacement.getCourseClassId())
                .orElseThrow(() -> new IllegalArgumentException("The selected course class does not exist."));
        TimeSlot requested = timeSlotDAO.findById(replacement.getTimeSlotId())
                .orElseThrow(() -> new IllegalArgumentException("The selected time slot does not exist."));
        if (candidate.getAcademicPeriodId() == null) return false;

        Map<Integer, CourseClass> classesById = new HashMap<>();
        for (CourseClass courseClass : courseClassDAO.findAll()) classesById.put(courseClass.getId(), courseClass);
        Map<Integer, TimeSlot> timesById = new HashMap<>();
        for (TimeSlot timeSlot : timeSlotDAO.findAll()) timesById.put(timeSlot.getId(), timeSlot);

        for (ClassSchedule existing : classScheduleDAO.findAll()) {
            if (existing.getCourseClassId() == oldCourseClassId && existing.getTimeSlotId() == oldTimeSlotId) continue;
            CourseClass existingClass = classesById.get(existing.getCourseClassId());
            TimeSlot existingTime = timesById.get(existing.getTimeSlotId());
            if (existingClass == null || existingTime == null
                    || !candidate.getAcademicPeriodId().equals(existingClass.getAcademicPeriodId())
                    || !requested.getDay().equalsIgnoreCase(existingTime.getDay())
                    || !requested.getStartTime().isBefore(existingTime.getEndTime())
                    || !requested.getEndTime().isAfter(existingTime.getStartTime())) continue;

            boolean sameRoom = candidate.getClassroomId() != null
                    && candidate.getClassroomId().equals(existingClass.getClassroomId());
            boolean sameLecturer = candidate.getLecturerId() != null
                    && candidate.getLecturerId().equals(existingClass.getLecturerId());
            if (sameRoom || sameLecturer) return true;
        }
        return false;
    }
}
