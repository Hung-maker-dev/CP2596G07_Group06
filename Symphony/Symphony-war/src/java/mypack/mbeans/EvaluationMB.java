//-------------------------- MAIN ----------------------------//
//  Filename	:	EvaluationMB.java
//  Purpose		:	UC15.3 Submit Course and Faculty Evaluation (Student) and UC15.4 Review Evaluations (Faculty: own classes, Admin: all).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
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

/** UC15.3 Submit Course and Faculty Evaluation (Student) and UC15.4 Review Evaluations (Faculty: own classes, Admin: all). */
@Named("evalMB")
@ViewScoped
public class EvaluationMB extends LearningBase {
    @EJB private EvaluationFacade evaluations;
    private Enrollment target;
    private Integer course, facultyRating, facility;
    private String comment;

    @Override public List<Clazz> getMyClasses() { return auth.hasRole("Admin") ? classes.findAll() : super.getMyClasses(); }
    private boolean eligible(Enrollment e) { return ("Completed".equals(e.getStatus()) || ("Enrolled".equals(e.getStatus()) && "Finished".equals(e.getClazz().getStatus()))) && evaluations.findBy("enrollment", e).isEmpty(); }
    public List<Enrollment> getEligible() { Student s = meStudent(); return s == null ? List.of() : enrollments.findBy("student", s).stream().filter(this::eligible).toList(); }
    private boolean ok(Integer v) { return v != null && v >= 1 && v <= 5; }
    public String submit() {
        if (target == null) { msg(false, Lang.t("Please select a course to evaluate")); return null; }
        Enrollment e = enrollments.find(target.getEnrollmentID());
        if (!e.getStudent().equals(meStudent()) || !eligible(e)) { msg(false, Lang.t("You can only evaluate a course you have completed and not evaluated yet")); return null; }
        if (!ok(course) || !ok(facultyRating) || !ok(facility)) { msg(false, Lang.t("Each criterion must be rated from 1 to 5")); return null; }
        if (comment != null && comment.length() > 1000) { msg(false, Lang.t("The comment can have up to 1000 characters")); return null; }
        Evaluation v = new Evaluation(); v.setEnrollment(e); v.setCourseRating(course.shortValue()); v.setFacultyRating(facultyRating.shortValue()); v.setFacilityRating(facility.shortValue()); v.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        evaluations.create(v); target = null; course = facultyRating = facility = null; comment = null; msg(true, Lang.t("Thank you for your evaluation")); return null;
    }
    public List<Evaluation> getReviews() { return cls == null || !classOk() ? List.of() : evaluations.findAll().stream().filter(v -> v.getEnrollment().getClazz().equals(cls)).toList(); }
    private String avg(java.util.function.ToIntFunction<Evaluation> f) { return getReviews().isEmpty() ? "-" : String.format("%.2f", getReviews().stream().mapToInt(f).average().getAsDouble()); }
    public String getAvgCourse() { return avg(v -> v.getCourseRating()); }
    public String getAvgFaculty() { return avg(v -> v.getFacultyRating()); }
    public String getAvgFacility() { return avg(v -> v.getFacilityRating()); }
    public Enrollment getTarget() { return target; } public void setTarget(Enrollment e) { target = e; }
    public Integer getCourse() { return course; } public void setCourse(Integer v) { course = v; }
    public Integer getFacultyRating() { return facultyRating; } public void setFacultyRating(Integer v) { facultyRating = v; }
    public Integer getFacility() { return facility; } public void setFacility(Integer v) { facility = v; }
    public String getComment() { return comment; } public void setComment(String v) { comment = v; }
    /** Average of every criterion, and how many students gave each course rating. */
    public List<Chart> getCharts() {
        List<Evaluation> all = getReviews();
        if (all.isEmpty()) return List.of();
        Chart stars = new Chart(Lang.t("Number of students by course rating")).columns();
        for (int i = 1; i <= 5; i++) { final int k = i; stars.add(k + "/5", all.stream().filter(v -> v.getCourseRating() == k).count()); }
        return List.of(new Chart(Lang.t("Average rating (1-5)")).scale("", 5).add(Lang.t("Course"), Chart.number(getAvgCourse())).add(Lang.t("Instructor"), Chart.number(getAvgFaculty())).add(Lang.t("Facilities"), Chart.number(getAvgFacility())), stars);
    }
}
