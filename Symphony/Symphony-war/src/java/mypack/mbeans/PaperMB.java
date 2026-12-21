//-------------------------- MAIN ----------------------------//
//  Filename	:	PaperMB.java
//  Purpose		:	UC19 Exam papers: create by structure (UC19.1), preview (UC19.3), delete (UC19.4), publish (UC19.5, Admin), view (UC19.6, Advisor).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.AuditService;
import mypack.util.PaperService;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC19 Exam papers: create by structure (UC19.1), preview (UC19.3), delete (UC19.4), publish (UC19.5, Admin), view (UC19.6, Advisor). */
@Named("paperMB")
@ViewScoped
public class PaperMB implements Serializable {
    @EJB private ExamPaperFacade papers;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private SubjectFacade subjects;
    @EJB private ExamTypeFacade types;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @EJB private PaperService service;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Subject subject;
    private ExamType type;
    private String title;
    private int nEasy, nMedium, nHard;
    private ExamPaper selected;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public boolean isCanEdit() { return auth.hasRole("Faculty", "Admin"); }
    public List<Subject> getSubjects() {
        if (!auth.hasRole("Faculty")) return subjects.findAll();
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return subjects.findAll().stream().filter(s -> ids.contains(s.getSubjectID())).toList();
    }
    public List<ExamType> getTypes() { return types.findAll(); }
    public List<ExamPaper> getList() { List<Subject> ok = getSubjects(); return papers.findAll().stream().filter(p -> auth.hasRole("Advisor") || ok.contains(p.getSubject())).sorted(Comparator.comparing(ExamPaper::getPaperID).reversed()).toList(); }

    public String create() {
        if (!isCanEdit() || subject == null || type == null || title == null || title.isBlank() || !getSubjects().contains(subject)) { msg(false, Lang.t("Please enter a title and select a valid course and exam type")); return null; }
        int[] need = {nEasy, nMedium, nHard};
        String problem = service.problem(subject, need);
        if (problem != null) { msg(false, problem); return null; }
        service.random(subject, type, title, need, auth.getUser());
        msg(true, Lang.t("Exam paper created with ") + (nEasy + nMedium + nHard) + Lang.t(" questions")); title = null; nEasy = nMedium = nHard = 0; return null;
    }
    public String preview(ExamPaper p) { selected = p; return null; }
    public List<Object[]> getPreview() {
        if (selected == null) return List.of();
        return paperQs.findBy("paperID", selected.getPaperID()).stream().sorted(Comparator.comparing(ExamPaperQuestion::getSortOrder)).map(pq -> {
            Question q = questions.find(pq.getQuestionID());
            return new Object[]{pq.getSortOrder(), q.getContent(), pq.getMark(), options.findBy("question", q).stream().sorted(Comparator.comparing(QuestionOption::getSortOrder)).toList()};
        }).toList();
    }
    public String delete(ExamPaper p) {
        if (!isCanEdit()) return null;
        String err = papers.deleteSafely(p.getPaperID());
        if (err == null) audit.record(auth.getUser(), "Delete", p, p.getTitle());
        msg(err == null, err == null ? Lang.t("Exam paper deleted") : err.replace(Lang.t("related records still use it"), Lang.t("exams still use this paper"))); selected = null; return null;
    }
    public String publish(ExamPaper p) {
        if (!auth.hasRole("Admin")) return null;
        ExamPaper x = papers.find(p.getPaperID()); x.setIsPublished(!Boolean.TRUE.equals(x.getIsPublished())); papers.edit(x); audit.record(auth.getUser(), x.getIsPublished() ? "Publish" : "Unpublish", x, x.getTitle()); return null;
    }
    public Subject getSubject() { return subject; } public void setSubject(Subject v) { subject = v; }
    public ExamType getType() { return type; } public void setType(ExamType v) { type = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public int getNEasy() { return nEasy; } public void setNEasy(int v) { nEasy = v; }
    public int getNMedium() { return nMedium; } public void setNMedium(int v) { nMedium = v; }
    public int getNHard() { return nHard; } public void setNHard(int v) { nHard = v; }
}
