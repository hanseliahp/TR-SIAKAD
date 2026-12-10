package siakad.model;

public record EnrollmentRow(int registrationId, int studentId, int courseClassId,
        String studentName, String nim, String courseCode, String courseName, int credits,
        String lecturerName, String day, String startTime, String endTime, String grade) { }
