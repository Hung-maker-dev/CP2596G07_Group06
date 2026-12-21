//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamMonitorMB.java
//  Purpose		:	UC22.2 Monitor Online Exam (Faculty: own subjects, Advisor: all) with time extension.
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
import jakarta.servlet.http.Part;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC22.2 Monitor Online Exam (Faculty: own subjects, Advisor: all) with time extension. */
@Named("monitorMB")
@ViewScoped
public class ExamMonitorMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamAnswerFacade answers;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    @Inject private AccessMB access;
    @Inject private AuditService audit;
    private Exam exam;
    private Integer minutes = 10;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Exam> getExams() {
        Set<Integer> ids = auth.hasRole("Faculty") ? faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of()) : null;
        return access.scope(exams.findAll(), Exam::getBranch).stream().filter(e -> "Online".equals(e.getMode()) && !"Draft".equals(e.getStatus()) && (ids == null || ids.contains(e.getPaper().getSubject().getSubjectID()))).sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    private boolean ok() { return exam != null && getExams().contains(exam); }
    /** Row: application, state, answered, minutes left. */
    public List<Object[]> getRows() {
        if (!ok()) return List.of(); int dur = exam.getExamType().getDurationMinutes();
        return apps.findBy("exam", exam).stream().filter(a -> "Accepted".equals(a.getStatus())).sorted(Comparator.comparing(ExamApplication::getRollNumber)).map(a -> new Object[]{a,
                a.getSubmittedAt() != null ? "Submitted" : a.getStartedAt() != null ? "In progress" : "Not started", answers.findBy("applicationID", a.getApplicationID()).size(),
                a.getStartedAt() != null && a.getSubmittedAt() == null ? Math.max(0, Duration.between(LocalDateTime.now(), a.getStartedAt().plusMinutes(dur)).toMinutes()) : "-"}).toList();
    }
    public long count(String state) { return getRows().stream().filter(r -> state.equals(r[1])).count(); }
    public String extend(ExamApplication x) {
        if (!ok()) return null;
        if (minutes == null || minutes < 1 || minutes > 60) { msg(false, Lang.t("The extra time must be from 1 to 60 minutes")); return null; }
        ExamApplication a = apps.find(x.getApplicationID());
        if (!a.getExam().equals(exam) || a.getStartedAt() == null || a.getSubmittedAt() != null) { msg(false, Lang.t("Extra time is only for candidates who are taking the exam")); return null; }
        a.setStartedAt(a.getStartedAt().plusMinutes(minutes)); apps.edit(a); audit.log(auth.getUser(), "ExtendTime", "ExamApplication", a.getApplicationID(), "+" + minutes + " minutes");
        msg(true, Lang.t("Extra time given: ") + minutes + Lang.t(" minutes for ") + a.getStudent().getUser().getFullName()); return null;
    }
    public String refresh() { return null; }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; }
    public Integer getMinutes() { return minutes; } public void setMinutes(Integer m) { minutes = m; }
}
