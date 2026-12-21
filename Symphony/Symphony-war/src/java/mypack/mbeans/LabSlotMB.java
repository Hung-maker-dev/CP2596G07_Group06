//-------------------------- MAIN ----------------------------//
//  Filename	:	LabSlotMB.java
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
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("labSlotMB")
@ViewScoped
public class LabSlotMB extends CrudBase<LabSlot> {
    @EJB private LabSlotFacade facade;
    @EJB private RoomFacade labRoomFacade;
    @EJB private FacultyFacade facultyFacade;

    @Override protected AbstractFacade<LabSlot> facade() { return facade; }
    @Override protected LabSlot create() { return new LabSlot(); }
    @Override protected Object idOf(LabSlot t) { return t.getLabSlotID(); }
    @Override protected String idField() { return "labSlotID"; }
    @Override protected String[] searchFields() { return new String[]{"room.roomName","status"}; }

    @Override public List<?> options(String key) {
        if ("labRoom".equals(key)) return labRoomFacade.findBy("roomType", "Lab");
        if ("faculty".equals(key)) return facultyFacade.findAll();
        return List.of();
    }

    @EJB private SystemParameterFacade params;
    @EJB private mypack.util.ScheduleChecker checker;
    @Override protected void beforeSave(LabSlot l) {
        SystemParameter p = params.find("LabClosingTime");
        java.time.LocalTime closing = java.time.LocalTime.parse(p == null ? "21:00" : p.getParamValue().trim());
        if (!"Lab".equals(l.getRoom().getRoomType())) throw new IllegalArgumentException(Lang.t("The selected room is not a lab room"));
        if (!l.getEndTime().isAfter(l.getStartTime())) throw new IllegalArgumentException(Lang.t("The end time must be after the start time"));
        if (l.getEndTime().isAfter(closing)) throw new IllegalArgumentException(Lang.t("The end time cannot be later than the lab closing time (") + closing + ")");
        if (l.getLabSlotID() == null && l.getSlotDate().isBefore(java.time.LocalDate.now())) throw new IllegalArgumentException(Lang.t("The date cannot be in the past"));
        if (l.getSeats() > l.getRoom().getCapacity()) throw new IllegalArgumentException(Lang.t("The number of seats is larger than the lab capacity (") + l.getRoom().getCapacity() + ")");
        for (LabSlot o : facade.findBy("slotDate", l.getSlotDate())) {
            if (java.util.Objects.equals(o.getLabSlotID(), l.getLabSlotID()) || !(o.getStartTime().isBefore(l.getEndTime()) && l.getStartTime().isBefore(o.getEndTime()))) continue;
            if (o.getRoom().equals(l.getRoom())) throw new IllegalArgumentException(Lang.t("The lab already has a slot at this time"));
            if (l.getSupervisor() != null && l.getSupervisor().equals(o.getSupervisor())) throw new IllegalArgumentException(Lang.t("The instructor already supervises another lab slot at this time"));
        }
        java.util.List<String> cf = checker.conflicts(null, null, l.getSlotDate(), l.getStartTime(), l.getEndTime(), l.getSupervisor(), l.getRoom());
        if (!cf.isEmpty()) throw new IllegalArgumentException(Lang.t("Schedule conflict: ") + String.join("; ", cf));
    }
}
