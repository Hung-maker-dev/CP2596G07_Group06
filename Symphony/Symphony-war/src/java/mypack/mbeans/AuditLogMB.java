//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditLogMB.java
//  Purpose		:	UC03.8 View Audit Logs (read only).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.ebeans.AppUser;
import java.util.List;
import java.time.LocalDate;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import mypack.ebeans.AuditLog;
import mypack.sbeans.*;
import jakarta.ejb.EJB;

/** UC03.8 View Audit Logs (read only). */
@Named("auditMB")
@ViewScoped
public class AuditLogMB extends CrudBase<AuditLog> {
    @EJB private AuditLogFacade facade;
    @Override protected AbstractFacade<AuditLog> facade() { return facade; }
    @Override protected AuditLog create() { return new AuditLog(); }
    @Override protected Object idOf(AuditLog t) { return t.getLogID(); }
    @Override protected String idField() { return "logID"; }
    @Override protected String[] searchFields() { return new String[]{"action", "entityName", "user.fullName", "newValue"}; }
    private LocalDate from, to;
    private Integer userId;
    private String action;

    /** Filter by date range, user, action and keyword; the newest 500 entries are shown. */
    @Override public String reload() {
        if (from != null && to != null && from.isAfter(to)) { msg(false, Lang.t("The start date must not be after the end date.")); return null; }
        list = facade.filter(from, to, userId, action, keyword, 500);
        return null;
    }
    /** The audit log is read-only. */
    @Override public String save() { return null; }
    @Override public String delete(AuditLog t) { return null; }

    public List<String> getActions() { return facade.actions(); }
    public List<AppUser> getActors() { return facade.actors(); }
    public LocalDate getFrom() { return from; } public void setFrom(LocalDate v) { from = v; }
    public LocalDate getTo() { return to; } public void setTo(LocalDate v) { to = v; }
    public Integer getUserId() { return userId; } public void setUserId(Integer v) { userId = v; }
    public String getAction() { return action; } public void setAction(String v) { action = v; }
}
