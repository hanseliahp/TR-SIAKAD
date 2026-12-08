package siakad.model;

public class StudyProgram {
    private int id;
    private String programCode;
    private String name;
    private Integer facultyId;
    private int costPerCredit;

    public StudyProgram() { }

    public StudyProgram(int id, String programCode, String name, Integer facultyId, int costPerCredit) {
        this.id = id;
        this.programCode = programCode;
        this.name = name;
        this.facultyId = facultyId;
        this.costPerCredit = costPerCredit;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getProgramCode() { return programCode; }
    public void setProgramCode(String programCode) { this.programCode = programCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getFacultyId() { return facultyId; }
    public void setFacultyId(Integer facultyId) { this.facultyId = facultyId; }
    public int getCostPerCredit() { return costPerCredit; }
    public void setCostPerCredit(int costPerCredit) { this.costPerCredit = costPerCredit; }
}
