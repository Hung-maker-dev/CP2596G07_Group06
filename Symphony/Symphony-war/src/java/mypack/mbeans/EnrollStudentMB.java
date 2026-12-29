//-------------------------- MAIN ----------------------------//
//  Filename	:	EnrollStudentMB.java
//  Purpose		:	UC13.1 Request Enrollment (includes UC23.2 view result and suggested level) and UC13.3 View Enrollment Status.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC13.1 Request Enrollment (includes UC23.2 view result and suggested level) and UC13.3 View Enrollment Status. */
@Named("enrollStudentMB")
@ViewScoped
public class EnrollStudentMB implements Serializable {
    @EJB private StudentFacade students;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private ClazzFacade classes;
    @EJB private EnrollmentFacade enrollments;
    @EJB private SubjectLevelFacade levels;
    @EJB private SystemParameterFacade params;
    @Inject private AuthMB auth;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    private static boolean active(Enrollment e) { return "Reserved".equals(e.getStatus()) || "Enrolled".equals(e.getStatus()); }
    private static boolean resultAvailable(ExamApplication a) {
        return Boolean.TRUE.equals(a.getExam().getResultsPublished())
                || ("Online".equals(a.getExam().getMode()) && a.getSubmittedAt() != null);
    }

    /** Published results of the logged-in candidate. */
    public List<ExamResult> getResults() {
        Student s = me(); if (s == null) return List.of();
        List<ExamResult> out = new ArrayList<>();
        for (ExamApplication a : apps.findBy("student", s)) {
            if ("Entrance".equals(a.getExam().getExamType().getTypeName()) && resultAvailable(a)) out.addAll(results.findBy("application", a));
        }
        return out;
    }
    /** Practice scores are visible immediately, but never participate in class placement. */
    public List<ExamResult> getPracticeResults() {
        Student s = me(); if (s == null) return List.of();
        List<ExamResult> out = new ArrayList<>();
        for (ExamApplication a : apps.findBy("student", s)) {
            if ("Practice".equalsIgnoreCase(a.getExam().getExamType().getTypeName())
                    && "Online".equals(a.getExam().getMode()) && a.getSubmittedAt() != null)
                out.addAll(results.findBy("application", a));
        }
        out.sort(Comparator.comparing(ExamResult::getResultID).reversed());
        return out;
    }
    public String practiceAssessment(ExamResult r) {
        if (r == null || r.getScore() == null) return "-";
        BigDecimal max = r.getApplication().getExam().getExamType().getMaxScore();
        if (max == null || max.signum() <= 0) return "-";
        BigDecimal percent = r.getScore().multiply(new BigDecimal("100")).divide(max, 2, java.math.RoundingMode.HALF_UP);
        if (percent.compareTo(new BigDecimal("80")) >= 0) return Lang.t("Strong understanding");
        if (percent.compareTo(new BigDecimal("60")) >= 0) return Lang.t("Good progress");
        if (percent.compareTo(new BigDecimal("40")) >= 0) return Lang.t("More practice recommended");
        return Lang.t("Review the fundamentals");
    }
    public long seats(Clazz c) { return c.getCapacity() - enrollments.findBy("clazz", c).stream().filter(EnrollStudentMB::active).count(); }
    public List<Clazz> eligible(ExamResult r) {
        if (r.getSuggestedLevel() == null) return List.of();
        Subject sub = r.getApplication().getExam().getPaper().getSubject();
        return classes.findBy("status", "Open").stream().filter(c -> c.getSubject().equals(sub) && c.getLevel().equals(r.getSuggestedLevel()) && seats(c) > 0).toList();
    }
    public SubjectLevel fee(Clazz c) { return levels.findBy("subject", c.getSubject()).stream().filter(l -> l.getLevel().equals(c.getLevel())).findFirst().orElse(null); }

    public String request(ExamResult r, Clazz c) {
        if (r == null || c == null || r.getResultID() == null || c.getClassID() == null) { msg(false, Lang.t("Please select a valid result and class")); return null; }
        Student s = me(); ExamResult result = results.find(r.getResultID()); Clazz cl = classes.find(c.getClassID());
        if (s == null) { msg(false, Lang.t("Student profile not found")); return null; }
        if (result == null || cl == null || !result.getApplication().getStudent().equals(s)
                || !resultAvailable(result.getApplication())
                || result.getSuggestedLevel() == null
                || !result.getApplication().getExam().getPaper().getSubject().equals(cl.getSubject())
                || !result.getSuggestedLevel().equals(cl.getLevel())) {
            msg(false, Lang.t("This result does not qualify for the selected class")); return null;
        }
        if (!"Open".equals(cl.getStatus()) || seats(cl) <= 0) { msg(false, Lang.t("The class is closed for registration or full")); return null; }
        List<Enrollment> mine = enrollments.findBy("student", s);
        if (mine.stream().anyMatch(e -> active(e) && e.getClazz().getSubject().equals(cl.getSubject()))) { msg(false, Lang.t("You already have an active enrollment for this course")); return null; }
        SystemParameter p = params.find("PaymentDeadlineDays");
        int days = p == null ? 1 : Integer.parseInt(p.getParamValue().trim());
        LocalDateTime deadline = cl.getStartDate().atStartOfDay().minusDays(days);
        if (!deadline.isAfter(LocalDateTime.now())) { msg(false, Lang.t("The registration deadline for this class has passed")); return null; }
        SubjectLevel l = fee(cl);
        if (l == null) { msg(false, Lang.t("Tuition is not set up for this course")); return null; }
        Enrollment e = mine.stream().filter(x -> x.getClazz().equals(cl)).findFirst().orElse(null);
        if (e != null && !"Cancelled".equals(e.getStatus())) { msg(false, Lang.t("You have already registered for this class")); return null; }
        if (e == null) { e = new Enrollment(); e.setStudent(s); e.setClazz(cl); }
        e.setApplication(result.getApplication()); e.setTuitionFee(l.getTuitionFee()); e.setStatus("Reserved"); e.setReservedAt(LocalDateTime.now()); e.setPaymentDeadline(deadline);
        if (e.getEnrollmentID() == null) enrollments.create(e); else enrollments.edit(e);
        msg(true, Lang.t("Your seat is held. Please pay the tuition before ") + deadline.toLocalDate()); return null;
    }
    private String reason;
    /** UC23.3 Request Result Re-check. */
    public String requestRecheck(ExamResult r) {
        ExamResult x = results.find(r.getResultID()); Student s = me();
        if (s == null || !x.getApplication().getStudent().equals(s) || !Boolean.TRUE.equals(x.getApplication().getExam().getResultsPublished())) { msg(false, Lang.t("This result cannot be rechecked")); return null; }
        if (!"None".equals(x.getRecheckStatus())) { msg(false, Lang.t("A recheck has already been requested for this result")); return null; }
        if (reason == null || reason.trim().length() < 10 || reason.length() > 255) { msg(false, Lang.t("The recheck reason must have 10 to 255 characters")); return null; }
        x.setRecheckStatus("Pending"); x.setRecheckReason(reason.trim()); results.edit(x); reason = null; msg(true, Lang.t("Recheck request sent")); return null;
    }
    public String getReason() { return reason; } public void setReason(String v) { reason = v; }
    public List<Enrollment> getMine() {
        Student s = me(); if (s == null) return List.of();
        return enrollments.findBy("student", s).stream().sorted(Comparator.comparing(Enrollment::getEnrollmentID).reversed()).toList();
    }
}
