package siakad.model;

public record TranscriptEntry(int academicPeriodId, String academicYear, String semester,
        String courseCode, String courseName, int credits, String grade) { }
