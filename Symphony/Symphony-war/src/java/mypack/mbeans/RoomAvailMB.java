//-------------------------- MAIN ----------------------------//
//  Filename	:	RoomAvailMB.java
//  Purpose		:	UC27.4 View Room Availability (Faculty, Advisor, Admin).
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

/** UC27.4 View Room Availability (Faculty, Advisor, Admin). */
@Named("roomFreeMB")
@ViewScoped
public class RoomAvailMB implements Serializable {
    @EJB private BranchFacade branches;
    @EJB private RoomFacade rooms;
    @EJB private ScheduleChecker checker;
    private Branch branch;
    private LocalDate date = LocalDate.now();
    private LocalTime start, end;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    public List<Branch> getBranches() { return branches.findBy("status", "Active"); }
    public List<Room> getFree() {
        if (branch == null || date == null || start == null || end == null || !end.isAfter(start)) return List.of();
        return rooms.findBy("branch", branch).stream().filter(r -> "Active".equals(r.getStatus()) && checker.conflicts(null, null, date, start, end, null, r).isEmpty()).toList();
    }
    public String search() { if (branch == null || start == null || end == null || !end.isAfter(start)) msg(false, Lang.t("Please select a branch and a valid time range (the end time must be after the start time)")); return null; }
    public Branch getBranch() { return branch; } public void setBranch(Branch b) { branch = b; }
    public LocalDate getDate() { return date; } public void setDate(LocalDate d) { date = d; }
    public LocalTime getStart() { return start; } public void setStart(LocalTime t) { start = t; }
    public LocalTime getEnd() { return end; } public void setEnd(LocalTime t) { end = t; }
}
