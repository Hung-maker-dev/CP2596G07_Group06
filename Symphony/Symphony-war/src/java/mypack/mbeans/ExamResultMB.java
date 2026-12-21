//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamResultMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("recheckMB")
@ViewScoped
public class ExamResultMB extends CrudBase<ExamResult> {
    @EJB private ExamResultFacade facade;

    @Override protected AbstractFacade<ExamResult> facade() { return facade; }
    @Override protected ExamResult create() { return new ExamResult(); }
    @Override protected Object idOf(ExamResult t) { return t.getResultID(); }
    @Override protected String idField() { return "resultID"; }
    @Override protected Branch branchOf(ExamResult t) { return t.getApplication().getExam().getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"application.student.user.fullName","application.exam.title","recheckStatus"}; }

    @Override protected java.util.Comparator<ExamResult> order() { return waitingFirst(p -> "Pending".equals(p.getRecheckStatus()), r -> null, ExamResult::getResultID); }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private SubjectLevelFacade levels;
    @Override protected void beforeSave(ExamResult r) {
        ExamResult old = facade.find(r.getResultID());
        if (!"Pending".equals(old.getRecheckStatus())) throw new IllegalArgumentException(Lang.t("Only pending recheck requests can be processed"));
        if (r.getRecheckNote() == null || r.getRecheckNote().isBlank()) throw new IllegalArgumentException(Lang.t("Please enter a reason"));
        Exam ex = r.getApplication().getExam();
        if (r.getScore().compareTo(ex.getExamType().getMaxScore()) > 0) throw new IllegalArgumentException(Lang.t("The score is higher than the maximum score"));
        if ("Rejected".equals(r.getRecheckStatus())) { r.setScore(old.getScore()); return; }
        if (!"Updated".equals(r.getRecheckStatus())) throw new IllegalArgumentException(Lang.t("Please select a decision"));
        r.setOldScore(old.getScore());
        if ("Entrance".equals(ex.getExamType().getTypeName())) {
            SubjectLevel adv = levels.findBy("subject", ex.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null);
            r.setSuggestedLevel(adv != null && r.getScore().compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic");
        }
        if ("Final".equals(ex.getExamType().getTypeName()) && ex.getExamType().getPassMark() != null) r.setIsPassed(r.getScore().compareTo(ex.getExamType().getPassMark()) >= 0);
        r.setEnteredBy(auth.getUser());
    }
}
