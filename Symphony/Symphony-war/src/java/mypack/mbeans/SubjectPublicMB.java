//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectPublicMB.java
//  Purpose		:	UC11.1 Browse and Search Subjects, UC11.2 View and Compare Subjects (no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC11.1 Browse and Search Subjects, UC11.2 View and Compare Subjects (no login). */
@Named("subjectPublicMB")
@ViewScoped
public class SubjectPublicMB implements Serializable {
    @EJB private SubjectFacade subjects;
    @EJB private SubjectLevelFacade levels;
    private String keyword, category, levelFilter;
    private BigDecimal maxFee;
    private Integer maxMonths;
    private Map<Integer, Boolean> sel = new HashMap<>();

    @PostConstruct
    public void init() {
        keyword = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("q");   // search box of the home page
    }

    private List<Subject> published() { return subjects.findBy("status", "Published"); }

    public List<Subject> getSubjects() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return published().stream()
                .filter(s -> k.isEmpty() || s.getSubjectName().toLowerCase().contains(k) || s.getSubjectCode().toLowerCase().contains(k)
                        || (s.getCategory() != null && (s.getCategory().toLowerCase().contains(k) || Lang.t(s.getCategory()).toLowerCase().contains(k)))
                        || (s.getDescription() != null && Lang.t(s.getDescription()).toLowerCase().contains(k)))
                .filter(s -> category == null || category.isEmpty() || category.equals(s.getCategory()))
                .filter(s -> ((levelFilter == null || levelFilter.isEmpty()) && maxFee == null && maxMonths == null) || levels.findBy("subject", s).stream().anyMatch(l ->
                        (levelFilter == null || levelFilter.isEmpty() || levelFilter.equals(l.getLevel()))
                        && (maxFee == null || l.getTuitionFee().compareTo(maxFee) <= 0)
                        && (maxMonths == null || l.getDurationMonths() <= maxMonths)))
                .sorted(Comparator.comparing(Subject::getSubjectName)).toList();
    }
    public List<String> getCategories() { return published().stream().map(Subject::getCategory).filter(Objects::nonNull).distinct().sorted().collect(Collectors.toList()); }
    public SubjectLevel level(Subject s, String lv) { return levels.findBy("subject", s).stream().filter(l -> lv.equals(l.getLevel())).findFirst().orElse(null); }
    public List<Subject> getCompared() { return published().stream().filter(s -> Boolean.TRUE.equals(sel.get(s.getSubjectID()))).toList(); }
    public String search() { return null; }

    public String getKeyword() { return keyword; } public void setKeyword(String v) { keyword = v; }
    public String getCategory() { return category; } public void setCategory(String v) { category = v; }
    public String getLevelFilter() { return levelFilter; } public void setLevelFilter(String v) { levelFilter = v; }
    public BigDecimal getMaxFee() { return maxFee; } public void setMaxFee(BigDecimal v) { maxFee = v; }
    public Integer getMaxMonths() { return maxMonths; } public void setMaxMonths(Integer v) { maxMonths = v; }
    public Map<Integer, Boolean> getSel() { return sel; }
}
