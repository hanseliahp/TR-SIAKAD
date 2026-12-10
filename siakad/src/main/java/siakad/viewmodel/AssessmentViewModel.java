package siakad.viewmodel;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import siakad.dao.AcademicPeriodDAO;
import siakad.dao.AssessmentDAO;
import siakad.dao.CourseClassDAO;
import siakad.model.AcademicPeriod;
import siakad.model.CourseClass;
import siakad.model.Grade;
import siakad.model.GradeEntry;

public class AssessmentViewModel {
    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final AcademicPeriodDAO academicPeriodDAO = new AcademicPeriodDAO();
    private final CourseClassDAO courseClassDAO = new CourseClassDAO();

    public List<AcademicPeriod> findAcademicPeriods() throws SQLException {
        return academicPeriodDAO.findAll();
    }

    public List<CourseClass> findClasses(int periodId) throws SQLException {
        if (periodId <= 0) throw new IllegalArgumentException("Pilih periode akademik yang valid.");
        return courseClassDAO.findByAcademicPeriodId(periodId);
    }

    public List<GradeEntry> findStudents(int courseClassId) throws SQLException {
        if (courseClassId <= 0) throw new IllegalArgumentException("Pilih kelas mata kuliah yang valid.");
        return assessmentDAO.findStudentsForClass(courseClassId);
    }

    public void saveAll(int courseClassId, List<GradeEntry> entries, List<String> selectedGrades) throws SQLException {
        if (courseClassId <= 0 || entries == null || selectedGrades == null || entries.size() != selectedGrades.size()) {
            throw new IllegalArgumentException("Pilih kelas dan nilai peserta yang valid.");
        }
        Map<Integer, String> grades = new LinkedHashMap<>();
        for (int index = 0; index < entries.size(); index++) {
            String grade = selectedGrades.get(index);
            if (!Grade.isValid(grade)) {
                throw new IllegalArgumentException("Nilai harus kosong atau salah satu dari A, AB, B, BC, C, D, E.");
            }
            grades.put(entries.get(index).registrationId(), grade == null || grade.isBlank() ? null : grade.trim());
        }
        assessmentDAO.saveFinalGrades(courseClassId, grades);
    }
}
