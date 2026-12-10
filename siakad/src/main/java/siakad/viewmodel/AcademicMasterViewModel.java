package siakad.viewmodel;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.ClassroomDAO;
import siakad.dao.CourseClassDAO;
import siakad.dao.CourseDAO;
import siakad.dao.FacultyDAO;
import siakad.dao.LecturerDAO;
import siakad.dao.StudentDAO;
import siakad.dao.StudyProgramDAO;
import siakad.dao.TimeSlotDAO;
import siakad.model.AcademicPeriod;
import siakad.model.Classroom;
import siakad.model.Course;
import siakad.model.Faculty;
import siakad.model.Lecturer;
import siakad.model.Student;
import siakad.model.StudyProgram;
import siakad.model.TimeSlot;
import siakad.security.SessionContext;
import siakad.util.ValidationHelper;

public class AcademicMasterViewModel {
    public AcademicMasterViewModel() { SessionContext.requireAdmin(); }
    private final StudentDAO studentDAO = new StudentDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final StudyProgramDAO studyProgramDAO = new StudyProgramDAO();
    private final ClassroomDAO classroomDAO = new ClassroomDAO();
    private final AcademicPeriodDAO academicPeriodDAO = new AcademicPeriodDAO();
    private final TimeSlotDAO timeSlotDAO = new TimeSlotDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public StudentDAO getStudentDAO() { return studentDAO; }
    public LecturerDAO getLecturerDAO() { return lecturerDAO; }
    public CourseDAO getCourseDAO() { return courseDAO; }
    public FacultyDAO getFacultyDAO() { return facultyDAO; }
    public StudyProgramDAO getStudyProgramDAO() { return studyProgramDAO; }
    public ClassroomDAO getClassroomDAO() { return classroomDAO; }
    public AcademicPeriodDAO getAcademicPeriodDAO() { return academicPeriodDAO; }
    public TimeSlotDAO getTimeSlotDAO() { return timeSlotDAO; }

    public List<Lecturer> findLecturers() throws SQLException { return lecturerDAO.findAll(); }
    public List<Lecturer> searchLecturers(String keyword) throws SQLException { return lecturerDAO.search(keyword); }
    public Optional<Lecturer> findLecturerById(int id) throws SQLException { return lecturerDAO.findById(id); }
    public boolean insertLecturer(Lecturer value) throws SQLException {
        requireText(value == null ? null : value.getNip(), "NIP", 20);
        requireText(value.getName(), "Lecturer name", 100);
        return lecturerDAO.insert(value);
    }
    public boolean updateLecturer(Lecturer value) throws SQLException {
        requireText(value == null ? null : value.getNip(), "NIP", 20);
        requireText(value.getName(), "Lecturer name", 100);
        return lecturerDAO.update(value);
    }
    public boolean deleteLecturer(int id) throws SQLException { return lecturerDAO.delete(id); }

    public List<Course> findCourses() throws SQLException { return courseDAO.findAll(); }
    public List<Course> searchCourses(String keyword) throws SQLException { return courseDAO.search(keyword); }
    public Optional<Course> findCourseById(int id) throws SQLException { return courseDAO.findById(id); }
    public boolean insertCourse(Course value) throws SQLException {
        validateCourse(value);
        return courseDAO.insert(value);
    }
    public boolean updateCourse(Course value) throws SQLException {
        validateCourse(value);
        return courseDAO.update(value);
    }
    public boolean deleteCourse(int id) throws SQLException { return courseDAO.delete(id); }

    public List<Faculty> findFaculties() throws SQLException { return facultyDAO.findAll(); }
    public List<Faculty> searchFaculties(String keyword) throws SQLException { return facultyDAO.search(keyword); }
    public Optional<Faculty> findFacultyById(int id) throws SQLException { return facultyDAO.findById(id); }
    public boolean insertFaculty(Faculty value) throws SQLException {
        requireText(value == null ? null : value.getFacultyCode(), "Faculty code", 10);
        requireText(value == null ? null : value.getName(), "Faculty name", 255);
        return facultyDAO.insert(value);
    }
    public boolean updateFaculty(Faculty value) throws SQLException {
        requireText(value == null ? null : value.getFacultyCode(), "Faculty code", 10);
        requireText(value == null ? null : value.getName(), "Faculty name", 255);
        return facultyDAO.update(value);
    }
    public boolean deleteFaculty(int id) throws SQLException { return facultyDAO.delete(id); }

