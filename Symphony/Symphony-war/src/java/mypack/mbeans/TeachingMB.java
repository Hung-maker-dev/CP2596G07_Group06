//-------------------------- MAIN ----------------------------//
//  Filename	:	TeachingMB.java
//  Purpose		:	UC25.4 View Faculty Profile, UC25.5 View Teaching History, UC26.4 View Teaching Assignments, UC26.5 View Assigned Class and Room.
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
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC25.4 View Faculty Profile, UC25.5 View Teaching History, UC26.4 View Teaching Assignments, UC26.5 View Assigned Class and Room. */
@Named("teachingMB")
@ViewScoped
public class TeachingMB extends LearningBase {
    @Inject private AccessMB access;
    @EJB private ClassSessionFacade sessions;
    @EJB private FacultySubjectFacade teach;
    @EJB private SubjectFacade subjects;
    private Faculty selected;

    public List<Faculty> getFaculties() { return access.scope(faculties.findAll(), f -> f.getUser().getBranch()).stream().sorted(Comparator.comparing(f -> f.getUser().getFullName())).toList(); }
    public Faculty getFaculty() { return auth.hasRole("Faculty") ? meFaculty() : selected != null && access.inScope(selected.getUser().getBranch()) ? selected : null; }
    public String getSubjectNames() { Faculty f = getFaculty(); return f == null ? "" : teach.findBy("facultyID", f.getFacultyID()).stream().map(x -> subjects.find(x.getSubjectID()).getSubjectName()).collect(Collectors.joining(", ")); }
    /** Row: class, sessions done, sessions total, enrolled students. */
    public List<Object[]> getHistory() {
        Faculty f = getFaculty(); if (f == null) return List.of();
        return classes.findBy("faculty", f).stream().sorted(Comparator.comparing(Clazz::getStartDate).reversed()).map(c -> {
            List<ClassSession> l = sessions.findBy("clazz", c);
            return new Object[]{c, l.stream().filter(s -> "Done".equals(s.getStatus())).count(), l.size(), enrollments.findBy("clazz", c).stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).count()};
        }).toList();
    }
    public List<ClassSession> getUpcoming() {
        Faculty f = getFaculty(); if (f == null) return List.of();
        return sessions.findBy("faculty", f).stream().filter(s -> !"Cancelled".equals(s.getStatus()) && !s.getSessionDate().isBefore(LocalDate.now())).sorted(Comparator.comparing(ClassSession::getSessionDate)).limit(15).toList();
    }
    /** Student: enrolled classes with faculty, room and next session. */
    public List<Object[]> getMine() {
        Student s = meStudent(); if (s == null) return List.of();
        return enrollments.findBy("student", s).stream().filter(e -> "Enrolled".equals(e.getStatus())).map(e -> new Object[]{e.getClazz(),
                sessions.findBy("clazz", e.getClazz()).stream().filter(x -> !"Cancelled".equals(x.getStatus()) && !x.getSessionDate().isBefore(LocalDate.now())).min(Comparator.comparing(ClassSession::getSessionDate)).orElse(null)}).toList();
    }
    public Faculty getSelected() { return selected; } public void setSelected(Faculty f) { selected = f; }
}
