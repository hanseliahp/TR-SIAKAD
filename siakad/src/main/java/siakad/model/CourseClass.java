package siakad.model;

public class CourseClass {
    private int id;
    private Integer courseId;
    private Integer lecturerId;
    private Integer classroomId;
    private Integer academicPeriodId;

    public CourseClass() { }

    public CourseClass(int id, Integer courseId, Integer lecturerId, Integer classroomId, Integer academicPeriodId) {
        this.id = id;
        this.courseId = courseId;
        this.lecturerId = lecturerId;
        this.classroomId = classroomId;
        this.academicPeriodId = academicPeriodId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getLecturerId() { return lecturerId; }
    public void setLecturerId(Integer lecturerId) { this.lecturerId = lecturerId; }
    public Integer getClassroomId() { return classroomId; }
    public void setClassroomId(Integer classroomId) { this.classroomId = classroomId; }
    public Integer getAcademicPeriodId() { return academicPeriodId; }
    public void setAcademicPeriodId(Integer academicPeriodId) { this.academicPeriodId = academicPeriodId; }
}
