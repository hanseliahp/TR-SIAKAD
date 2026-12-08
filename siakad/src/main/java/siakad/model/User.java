package siakad.model;

public final class User {
    private final int id;
    private final String username;
    private final String passwordHash;
    private final String role;
    private final Integer lecturerId;
    private final Integer studentId;

    public User(int id, String username, String passwordHash, String role, Integer lecturerId, Integer studentId) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.lecturerId = lecturerId;
        this.studentId = studentId;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public Integer getLecturerId() { return lecturerId; }
    public Integer getStudentId() { return studentId; }
}
