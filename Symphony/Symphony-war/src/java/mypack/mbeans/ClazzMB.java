//-------------------------- MAIN ----------------------------//
//  Filename	:	ClazzMB.java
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

@Named("classMB")
@ViewScoped
public class ClazzMB extends CrudBase<Clazz> {
    @EJB private ClazzFacade facade;
    @EJB private SubjectFacade subjectFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private FacultyFacade facultyFacade;
    @EJB private RoomFacade roomFacade;

    @Override protected AbstractFacade<Clazz> facade() { return facade; }
    @Override protected Clazz create() { return new Clazz(); }
    @Override protected Object idOf(Clazz t) { return t.getClassID(); }
    @Override protected String idField() { return "classID"; }
    @Override protected Branch branchOf(Clazz t) { return t.getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"classCode","subject.subjectName"}; }
    @Override protected String[] uniqueField() { return new String[]{"classCode", Lang.t("Class code")}; }
    @Override protected Object uniqueValue(Clazz t) { return t.getClassCode(); }
    @Override public List<?> options(String key) {
        if ("subject".equals(key)) return subjectFacade.findAll();
        if ("branch".equals(key)) return branchFacade.findAll();
        if ("faculty".equals(key)) return facultyFacade.findAll();
        if ("room".equals(key)) return roomFacade.findAll();
        return List.of();
    }

    @EJB private mypack.util.ScheduleChecker scheduleChecker;
    @EJB private ExamClassFacade examClassFacade;
    @EJB private ExamFacade examFacade;
    @EJB private FacultySubjectFacade facultySubjectFacade;
    private static final List<String> FLOW = List.of("Draft", "Open", "Closed", "InProgress", "Finished");
    @Override protected void beforeSave(Clazz c) {
        if (!c.getEndDate().isAfter(c.getStartDate())) throw new IllegalArgumentException(Lang.t("The end date must be after the start date"));
        Integer id = c.getClassID();
        if (id == null) {
            if (c.getStartDate().isBefore(java.time.LocalDate.now())) throw new IllegalArgumentException(Lang.t("The start date cannot be in the past"));
            if ("Archived".equals(c.getSubject().getStatus())) throw new IllegalArgumentException(Lang.t("This course is archived, so new classes cannot be created"));
        } else {
            Clazz old = facade.find(id);
            if (FLOW.indexOf(c.getStatus()) < FLOW.indexOf(old.getStatus())) throw new IllegalArgumentException(Lang.t("The status cannot go back to ") + c.getStatus());
            if ("Finished".equals(old.getStatus())) throw new IllegalArgumentException(Lang.t("The class has finished and cannot be edited"));
        }
        if (c.getFaculty() != null && facultySubjectFacade.find(new FacultySubject.Pk(c.getFaculty().getFacultyID(), c.getSubject().getSubjectID())) == null)
            throw new IllegalArgumentException(Lang.t("This instructor is not assigned to teach this course"));
        if (c.getRoom() != null && c.getRoom().getCapacity() < c.getCapacity()) throw new IllegalArgumentException(Lang.t("The class capacity is larger than the classroom capacity"));
        if (id != null) { java.util.List<String> cf = scheduleChecker.classConflicts(c, c.getFaculty(), c.getRoom()); if (!cf.isEmpty()) throw new IllegalArgumentException(Lang.t("Schedule conflict: ") + String.join("; ", cf)); }
        if ("Open".equals(c.getStatus()) && (id == null || examClassFacade.findBy("classID", id).stream().noneMatch(e -> "Entrance".equals(examFacade.find(e.getExamID()).getExamType().getTypeName()))))
            throw new IllegalArgumentException(Lang.t("A class can only open for registration after it is linked to an entrance exam"));
    }
}
