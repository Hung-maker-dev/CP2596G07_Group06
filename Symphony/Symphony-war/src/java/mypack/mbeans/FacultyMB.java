//-------------------------- MAIN ----------------------------//
//  Filename	:	FacultyMB.java
//  Purpose		:	Class hỗ trợ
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
import java.util.ArrayList;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("facultyMB")
@ViewScoped
public class FacultyMB extends CrudBase<Faculty> {
    @EJB private FacultyFacade facade;
    @EJB private AppUserFacade facultyUserFacade;
    @EJB private SubjectFacade subjectAllFacade;

    @Override protected AbstractFacade<Faculty> facade() { return facade; }
    @Override protected Faculty create() { return new Faculty(); }
    @Override protected Object idOf(Faculty t) { return t.getFacultyID(); }
    @Override protected String idField() { return "facultyID"; }
    @Override protected String[] searchFields() { return new String[]{"user.fullName","expertise"}; }

    @Override public List<?> options(String key) {
        if ("facultyUser".equals(key)) return facultyUserFacade.findBy("role", "Faculty");
        if ("subjectAll".equals(key)) return subjectAllFacade.findAll();
        return List.of();
    }

    @EJB private FacultySubjectFacade teachFacade;
    @EJB private SubjectFacade subjectFacade;
    @EJB private ClazzFacade classFacade;
    private List<Subject> teach = new ArrayList<>();
    public List<Subject> getTeach() { return teach; } public void setTeach(List<Subject> t) { teach = t; }
    @Override protected void beforeSave(Faculty f) {
        if (f.getUser() == null || !"Faculty".equals(f.getUser().getRole())) throw new IllegalArgumentException(Lang.t("The account must have the Faculty role"));
        if (facade.findBy("user", f.getUser()).stream().anyMatch(o -> !o.getFacultyID().equals(f.getFacultyID()))) throw new IllegalArgumentException(Lang.t("This account already has an instructor profile"));
        if (teach == null || teach.isEmpty()) throw new IllegalArgumentException(Lang.t("Select at least one course the instructor can teach"));
        if (f.getFacultyID() != null) for (Clazz c : classFacade.findBy("faculty", f)) if (!"Finished".equals(c.getStatus()) && !teach.contains(c.getSubject())) throw new IllegalArgumentException(Lang.t("Assigned to class ") + c.getClassCode() + Lang.t(" , so this course cannot be removed: ") + c.getSubject().getSubjectName());
    }
    @Override protected void afterSave(Faculty f) {
        teachFacade.findBy("facultyID", f.getFacultyID()).forEach(teachFacade::remove);
        for (Subject s : teach) { FacultySubject fs = new FacultySubject(); fs.setFacultyID(f.getFacultyID()); fs.setSubjectID(s.getSubjectID()); teachFacade.create(fs); }
        teach = new ArrayList<>();
    }
    @Override public String edit(Faculty t) {
        super.edit(t); teach = teachFacade.findBy("facultyID", t.getFacultyID()).stream().map(fs -> subjectFacade.find(fs.getSubjectID())).collect(java.util.stream.Collectors.toList()); return null;
    }
    @Override public String reset() { teach = new ArrayList<>(); return super.reset(); }
}
