//-------------------------- MAIN ----------------------------//
//  Filename	:	CalendarMB.java
//  Purpose		:	UC28.5 View Timetable and Calendar (every role).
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

/** UC28.5 View Timetable and Calendar (every role). */
@Named("calendarMB")
@ViewScoped
public class CalendarMB implements Serializable {
    @EJB private CalendarService service;
    @Inject private AuthMB auth;
    private LocalDate from = LocalDate.now(), to = LocalDate.now().plusDays(30);
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    public List<Object[]> getRows() {
        if (from == null || to == null || to.isBefore(from) || from.plusDays(400).isBefore(to)) return List.of();
        return service.events(auth.getUser(), from, to);
    }
    public String show() { if (from == null || to == null || to.isBefore(from)) msg(false, Lang.t("The date range is not valid")); return null; }
    public LocalDate getFrom() { return from; } public void setFrom(LocalDate d) { from = d; }
    public LocalDate getTo() { return to; } public void setTo(LocalDate d) { to = d; }
}
