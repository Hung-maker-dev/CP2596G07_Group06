//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamReviewMB.java
//  Purpose		:	UC22.3 Review Online Submissions (Faculty): correct auto-graded answers; score, level and pass flag are recalculated.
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

/** UC22.3 Review Online Submissions (Faculty): correct auto-graded answers; score, level and pass flag are recalculated. */
@Named("reviewMB")
@ViewScoped
public class ExamReviewMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamAnswerFacade answers;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private ExamResultFacade results;
    @EJB private SubjectLevelFacade levels;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Exam exam;
    private ExamApplication app;
    private Map<Integer, Boolean> correct = new HashMap<>();
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Exam> getExams() {
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return exams.findAll().stream().filter(e -> "Online".equals(e.getMode()) && ids.contains(e.getPaper().getSubject().getSubjectID())).sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    public List<ExamApplication> getSubmitted() { return exam == null || !getExams().contains(exam) ? List.of() : apps.findBy("exam", exam).stream().filter(a -> a.getSubmittedAt() != null).sorted(Comparator.comparing(ExamApplication::getRollNumber)).toList(); }
    public String open(ExamApplication a) { app = a; correct.clear(); answers.findBy("applicationID", a.getApplicationID()).forEach(x -> correct.put(x.getQuestionID(), Boolean.TRUE.equals(x.getIsCorrect()))); return null; }
    /** Row: answer, question text, forsen option text. */
    public List<Object[]> getRows() {
        if (app == null) return List.of();
        return answers.findBy("applicationID", app.getApplicationID()).stream().sorted(Comparator.comparing(ExamAnswer::getSortOrder)).map(x -> {
            Question q = questions.find(x.getQuestionID()); String forsen = options.findBy("question", q).stream().filter(o -> x.isSelected(o.getOptionID())).map(QuestionOption::getOptionText).collect(Collectors.joining(" | "));
            String right = options.findBy("question", q).stream().filter(o -> Boolean.TRUE.equals(o.getIsCorrect())).map(QuestionOption::getOptionText).collect(Collectors.joining(" | "));
            return new Object[]{x, q.getContent(), forsen.isEmpty() ? "-" : forsen, right}; }).toList();
    }
    public String save() {
        if (app == null || !getSubmitted().contains(app)) { msg(false, Lang.t("Please select an exam submission")); return null; }
        ExamApplication a = apps.find(app.getApplicationID()); Exam ex = a.getExam(); BigDecimal max = ex.getExamType().getMaxScore();
        List<ExamAnswer> list = answers.findBy("applicationID", a.getApplicationID()).stream().sorted(Comparator.comparing(ExamAnswer::getSortOrder)).toList();
        List<AdaptiveEngine.Response> rs = new ArrayList<>(); BigDecimal sum = BigDecimal.ZERO;
        for (ExamAnswer x : list) {
            boolean ok = Boolean.TRUE.equals(correct.get(x.getQuestionID())); Question q = questions.find(x.getQuestionID());
            BigDecimal mark = ok ? paperQs.findBy("paperID", ex.getPaper().getPaperID()).stream().filter(p -> p.getQuestionID().equals(x.getQuestionID())).findFirst().get().getMark() : BigDecimal.ZERO;
            x.setIsCorrect(ok); x.setMarkAwarded(mark); answers.edit(x); sum = sum.add(mark);
            rs.add(new AdaptiveEngine.Response(new AdaptiveEngine.Item(q.getQuestionID(), q.getIrtA().doubleValue(), q.getIrtB().doubleValue(), q.getIrtC().doubleValue()), ok));
        }
        BigDecimal score = sum;
        if (Boolean.TRUE.equals(ex.getIsAdaptive()) && !rs.isEmpty()) {
            AdaptiveEngine.Estimate e = AdaptiveEngine.estimate(rs, ex.getEstimator());
            a.setTheta(BigDecimal.valueOf(e.theta()).setScale(6, RoundingMode.HALF_UP)); a.setThetaSE(BigDecimal.valueOf(Math.min(e.se(), 99.0)).setScale(6, RoundingMode.HALF_UP)); apps.edit(a);
            score = BigDecimal.valueOf(AdaptiveEngine.score(e.theta())).multiply(max).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        }
        score = score.max(BigDecimal.ZERO).min(max);
        ExamResult r = results.findBy("application", a).stream().findFirst().orElse(null); BigDecimal was = r == null ? null : r.getScore();
        if (r != null) {
            if (r.getScore().compareTo(score) != 0) r.setOldScore(r.getScore());
            r.setScore(score);
            if ("Entrance".equals(ex.getExamType().getTypeName())) { SubjectLevel adv = levels.findBy("subject", ex.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null); r.setSuggestedLevel(adv != null && score.compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic"); }
            if ("Final".equals(ex.getExamType().getTypeName()) && ex.getExamType().getPassMark() != null) r.setIsPassed(score.compareTo(ex.getExamType().getPassMark()) >= 0);
            r.setEnteredBy(auth.getUser()); results.edit(r);
        }
        audit.log(auth.getUser(), "ReviewExam", "ExamApplication", a.getApplicationID(), was == null ? null : "Score=" + was, "Score=" + score); msg(true, Lang.t("Submission updated. New score: ") + score); app = null; return null;
    }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; app = null; }
    public ExamApplication getApp() { return app; }
    public Map<Integer, Boolean> getCorrect() { return correct; }
}
