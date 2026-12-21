//-------------------------- MAIN ----------------------------//
//  Filename	:	AssignmentMB.java
//  Purpose		:	UC14.4 Create, UC14.5 Update, UC14.6 Delete Assignment and UC14.7 Grade Submission (Faculty).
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
import jakarta.servlet.http.Part;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC14.4 Create, UC14.5 Update, UC14.6 Delete Assignment and UC14.7 Grade Submission (Faculty). */
@Named("assignmentMB")
@ViewScoped
public class AssignmentMB extends LearningBase {
    @Inject private AuditService audit;
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    private Assignment a = new Assignment();
    private Assignment graded;
    private transient Part file;
    private Map<Integer, String> grades = new HashMap<>(), feedbacks = new HashMap<>();

    public List<Assignment> getList() { return cls == null || !classOk() ? List.of() : assignments.findBy("clazz", cls).stream().sorted(Comparator.comparing(Assignment::getDueDate)).toList(); }
    public String save() {
        if (!classOk()) { msg(false, Lang.t("Please select a class you are teaching")); return null; }
        if (a.getTitle() == null || a.getTitle().isBlank() || a.getTitle().length() > 150) { msg(false, Lang.t("The title is required and can have up to 150 characters")); return null; }
        if (a.getDueDate() == null) { msg(false, Lang.t("Please enter the due date")); return null; }
        if (a.getAssignmentID() == null && !a.getDueDate().isAfter(LocalDateTime.now())) { msg(false, Lang.t("The due date must be in the future")); return null; }
        try {
            if (file != null && file.getSize() > 0) { FileStore.delete(a.getAttachmentUrl()); a.setAttachmentUrl(FileStore.save(file)); }
            if (a.getAssignmentID() == null) { a.setClazz(cls); a.setCreatedBy(meFaculty()); assignments.create(a); audit.record(auth.getUser(), "Create", a, a.getTitle()); }
            else { Map<String, String> before = AuditService.values(assignments.find(a.getAssignmentID())); audit.logChange(auth.getUser(), "Assignment", a.getAssignmentID(), before, AuditService.values(assignments.edit(a))); }
            a = new Assignment(); msg(true, Lang.t("Assignment saved"));
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (java.io.IOException e) { msg(false, Lang.t("The file could not be saved, please try again")); }
        return null;
    }
    public String edit(Assignment x) { a = assignments.find(x.getAssignmentID()); return null; }
    public String reset() { a = new Assignment(); return null; }
    public String delete(Assignment x) {
        if (!submissions.findBy("assignment", x).isEmpty()) { msg(false, Lang.t("An assignment that already has submissions cannot be deleted")); return null; }
        Assignment y = assignments.find(x.getAssignmentID()); assignments.remove(y); audit.record(auth.getUser(), "Delete", y, y.getTitle()); FileStore.delete(y.getAttachmentUrl()); msg(true, Lang.t("Assignment deleted")); return null;
    }
    public String select(Assignment x) { graded = x; grades.clear(); feedbacks.clear(); return null; }
    public List<AssignmentSubmission> getSubs() { return graded == null ? List.of() : submissions.findBy("assignment", graded).stream().sorted(Comparator.comparing(s -> s.getStudent().getStudentCode())).toList(); }
    public String saveGrades() {
        int n = 0;
        for (AssignmentSubmission s : getSubs()) {
            String g = grades.get(s.getSubmissionID()); if (g == null || g.isBlank()) continue;
            BigDecimal v;
            try { v = new BigDecimal(g.trim()); } catch (NumberFormatException e) { msg(false, Lang.t("The score of ") + s.getStudent().getUser().getFullName() + Lang.t(" is not a number")); return null; }
            if (v.signum() < 0 || v.compareTo(BigDecimal.TEN) > 0) { msg(false, Lang.t("The score must be from 0 to 10 (") + s.getStudent().getUser().getFullName() + ")"); return null; }
            BigDecimal was = s.getGrade();
            s.setGrade(v); s.setFeedback(feedbacks.get(s.getSubmissionID())); s.setGradedAt(LocalDateTime.now()); submissions.edit(s); n++;
            audit.log(auth.getUser(), "Grade", "AssignmentSubmission", s.getSubmissionID(), was == null ? null : "Grade=" + was, "Grade=" + v);
        }
        msg(true, Lang.t("Graded ") + n + Lang.t(" submission(s)")); grades.clear(); feedbacks.clear(); return null;
    }
    public String name(String stored) { return FileStore.displayName(stored); }
    public Assignment getA() { return a; } public Assignment getGraded() { return graded; }
    public Part getFile() { return file; } public void setFile(Part p) { file = p; }
    public Map<Integer, String> getGrades() { return grades; } public Map<Integer, String> getFeedbacks() { return feedbacks; }
}
