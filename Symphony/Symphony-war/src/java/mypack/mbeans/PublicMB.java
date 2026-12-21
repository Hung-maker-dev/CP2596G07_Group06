//-------------------------- MAIN ----------------------------//
//  Filename	:	PublicMB.java
//  Purpose		:	Public (no login) views: UC05.1 banners, UC07.1 news, UC06.1 FAQ search.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.faces.context.FacesContext;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mypack.ebeans.ContentItem;
import mypack.ebeans.Clazz;
import mypack.ebeans.Subject;
import mypack.sbeans.ContentItemFacade;
import mypack.sbeans.SubjectFacade;
import mypack.sbeans.SubjectLevelFacade;
import mypack.sbeans.ClazzFacade;

/** Public (no login) views: UC05.1 banners, UC07.1 news, UC06.1 FAQ search. */
@Named("publicMB")
@RequestScoped
public class PublicMB {
    @EJB private ContentItemFacade facade;
    @EJB private mypack.sbeans.BranchFacade branchFacade;
    @EJB private SubjectFacade subjectFacade;
    @EJB private SubjectLevelFacade subjectLevelFacade;
    @EJB private ClazzFacade classFacade;
    private Map<Integer, Object[]> basicSummaries;
    private String keyword;

    private List<ContentItem> published(String type) {
        return facade.findPublishedByType(type);
    }
    public List<ContentItem> getBanners() { return published("Banner"); }
    public List<ContentItem> getNews() {
        return published("News").stream()
                .sorted(Comparator.comparing(ContentItem::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
    public List<ContentItem> getRecentNews() { return getNews().stream().limit(3).toList(); }
    public List<ContentItem> getInfoPages() {
        return java.util.stream.Stream.of("AboutUs", "WhyJoin", "HowToJoin")
                .flatMap(type -> published(type).stream())
                .sorted(Comparator.comparing(ContentItem::getDisplayOrder))
                .toList();
    }
    public List<ContentItem> getFaqs() {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return published("FAQ").stream().filter(i -> k.isEmpty() || contains(i.getTitleEn(), k) || contains(i.getTitleVi(), k)
                || contains(i.getBodyEn(), k) || contains(i.getBodyVi(), k) || contains(i.getCategory(), k)).toList();
    }
    private static boolean contains(String value, String keyword) { return value != null && value.toLowerCase().contains(keyword); }
    public String imageSrc(ContentItem item) {
        if (item == null || item.getImageUrl() == null || item.getImageUrl().isBlank()) return null;
        if (item.getImageUrl().startsWith("https://") || item.getImageUrl().startsWith("http://")) return item.getImageUrl();
        return "/content-image?id=" + item.getContentID();
    }
    public List<mypack.ebeans.Branch> getBranches() { return branchFacade.findBy("status", "Active"); }
    public List<Subject> getSubjects() {
        return subjectFacade.findBy("status", "Published").stream()
                .limit(8).toList();
    }
    private Map<Integer, Object[]> getBasicSummaries() {
        if (basicSummaries == null) {
            basicSummaries = new HashMap<>();
            for (Object[] summary : subjectLevelFacade.findPublishedBasicSummaries()) {
                basicSummaries.put((Integer) summary[0], summary);
            }
        }
        return basicSummaries;
    }
    public BigDecimal getBasicLevelFee(Integer subjectID) {
        Object[] summary = getBasicSummaries().get(subjectID);
        return summary == null ? null : (BigDecimal) summary[1];
    }
    public Integer getBasicLevelDuration(Integer subjectID) {
        Object[] summary = getBasicSummaries().get(subjectID);
        return summary == null ? null : (Integer) summary[2];
    }
    /** Courses for the cards of the home page. */
    public List<Subject> getFeatured() { return getSubjects().stream().limit(6).toList(); }
    private List<Clazz> openClasses;
    private List<Clazz> open() { if (openClasses == null) openClasses = classFacade.findBy("status", "Open"); return openClasses; }
    /** The next open classes that have not started yet. */
    public List<Clazz> getNextClasses() {
        java.time.LocalDate today = java.time.LocalDate.now();
        return open().stream().filter(c -> !c.getStartDate().isBefore(today)).sorted(Comparator.comparing(Clazz::getStartDate)).limit(5).toList();
    }
    public int getSubjectCount() { return subjectFacade.findBy("status", "Published").size(); }
    public int getOpenClassCount() { return open().size(); }
    public int getOpenSeatCount() { return open().stream().mapToInt(Clazz::getCapacity).sum(); }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
}