    public List<StudyProgram> findStudyPrograms() throws SQLException { return studyProgramDAO.findAll(); }
    public List<StudyProgram> searchStudyPrograms(String keyword) throws SQLException { return studyProgramDAO.search(keyword); }
    public Optional<StudyProgram> findStudyProgramById(int id) throws SQLException { return studyProgramDAO.findById(id); }
    public boolean insertStudyProgram(StudyProgram value) throws SQLException {
        requireText(value == null ? null : value.getProgramCode(), "Program code", 10);
        requireText(value == null ? null : value.getName(), "Study program", 100);
        if (value.getFacultyId() == null || value.getFacultyId() <= 0) {
            throw new IllegalArgumentException("Select a faculty for the study program.");
        }
        if (facultyDAO.findById(value.getFacultyId()).isEmpty()) {
            throw new IllegalArgumentException("The selected faculty does not exist.");
        }
        return studyProgramDAO.insert(value);
    }
    public boolean updateStudyProgram(StudyProgram value) throws SQLException {
        requireText(value == null ? null : value.getProgramCode(), "Program code", 10);
        requireText(value == null ? null : value.getName(), "Study program", 100);
        if (value.getFacultyId() == null || value.getFacultyId() <= 0) {
            throw new IllegalArgumentException("Select a faculty for the study program.");
        }
        if (facultyDAO.findById(value.getFacultyId()).isEmpty()) {
            throw new IllegalArgumentException("The selected faculty does not exist.");
        }
        return studyProgramDAO.update(value);
    }
    public boolean deleteStudyProgram(int id) throws SQLException { return studyProgramDAO.delete(id); }

    public List<Student> findStudents() throws SQLException { return studentDAO.findAll(); }

    public List<Classroom> findClassrooms() throws SQLException { return classroomDAO.findAll(); }
    public List<Classroom> searchClassrooms(String keyword) throws SQLException { return classroomDAO.search(keyword); }
    public Optional<Classroom> findClassroomById(int id) throws SQLException { return classroomDAO.findById(id); }
    public boolean insertClassroom(Classroom value) throws SQLException {
        validateClassroom(value);
        return classroomDAO.insert(value);
    }
    public boolean updateClassroom(Classroom value) throws SQLException {
        validateClassroom(value);
        return classroomDAO.update(value);
    }
    public boolean deleteClassroom(int id) throws SQLException { return classroomDAO.delete(id); }

    public List<AcademicPeriod> findAcademicPeriods() throws SQLException { return academicPeriodDAO.findAll(); }
    public List<AcademicPeriod> searchAcademicPeriods(String keyword) throws SQLException { return academicPeriodDAO.search(keyword); }
    public Optional<AcademicPeriod> findAcademicPeriodById(int id) throws SQLException { return academicPeriodDAO.findById(id); }
    public boolean insertAcademicPeriod(AcademicPeriod value) throws SQLException {
        validateAcademicPeriod(value);
        return academicPeriodDAO.insert(value);
    }
    public boolean updateAcademicPeriod(AcademicPeriod value) throws SQLException {
        validateAcademicPeriod(value);
        return academicPeriodDAO.update(value);
    }
    public boolean activateAcademicPeriod(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid academic period.");
        return academicPeriodDAO.setActive(id);
    }
    public boolean deleteAcademicPeriod(int id) throws SQLException { return academicPeriodDAO.delete(id); }

    public List<TimeSlot> findTimeSlots() throws SQLException { return timeSlotDAO.findAll(); }
    public List<TimeSlot> searchTimeSlots(String keyword) throws SQLException { return timeSlotDAO.search(keyword); }
    public Optional<TimeSlot> findTimeSlotById(int id) throws SQLException { return timeSlotDAO.findById(id); }
    public boolean insertTimeSlot(TimeSlot value) throws SQLException {
        validateTimeSlot(value);
        return timeSlotDAO.insert(value);
    }
    public boolean updateTimeSlot(TimeSlot value) throws SQLException {
        validateTimeSlot(value);
        return timeSlotDAO.update(value);
    }
    public boolean deleteTimeSlot(int id) throws SQLException { return timeSlotDAO.delete(id); }

    public Map<String, Integer> getDashboardCounts() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Students", studentDAO.count());
        counts.put("Lecturers", lecturerDAO.count());
        counts.put("Courses", courseDAO.count());
        counts.put("Course classes", courseClassDAO.count());
        return counts;
    }

    private void validateCourse(Course value) throws SQLException {
        requireText(value == null ? null : value.getCode(), "Course code", 10);
        requireText(value.getName(), "Course name", 100);
        if (value.getStudyProgramId() == null || value.getStudyProgramId() <= 0) {
            throw new IllegalArgumentException("Select a study program for the course.");
        }
        if (studyProgramDAO.findById(value.getStudyProgramId()).isEmpty()) {
            throw new IllegalArgumentException("The selected study program does not exist.");
        }
    }

    private static void validateClassroom(Classroom value) {
        requireText(value == null ? null : value.getCode(), "Classroom code", 10);
        requireText(value.getBuilding(), "Building", 100);
    }

    private static void validateAcademicPeriod(AcademicPeriod value) {
        requireText(value == null ? null : value.getAcademicYear(), "Academic year", 9);
        requireText(value.getSemester(), "Semester", 10);
    }

    private static void validateTimeSlot(TimeSlot value) {
        requireText(value == null ? null : value.getDay(), "Day", 10);
        if (!ValidationHelper.isValidTimeRange(value.getStartTime(), value.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
    }

    private static void requireText(String value, String label, int maximumLength) {
        if (!ValidationHelper.isNotBlank(value) || value.length() > maximumLength) {
            throw new IllegalArgumentException(label + " is required and must be at most " + maximumLength + " characters.");
        }
    }
}
