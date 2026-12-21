//-------------------------- MAIN ----------------------------//
//  Filename	:	AssignMB.java
//  Purpose		:	UC26.1 Assign Faculty to Class and UC26.3 Assign Class Students to Room (Admin), with the schedule conflict check (UC26.2).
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
import java.io.Serializable;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC26.1 Assign Faculty to Class and UC26.3 Assign Class Students to Room (Admin), with the schedule conflict check (UC26.2). */
@Named("assignMB")
@ViewScoped
public class AssignMB implements Serializable {
    @EJB private ClazzFacade classes;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @EJB private RoomFacade rooms;
    @EJB private EnrollmentFacade enrollments;
    @EJB private ClassSessionFacade sessions;
    @EJB private ScheduleChecker checker;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Clazz cls;
    private Faculty faculty;
    private Room room;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Clazz> getClasses() { return classes.findAll().stream().filter(c -> !"Finished".equals(c.getStatus())).sorted(Comparator.comparing(Clazz::getClassCode)).toList(); }
    public void classChanged(jakarta.faces.event.ValueChangeEvent e) { cls = (Clazz) e.getNewValue(); faculty = cls == null ? null : cls.getFaculty(); room = cls == null ? null : cls.getRoom(); }
    public long getEnrolled() { return cls == null ? 0 : enrollments.findBy("clazz", cls).stream().filter(e -> "Reserved".equals(e.getStatus()) || "Enrolled".equals(e.getStatus())).count(); }
    public List<Faculty> getFaculties() {
        if (cls == null) return List.of();
        Set<Integer> ids = teach.findBy("subjectID", cls.getSubject().getSubjectID()).stream().map(FacultySubject::getFacultyID).collect(Collectors.toSet());
        return faculties.findAll().stream().filter(f -> ids.contains(f.getFacultyID()) && "Active".equals(f.getTeachingStatus())).toList();
    }
    public List<Room> getRooms() {
        if (cls == null) return List.of();
        long n = Math.max(getEnrolled(), cls.getCapacity());
        return rooms.findBy("branch", cls.getBranch()).stream().filter(r -> "Active".equals(r.getStatus()) && !"ExamHall".equals(r.getRoomType()) && r.getCapacity() >= n).toList();
    }
    public String save() {
        if (cls == null || faculty == null || room == null) { msg(false, Lang.t("Please select a class, an instructor, and a classroom")); return null; }
        if (!getFaculties().contains(faculty)) { msg(false, Lang.t("The instructor does not teach this course or is no longer active")); return null; }
        if (!getRooms().contains(room)) { msg(false, Lang.t("The room is not in the class's branch or is too small for the class size of ") + Math.max(getEnrolled(), cls.getCapacity())); return null; }
        List<String> cf = checker.classConflicts(cls, faculty, room);
        if (!cf.isEmpty()) { cf.forEach(m -> msg(false, m)); return null; }
        Clazz c = classes.find(cls.getClassID()); c.setFaculty(faculty); c.setRoom(room); classes.edit(c);
        for (ClassSession s : sessions.findBy("clazz", c)) if ("Planned".equals(s.getStatus()) && !s.getSessionDate().isBefore(LocalDate.now())) { s.setFaculty(faculty); s.setRoom(room); sessions.edit(s); }
        audit.log(auth.getUser(), "Assign", "Class", c.getClassID(), faculty.getUser().getFullName() + " / " + room.getRoomName());
        msg(true, Lang.t("Instructor and room assigned to class ") + c.getClassCode()); return null;
    }
    public Clazz getCls() { return cls; } public void setCls(Clazz c) { cls = c; }
    public Faculty getFaculty() { return faculty; } public void setFaculty(Faculty f) { faculty = f; }
    public Room getRoom() { return room; } public void setRoom(Room r) { room = r; }
}
