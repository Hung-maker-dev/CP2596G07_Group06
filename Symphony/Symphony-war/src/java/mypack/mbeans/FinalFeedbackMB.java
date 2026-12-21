//-------------------------- MAIN ----------------------------//
//  Filename	:	FinalFeedbackMB.java
//  Purpose		:	UC15.2 Write Final Feedback and Recommendations (Faculty) and UC15.1 View Final Result and Faculty Feedback (Student).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC15.2 Write Final Feedback and Recommendations (Faculty) and UC15.1 View Final Result and Faculty Feedback (Student). */
@Named("finalMB")
@ViewScoped
public class FinalFeedbackMB extends LearningBase {
    @Inject private AuditService audit;
    @EJB private CourseReportService report;
    @EJB private StudentFeedbackFacade feedbacks;
    private Student student;
    private String improve, extra, materials;

    private StudentFeedback existing(Student s) { return feedbacks.findBy("student", s).stream().filter(f -> f.getClazz().equals(cls) && "Final".equals(f.getFeedbackType())).findFirst().orElse(null); }
    public List<Object[]> getRows() {
        if (cls == null || !classOk()) return List.of();
        return enrollments.findBy("clazz", cls).stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).map(Enrollment::getStudent)
                .sorted(Comparator.comparing(Student::getStudentCode)).map(s -> new Object[]{s, report.finalResult(s, cls), existing(s) != null}).toList();
    }
    public String edit(Student s) { student = s; StudentFeedback f = existing(s); improve = f == null ? null : f.getImprovementAreas(); extra = f == null ? null : f.getExtraPractice(); materials = f == null ? null : f.getRecommendedMaterials(); return null; }
    public String save() {
        Faculty fac = meFaculty();
        if (!auth.hasRole("Faculty") || fac == null || !classOk() || student == null || getRows().stream().noneMatch(r -> r[0].equals(student))) { msg(false, Lang.t("Please select one of your classes and a student")); return null; }
        if (report.finalResult(student, cls) == null) { msg(false, Lang.t("The student has no final exam result yet")); return null; }
        if (improve == null || improve.trim().length() < 5) { msg(false, Lang.t("Please enter what needs improvement (at least 5 characters)")); return null; }
        if (improve.length() > 1000 || (extra != null && extra.length() > 1000) || (materials != null && materials.length() > 1000)) { msg(false, Lang.t("Each field can have up to 1000 characters")); return null; }
        StudentFeedback f = existing(student); boolean isNew = f == null;
        if (isNew) { f = new StudentFeedback(); f.setClazz(cls); f.setStudent(student); f.setFaculty(fac); f.setFeedbackType("Final"); }
        f.setImprovementAreas(improve.trim()); f.setExtraPractice(extra == null || extra.isBlank() ? null : extra.trim()); f.setRecommendedMaterials(materials == null || materials.isBlank() ? null : materials.trim());
        if (isNew) feedbacks.create(f); else feedbacks.edit(f);
        audit.record(auth.getUser(), isNew ? "Create" : "Update", f, "Final feedback for " + student.getStudentCode());
        student = null; improve = extra = materials = null; msg(true, Lang.t("Final feedback saved")); return null;
    }
    /** Student view of the forsen class: final result and feedback. */
    public Object[] getMine() {
        Student s = meStudent(); if (s == null || cls == null || !classOk()) return null;
        return new Object[]{report.finalResult(s, cls), feedbacks.findBy("student", s).stream().filter(f -> f.getClazz().equals(cls) && "Final".equals(f.getFeedbackType())).findFirst().orElse(null)};
    }
    public Student getStudent() { return student; }
    public String getImprove() { return improve; } public void setImprove(String v) { improve = v; }
    public String getExtra() { return extra; } public void setExtra(String v) { extra = v; }
    public String getMaterials() { return materials; } public void setMaterials(String v) { materials = v; }
}
