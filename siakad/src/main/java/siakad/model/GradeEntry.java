package siakad.model;

public record GradeEntry(int registrationId, int studentId, String nim, String studentName,
        Double taskAverage, String finalGrade) { }
