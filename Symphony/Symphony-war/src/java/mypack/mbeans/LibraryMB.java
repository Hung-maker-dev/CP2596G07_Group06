//-------------------------- MAIN ----------------------------//
//  Filename	:	LibraryMB.java
//  Purpose		:	UC29.13 Log Library Visit (Admin) and UC29.14 Search Library Catalogue (Student, Admin). Books are read in the library only.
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

/** UC29.13 Log Library Visit (Admin) and UC29.14 Search Library Catalogue (Student, Admin). Books are read in the library only. */
@Named("libraryUseMB")
@ViewScoped
public class LibraryMB implements Serializable {
    @EJB private LibraryResourceFacade resources;
    @EJB private LibraryVisitFacade visits;
    @EJB private StudentFacade students;
    @EJB private BranchFacade branches;
    @Inject private AuthMB auth;
    private String keyword, code;
    private Branch branch;
    protected void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<LibraryResource> getResults() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return resources.findBy("status", "Active").stream().filter(r -> k.isEmpty() || r.getTitle().toLowerCase().contains(k) || (r.getAuthor() != null && r.getAuthor().toLowerCase().contains(k)) || (r.getCategory() != null && r.getCategory().toLowerCase().contains(k)))
                .filter(r -> branch == null || branch.equals(r.getBranch())).sorted(Comparator.comparing(LibraryResource::getTitle)).limit(100).toList();
    }
    public String search() { return null; }
    public String log() {
        if (branch == null) branch = auth.getUser().getBranch();
        if (branch == null) { msg(false, Lang.t("Please select a branch")); return null; }
        if (code == null || !code.trim().matches("^[A-Za-z0-9]{3,20}$")) { msg(false, Lang.t("The student ID (QR) is not valid")); return null; }
        Student s = students.findBy("studentCode", code.trim().toUpperCase()).stream().findFirst().orElse(null);
        if (s == null || !"Active".equals(s.getStatus())) { msg(false, Lang.t("No active student found")); return null; }
        if (visits.findBy("student", s).stream().anyMatch(v -> v.getVisitTime() != null && v.getVisitTime().isAfter(LocalDateTime.now().minusMinutes(5)))) { msg(false, Lang.t("A visit by this student was just recorded")); return null; }
        LibraryVisit v = new LibraryVisit(); v.setStudent(s); v.setBranch(branch); v.setLoggedBy(auth.getUser()); visits.create(v);
        code = null; msg(true, Lang.t("Visit recorded for ") + s.getUser().getFullName()); return null;
    }
    public List<LibraryVisit> getToday() { return visits.findAll().stream().filter(v -> v.getVisitTime() != null && v.getVisitTime().toLocalDate().equals(LocalDate.now())).sorted(Comparator.comparing(LibraryVisit::getVisitID).reversed()).limit(30).toList(); }
    public List<Branch> getBranches() { return branches.findBy("status", "Active"); }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
    public String getCode() { return code; } public void setCode(String c) { code = c; }
    public Branch getBranch() { return branch; } public void setBranch(Branch b) { branch = b; }
}
