//-------------------------- MAIN ----------------------------//
//  Filename	:	RosterMB.java
//  Purpose		:	UC12.6 View Class Roster (Faculty: own classes only; Advisor, Admin: all classes).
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
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC12.6 View Class Roster (Faculty: own classes only; Advisor, Admin: all classes). */
@Named("rosterMB")
@ViewScoped
public class RosterMB implements Serializable {
    @EJB private ClazzFacade classes;
    @EJB private EnrollmentFacade enrollments;
    @EJB private AttendanceFacade attendance;
    @EJB private FacultyFacade faculties;
    @Inject private AuthMB auth;
    @Inject private AccessMB access;
    private Clazz cls;

    /** An instructor sees the class that is running now; the staff choose a class. */
    @jakarta.annotation.PostConstruct
    protected void openFirstClass() {
        if (!auth.hasRole("Faculty")) return;
        List<Clazz> mine = getClasses();
        cls = mine.stream().filter(c -> "InProgress".equals(c.getStatus())).findFirst().orElse(mine.isEmpty() ? null : mine.get(0));
    }

    public List<Clazz> getClasses() {
        List<Clazz> l = auth.hasRole("Faculty")
                ? faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> classes.findBy("faculty", f)).orElse(List.of())
                : classes.findAll();
        return access.scope(l, Clazz::getBranch).stream().sorted(Comparator.comparing(Clazz::getClassCode)).toList();
    }
    public List<Enrollment> getRows() {
        if (cls == null || !getClasses().contains(cls)) return List.of();
        return enrollments.findBy("clazz", cls).stream().filter(e -> !"Cancelled".equals(e.getStatus())).sorted(Comparator.comparing(e -> e.getStudent().getStudentCode())).toList();
    }
    private long count(Enrollment e, String st) {
        return attendance.findBy("student", e.getStudent()).stream().filter(a -> a.getSession().getClazz().equals(cls) && st.equals(a.getStatus())).count();
    }
    public long present(Enrollment e) { return count(e, "Present"); }
    public long absent(Enrollment e) { return count(e, "Absent"); }
    public Clazz getCls() { return cls; } public void setCls(Clazz c) { cls = c; }
}
