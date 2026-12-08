package siakad.model;

public class Course {
    private int id;
    private Integer studyProgramId;
    private String code;
    private String name;
    private int credits;

    public Course() { }

    public Course(int id, Integer studyProgramId, String code, String name, int credits) {
        this.id = id;
        this.studyProgramId = studyProgramId;
        this.code = code;
        this.name = name;
        this.credits = credits;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getStudyProgramId() { return studyProgramId; }
    public void setStudyProgramId(Integer studyProgramId) { this.studyProgramId = studyProgramId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
}
