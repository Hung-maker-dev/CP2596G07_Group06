//-------------------------- MAIN ----------------------------//
//  Filename	:	CourseMB.java
//  Purpose		:	UC11.2 View Subject Details: levels, topics, learning path and open classes (no login).
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC11.2 View Subject Details: one published course, addressed by /course.xhtml?id=. */
@Named("courseMB")
@ViewScoped
public class CourseMB implements Serializable {
    private static final long serialVersionUID = 1L;
    @EJB private SubjectFacade subjects;
    @EJB private SubjectLevelFacade levelFacade;
    @EJB private ClazzFacade classFacade;
    @EJB private ExamTypeFacade examTypes;
    @EJB private ExamClassFacade examClasses;
    @EJB private ExamFacade exams;
    private Subject subject;
    private ExamType entrance;
    private List<SubjectLevel> levels = List.of();
    private List<Clazz> classes = List.of();
    private Exam selectedPractice;

    @PostConstruct
    public void init() {
        String id = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("id");
        if (id == null || !id.matches("\\d{1,9}")) return;
        Subject found = subjects.find(Integer.valueOf(id));
        if (found == null || !"Published".equals(found.getStatus())) return;
        subject = found;
        levels = levelFacade.findBy("subject", subject).stream().sorted(Comparator.comparing(SubjectLevel::getMinPlacementScore)).toList();
        LocalDate today = LocalDate.now();
        classes = classFacade.findBy("subject", subject).stream()
                .filter(c -> "Open".equals(c.getStatus()) && !c.getStartDate().isBefore(today))
                .sorted(Comparator.comparing(Clazz::getStartDate)).toList();
        entrance = examTypes.findBy("typeName", "Entrance").stream().findFirst().orElse(null);
    }

    /** Tuition and duration of the level that a class teaches. */
    public SubjectLevel levelOf(Clazz c) { return levels.stream().filter(l -> l.getLevel().equals(c.getLevel())).findFirst().orElse(null); }
    /** Open online practice exams linked to an open class of this course. */
    public List<Exam> getPracticeExams() {
        if (subject == null) return List.of();
        Set<Integer> classIds = classes.stream().map(Clazz::getClassID).collect(java.util.stream.Collectors.toSet());
        return classIds.stream().flatMap(id -> examClasses.findBy("classID", id).stream())
                .map(link -> exams.find(link.getExamID()))
                .filter(e -> e != null && "Open".equals(e.getStatus()) && "Online".equals(e.getMode())
                        && "Practice".equalsIgnoreCase(e.getExamType().getTypeName())
                        && e.getPaper().getSubject().equals(subject))
                .collect(java.util.stream.Collectors.toMap(Exam::getExamID, e -> e, (a, b) -> a))
                .values().stream().sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    public List<String> getTopics() { return lines(subject == null ? null : subject.getTopics()); }
    public List<String> getSteps() { return lines(subject == null ? null : subject.getRoadmap()); }
    private static List<String> lines(String text) { return text == null ? List.of() : text.lines().map(String::trim).filter(l -> !l.isEmpty()).toList(); }

    public Subject getSubject() { return subject; }
    public ExamType getEntrance() { return entrance; }
    public List<SubjectLevel> getLevels() { return levels; }
    public List<Clazz> getClasses() { return classes; }
    public Exam getSelectedPractice() { return selectedPractice; }
    public void setSelectedPractice(Exam value) { selectedPractice = value; }
}
