//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentPaperMB.java
//  Purpose		:	UC19.7 View Published Exam Paper (Student): the paper of an exam the student has submitted, once published, with correct answers.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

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

/** UC19.7 View Published Exam Paper (Student): the paper of an exam the student has submitted, once published, with correct answers. */
@Named("studentPaperMB")
@ViewScoped
public class StudentPaperMB implements Serializable {
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private ExamAnswerFacade answers;
    @EJB private StudentFacade students;
    @Inject private AuthMB auth;
    private ExamApplication app;

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    public List<ExamApplication> getList() { Student s = me(); return s == null ? List.of() : apps.findBy("student", s).stream().filter(a -> a.getSubmittedAt() != null && Boolean.TRUE.equals(a.getExam().getPaper().getIsPublished())).toList(); }
    public String open(ExamApplication a) { app = getList().contains(a) ? a : null; return null; }
    /** Row: order, content, options, answer, answered correctly. */
    public List<Object[]> getRows() {
        if (app == null) return List.of();
        Map<Integer, ExamAnswer> ans = answers.findBy("applicationID", app.getApplicationID()).stream().collect(Collectors.toMap(ExamAnswer::getQuestionID, x -> x));
        return paperQs.findBy("paperID", app.getExam().getPaper().getPaperID()).stream().sorted(Comparator.comparing(ExamPaperQuestion::getSortOrder)).filter(p -> ans.containsKey(p.getQuestionID())).map(p -> {
            Question q = questions.find(p.getQuestionID()); ExamAnswer x = ans.get(p.getQuestionID());
            return new Object[]{p.getSortOrder(), q.getContent(), options.findBy("question", q).stream().sorted(Comparator.comparing(QuestionOption::getSortOrder)).toList(), x, x.getIsCorrect()}; }).toList();
    }
    public ExamApplication getApp() { return app; }
}
