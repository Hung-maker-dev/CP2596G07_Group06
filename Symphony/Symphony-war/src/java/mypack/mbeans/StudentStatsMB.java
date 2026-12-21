//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentStatsMB.java
//  Purpose		:	UC04.7 View Student Statistics (Admin): by branch, status and gender.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
import mypack.util.Lang;
import mypack.sbeans.EnrollmentFacade;
import mypack.ebeans.Enrollment;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import mypack.ebeans.Student;
import mypack.sbeans.StudentFacade;

/** UC04.7 View Student Statistics (Admin): by branch, status and gender. */
@Named("studentStatsMB")
@RequestScoped
public class StudentStatsMB {
    @EJB private StudentFacade facade;
    @EJB private EnrollmentFacade enrollments;
    private List<Student> all;
    private List<Enrollment> learning;
    private List<Map.Entry<String, Long>> by(Function<Student, String> f) {
        if (all == null) all = facade.findAll();
        return new TreeMap<>(all.stream().collect(Collectors.groupingBy(f, Collectors.counting()))).entrySet().stream().toList();
    }
    public List<Map.Entry<String, Long>> getByBranch() { return by(s -> s.getUser().getBranch() == null ? Lang.t("(Not assigned)") : s.getUser().getBranch().getBranchName()); }
    public List<Map.Entry<String, Long>> getByStatus() { return by(Student::getStatus); }
    public List<Map.Entry<String, Long>> getByGender() { return by(s -> s.getGender() == null ? Lang.t("(Unknown)") : s.getGender()); }
    /** Students per course and per level: a student is counted once for each course (level); cancelled registrations are left out. */
    private List<Map.Entry<String, Long>> learning(Function<Enrollment, String> f) {
        if (learning == null) learning = enrollments.findAll().stream().filter(e -> !"Cancelled".equals(e.getStatus())).toList();
        Map<String, Long> out = new TreeMap<>();
        learning.stream().collect(Collectors.groupingBy(f, Collectors.mapping(Enrollment::getStudent, Collectors.toSet()))).forEach((k, v) -> out.put(k, (long) v.size()));
        return out.entrySet().stream().toList();
    }
    public List<Map.Entry<String, Long>> getBySubject() { return learning(e -> e.getClazz().getSubject().getSubjectName()); }
    public List<Map.Entry<String, Long>> getByLevel() { return learning(e -> e.getClazz().getLevel()); }
    public List<Map.Entry<String, Long>> getByMonth() { return by(s -> s.getCreatedAt() == null ? Lang.t("(No information)") : s.getCreatedAt().toString().substring(0, 7)); }
    public List<Chart> getCharts() {
        return List.of(new Chart(Lang.t("Registration month")).columns().addAll(getByMonth()).everyMonth(), new Chart(Lang.t("Branch")).addAll(getByBranch()), new Chart(Lang.t("Course")).addAll(getBySubject()),
                new Chart(Lang.t("Status")).addAll(getByStatus()), new Chart(Lang.t("Level")).addAll(getByLevel()), new Chart(Lang.t("Gender")).addAll(getByGender()));
    }
}
