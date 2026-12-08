package siakad.model;

public class AcademicPeriod {
    private int id;
    private String academicYear;
    private String semester;
    private boolean active;

    public AcademicPeriod() { }

    public AcademicPeriod(int id, String academicYear, String semester) {
        this(id, academicYear, semester, false);
    }

    public AcademicPeriod(int id, String academicYear, String semester, boolean active) {
        this.id = id;
        this.academicYear = academicYear;
        this.semester = semester;
        this.active = active;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
