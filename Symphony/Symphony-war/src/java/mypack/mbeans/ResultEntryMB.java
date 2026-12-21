//-------------------------- MAIN ----------------------------//
//  Filename	:	ResultEntryMB.java
//  Purpose		:	UC23.4 Enter Exam Results (Faculty: final exams; Advisor: other exams) with automatic placement suggestion (UC23.5).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.AuditService;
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
import mypack.util.SheetReader;

/** UC23.4 Enter Exam Results (Faculty: final exams; Advisor: other exams) with automatic placement suggestion (UC23.5). */
@Named("resultEntryMB")
@ViewScoped
public class ResultEntryMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private SubjectLevelFacade levels;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    @Inject private AccessMB access;
    private Exam exam;
    private Map<Integer, String> scores = new HashMap<>();
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Exam> getExams() {
        boolean fac = auth.hasRole("Faculty");
        return access.scope(exams.findAll(), Exam::getBranch).stream().filter(e -> !"Draft".equals(e.getStatus()) && (fac == "Final".equals(e.getExamType().getTypeName()))).sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    public List<ExamApplication> getRows() {
        if (exam == null) return List.of();
        return apps.findBy("exam", exam).stream().filter(a -> "Accepted".equals(a.getStatus()) && results.findBy("application", a).isEmpty()).toList();
    }
    public String save() {
        if (exam == null || !getExams().contains(exam)) { msg(false, Lang.t("Please select an exam")); return null; }
        BigDecimal max = exam.getExamType().getMaxScore(); int n = 0;
        SubjectLevel adv = levels.findBy("subject", exam.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null);
        for (ExamApplication a : getRows()) {
            String v = scores.get(a.getApplicationID()); if (v == null || v.isBlank()) continue;
            BigDecimal sc;
            try { sc = new BigDecimal(v.trim()).setScale(2, RoundingMode.HALF_UP); } catch (NumberFormatException e) { msg(false, Lang.t("The score of ") + a.getStudent().getUser().getFullName() + Lang.t(" is not a number")); return null; }
            if (sc.signum() < 0 || sc.compareTo(max) > 0) { msg(false, Lang.t("The score of ") + a.getStudent().getUser().getFullName() + Lang.t(" must be from 0 to ") + max); return null; }
            ExamResult r = new ExamResult(); r.setApplication(a); r.setScore(sc); r.setEnteredBy(auth.getUser());
            String type = exam.getExamType().getTypeName();
            if ("Entrance".equals(type)) r.setSuggestedLevel(adv != null && sc.compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic");
            if ("Final".equals(type) && exam.getExamType().getPassMark() != null) r.setIsPassed(sc.compareTo(exam.getExamType().getPassMark()) >= 0);
            a.setAttendanceStatus("Present"); apps.edit(a); results.create(r); audit.record(auth.getUser(), "Create", r, "Application=" + a.getApplicationID() + "; Score=" + sc); n++;
        }
        scores.clear(); msg(true, Lang.t("Saved ") + n + Lang.t(" result(s)")); return null;
    }

    private transient jakarta.servlet.http.Part file;
    public jakarta.servlet.http.Part getFile() { return file; } public void setFile(jakarta.servlet.http.Part f) { file = f; }
    public String getAccept() { return ".xlsx,.csv"; }
    /** UC23.4 import: columns RollNumber, Score. Valid rows are saved; unknown roll numbers are reported. */
    public String importFile() throws Exception {
        if (exam == null || !getExams().contains(exam)) { msg(false, Lang.t("Please select an exam before importing the file")); return null; }
        List<String[]> rows;
        try { rows = SheetReader.read(file); } catch (IllegalArgumentException e) { msg(false, e.getMessage()); return null; } catch (java.io.IOException e) { msg(false, Lang.t("The file could not be read")); return null; }
        Map<String, ExamApplication> byRoll = getRows().stream().collect(Collectors.toMap(a -> a.getRollNumber().toUpperCase(), a -> a)); scores.clear(); int bad = 0;
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i); if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("RollNumber")) continue;
            ExamApplication a = r.length < 2 ? null : byRoll.get(r[0].trim().toUpperCase());
            if (a == null) { bad++; if (bad <= 5) msg(false, Lang.t("Row ") + (i + 1) + Lang.t(": the candidate number is not in the list waiting for scores")); continue; }
            scores.put(a.getApplicationID(), r[1].trim());
        }
        if (bad > 0) { msg(false, bad + Lang.t(" invalid rows, no scores were saved. Please fix the file and import it again")); scores.clear(); return null; }
        return save();
    }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; }
    public Map<Integer, String> getScores() { return scores; }
}
