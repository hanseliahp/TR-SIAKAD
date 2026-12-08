package siakad.model;

public class Lecturer {
    private int id;
    private String nip;
    private String name;

    public Lecturer() { }

    public Lecturer(int id, String nip, String name) {
        this.id = id;
        this.nip = nip;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNip() { return nip; }
    public void setNip(String nip) { this.nip = nip; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
