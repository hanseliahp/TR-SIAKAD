package siakad.model;

public class Faculty {
    private int id;
    private String facultyCode;
    private String name;

    public Faculty() { }

    public Faculty(int id, String facultyCode, String name) {
        this.id = id;
        this.facultyCode = facultyCode;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFacultyCode() { return facultyCode; }
    public void setFacultyCode(String facultyCode) { this.facultyCode = facultyCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
