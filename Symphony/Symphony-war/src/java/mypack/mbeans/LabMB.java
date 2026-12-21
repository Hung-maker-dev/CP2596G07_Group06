//-------------------------- MAIN ----------------------------//
//  Filename	:	LabMB.java
//  Purpose		:	UC29.1-29.3 Create, Update, Delete Lab (Admin): rooms of type Lab.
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
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC29.1-29.3 Create, Update, Delete Lab (Admin): rooms of type Lab. */
@Named("labMB")
@ViewScoped
public class LabMB extends CrudBase<Room> {
    @EJB private RoomFacade facade;
    @EJB private BranchFacade branches;
    @Override protected mypack.sbeans.AbstractFacade<Room> facade() { return facade; }
    @Override protected Room create() { Room r = new Room(); r.setRoomType("Lab"); return r; }
    @Override protected Object idOf(Room t) { return t.getRoomID(); }
    @Override protected String idField() { return "roomID"; }
    @Override protected String[] searchFields() { return new String[]{"roomName"}; }
    @Override public String reload() { super.reload(); list = list.stream().filter(r -> "Lab".equals(r.getRoomType())).toList(); return null; }
    @Override protected void beforeSave(Room r) {
        r.setRoomType("Lab");
        if (facade.findBy("branch", r.getBranch()).stream().anyMatch(o -> o.getRoomName().equalsIgnoreCase(r.getRoomName().trim()) && !o.getRoomID().equals(r.getRoomID()))) throw new IllegalArgumentException(Lang.t("This lab name already exists in the branch"));
        r.setRoomName(r.getRoomName().trim());
    }
    @Override public List<?> options(String key) { return branches.findBy("status", "Active"); }
}
