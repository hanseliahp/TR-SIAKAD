package siakad.model;

import java.time.LocalDateTime;

public class TaskGrade {
    private Integer id;
    private int taskId;
    private int registrationId;
    private int studentId;
    private String studentNumber;
    private String studentName;
    private LocalDateTime submissionDate;
    private Double score;

    public TaskGrade() { }

    public TaskGrade(Integer id, int taskId, int registrationId, int studentId,
            String studentNumber, String studentName, LocalDateTime submissionDate, Double score) {
        this.id = id;
        this.taskId = taskId;
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.submissionDate = submissionDate;
        this.score = score;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public int getRegistrationId() { return registrationId; }
    public void setRegistrationId(int registrationId) { this.registrationId = registrationId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}
