package siakad.model;

public class Student {
    private int id;
    private String nim;
    private String name;
    private Integer studyProgramId;

    public Student() { }

    public Student(int id, String nim, String name, Integer studyProgramId) {
        this.id = id;
        this.nim = nim;
        this.name = name;
        this.studyProgramId = studyProgramId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getStudyProgramId() { return studyProgramId; }
    public void setStudyProgramId(Integer studyProgramId) { this.studyProgramId = studyProgramId; }
}
