//-------------------------- MAIN ----------------------------//
//  Filename	:	NoticeMB.java
//  Purpose		:	Things that wait for the logged-in user, shown in the bell of every page and on the dashboard.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.Lang;

/** Things to do of a student (fees, exams, assignments, evaluation), an instructor, an advisor (WorkQueueMB) or an administrator. */
@Named("noticeMB")
@RequestScoped
public class NoticeMB {
    @EJB private StudentFacade students;
    @EJB private FacultyFacade faculties;
    @EJB private EnrollmentFacade enrollments;
    @EJB private ExamApplicationFacade applications;
    @EJB private PaymentFacade payments;
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    @EJB private EvaluationFacade evaluations;
    @EJB private ExamResultFacade results;
    @EJB private ClassSessionFacade sessions;
    @EJB private ClazzFacade classes;
    @Inject private AuthMB auth;
    @Inject private WorkQueueMB queue;
    private List<Item> items;

    /** One line: what to do, how many, the nearest deadline and the page to open. */
    public static class Item {
        private final String text, page;
        private final long count;
        private final LocalDateTime due;

        Item(String text, long count, LocalDateTime due, String page) { this.text = text; this.count = count; this.due = due; this.page = page; }
        public String getText() { return text; }
        public long getCount() { return count; }
        public LocalDateTime getDue() { return due; }
        public String getPage() { return page; }
    }

    public List<Item> getItems() {
        if (items != null) return items;
        items = new ArrayList<>();
        if (auth.hasRole("Student")) forStudent();
        else if (auth.hasRole("Faculty")) forFaculty();
        else if (auth.hasRole("Advisor")) forAdvisor();
        else if (auth.hasRole("Admin")) forAdmin();
        return items;
    }
    public long getTotal() { return getItems().stream().mapToLong(Item::getCount).sum(); }

    private void add(String text, long count, LocalDateTime due, String page) { if (count > 0) items.add(new Item(Lang.t(text), count, due, page)); }
    private static LocalDateTime first(List<LocalDateTime> days) { return days.stream().filter(Objects::nonNull).min(LocalDateTime::compareTo).orElse(null); }

    private void forStudent() {
        Student me = students.findBy("user", auth.getUser()).stream().findFirst().orElse(null);
        if (me == null) return;
        LocalDateTime now = LocalDateTime.now();
        List<Payment> sent = payments.findBy("student", me).stream().filter(p -> !"Rejected".equals(p.getStatus())).toList();
        List<ExamApplication> mine = applications.findBy("student", me);
        List<Enrollment> joined = enrollments.findBy("student", me);

        List<Enrollment> tuition = joined.stream().filter(e -> "Reserved".equals(e.getStatus()) && sent.stream().noneMatch(p -> e.equals(p.getEnrollment()))).toList();
        add("Pay the tuition to keep your seat", tuition.size(), first(tuition.stream().map(Enrollment::getPaymentDeadline).toList()), "/student/payments");

        List<ExamApplication> fees = mine.stream().filter(a -> "PendingPayment".equals(a.getStatus()) && sent.stream().noneMatch(p -> a.equals(p.getApplication()))).toList();
        List<LocalDateTime> ends = new ArrayList<>();
        for (ExamApplication a : fees) ends.add(a.getExam().getRegistrationEnd());
        add("Pay the exam fee", fees.size(), first(ends), "/student/exam-apply");

        long exams = mine.stream().filter(a -> "Accepted".equals(a.getStatus()) && a.getSubmittedAt() == null && "Online".equals(a.getExam().getMode())
                && "Open".equals(a.getExam().getStatus()) && results.findBy("application", a).isEmpty()).count();
        add("Take your online exam", exams, null, "/student/exam");

        List<Assignment> homework = joined.stream().filter(e -> "Enrolled".equals(e.getStatus())).flatMap(e -> assignments.findBy("clazz", e.getClazz()).stream())
                .filter(a -> a.getDueDate().isAfter(now) && submissions.findBy("assignment", a).stream().noneMatch(s -> me.equals(s.getStudent()))).toList();
        add("Submit your assignments", homework.size(), first(homework.stream().map(Assignment::getDueDate).toList()), "/student/assignments");

        long reviews = joined.stream().filter(NoticeMB::finished).filter(e -> evaluations.findBy("enrollment", e).isEmpty()).count();
        add("Evaluate the course you finished", reviews, null, "/student/evaluation");
    }
    /** The same rule as the evaluation page. */
    private static boolean finished(Enrollment e) { return "Completed".equals(e.getStatus()) || ("Enrolled".equals(e.getStatus()) && "Finished".equals(e.getClazz().getStatus())); }

    private void forFaculty() {
        Faculty me = faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null);
        if (me == null) return;
        LocalDate today = LocalDate.now();
        long open = sessions.findBy("faculty", me).stream().filter(s -> "Planned".equals(s.getStatus()) && s.getSessionDate().isBefore(today)).count();
        add("Take attendance for past sessions", open, null, "/faculty/attendance");
        long work = classes.findBy("faculty", me).stream().flatMap(c -> assignments.findBy("clazz", c).stream())
                .flatMap(a -> submissions.findBy("assignment", a).stream()).filter(s -> s.getGrade() == null).count();
        add("Grade submitted work", work, null, "/faculty/assignments");
    }

    private void forAdvisor() {
        add("New exam applications", queue.getApplications(), null, "/advisor/applications");
        add("Payments to confirm", queue.getPayments(), null, "/advisor/payments");
        add("New advising requests", queue.getInquiries(), null, "/advisor/inquiries");
        add("Recheck requests", queue.getRechecks(), null, "/advisor/rechecks");
        add("Overdue tuition", queue.getOverdue(), null, "/advisor/overdue");
    }

    private void forAdmin() {
        List<Clazz> running = classes.findAll().stream().filter(c -> "Open".equals(c.getStatus()) || "InProgress".equals(c.getStatus())).toList();
        add("Classes without an instructor", running.stream().filter(c -> c.getFaculty() == null).count(), null, "/admin/assign");
        add("Classes without a timetable", running.stream().filter(c -> sessions.findBy("clazz", c).isEmpty()).count(), null, "/admin/timetable");
    }
}
