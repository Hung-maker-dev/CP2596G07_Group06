//-------------------------- MAIN ----------------------------//
//  Filename	:	AccessService.java
//  Purpose		:	UC03.7 Rights of a role (view, create, update, delete) and the branch scope, as saved in the permission matrix.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.Map;
import mypack.ebeans.AppUser;
import mypack.ebeans.Branch;
import mypack.ebeans.RolePermission;
import mypack.sbeans.RolePermissionFacade;

/** UC03.7 Rights of a role per function group. The Admin has every right; a group without a saved row is not restricted. */
@Stateless
public class AccessService {
    @EJB private RolePermissionFacade perms;

    /** Page (without .xhtml) or servlet path -> function group of the matrix. */
    private static final Map<String, String> FUNCTION = Map.ofEntries(
            Map.entry("admin/content", "UC05"),
            Map.entry("admin/branches", "UC08"),
            Map.entry("admin/subjects", "UC11"),
            Map.entry("admin/levels", "UC11"),
            Map.entry("admin/backup", "UC10"),
            Map.entry("faculty/exam-monitor", "UC22"),
            Map.entry("advisor/exam-monitor", "UC22"),
            Map.entry("faculty/exam-review", "UC22"),
            Map.entry("staff/exam-day", "UC20"),
            Map.entry("faculty/invigilation", "UC20"),
            Map.entry("faculty/paper-edit", "UC19"),
            Map.entry("admin/paper-edit", "UC19"),
            Map.entry("student/exam-paper", "UC19"),
            Map.entry("faculty/question-stats", "UC24"),
            Map.entry("admin/question-stats", "UC24"),
            Map.entry("staff/exam-report-export", "UC24"),
            Map.entry("admin/labs", "UC29"),
            Map.entry("admin/lab-slots", "UC29"),
            Map.entry("admin/lab-stats", "UC29"),
            Map.entry("faculty/lab-stats", "UC29"),
            Map.entry("student/labs", "UC29"),
            Map.entry("faculty/lab-supervise", "UC29"),
            Map.entry("admin/library-use", "UC29"),
            Map.entry("student/library", "UC29"),
            Map.entry("admin/analytics", "UC31"),
            Map.entry("admin/analytics-export", "UC31"),
            Map.entry("admin/faculty", "UC25"),
            Map.entry("admin/assign", "UC26"),
            Map.entry("admin/timetable", "UC28"),
            Map.entry("faculty/teaching", "UC26"),
            Map.entry("staff/faculty-view", "UC25"),
            Map.entry("staff/rooms-free", "UC27"),
            Map.entry("faculty/rooms-free", "UC27"),
            Map.entry("student/my-classes", "UC26"),
            Map.entry("faculty/final", "UC15"),
            Map.entry("student/final", "UC15"),
            Map.entry("student/evaluation", "UC15"),
            Map.entry("faculty/evaluations", "UC15"),
            Map.entry("admin/evaluations", "UC15"),
            Map.entry("admin/certificates", "UC15"),
            Map.entry("student/certificates", "UC15"),
            Map.entry("student/certificate", "UC15"),
            Map.entry("staff/course-reports", "UC16"),
            Map.entry("faculty/course-reports", "UC16"),
            Map.entry("admin/course-reports", "UC16"),
            Map.entry("admin/course-report-export", "UC16"),
            Map.entry("faculty/attendance", "UC14"),
            Map.entry("student/attendance", "UC14"),
            Map.entry("faculty/progress", "UC14"),
            Map.entry("admin/progress", "UC14"),
            Map.entry("faculty/materials", "UC14"),
            Map.entry("student/materials", "UC14"),
            Map.entry("faculty/assignments", "UC14"),
            Map.entry("student/assignments", "UC14"),
            Map.entry("faculty/results", "UC23"),
            Map.entry("advisor/results", "UC23"),
            Map.entry("advisor/rechecks", "UC23"),
            Map.entry("staff/exam-stats", "UC24"),
            Map.entry("faculty/exam-stats", "UC24"),
            Map.entry("faculty/papers", "UC19"),
            Map.entry("admin/papers", "UC19"),
            Map.entry("advisor/papers", "UC19"),
            Map.entry("staff/exams", "UC20"),
            Map.entry("staff/exam-sessions", "UC20"),
            Map.entry("advisor/applications", "UC21"),
            Map.entry("student/exam-apply", "UC21"),
            Map.entry("student/hall-ticket", "UC21"),
            Map.entry("admin/questions", "UC17"),
            Map.entry("faculty/questions", "UC17"),
            Map.entry("student/exam", "UC22"),
            Map.entry("student/payments", "UC30"),
            Map.entry("student/receipt", "UC30"),
            Map.entry("advisor/payments", "UC30"),
            Map.entry("advisor/receipt", "UC30"),
            Map.entry("advisor/recon", "UC30"),
            Map.entry("advisor/overdue", "UC30"),
            Map.entry("staff/revenue", "UC30"),
            Map.entry("admin/enrollments", "UC13"),
            Map.entry("advisor/enrollments", "UC13"),
            Map.entry("student/enroll", "UC13"),
            Map.entry("staff/roster", "UC12"),
            Map.entry("faculty/roster", "UC12"),
            Map.entry("advisor/classes", "UC12"),
            Map.entry("admin/classes", "UC12"),
            Map.entry("admin/rooms", "UC27"),
            Map.entry("admin/examtypes", "UC18"),
            Map.entry("admin/library", "UC29"),
            Map.entry("admin/params", "UC10"),
            Map.entry("admin/student-stats", "UC04"),
            Map.entry("staff/students", "UC04"),
            Map.entry("staff/students-export", "UC04"),
            Map.entry("staff/student-new", "UC04"),
            Map.entry("staff/inquiry-stats", "UC09"),
            Map.entry("advisor/inquiries", "UC09"),
            Map.entry("advisor/slots", "UC09"),
            Map.entry("student/counseling", "UC09"),
            Map.entry("student/id-card", "UC04"),
            Map.entry("calendar", "UC28"));

    /** Function group of a page such as "/staff/exams.xhtml"; null when the page is not in the matrix. */
    public static String functionOf(String path) { return path == null || path.length() < 2 ? null : FUNCTION.get(path.substring(1).replace(".xhtml", "")); }

    private RolePermission row(AppUser user, String code) {
        return user == null || code == null || "Admin".equals(user.getRole()) ? null : perms.find(new RolePermission.Pk(user.getRole(), code));
    }

    /** right: View, Create, Update, Delete, or Save (create or update; the bean checks which one). */
    public boolean allowed(AppUser user, String code, String right) {
        RolePermission p = row(user, code);
        if (p == null) return true;
        return switch (right) {
            case "View" -> Boolean.TRUE.equals(p.getCanView());
            case "Create" -> Boolean.TRUE.equals(p.getCanCreate());
            case "Update" -> Boolean.TRUE.equals(p.getCanUpdate());
            case "Delete" -> Boolean.TRUE.equals(p.getCanDelete());
            case "Save" -> Boolean.TRUE.equals(p.getCanCreate()) || Boolean.TRUE.equals(p.getCanUpdate());
            default -> false;
        };
    }

    public boolean branchScoped(AppUser user, String code) { RolePermission p = row(user, code); return p != null && Boolean.TRUE.equals(p.getBranchScoped()); }

    /** A record without a branch belongs to nobody yet, so every branch can see it. */
    public boolean inScope(AppUser user, String code, Branch branch) {
        return branch == null || !branchScoped(user, code) || branch.equals(user.getBranch());
    }
}
