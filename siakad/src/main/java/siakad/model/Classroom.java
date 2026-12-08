package siakad.model;

public class Classroom {
    private int id;
    private String code;
    private String building;

    public Classroom() { }

    public Classroom(int id, String code, String building) {
        this.id = id;
        this.code = code;
        this.building = building;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
}
