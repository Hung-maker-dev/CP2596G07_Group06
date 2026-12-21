//-------------------------- MAIN ----------------------------//
//  Filename	:	QuestionStatsMB.java
//  Purpose		:	UC24.4 View Question Difficulty Statistics (Faculty, Admin): correct-answer rate against the declared difficulty.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC24.4 View Question Difficulty Statistics (Faculty, Admin): correct-answer rate against the declared difficulty. */
@Named("qStatsMB")
@ViewScoped
public class QuestionStatsMB implements Serializable {
    @EJB private QuestionFacade questions;
    @EJB private ExamAnswerFacade answers;
    @EJB private SubjectFacade subjects;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    private Subject subject;
    public List<Subject> getSubjects() {
        if (!auth.hasRole("Faculty")) return subjects.findAll();
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return subjects.findAll().stream().filter(s -> ids.contains(s.getSubjectID())).toList();
    }
    /** Row: question, times answered, correct rate, declared difficulty, suggested difficulty, mismatch. */
    public List<Object[]> getRows() {
        if (subject == null || !getSubjects().contains(subject)) return List.of();
        Map<Integer, List<ExamAnswer>> g = answers.findAll().stream().collect(Collectors.groupingBy(ExamAnswer::getQuestionID));
        return questions.findBy("subject", subject).stream().map(q -> {
            List<ExamAnswer> l = g.getOrDefault(q.getQuestionID(), List.of()); long ok = l.stream().filter(a -> Boolean.TRUE.equals(a.getIsCorrect())).count(); double r = l.isEmpty() ? -1 : (double) ok / l.size();
            String sug = l.size() < 5 ? Lang.t("Not enough data") : r >= 0.8 ? "Easy" : r >= 0.4 ? "Medium" : "Hard";
            return new Object[]{q, l.size(), l.isEmpty() ? "-" : String.format("%.0f%%", r * 100), q.getDifficulty(), sug, l.size() >= 5 && !sug.equals(q.getDifficulty())};
        }).toList();
    }
    public Subject getSubject() { return subject; } public void setSubject(Subject s) { subject = s; }
    /** Correct rate for each declared difficulty, and declared against suggested difficulty. */
    public List<Chart> getCharts() {
        List<Object[]> rows = getRows();
        if (rows.isEmpty()) return List.of();
        List<ExamAnswer> all = answers.findAll();
        Chart rate = new Chart(Lang.t("Correct rate by declared difficulty")).scale("%", 100), declared = new Chart(Lang.t("Questions by declared difficulty")), real = new Chart(Lang.t("Questions by suggested difficulty"));
        for (String d : List.of("Easy", "Medium", "Hard")) {
            Set<Integer> ids = rows.stream().filter(r -> d.equals(r[3])).map(r -> ((Question) r[0]).getQuestionID()).collect(Collectors.toSet());
            rate.add(Lang.code(d), all.stream().filter(a -> ids.contains(a.getQuestionID())).mapToInt(a -> Boolean.TRUE.equals(a.getIsCorrect()) ? 100 : 0).average().orElse(Double.NaN));
            declared.add(Lang.code(d), ids.size()); real.add(Lang.code(d), rows.stream().filter(r -> d.equals(r[4])).count());
        }
        real.add(Lang.t("Not enough data"), rows.stream().filter(r -> (Integer) r[1] < 5).count());
        return List.of(rate, declared, real);
    }
}
