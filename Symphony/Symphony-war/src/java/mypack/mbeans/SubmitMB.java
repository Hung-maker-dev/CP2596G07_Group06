//-------------------------- MAIN ----------------------------//
//  Filename	:	SubmitMB.java
//  Purpose		:	UC14.8 Submit Assignment (Student): upload before the due date, see the grade and feedback.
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
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC14.8 Submit Assignment (Student): upload before the due date, see the grade and feedback. */
@Named("submitMB")
@ViewScoped
public class SubmitMB extends LearningBase {
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    private Assignment target;
    private transient Part file;

    public List<Assignment> getList() { return cls == null || !classOk() ? List.of() : assignments.findBy("clazz", cls).stream().sorted(Comparator.comparing(Assignment::getDueDate)).toList(); }
    public AssignmentSubmission mine(Assignment x) { Student s = meStudent(); return s == null ? null : submissions.findBy("assignment", x).stream().filter(y -> y.getStudent().equals(s)).findFirst().orElse(null); }
    public String submit() {
        if (target == null) { msg(false, Lang.t("Please select an assignment to submit")); return null; }
        Assignment x = assignments.find(target.getAssignmentID()); cls = x.getClazz();
        if (!classOk()) { msg(false, Lang.t("You are not in the class of this assignment")); return null; }
        if (LocalDateTime.now().isAfter(x.getDueDate())) { msg(false, Lang.t("The due date has passed")); return null; }
        AssignmentSubmission old = mine(x);
        if (old != null && old.getGrade() != null) { msg(false, Lang.t("This work has been graded and cannot be submitted again")); return null; }
        try {
            String stored = FileStore.save(file);
            if (old == null) { old = new AssignmentSubmission(); old.setAssignment(x); old.setStudent(meStudent()); old.setFileUrl(stored); submissions.create(old); }
            else { String prev = old.getFileUrl(); old.setFileUrl(stored); old.setSubmittedAt(LocalDateTime.now()); submissions.edit(old); FileStore.delete(prev); }
            target = null; msg(true, Lang.t("Assignment submitted"));
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (java.io.IOException e) { msg(false, Lang.t("The file could not be saved, please try again")); }
        return null;
    }
    public String name(String stored) { return FileStore.displayName(stored); }
    public Assignment getTarget() { return target; } public void setTarget(Assignment t) { target = t; }
    public Part getFile() { return file; } public void setFile(Part p) { file = p; }
}
