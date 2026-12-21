//-------------------------- MAIN ----------------------------//
//  Filename	:	CourseReportService.java
//  Purpose		:	Course reports (UC16.1-16.4) and the final-exam result lookup shared by UC15. Row 0 of every report is the header.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** Course reports (UC16.1-16.4) and the final-exam result lookup shared by UC15. Row 0 of every report is the header. */
@Stateless
public class CourseReportService {
    @EJB private ClazzFacade classes;
    @EJB private EnrollmentFacade enrollments;
    @EJB private AttendanceFacade attendance;
    @EJB private ClassSessionFacade sessions;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private EvaluationFacade evaluations;

    /** Latest final-exam result of the student for the subject of the class (null when none). */
    public ExamResult finalResult(Student s, Clazz c) {
        return apps.findBy("student", s).stream()
                .filter(a -> "Final".equals(a.getExam().getExamType().getTypeName()) && a.getExam().getPaper().getSubject().equals(c.getSubject()))
                .flatMap(a -> results.findBy("application", a).stream()).max(Comparator.comparing(ExamResult::getResultID)).orElse(null);
    }
    private static String[] row(Object... v) { return Arrays.stream(v).map(String::valueOf).toArray(String[]::new); }
    private static String pct(long a, long b) { return b == 0 ? "-" : String.format("%.1f%%", 100.0 * a / b); }

    public List<String[]> report(String type, Faculty only) { return report(type, only, b -> true); }
    /** branch: which branches the reader may see (UC03.7). */
    public List<String[]> report(String type, Faculty only, java.util.function.Predicate<Branch> branch) {
        List<Clazz> cl = classes.findAll().stream().filter(c -> (only == null || only.equals(c.getFaculty())) && branch.test(c.getBranch())).sorted(Comparator.comparing(Clazz::getClassCode)).toList();
        List<String[]> out = new ArrayList<>();
        if ("enroll".equals(type)) {
            out.add(row(Lang.t("Class"), Lang.t("Course"), Lang.t("Level"), Lang.t("Branch"), Lang.t("Seats held"), Lang.t("Enrolled"), Lang.t("Completed"), Lang.t("Cancelled"), Lang.t("Capacity")));
            for (Clazz c : cl) { List<Enrollment> es = enrollments.findBy("clazz", c); out.add(row(c.getClassCode(), c.getSubject().getSubjectName(), Lang.code(c.getLevel()), c.getBranch().getBranchName(),
                    es.stream().filter(e -> "Reserved".equals(e.getStatus())).count(), es.stream().filter(e -> "Enrolled".equals(e.getStatus())).count(), es.stream().filter(e -> "Completed".equals(e.getStatus())).count(), es.stream().filter(e -> "Cancelled".equals(e.getStatus())).count(), c.getCapacity())); }
        } else if ("att".equals(type)) {
            out.add(row(Lang.t("Class"), Lang.t("Sessions held"), Lang.t("Attendance records"), Lang.t("Attendance rate"), Lang.t("Absent")));
            List<Attendance> all = attendance.findAll();
            for (Clazz c : cl) {
                List<Attendance> r = all.stream().filter(a -> a.getSession().getClazz().equals(c)).toList(); long abs = r.stream().filter(a -> "Absent".equals(a.getStatus())).count();
                out.add(row(c.getClassCode(), sessions.findBy("clazz", c).stream().filter(s -> "Done".equals(s.getStatus())).count(), r.size(), pct(r.size() - abs, r.size()), abs));
            }
        } else if ("final".equals(type)) {
            out.add(row(Lang.t("Class"), Lang.t("Student"), Lang.t("With a final score"), Lang.t("Average score"), Lang.t("Pass rate"), Lang.t("Completion rate")));
            for (Clazz c : cl) {
                List<Enrollment> es = enrollments.findBy("clazz", c).stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).toList();
                List<ExamResult> fr = es.stream().map(e -> finalResult(e.getStudent(), c)).filter(Objects::nonNull).toList();
                double avg = fr.stream().mapToDouble(x -> x.getScore().doubleValue()).average().orElse(Double.NaN);
                out.add(row(c.getClassCode(), es.size(), fr.size(), Double.isNaN(avg) ? "-" : String.format("%.2f", avg), pct(fr.stream().filter(x -> Boolean.TRUE.equals(x.getIsPassed())).count(), fr.size()), pct(es.stream().filter(e -> "Completed".equals(e.getStatus())).count(), es.size())));
            }
        } else if ("eval".equals(type)) {
            out.add(row(Lang.t("Instructor"), Lang.t("Number of evaluations"), Lang.t("Course"), Lang.t("Instructor"), Lang.t("Facilities")));
            Map<String, List<Evaluation>> g = evaluations.findAll().stream().filter(e -> e.getEnrollment().getClazz().getFaculty() != null).collect(Collectors.groupingBy(e -> e.getEnrollment().getClazz().getFaculty().getUser().getFullName(), TreeMap::new, Collectors.toList()));
            g.forEach((k, l) -> out.add(row(k, l.size(), String.format("%.2f", l.stream().mapToInt(Evaluation::getCourseRating).average().orElse(0)), String.format("%.2f", l.stream().mapToInt(Evaluation::getFacultyRating).average().orElse(0)), String.format("%.2f", l.stream().mapToInt(Evaluation::getFacilityRating).average().orElse(0)))));
        }
        return out;
    }
}
