//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamTakeMB.java
//  Purpose		:	UC22.1 Take Online Exam. Adaptive exams (Exam.IsAdaptive) pick each next question with CAT/IRT; others follow the paper order.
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
import jakarta.annotation.PostConstruct;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.AdaptiveEngine;

/** UC22.1 Take Online Exam. Adaptive exams (Exam.IsAdaptive) pick each next question with CAT/IRT; others follow the paper order. */
@Named("examTakeMB")
@ViewScoped
public class ExamTakeMB implements Serializable {
    @EJB private StudentFacade students;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamFacade exams;
    @EJB private ExamClassFacade examClasses;
    @EJB private ExamAnswerFacade answers;
    @EJB private ExamResultFacade results;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private SubjectLevelFacade levels;
    @EJB private ExamSubmissionWorkflow submissionWorkflow;
    @Inject private AuthMB auth;
    private ExamApplication app;
    private Question current;
    private Integer choice;
    private Integer[] picked = new Integer[0];
    private int number;
    private Integer classId;
    @PostConstruct public void init() {
        Map<String, String> params = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
        String raw = params.get("classId");
        if (raw != null && raw.matches("\\d{1,9}")) classId = Integer.valueOf(raw);
        String practiceId = params.get("practiceId");
        boolean examPage = FacesContext.getCurrentInstance().getViewRoot() != null
                && "/student/exam.xhtml".equals(FacesContext.getCurrentInstance().getViewRoot().getViewId());
        if (examPage && practiceId != null && practiceId.matches("\\d{1,9}")) beginPractice(exams.find(Integer.valueOf(practiceId)));
    }
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    public List<ExamApplication> getMine() {
        Student s = me(); if (s == null) return List.of();
        return apps.findBy("student", s).stream().filter(a -> "Accepted".equals(a.getStatus()) && "Online".equals(a.getExam().getMode())).toList();
    }
    public List<Exam> getPracticeExams() {
        Student s = me(); if (s == null) return List.of();
        Set<Integer> completed = apps.findBy("student", s).stream()
                .filter(a -> a.getSubmittedAt() != null && "Practice".equalsIgnoreCase(a.getExam().getExamType().getTypeName()))
                .map(a -> a.getExam().getExamID()).collect(Collectors.toSet());
        Set<Integer> linkedPracticeIds = classId == null ? null : examClasses.findBy("classID", classId).stream()
                .map(ExamClass::getExamID).collect(Collectors.toSet());
        return exams.findBy("status", "Open").stream()
                .filter(e -> "Online".equals(e.getMode()) && "Practice".equalsIgnoreCase(e.getExamType().getTypeName())
                        && !completed.contains(e.getExamID())
                        && (linkedPracticeIds == null || linkedPracticeIds.contains(e.getExamID())))
                .sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    public String beginPractice(Exam selected) {
        Student s = me();
        Exam e = selected == null || selected.getExamID() == null ? null : exams.find(selected.getExamID());
        if (s == null || e == null || !"Open".equals(e.getStatus()) || !"Online".equals(e.getMode())
                || !"Practice".equalsIgnoreCase(e.getExamType().getTypeName())) {
            msg(false, Lang.t("This practice exam is not available")); return null;
        }
        ExamApplication prior = apps.findBy("student", s).stream()
                .filter(a -> e.equals(a.getExam())).findFirst().orElse(null);
        if (prior != null) {
            if (prior.getSubmittedAt() != null) { msg(false, Lang.t("You have already completed this practice exam")); return null; }
            if (prior.getStartedAt() != null) return start(prior);
            app = prior;
        } else {
            ExamApplication a = new ExamApplication(); a.setExam(e); a.setStudent(s); a.setStatus("Accepted");
            a.setCreatedAt(LocalDateTime.now()); apps.createWithId(a); app = a;
        }
        if (app.getStartedAt() == null) { app.setStartedAt(LocalDateTime.now()); app = apps.edit(app); }
        return next();
    }
    public String openPractice(Exam selected) {
        Student s = me();
        Exam e = selected == null || selected.getExamID() == null ? null : exams.find(selected.getExamID());
        if (s == null || e == null || !"Open".equals(e.getStatus()) || !"Online".equals(e.getMode())
                || !"Practice".equalsIgnoreCase(e.getExamType().getTypeName())) {
            msg(false, Lang.t("This practice exam is not available")); return null;
        }
        return "/student/exam?faces-redirect=true&practiceId=" + e.getExamID();
    }
    public boolean canStart(ExamApplication a) { return a.getSubmittedAt() == null && "Open".equals(a.getExam().getStatus()) && results.findBy("application", a).isEmpty(); }

    public String start(ExamApplication a) {
        ExamApplication x = apps.find(a.getApplicationID()); Student s = me();
        if (s == null || !x.getStudent().equals(s) || !"Accepted".equals(x.getStatus())) { msg(false, Lang.t("You are not allowed to take this exam")); return null; }
        if (x.getSubmittedAt() != null) { msg(false, Lang.t("You have already submitted this exam")); return null; }
        if (!results.findBy("application", x).isEmpty()) { msg(false, Lang.t("This exam already has a result.")); return null; }
        if (!"Open".equals(x.getExam().getStatus())) { msg(false, Lang.t("The exam is not open yet or is closed")); return null; }
        if (x.getStartedAt() == null) { x.setStartedAt(LocalDateTime.now()); x = apps.edit(x); }
        app = x; return next();
    }

    private LocalDateTime deadline() { return app.getStartedAt().plusMinutes(app.getExam().getExamType().getDurationMinutes()); }
    public long getMinutesLeft() { return app == null ? 0 : Math.max(0, java.time.Duration.between(LocalDateTime.now(), deadline()).toMinutes()); }
    public long getSecondsLeft() { return app == null ? 0 : Math.max(0, java.time.Duration.between(LocalDateTime.now(), deadline()).getSeconds()); }
    public long getSecondsPart() { return getSecondsLeft() % 60; }
    public String expire() {
        if (app == null || current == null) return null;
        if (LocalDateTime.now().isBefore(deadline())) return null;
        msg(false, Lang.t("The exam time is over")); return finish();
    }
    private List<ExamAnswer> given() { return answers.findBy("applicationID", app.getApplicationID()).stream().sorted(Comparator.comparing(ExamAnswer::getSortOrder)).toList(); }
    private AdaptiveEngine.Item item(Question q) { return new AdaptiveEngine.Item(q.getQuestionID(), q.getIrtA().doubleValue(), q.getIrtB().doubleValue(), q.getIrtC().doubleValue()); }
    private double theta() { return app.getTheta() == null ? 0 : app.getTheta().doubleValue(); }
    private double se() { return app.getThetaSE() == null ? 9.99 : app.getThetaSE().doubleValue(); }
    private List<ExamPaperQuestion> paper() { return paperQs.findBy("paperID", app.getExam().getPaper().getPaperID()); }

    private String next() {
        if (!LocalDateTime.now().isBefore(deadline())) { msg(false, Lang.t("The exam time is over")); return finish(); }
        List<ExamAnswer> g = given(); Exam ex = app.getExam();
        Set<Integer> used = g.stream().map(ExamAnswer::getQuestionID).collect(Collectors.toSet());
        List<ExamPaperQuestion> left = paper().stream().filter(p -> !used.contains(p.getQuestionID())).sorted(Comparator.comparing(ExamPaperQuestion::getSortOrder)).toList();
        boolean adaptive = Boolean.TRUE.equals(ex.getIsAdaptive());
        if (left.isEmpty() || (adaptive && g.size() >= ex.getMaxItems()) || (adaptive && AdaptiveEngine.shouldStop(g.size(), ex.getMinItems(), ex.getMaxItems(), se(), ex.getTargetSE().doubleValue()))) return finish();
        if (adaptive) {
            List<AdaptiveEngine.Item> pool = left.stream().map(p -> item(questions.find(p.getQuestionID()))).toList();
            current = questions.find(AdaptiveEngine.next(theta(), pool).id());
        } else current = questions.find(left.get(0).getQuestionID());
        choice = null; picked = new Integer[0]; number = g.size() + 1; return null;
    }

    public List<QuestionOption> getChoices() {
        return current == null ? List.of() : options.findBy("question", current).stream().sorted(Comparator.comparing(QuestionOption::getSortOrder)).toList();
    }

    public String submit() {
        if (current == null) return null;
        if (!LocalDateTime.now().isBefore(deadline())) { msg(false, Lang.t("The exam time is over")); return finish(); }
        Set<Integer> chosen = new TreeSet<>();
        if (isMulti()) { if (picked != null) chosen.addAll(Arrays.asList(picked)); } else if (choice != null) chosen.add(choice);
        if (chosen.isEmpty()) { msg(false, Lang.t("Please choose an answer")); return null; }
        List<QuestionOption> all = getChoices();
        if (!all.stream().map(QuestionOption::getOptionID).collect(Collectors.toSet()).containsAll(chosen)) { msg(false, Lang.t("The answer is not valid")); return null; }
        boolean ok = all.stream().filter(o -> Boolean.TRUE.equals(o.getIsCorrect())).map(QuestionOption::getOptionID).collect(Collectors.toSet()).equals(chosen);   // every correct option and no other
        Integer qid = current.getQuestionID();
        BigDecimal mark = ok ? paper().stream().filter(p -> p.getQuestionID().equals(qid)).findFirst().get().getMark() : BigDecimal.ZERO;
        List<AdaptiveEngine.Response> rs = new ArrayList<>();
        for (ExamAnswer a : given()) rs.add(new AdaptiveEngine.Response(item(questions.find(a.getQuestionID())), Boolean.TRUE.equals(a.getIsCorrect())));
        rs.add(new AdaptiveEngine.Response(item(current), ok));
        AdaptiveEngine.Estimate e = AdaptiveEngine.estimate(rs, app.getExam().getEstimator());
        ExamAnswer ea = new ExamAnswer(); ea.setApplicationID(app.getApplicationID()); ea.setQuestionID(qid); ea.setSelectedOptionIds(chosen.stream().map(String::valueOf).collect(Collectors.joining(",")));
        ea.setIsCorrect(ok); ea.setMarkAwarded(mark); ea.setSortOrder(rs.size()); ea.setThetaAfter(BigDecimal.valueOf(e.theta()).setScale(6, RoundingMode.HALF_UP));
        answers.create(ea);
        app.setTheta(ea.getThetaAfter()); app.setThetaSE(BigDecimal.valueOf(Math.min(e.se(), 99.0)).setScale(6, RoundingMode.HALF_UP)); app = apps.edit(app);
        return next();
    }

    private String finish() {
        List<ExamAnswer> g = given(); Exam ex = app.getExam(); BigDecimal max = ex.getExamType().getMaxScore();
        BigDecimal sc = Boolean.TRUE.equals(ex.getIsAdaptive()) && !g.isEmpty()
                ? BigDecimal.valueOf(AdaptiveEngine.score(theta())).multiply(max).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
                : g.stream().map(a -> a.getMarkAwarded() == null ? BigDecimal.ZERO : a.getMarkAwarded()).reduce(BigDecimal.ZERO, BigDecimal::add);
        sc = sc.max(BigDecimal.ZERO).min(max);
        String type = ex.getExamType().getTypeName();
        String suggestedLevel = null;
        if ("Entrance".equals(type)) {
            SubjectLevel adv = levels.findBy("subject", ex.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null);
            suggestedLevel = adv != null && sc.compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic";
        }
        Boolean passed = "Final".equals(type) && ex.getExamType().getPassMark() != null
                ? sc.compareTo(ex.getExamType().getPassMark()) >= 0 : null;
        submissionWorkflow.submit(app.getApplicationID(), sc, suggestedLevel, passed);
        boolean entranceOnline = "Online".equals(ex.getMode()) && "Entrance".equals(ex.getExamType().getTypeName());
        boolean practiceOnline = "Online".equals(ex.getMode()) && "Practice".equalsIgnoreCase(ex.getExamType().getTypeName());
        current = null; app = null;
        msg(true, entranceOnline ? Lang.t("Exam submitted. Your score and recommended level are ready in Enrollment.")
                : practiceOnline ? Lang.t("Practice exam submitted. Your score and assessment are ready in Enrollment.")
                : Lang.t("Exam submitted. Your result will appear when it is published."));
        return null;
    }
    public boolean isMulti() { return current != null && "MultiChoice".equals(current.getQuestionType()); }
    public Integer[] getPicked() { return picked; } public void setPicked(Integer[] p) { picked = p; }
    public Question getCurrent() { return current; }
    public int getNumber() { return number; }
    public Integer getChoice() { return choice; } public void setChoice(Integer c) { choice = c; }
}
