package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.StudentDAO;
import siakad.dao.TranscriptDAO;
import siakad.model.AcademicPeriod;
import siakad.model.Grade;
import siakad.model.Student;
import siakad.model.TranscriptEntry;
import siakad.model.TranscriptSummary;

public class TranscriptViewModel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final AcademicPeriodDAO periodDAO = new AcademicPeriodDAO();
    private final TranscriptDAO transcriptDAO = new TranscriptDAO();

    public List<Student> findStudents() throws SQLException { return studentDAO.findAll(); }
    public List<AcademicPeriod> findAcademicPeriods() throws SQLException { return periodDAO.findAll(); }

    public TranscriptSummary load(int studentId, Integer selectedPeriodId) throws SQLException {
        if (studentId <= 0) throw new IllegalArgumentException("Pilih mahasiswa yang valid.");
        List<TranscriptEntry> allEntries = transcriptDAO.findGradedCourses(studentId, null);
        List<TranscriptEntry> selectedEntries = new ArrayList<>();
        for (TranscriptEntry entry : allEntries) {
            if (selectedPeriodId == null || entry.academicPeriodId() == selectedPeriodId) selectedEntries.add(entry);
        }
        double semesterIndex = selectedPeriodId == null ? 0.0 : calculateIndex(selectedEntries);
        return new TranscriptSummary(List.copyOf(selectedEntries), semesterIndex, calculateIndex(allEntries));
    }

    public static double calculateIndex(List<TranscriptEntry> entries) {
        double weightedPoints = 0;
        int totalCredits = 0;
        for (TranscriptEntry entry : entries) {
            if (entry.grade() == null || entry.grade().isBlank()) continue;
            Grade grade = Grade.fromCode(entry.grade()).orElseThrow(
                    () -> new IllegalArgumentException("Terdapat nilai huruf yang tidak valid."));
            if (entry.credits() <= 0) throw new IllegalArgumentException("Jumlah SKS mata kuliah tidak valid.");
            weightedPoints += grade.getWeight() * entry.credits();
            totalCredits += entry.credits();
        }
        return totalCredits == 0 ? 0.0 : weightedPoints / totalCredits;
    }
}
