//-------------------------- MAIN ----------------------------//
//  Filename	:	CounselingBookMB.java
//  Purpose		:	UC09.6 Book Counseling Appointment: forose, reschedule (cancel + forose again) or cancel a slot.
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
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC09.6 Book Counseling Appointment: forose, reschedule (cancel + forose again) or cancel a slot. */
@Named("bookMB")
@ViewScoped
public class CounselingBookMB implements Serializable {
    @EJB private CounselingAppointmentFacade slots;
    @EJB private StudentFacade students;
    @Inject private AuthMB auth;

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<CounselingAppointment> getOpen() {
        return slots.findBy("status", "Open").stream().filter(s -> s.getStartTime().isAfter(LocalDateTime.now())).sorted(Comparator.comparing(CounselingAppointment::getStartTime)).toList();
    }
    public List<CounselingAppointment> getMine() {
        Student s = me(); if (s == null) return List.of();
        return slots.findBy("student", s).stream().sorted(Comparator.comparing(CounselingAppointment::getStartTime)).toList();
    }
    public String book(CounselingAppointment a) {
        CounselingAppointment c = slots.find(a.getAppointmentID()); Student s = me();
        if (s == null) { msg(false, Lang.t("Student profile not found")); return null; }
        if (!"Open".equals(c.getStatus()) || c.getStudent() != null) { msg(false, Lang.t("Someone has already booked this time slot")); return null; }
        c.setStudent(s); c.setStatus("Booked"); slots.edit(c); msg(true, Lang.t("Advising session booked")); return null;
    }
    public String cancel(CounselingAppointment a) {
        CounselingAppointment c = slots.find(a.getAppointmentID());
        if (c.getStudent() == null || !c.getStudent().equals(me()) || !"Booked".equals(c.getStatus())) { msg(false, Lang.t("This appointment cannot be cancelled")); return null; }
        if (!c.getStartTime().isAfter(LocalDateTime.now().plusHours(2))) { msg(false, Lang.t("You can only cancel at least 2 hours before the appointment")); return null; }
        c.setStudent(null); c.setStatus("Open"); slots.edit(c); msg(true, Lang.t("Appointment cancelled")); return null;
    }
}
