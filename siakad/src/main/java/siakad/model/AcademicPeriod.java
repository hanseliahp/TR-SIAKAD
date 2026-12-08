package siakad.model;

public class AcademicPeriod {
    private int id;
    private String academicYear;
    private String semester;

    public AcademicPeriod() { }

    public AcademicPeriod(int id, String academicYear, String semester) {
        this.id = id;
        this.academicYear = academicYear;
        this.semester = semester;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
