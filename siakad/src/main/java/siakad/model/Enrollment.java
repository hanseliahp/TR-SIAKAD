package siakad.model;

public class Enrollment {
    private int id;
    private Integer studentId;
    private Integer courseClassId;
    private String grade;

    public Enrollment() { }

    public Enrollment(int id, Integer studentId, Integer courseClassId, String grade) {
        this.id = id;
        this.studentId = studentId;
        this.courseClassId = courseClassId;
        this.grade = grade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public Integer getCourseClassId() { return courseClassId; }
    public void setCourseClassId(Integer courseClassId) { this.courseClassId = courseClassId; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
