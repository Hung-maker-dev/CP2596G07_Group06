//-------------------------- MAIN ----------------------------//
//  Filename	:	ClassPublicMB.java
//  Purpose		:	UC12.1 Browse Open Classes (no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC12.1 Browse Open Classes (no login). */
@Named("classPublicMB")
@ViewScoped
public class ClassPublicMB implements Serializable {
    @EJB private ClazzFacade classes;
    @EJB private SubjectLevelFacade levels;
    @EJB private BranchFacade branches;
    @EJB private ExamClassFacade examClasses;
    @EJB private ExamFacade exams;
    private String keyword, level;
    private Branch branch;
    private LocalDate startFrom;

    /** ?q= comes from the search box and the class list of the home page. */
    @jakarta.annotation.PostConstruct public void init() { keyword = jakarta.faces.context.FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("q"); }

    public List<Clazz> getClasses() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return classes.findBy("status", "Open").stream()
                .filter(c -> k.isEmpty() || c.getSubject().getSubjectName().toLowerCase().contains(k))
                .filter(c -> level == null || level.isEmpty() || level.equals(c.getLevel()))
                .filter(c -> branch == null || branch.equals(c.getBranch()))
                .filter(c -> startFrom == null || !c.getStartDate().isBefore(startFrom))
                .sorted(Comparator.comparing(Clazz::getStartDate)).toList();
    }
    public SubjectLevel fee(Clazz c) { return levels.findBy("subject", c.getSubject()).stream().filter(l -> l.getLevel().equals(c.getLevel())).findFirst().orElse(null); }
    /** Last day to register for an open entrance exam of the class, null when no exam is open. */
    public LocalDateTime deadline(Clazz c) {
        LocalDateTime now = LocalDateTime.now();
        return examClasses.findBy("classID", c.getClassID()).stream().map(x -> exams.find(x.getExamID()))
                .filter(e -> e != null && "Open".equals(e.getStatus()) && "Entrance".equals(e.getExamType().getTypeName()) && e.getRegistrationEnd() != null && e.getRegistrationEnd().isAfter(now))
                .map(Exam::getRegistrationEnd).min(Comparator.naturalOrder()).orElse(null);
    }
    /** Entrance exam registration windows linked to a class, including future and closed rounds. */
    public List<Exam> examRounds(Clazz c) {
        return examClasses.findBy("classID", c.getClassID()).stream().map(x -> exams.find(x.getExamID()))
                .filter(e -> e != null && "Entrance".equals(e.getExamType().getTypeName()))
                .sorted(Comparator.comparing(Exam::getRegistrationStart, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
    public String roundStatus(Exam e) {
        LocalDateTime now = LocalDateTime.now();
        if (!"Open".equals(e.getStatus())) return e.getStatus();
        if (e.getRegistrationStart() != null && now.isBefore(e.getRegistrationStart())) return "Upcoming";
        if (e.getRegistrationEnd() != null && now.isAfter(e.getRegistrationEnd())) return "Expired";
        return "Registration open";
    }
    public List<Branch> getBranches() { return branches.findBy("status", "Active"); }
    public String search() { return null; }
    public String getKeyword() { return keyword; } public void setKeyword(String v) { keyword = v; }
    public String getLevel() { return level; } public void setLevel(String v) { level = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
    public LocalDate getStartFrom() { return startFrom; } public void setStartFrom(LocalDate v) { startFrom = v; }
}
