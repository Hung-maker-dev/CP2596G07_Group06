//-------------------------- MAIN ----------------------------//
//  Filename	:	ProgressMB.java
//  Purpose		:	UC14.9 Write Student Comments (Faculty) and UC14.11 Monitor Class Progress (Faculty, Admin).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
import mypack.util.Lang;
import mypack.util.AuditService;
import jakarta.inject.Inject;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC14.9 Write Student Comments (Faculty) and UC14.11 Monitor Class Progress (Faculty, Admin). */
@Named("progressMB")
@ViewScoped
public class ProgressMB extends LearningBase {
    @Inject private AuditService audit;
    @EJB private AttendanceFacade attendance;
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    @EJB private ClassSessionFacade sessions;
    @EJB private StudentFeedbackFacade feedbacks;
    @EJB private SystemParameterFacade params;
    private Student student;
    private String text;
    private List<Object[]> cache; private Clazz cacheCls;

    @Override public List<Clazz> getMyClasses() { return auth.hasRole("Admin") ? classes.findAll() : super.getMyClasses(); }

    /** Row: student, present, absent, late, excused, absence rate %, warning, submitted, total assignments, average grade. */
    public List<Object[]> getRows() {
        if (cls == null || !classOk()) return List.of();
        if (cache != null && cls.equals(cacheCls)) return cache;
        SystemParameter p = params.find("AbsenceWarningRate"); double limit = p == null ? 20 : Double.parseDouble(p.getParamValue());
        long held = sessions.findBy("clazz", cls).stream().filter(x -> !x.getSessionDate().isAfter(java.time.LocalDate.now())).count();
        List<Assignment> as = assignments.findBy("clazz", cls); cache = new ArrayList<>(); cacheCls = cls;
        for (Enrollment e : enrollments.findBy("clazz", cls)) {
            if (!"Enrolled".equals(e.getStatus())) continue;
            Student s = e.getStudent();
            List<Attendance> at = attendance.findBy("student", s).stream().filter(a -> a.getSession().getClazz().equals(cls)).toList();
            long pr = at.stream().filter(a -> "Present".equals(a.getStatus())).count(), ab = at.stream().filter(a -> "Absent".equals(a.getStatus())).count();
            long la = at.stream().filter(a -> "Late".equals(a.getStatus())).count(), ex = at.stream().filter(a -> "Excused".equals(a.getStatus())).count();
            double rate = held == 0 ? 0 : 100.0 * ab / held;
            List<AssignmentSubmission> subs = submissions.findBy("student", s).stream().filter(x -> as.contains(x.getAssignment())).toList();
            double avg = subs.stream().filter(x -> x.getGrade() != null).mapToDouble(x -> x.getGrade().doubleValue()).average().orElse(Double.NaN);
            cache.add(new Object[]{s, pr, ab, la, ex, String.format("%.1f", rate), rate > limit, subs.size(), as.size(), Double.isNaN(avg) ? "-" : String.format("%.2f", avg)});
        }
        return cache;
    }
    public String saveComment() {
        Faculty f = meFaculty();
        if (!auth.hasRole("Faculty") || f == null || !classOk() || student == null) { msg(false, Lang.t("Please select one of your classes and a student")); return null; }
        if (getRows().stream().noneMatch(r -> r[0].equals(student))) { msg(false, Lang.t("The student is not in this class")); return null; }
        if (text == null || text.trim().length() < 5 || text.length() > 1000) { msg(false, Lang.t("The comment must have 5 to 1000 characters")); return null; }
        StudentFeedback x = new StudentFeedback(); x.setClazz(cls); x.setStudent(student); x.setFaculty(f); x.setFeedbackType("Comment"); x.setContent(text.trim()); feedbacks.create(x);
        audit.record(auth.getUser(), "Create", x, "Comment for " + student.getStudentCode());
        text = null; student = null; msg(true, Lang.t("Comment saved")); return null;
    }
    public List<StudentFeedback> getComments() {
        return cls == null || !classOk() ? List.of() : feedbacks.findBy("clazz", cls).stream().filter(f -> "Comment".equals(f.getFeedbackType())).sorted(Comparator.comparing(StudentFeedback::getFeedbackID).reversed()).toList();
    }
    public List<Student> getStudents() { return getRows().stream().map(r -> (Student) r[0]).toList(); }
    public Student getStudent() { return student; } public void setStudent(Student s) { student = s; }
    public String getText() { return text; } public void setText(String t) { text = t; }
    /** Attendance and average score of every student of the class. */
    public List<Chart> getCharts() {
        if (getRows().isEmpty()) return List.of();
        Chart att = new Chart(Lang.t("Attendance by student (sessions)"), Lang.code("Present"), Lang.code("Absent"), Lang.code("Late"), Lang.code("Excused")), avg = new Chart(Lang.t("Average assignment score by student"));
        for (Object[] r : getRows()) {
            String name = ((Student) r[0]).getUser().getFullName();
            att.add(name, (Long) r[1], (Long) r[2], (Long) r[3], (Long) r[4]); avg.add(name, Chart.number((String) r[9]));
        }
        return List.of(att, avg.known());
    }
}
