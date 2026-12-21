//-------------------------- MAIN ----------------------------//
//  Filename	:	QuestionMB.java
//  Purpose		:	UC17.1-17.3, 17.5 Question bank (Faculty: own subjects only; Admin: all).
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.AdaptiveEngine;
import mypack.util.SheetReader;

/** UC17.1-17.3, 17.5 Question bank (Faculty: own subjects only; Admin: all). */
@Named("questionMB")
@ViewScoped
public class QuestionMB implements Serializable {
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private SubjectFacade subjects;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    @Inject private mypack.util.AuditService audit;
    private Question q = new Question();
    private String[] opt = new String[4];
    private Boolean[] ok = noneCorrect();   // objects, because EL cannot write into a boolean[]
    private Subject fSubject;
    private String fKeyword, fDifficulty;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Subject> getSubjects() {
        if (!auth.hasRole("Faculty")) return subjects.findAll();
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return subjects.findAll().stream().filter(s -> ids.contains(s.getSubjectID())).toList();
    }
    private boolean allowed(Subject s) { return s != null && getSubjects().contains(s); }
    public List<Question> getList() {
        List<Subject> mine = getSubjects();
        return questions.search(fKeyword, 0, 300, "content", "topic").stream().filter(x -> mine.contains(x.getSubject()))
                .filter(x -> fSubject == null || fSubject.equals(x.getSubject())).filter(x -> fDifficulty == null || fDifficulty.isEmpty() || fDifficulty.equals(x.getDifficulty())).toList();
    }
    private static Boolean[] noneCorrect() { return new Boolean[]{false, false, false, false}; }
    public String search() { return null; }
    public String reset() { q = new Question(); opt = new String[4]; ok = noneCorrect(); return null; }

    public String save() {
        if (!allowed(q.getSubject())) { msg(false, Lang.t("You are not allowed to manage questions of this course")); return null; }
        List<String> texts = new ArrayList<>(); int correct = 0;
        for (int i = 0; i < 4; i++) if (opt[i] != null && !opt[i].isBlank()) { texts.add(opt[i].trim()); if (ok[i]) correct++; }
        else if (ok[i]) { msg(false, Lang.t("An empty answer cannot be marked as correct")); return null; }
        if (new HashSet<>(texts).size() != texts.size()) { msg(false, Lang.t("The answers must be different from each other")); return null; }
        String t = q.getQuestionType();
        if (texts.size() < 2) { msg(false, Lang.t("At least 2 answers are required")); return null; }
        if ("TrueFalse".equals(t) && texts.size() != 2) { msg(false, Lang.t("A True/False question must have exactly 2 answers")); return null; }
        if (!"MultiChoice".equals(t) && correct != 1) { msg(false, Lang.t("This question must have exactly 1 correct answer")); return null; }
        if ("MultiChoice".equals(t) && (correct < 1 || correct == texts.size())) { msg(false, Lang.t("A multiple-choice question needs at least 1 correct answer, but not all of them")); return null; }
        boolean isNew = q.getQuestionID() == null;
        if (isNew) { q.setCreatedBy(auth.getUser()); questions.create(q); } else { q = questions.edit(q); options.findBy("question", q).forEach(options::remove); }
        int n = 0;
        for (int i = 0; i < 4; i++) if (opt[i] != null && !opt[i].isBlank()) { QuestionOption o = new QuestionOption(); o.setQuestion(q); o.setOptionText(opt[i].trim()); o.setIsCorrect(ok[i]); o.setSortOrder(++n); options.create(o); }
        audit.log(auth.getUser(), isNew ? "Create" : "Update", "Question", q.getQuestionID(), q.getTopic());
        msg(true, Lang.t("Question saved")); return reset();
    }
    public String edit(Question x) {
        q = questions.find(x.getQuestionID()); opt = new String[4]; ok = noneCorrect(); int i = 0;
        for (QuestionOption o : options.findBy("question", q).stream().sorted(Comparator.comparing(QuestionOption::getSortOrder)).toList()) { opt[i] = o.getOptionText(); ok[i++] = Boolean.TRUE.equals(o.getIsCorrect()); }
        return null;
    }
    public String delete(Question x) {
        if (!allowed(x.getSubject())) { msg(false, Lang.t("You are not allowed to manage questions of this course")); return null; }
        String err = questions.deleteSafely(x.getQuestionID());
        if (err == null) audit.log(auth.getUser(), "Delete", "Question", x.getQuestionID(), x.getTopic());
        msg(err == null, err == null ? Lang.t("Question deleted") : err.replace(Lang.t("related records still use it"), Lang.t("uses in exam papers or submissions"))); return null;
    }

