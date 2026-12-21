//-------------------------- MAIN ----------------------------//
//  Filename	:	PermissionMB.java
//  Purpose		:	UC03.7 Edit Permission Matrix: rights of each role per function group (UC03..UC31).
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
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

/** UC03.7 Edit Permission Matrix: rights of each role per function group (UC03..UC31). */
@Named("permMB")
@ViewScoped
public class PermissionMB implements Serializable {
    @EJB private RolePermissionFacade facade;
    @Inject private AuthMB auth;
    @Inject private mypack.util.AuditService audit;
    private String role = "Advisor";
    private List<RolePermission> rows;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    @jakarta.annotation.PostConstruct public void load() {
        rows = new ArrayList<>();
        for (int i = 3; i <= 31; i++) {
            String code = String.format("UC%02d", i);
            RolePermission p = facade.find(new RolePermission.Pk(role, code));
            if (p == null) { p = new RolePermission(); p.setRole(role); p.setFunctionCode(code); p.setCanView(true); p.setCanCreate(true); p.setCanUpdate(true); p.setCanDelete(true); p.setBranchScoped(false); }   // no saved row = not restricted
            rows.add(p);
        }
    }
    public void roleChanged(jakarta.faces.event.ValueChangeEvent e) { role = (String) e.getNewValue(); load(); }
    public String save() {
        List<String> before = new ArrayList<>(), after = new ArrayList<>();
        for (RolePermission p : rows) {
            RolePermission old = facade.find(new RolePermission.Pk(role, p.getFunctionCode())); String o = rights(old), n = rights(p);
            if (!o.equals(n)) { before.add(p.getFunctionCode() + ": " + o); after.add(p.getFunctionCode() + ": " + n); }
            facade.edit(p);
        }
        if (!after.isEmpty()) audit.log(auth.getUser(), "Update", "RolePermission", null, "Role " + role + " - " + String.join("; ", before), "Role " + role + " - " + String.join("; ", after));
        msg(true, Lang.t("Permission matrix saved for the role ") + role); load(); return null;
    }
    /** Rights as text, for the audit log. A missing row means that nothing is restricted. */
    private static String rights(RolePermission p) {
        if (p == null) return "view,create,update,delete";
        List<String> l = new ArrayList<>();
        if (Boolean.TRUE.equals(p.getCanView())) l.add("view");
        if (Boolean.TRUE.equals(p.getCanCreate())) l.add("create");
        if (Boolean.TRUE.equals(p.getCanUpdate())) l.add("update");
        if (Boolean.TRUE.equals(p.getCanDelete())) l.add("delete");
        if (Boolean.TRUE.equals(p.getBranchScoped())) l.add("own branch");
        return l.isEmpty() ? "none" : String.join(",", l);
    }
    public List<String> getRoles() { return List.of("Student", "Faculty", "Advisor", "Admin"); }
    public List<RolePermission> getRows() { return rows; }
    public String functionName(String code) {
        return switch (code) {
            case "UC03" -> Lang.t("Accounts and permissions");
            case "UC04" -> Lang.t("Student profiles");
            case "UC05" -> "Banner";
            case "UC06" -> Lang.t("Frequently asked questions");
            case "UC07" -> Lang.t("News");
            case "UC08" -> Lang.t("Branches");
            case "UC09" -> Lang.t("Advising");
            case "UC10" -> Lang.t("Settings and backup");
            case "UC11" -> Lang.t("Courses and levels");
            case "UC12" -> Lang.t("Classes");
            case "UC13" -> Lang.t("Enrollment");
            case "UC14" -> Lang.t("Learning activities");
            case "UC15" -> Lang.t("Results and certificates");
            case "UC16" -> Lang.t("Course reports");
            case "UC17" -> Lang.t("Question bank");
            case "UC18" -> Lang.t("Exam types");
            case "UC19" -> Lang.t("Exam papers");
            case "UC20" -> Lang.t("Exams and exam sessions");
            case "UC21" -> Lang.t("Exam registration");
            case "UC22" -> Lang.t("Online exams");
            case "UC23" -> Lang.t("Exam results and placement");
            case "UC24" -> Lang.t("Exam statistics");
            case "UC25" -> Lang.t("Instructor profiles");
            case "UC26" -> Lang.t("Teaching assignments");
            case "UC27" -> Lang.t("Classrooms");
            case "UC28" -> Lang.t("Timetable");
            case "UC29" -> Lang.t("Labs and library");
            case "UC30" -> Lang.t("Tuition and payments");
            case "UC31" -> Lang.t("Summary reports");
            default -> code;
        };
    }
    public String getRole() { return role; } public void setRole(String r) { role = r; }
}
