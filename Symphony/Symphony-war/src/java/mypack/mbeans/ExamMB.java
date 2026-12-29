//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.PaperService;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("examMB")
@ViewScoped
public class ExamMB extends CrudBase<Exam> {
    @EJB private ExamFacade facade;
    @EJB private ExamTypeFacade examTypeFacade;
    @EJB private ExamPaperFacade paperFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private ClazzFacade classAnyFacade;

    @Override protected AbstractFacade<Exam> facade() { return facade; }
    @Override protected Exam create() {
        kind = "random"; paper = null; subject = null; nEasy = nMedium = 2; nHard = 1;
        Exam e = new Exam(); e.setMinItems(4); e.setMaxItems(8); return e;   // a course has about 8 questions in the bank
    }
    @Override protected Object idOf(Exam t) { return t.getExamID(); }
    @Override protected String idField() { return "examID"; }
    @Override protected Branch branchOf(Exam t) { return t.getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"title","status","mode"}; }

    @Override public List<?> options(String key) {
        if ("examType".equals(key)) return examTypeFacade.findAll();
        if ("paper".equals(key)) return paperFacade.findAll();
        if ("branch".equals(key)) return branchFacade.findAll();
        if ("classAny".equals(key)) return classAnyFacade.findAll();
        return List.of();
    }

    /** Where the questions come from: random (a new paper drawn from the bank), adaptive (chosen during the exam) or paper (one that exists). */
    private String kind;
    private ExamPaper paper;
    private Subject subject;
    private int nEasy, nMedium, nHard, made;
    private List<Subject> subjects;
    @EJB private SubjectFacade subjectFacade;
    @EJB private PaperService paperService;
    @EJB private ExamApplicationFacade applications;
    @Inject private AuthMB auth;
    @EJB private ExamClassFacade examClassFacade;
    @EJB private ExamPaperQuestionFacade paperQuestions;
    @EJB private ExamSessionFacade sessionFacade;
    @EJB private SystemParameterFacade params;
    private Clazz linkClass;
    public Clazz getLinkClass() { return linkClass; } public void setLinkClass(Clazz c) { linkClass = c; }
    @Override protected void beforeSave(Exam e) {
        boolean practice = e.getExamType() != null && "Practice".equalsIgnoreCase(e.getExamType().getTypeName());
        if (practice) {
            e.setMode("Online"); e.setRegistrationStart(null); e.setRegistrationEnd(null);
            e.setStatus("Open"); e.setResultsPublished(false);
        } else {
            if (e.getRegistrationStart() == null || e.getRegistrationEnd() == null) throw new IllegalArgumentException(Lang.t("The registration start and end times are required"));
            if (!e.getRegistrationEnd().isAfter(e.getRegistrationStart())) throw new IllegalArgumentException(Lang.t("The registration end time must be after the start time"));
        }
        boolean adaptive = "adaptive".equals(kind), random = "random".equals(kind);
        if (adaptive || random) { if (subject == null) throw new IllegalArgumentException(Lang.t("Please select: course")); }
        else if (paper == null) throw new IllegalArgumentException(Lang.t("Please select: exam paper"));
        else if (!paper.getExamType().equals(e.getExamType())) throw new IllegalArgumentException(Lang.t("The exam paper does not belong to the selected exam type"));
        if (adaptive && e.getMaxItems() < e.getMinItems()) throw new IllegalArgumentException(Lang.t("The maximum number of questions must be at least the minimum"));
        if (adaptive && "Offline".equals(e.getMode())) throw new IllegalArgumentException(Lang.t("Adaptive exams are only available online"));
        // An adaptive exam keeps its question pool while the course and the exam type stay the same.
        Exam old = e.getExamID() == null ? null : facade.find(e.getExamID());
        boolean samePool = adaptive && old != null && old.getIsAdaptive() && old.getPaper().getSubject().equals(subject) && old.getPaper().getExamType().equals(e.getExamType());
        if (old != null && (random || old.getIsAdaptive() != adaptive || (adaptive ? !samePool : !old.getPaper().equals(paper))) && !applications.findBy("exam", old).isEmpty())
            throw new IllegalArgumentException(Lang.t("This exam already has applicants, so its questions cannot be changed"));
        if (adaptive) {
            int has = samePool ? paperQuestions.findBy("paperID", old.getPaper().getPaperID()).size() : paperService.bank(subject, null).size();
            if (has < e.getMaxItems()) throw new IllegalArgumentException(Lang.t("The maximum number of questions is too high. Questions of this course that can be used: ") + has);
        }
        if (random) { String problem = paperService.problem(subject, need()); if (problem != null) throw new IllegalArgumentException(problem); }
        if (linkClass != null && !"Entrance".equals(e.getExamType().getTypeName()) && !practice) throw new IllegalArgumentException(Lang.t("Only entrance or practice exams can be linked to a class"));
        if (practice && linkClass != null && !linkClass.getSubject().equals(adaptive || random ? subject : paper.getSubject()))
            throw new IllegalArgumentException(Lang.t("The practice exam course must match the linked class"));
        if (!practice) checkInterval(e, adaptive || random ? subject : paper.getSubject());
        // Everything is checked, so the paper can be made now.
        made = random ? nEasy + nMedium + nHard : 0;
        e.setIsAdaptive(adaptive);
        e.setPaper(random ? paperService.random(subject, e.getExamType(), e.getTitle(), need(), auth.getUser())
                : !adaptive ? paper : samePool ? old.getPaper() : paperService.pool(subject, e.getExamType(), e.getTitle(), auth.getUser()));
        if (e.getExamID() == null) e.setCreatedBy(auth.getUser());
    }
    /** The entrance examination of a course is held once every ExamIntervalMonths (default 6) in a branch. */
    private void checkInterval(Exam e, Subject course) {
        if (!"Entrance".equals(e.getExamType().getTypeName())) return;
        Exam old = e.getExamID() == null ? null : facade.find(e.getExamID());
        if (old != null && old.getExamType().equals(e.getExamType()) && old.getPaper().getSubject().equals(course) && java.util.Objects.equals(old.getBranch(), e.getBranch()) && e.getRegistrationStart().equals(old.getRegistrationStart())) return;
        SystemParameter p = params.find("ExamIntervalMonths");
        int months = p == null ? 6 : new java.math.BigDecimal(p.getParamValue().trim()).intValue();
        for (Exam o : facade.findBy("examType", e.getExamType())) {
            if (o.getExamID().equals(e.getExamID()) || o.getRegistrationStart() == null || !java.util.Objects.equals(o.getBranch(), e.getBranch()) || !o.getPaper().getSubject().equals(course)) continue;
            java.time.LocalDate a = o.getRegistrationStart().toLocalDate(), b = e.getRegistrationStart().toLocalDate();
            if (b.isBefore(a.plusMonths(months)) && a.isBefore(b.plusMonths(months)))
                throw new IllegalArgumentException(Lang.t("An entrance exam of a course is held once every ") + months + Lang.t(" months in a branch. \"") + o.getTitle() + Lang.t("\" opens on ") + a + ".");
        }
    }
    @Override protected void afterSave(Exam e) {
        if (made > 0) msg(true, Lang.t("Exam paper created with ") + made + Lang.t(" questions"));
        if (linkClass == null) return;
        if (examClassFacade.find(new ExamClass.Pk(e.getExamID(), linkClass.getClassID())) == null) {
            ExamClass ec = new ExamClass(); ec.setExamID(e.getExamID()); ec.setClassID(linkClass.getClassID()); examClassFacade.create(ec);
        }
        linkClass = null;
    }
    @Override public String edit(Exam t) {
        super.edit(t);
        kind = Boolean.TRUE.equals(item.getIsAdaptive()) ? "adaptive" : "paper"; paper = item.getPaper(); subject = paper.getSubject();
        return null;
    }
    private int[] need() { return new int[]{nEasy, nMedium, nHard}; }
    /** Courses that have questions in the bank. */
    public List<Subject> getSubjects() {
        if (subjects == null) subjects = subjectFacade.findAll().stream().filter(s -> !paperService.bank(s, null).isEmpty()).toList();
        return subjects;
    }
    /** Name of a course with the number of its easy, medium and hard questions. */
    public String bankOf(Subject s) {
        StringBuilder b = new StringBuilder(s.getSubjectName()).append(" (");
        for (String l : PaperService.LEVELS) b.append(b.charAt(b.length() - 1) == '(' ? "" : ", ").append(paperService.bank(s, l).size()).append(' ').append(Lang.code(l).toLowerCase());
        return b.append(')').toString();
    }
    public String getKind() { return kind; } public void setKind(String v) { kind = v; }
    public ExamPaper getPaper() { return paper; } public void setPaper(ExamPaper v) { paper = v; }
    public Subject getSubject() { return subject; } public void setSubject(Subject v) { subject = v; }
    public int getNEasy() { return nEasy; } public void setNEasy(int v) { nEasy = v; }
    public int getNMedium() { return nMedium; } public void setNMedium(int v) { nMedium = v; }
    public int getNHard() { return nHard; } public void setNHard(int v) { nHard = v; }
    public String toggle(Exam i) {
        Exam e = facade.find(i.getExamID());
        if ("Open".equals(e.getStatus())) e.setStatus("Closed");
        else {
            boolean practice = "Practice".equalsIgnoreCase(e.getExamType().getTypeName());
            if (!practice && (e.getRegistrationEnd() == null || !e.getRegistrationEnd().isAfter(java.time.LocalDateTime.now()))) { msg(false, Lang.t("The registration end time has passed, please update it before opening")); return null; }
            if ("Offline".equals(e.getMode()) && sessionFacade.findBy("exam", e).isEmpty()) { msg(false, Lang.t("An offline exam needs at least one exam session")); return null; }
            e.setStatus("Open");
        }
        facade.edit(e); audit("Open".equals(e.getStatus()) ? "Open" : "Close", e, e.getTitle()); reload(); return null;
    }
    public String publish(Exam i) {
        Exam e = facade.find(i.getExamID());
        if ("Draft".equals(e.getStatus()) || "Open".equals(e.getStatus())) { msg(false, Lang.t("Results can only be published after registration closes")); return null; }
        e.setResultsPublished(true); facade.edit(e); audit("PublishResults", e, e.getTitle()); msg(true, Lang.t("Results published to candidates")); reload(); return null;
    }
}
