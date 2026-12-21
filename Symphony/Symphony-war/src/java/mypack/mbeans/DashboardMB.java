package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import mypack.sbeans.*;
import java.time.LocalDate;
import java.util.List;
import mypack.util.CalendarService;

@Named("dashboardMB")
@RequestScoped
public class DashboardMB {
    @Inject private AuthMB auth;
    @EJB private EnrollmentFacade enrollments;
    @EJB private ExamApplicationFacade applications;
    @EJB private ExamResultFacade examResults;
    @EJB private PaymentFacade payments;
    @EJB private ClazzFacade classes;
    @EJB private InquiryFacade inquiries;
    @EJB private AttendanceFacade attendance;
    @EJB private StudentFacade students;
    @EJB private ClassSessionFacade sessions;
    @EJB private CalendarService calendar;
    private List<Object[]> events;

    public long getActiveEnrollments() { return enrollments.findAll().stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).count(); }
    public long getOpenClasses() { return classes.findBy("status", "Open").size(); }
    public long getApplications() { return applications.findAll().stream().filter(a -> !"Cancelled".equals(a.getStatus()) && !"Draft".equals(a.getStatus())).count(); }
    public long getExamResults() { return examResults.count(); }
    public long getConfirmedPayments() { return payments.findBy("status", "Confirmed").size(); }
    public long getOpenInquiries() { return inquiries.findAll().stream().filter(i -> !"Closed".equals(i.getStatus()) && !"Cancelled".equals(i.getStatus())).count(); }
    public long getStudents() { return students.count(); }
    public long getSessions() { return sessions.findAll().size(); }
    public long getAttendanceRecords() { return attendance.count(); }
    /** Events of the logged-in user in the next 30 days. Row: start, end, title, place. */
    public List<Object[]> getEvents() {
        if (events == null) events = auth.getUser() == null ? List.of() : calendar.events(auth.getUser(), LocalDate.now(), LocalDate.now().plusDays(30));
        return events;
    }
    public List<Object[]> getNextEvents() { return getEvents().stream().limit(6).toList(); }
    public String getRole() { return auth.getUser() == null ? "" : auth.getUser().getRole(); }
}
