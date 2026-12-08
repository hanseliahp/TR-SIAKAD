package siakad.model;

public class Faculty {
    private int id;
    private int facultyCode;
    private String name;

    public Faculty() { }

    public Faculty(int id, int facultyCode, String name) {
        this.id = id;
        this.facultyCode = facultyCode;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFacultyCode() { return facultyCode; }
    public void setFacultyCode(int facultyCode) { this.facultyCode = facultyCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