    private transient jakarta.servlet.http.Part file;
    public jakarta.servlet.http.Part getFile() { return file; } public void setFile(jakarta.servlet.http.Part f) { file = f; }
    public String getAccept() { return ".xlsx,.csv"; }
    /** UC17.4 Import Questions from Excel/CSV: SubjectCode, Topic, Type, Difficulty, Content, OptionA-D, Correct (A-D, e.g. A or A;C), optional IRT a, b, c. */
    public String importFile() throws Exception {
        List<String[]> rows;
        try { rows = SheetReader.read(file); } catch (IllegalArgumentException e) { msg(false, e.getMessage()); return null; } catch (java.io.IOException e) { msg(false, Lang.t("The file could not be read")); return null; }
        if (rows.size() > 501) { msg(false, Lang.t("Up to 500 questions can be imported at a time")); return null; }
        int ok = 0, bad = 0; List<String> errs = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i); if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("SubjectCode")) continue;
            try { importRow(r); ok++; } catch (IllegalArgumentException e) { bad++; if (errs.size() < 8) errs.add(Lang.t("Row ") + (i + 1) + ": " + e.getMessage()); }
        }
        msg(bad == 0, Lang.t("Imported ") + ok + Lang.t(" valid question(s)") + (bad == 0 ? "" : ", " + bad + Lang.t(" invalid rows"))); errs.forEach(e -> msg(false, e)); return null;
    }
    private String c(String[] r, int i) { return i < r.length ? r[i].trim() : ""; }
    private void importRow(String[] r) {
        Subject sub = subjects.findAll().stream().filter(s -> s.getSubjectCode().equalsIgnoreCase(c(r, 0))).findFirst().orElseThrow(() -> new IllegalArgumentException(Lang.t("there is no course with the code ") + c(r, 0)));
        if (!allowed(sub)) throw new IllegalArgumentException(Lang.t("you do not manage the course ") + sub.getSubjectCode());
        String type = Set.of("SingleChoice", "MultiChoice", "TrueFalse").stream().filter(x -> x.equalsIgnoreCase(c(r, 2))).findFirst().orElseThrow(() -> new IllegalArgumentException(Lang.t("the question type is not valid")));
        String diff = Set.of("Easy", "Medium", "Hard").stream().filter(x -> x.equalsIgnoreCase(c(r, 3))).findFirst().orElseThrow(() -> new IllegalArgumentException(Lang.t("the difficulty is not valid")));
        if (c(r, 4).isEmpty()) throw new IllegalArgumentException(Lang.t("the question text is missing"));
        List<String> texts = new ArrayList<>(); for (int i = 5; i <= 8; i++) if (!c(r, i).isEmpty()) texts.add(c(r, i));
        if (texts.size() < 2 || new HashSet<>(texts).size() != texts.size()) throw new IllegalArgumentException(Lang.t("at least 2 different answers are required"));
        if ("TrueFalse".equals(type) && texts.size() != 2) throw new IllegalArgumentException(Lang.t("a True/False question needs exactly 2 answers"));
        Set<Integer> right = new HashSet<>(); for (String k : c(r, 9).toUpperCase().split("[;,\\s]+")) { if (k.isEmpty()) continue; int idx = k.charAt(0) - 'A'; if (k.length() != 1 || idx < 0 || idx > 3 || c(r, 5 + idx).isEmpty()) throw new IllegalArgumentException(Lang.t("the correct answer is not valid")); right.add(idx); }
        if (!"MultiChoice".equals(type) && right.size() != 1) throw new IllegalArgumentException(Lang.t("exactly 1 correct answer is required"));
        if ("MultiChoice".equals(type) && (right.isEmpty() || right.size() == texts.size())) throw new IllegalArgumentException(Lang.t("a multiple-choice question needs at least 1 correct answer, but not all of them"));
        Question x = new Question(); x.setSubject(sub); x.setTopic(c(r, 1).isEmpty() ? null : c(r, 1)); x.setQuestionType(type); x.setDifficulty(diff); x.setContent(c(r, 4)); x.setCreatedBy(auth.getUser());
        try {
            x.setIrtA(c(r, 10).isEmpty() ? BigDecimal.ONE : new BigDecimal(c(r, 10))); x.setIrtB(c(r, 11).isEmpty() ? new BigDecimal("Easy".equals(diff) ? "-1.3" : "Medium".equals(diff) ? "0.2" : "1.6") : new BigDecimal(c(r, 11))); x.setIrtC(c(r, 12).isEmpty() ? new BigDecimal(texts.size() >= 4 ? "0.25" : texts.size() == 3 ? "0.33" : "0.50") : new BigDecimal(c(r, 12)));
        } catch (NumberFormatException e) { throw new IllegalArgumentException(Lang.t("an IRT parameter is not a number")); }
        if (x.getIrtA().signum() <= 0 || x.getIrtB().abs().compareTo(new BigDecimal("4")) > 0 || x.getIrtC().signum() < 0 || x.getIrtC().compareTo(new BigDecimal("0.5")) > 0) throw new IllegalArgumentException(Lang.t("an IRT parameter is out of range (a>0, |b|≤4, 0≤c≤0.5)"));
        questions.create(x); int n = 0;
        for (int i = 0; i < 4; i++) if (!c(r, 5 + i).isEmpty()) { QuestionOption o = new QuestionOption(); o.setQuestion(x); o.setOptionText(c(r, 5 + i)); o.setIsCorrect(right.contains(i)); o.setSortOrder(++n); options.create(o); }
    }
    public List<String> getTypes() { return List.of("SingleChoice", "MultiChoice", "TrueFalse"); }
    public Question getQ() { return q; }
    public String[] getOpt() { return opt; } public Boolean[] getOk() { return ok; }
    public Subject getFSubject() { return fSubject; } public void setFSubject(Subject v) { fSubject = v; }
    public String getFKeyword() { return fKeyword; } public void setFKeyword(String v) { fKeyword = v; }
    public String getFDifficulty() { return fDifficulty; } public void setFDifficulty(String v) { fDifficulty = v; }
}
