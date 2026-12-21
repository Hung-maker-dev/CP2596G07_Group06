//-------------------------- MAIN ----------------------------//
//  Filename	:	CourseReportMB.java
//  Purpose		:	UC16.1-16.4 Course reports by role: Advisor (enrollment), Faculty (own classes: attendance, final), Admin (all, plus evaluations and export).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC16.1-16.4 Course reports by role: Advisor (enrollment), Faculty (own classes: attendance, final), Admin (all, plus evaluations and export). */
@Named("courseReportMB")
@ViewScoped
public class CourseReportMB implements java.io.Serializable {
    @EJB private CourseReportService service;
    @EJB private FacultyFacade faculties;
    @Inject private AuthMB auth;
    @Inject private AccessMB access;
    private String type = "enroll";

    public List<SelectItem> getTypes() {
        List<SelectItem> l = new ArrayList<>();
        if (auth.hasRole("Admin", "Advisor")) l.add(new SelectItem("enroll", Lang.t("Enrollment statistics")));
        if (auth.hasRole("Admin", "Faculty")) { l.add(new SelectItem("att", Lang.t("Attendance statistics"))); l.add(new SelectItem("final", Lang.t("Completion and final scores"))); }
        if (auth.hasRole("Admin")) l.add(new SelectItem("eval", Lang.t("Instructor evaluations")));
        return l;
    }
    public List<String[]> getRows() {
        if (getTypes().stream().noneMatch(s -> s.getValue().equals(type))) return List.of();
        Faculty only = auth.hasRole("Faculty") ? faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null) : null;
        if (auth.hasRole("Faculty") && only == null) return List.of();
        return service.report(type, only, access::inScope);
    }
    public String show() { return null; }
    public String getType() { return type; } public void setType(String t) { type = t; }
    /** Charts of the chosen report, from the same rows as its table. */
    public List<Chart> getCharts() {
        List<String[]> rows = getRows();
        if (rows.size() < 2) return List.of();
        String[] h = rows.get(0);
        return switch (type) {
            case "enroll" -> {
                Chart c = new Chart(Lang.t("Students by class"), h[5], h[4], h[6]);
                rows.stream().skip(1).forEach(r -> c.add(r[0] + " - " + r[1], Chart.number(r[5]), Chart.number(r[4]), Chart.number(r[6]))); yield List.of(c);
            }
            case "att" -> List.of(Chart.of(h[3], rows, 0, 3).scale("%", 100).known());
            case "final" -> List.of(Chart.of(h[3], rows, 0, 3).scale("", 100).known(), Chart.of(h[4], rows, 0, 4).scale("%", 100).known(), Chart.of(h[5], rows, 0, 5).scale("%", 100).known());
            default -> List.of(Chart.of(h[2] + " (1-5)", rows, 0, 2).scale("", 5), Chart.of(h[3] + " (1-5)", rows, 0, 3).scale("", 5), Chart.of(h[4] + " (1-5)", rows, 0, 4).scale("", 5));
        };
    }
}
