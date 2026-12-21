//-------------------------- MAIN ----------------------------//
//  Filename	:	LearningBase.java
//  Purpose		:	Shared helpers of the learning-activity pages: the classes of the logged-in faculty member or student.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.annotation.PostConstruct;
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

/** Shared helpers of the learning-activity pages: the classes of the logged-in faculty member or student. */
public abstract class LearningBase implements Serializable {
    @EJB protected ClazzFacade classes;
    @EJB protected FacultyFacade faculties;
    @EJB protected StudentFacade students;
    @EJB protected EnrollmentFacade enrollments;
    @Inject protected AuthMB auth;
    protected Clazz cls;

    /** The page opens with the running class of the user (else the first one), so its data is visible at once. */
    @PostConstruct
    protected void openFirstClass() {
        if (!auth.hasRole("Faculty") && !auth.hasRole("Student")) return;
        List<Clazz> mine = getMyClasses();
        cls = mine.stream().filter(c -> "InProgress".equals(c.getStatus())).findFirst().orElse(mine.isEmpty() ? null : mine.get(0));
    }

    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    protected Faculty meFaculty() { return faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    protected Student meStudent() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }

    public List<Clazz> getMyClasses() {
        if (auth.hasRole("Faculty")) { Faculty f = meFaculty(); return f == null ? List.of() : classes.findBy("faculty", f).stream().filter(c -> !"Draft".equals(c.getStatus())).toList(); }
        Student s = meStudent(); if (s == null) return List.of();
        return enrollments.findBy("student", s).stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).map(Enrollment::getClazz).toList();
    }
    /** The selected class must belong to the current user (never trust the posted value). */
    protected boolean classOk() { return cls != null && getMyClasses().contains(cls); }
    public Clazz getCls() { return cls; } public void setCls(Clazz c) { cls = c; }
    public String getAccept() { return FileStore.ACCEPT; }
}
