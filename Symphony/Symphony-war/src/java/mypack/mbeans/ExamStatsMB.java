//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamStatsMB.java
//  Purpose		:	UC24 Exam statistics: registration and attendance, scores, placement ratio, final-exam pass rate.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.Chart;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC24 Exam statistics: registration and attendance, scores, placement ratio, final-exam pass rate. */
@Named("examStatsMB")
@ViewScoped
public class ExamStatsMB implements Serializable {
    @Inject private AccessMB access;
    @Inject private AuthMB auth;
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    private Exam exam;

    public List<Exam> getExams() { return access.scope(exams.findAll(), Exam::getBranch).stream().sorted(Comparator.comparing(Exam::getTitle)).toList(); }
    private List<ExamApplication> apps() { return exam == null || !access.inScope(exam.getBranch()) ? List.of() : apps.findBy("exam", exam); }
    private List<ExamResult> res() { return apps().stream().flatMap(a -> results.findBy("application", a).stream()).toList(); }
    public long getRegistered() { return apps().stream().filter(a -> !"Cancelled".equals(a.getStatus()) && !"Draft".equals(a.getStatus())).count(); }
    public long getAccepted() { return apps().stream().filter(a -> "Accepted".equals(a.getStatus())).count(); }
    public long getPresent() { return apps().stream().filter(a -> a.getSubmittedAt() != null || "Present".equals(a.getAttendanceStatus())).count(); }
    public long getAbsent() { return Math.max(0, getAccepted() - getPresent()); }
    public String getAverage() { return res().isEmpty() ? "-" : res().stream().map(ExamResult::getScore).reduce(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal.valueOf(res().size()), 2, RoundingMode.HALF_UP).toString(); }
    public List<Object[]> getBuckets() {
        if (exam == null) return List.of();
        double step = exam.getExamType().getMaxScore().doubleValue() / 5; List<Object[]> out = new ArrayList<>();
        for (int i = 0; i < 5; i++) { final int k = i; out.add(new Object[]{String.format("%.0f - %.0f", i * step, (i + 1) * step), res().stream().filter(r -> Math.min(4, (int) (r.getScore().doubleValue() / step)) == k).count()}); }
        return out;
    }
    public long getBasic() { return res().stream().filter(r -> "Basic".equals(r.getSuggestedLevel())).count(); }
    public long getAdvanced() { return res().stream().filter(r -> "Advanced".equals(r.getSuggestedLevel())).count(); }
    public String getPassRate() {
        List<ExamResult> l = res().stream().filter(r -> r.getIsPassed() != null).toList();
        return l.isEmpty() ? "-" : String.format("%.1f%%", 100.0 * l.stream().filter(ExamResult::getIsPassed).count() / l.size());
    }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; }
    /** The same figures as the cards of the page; a role gets only the charts of the cards it can read. */
    public List<Chart> getCharts() {
        if (exam == null || !access.inScope(exam.getBranch())) return List.of();
        List<Chart> out = new ArrayList<>();
        Chart scores = new Chart(Lang.t("Number of candidates by score range")).columns();
        for (Object[] b : getBuckets()) scores.add((String) b[0], (Long) b[1]);
        out.add(scores);
        if (!auth.hasRole("Faculty")) {
            out.add(new Chart(Lang.t("Registration and attendance")).add(Lang.t("Registered"), getRegistered()).add(Lang.t("Accepted"), getAccepted()).add(Lang.code("Present"), getPresent()).add(Lang.code("Absent"), getAbsent()));
            if (getBasic() + getAdvanced() > 0) out.add(new Chart(Lang.t("Recommended placement")).add(Lang.code("Basic"), getBasic()).add(Lang.code("Advanced"), getAdvanced()));
        }
        List<ExamResult> judged = res().stream().filter(r -> r.getIsPassed() != null).toList();
        if (!auth.hasRole("Advisor") && !judged.isEmpty()) {
            long passed = judged.stream().filter(ExamResult::getIsPassed).count();
            out.add(new Chart(Lang.t("Final exam results")).add(Lang.t("Passed"), passed).add(Lang.t("Not passed"), judged.size() - passed));
        }
        return out;
    }
}
