//-------------------------- MAIN ----------------------------//
//  Filename	:	CalendarService.java
//  Purpose		:	UC28.5 events of a user in a period: class sessions, exams, counseling appointments. Row: start, end, title, place.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC28.5 events of a user in a period: class sessions, exams, counseling appointments. Row: start, end, title, place. */
@Stateless
public class CalendarService {
    @EJB private ClassSessionFacade sessions;
    @EJB private ExamSessionFacade examSessions;
    @EJB private ExamApplicationFacade apps;
    @EJB private CounselingAppointmentFacade counseling;
    @EJB private EnrollmentFacade enrollments;
    @EJB private StudentFacade students;
    @EJB private FacultyFacade faculties;

    private static Object[] ev(LocalDateTime s, LocalDateTime e, String t, String p) { return new Object[]{s, e, t, p == null ? "" : p}; }
    private static Object[] cs(ClassSession x) { return ev(x.getSessionDate().atTime(x.getStartTime()), x.getSessionDate().atTime(x.getEndTime()), Lang.t("Class ") + x.getClazz().getClassCode() + ": " + x.getTopic(), x.getRoom() == null ? null : x.getRoom().getRoomName()); }
    private static Object[] es(ExamSession x, String title) { return ev(x.getSessionDate().atTime(x.getStartTime()), x.getSessionDate().atTime(x.getEndTime()), title + x.getExam().getTitle(), x.getRoom() == null ? null : x.getRoom().getRoomName()); }

    public List<Object[]> events(AppUser u, LocalDate from, LocalDate to) {
        List<Object[]> out = new ArrayList<>();
        java.util.function.Predicate<LocalDate> in = d -> !d.isBefore(from) && !d.isAfter(to);
        if ("Student".equals(u.getRole())) {
            Student s = students.findBy("user", u).stream().findFirst().orElse(null);
            if (s != null) {
                for (Enrollment e : enrollments.findBy("student", s)) if ("Enrolled".equals(e.getStatus())) sessions.findBy("clazz", e.getClazz()).stream().filter(x -> !"Cancelled".equals(x.getStatus()) && in.test(x.getSessionDate())).forEach(x -> out.add(cs(x)));
                apps.findBy("student", s).stream().filter(a -> "Accepted".equals(a.getStatus()) && a.getExamSession() != null && in.test(a.getExamSession().getSessionDate())).forEach(a -> out.add(es(a.getExamSession(), Lang.t("Exam: "))));
                counseling.findBy("student", s).stream().filter(c -> "Booked".equals(c.getStatus()) && in.test(c.getStartTime().toLocalDate())).forEach(c -> out.add(ev(c.getStartTime(), c.getEndTime(), Lang.t("Advising at ") + c.getBranch().getBranchName(), c.getBranch().getBranchName())));
            }
        } else if ("Faculty".equals(u.getRole())) {
            Faculty f = faculties.findBy("user", u).stream().findFirst().orElse(null);
            if (f != null) {
                sessions.findBy("faculty", f).stream().filter(x -> !"Cancelled".equals(x.getStatus()) && in.test(x.getSessionDate())).forEach(x -> out.add(cs(x)));
                examSessions.findBy("invigilator", f).stream().filter(x -> in.test(x.getSessionDate())).forEach(x -> out.add(es(x, Lang.t("Proctoring: "))));
            }
        } else if ("Advisor".equals(u.getRole())) {
            counseling.findBy("advisor", u).stream().filter(c -> in.test(c.getStartTime().toLocalDate())).forEach(c -> out.add(ev(c.getStartTime(), c.getEndTime(), Lang.t("Advising (") + Lang.code(c.getStatus()).toLowerCase() + ")", c.getBranch().getBranchName())));
            examSessions.findAll().stream().filter(x -> in.test(x.getSessionDate())).forEach(x -> out.add(es(x, Lang.t("Exam: "))));
        } else sessions.findAll().stream().filter(x -> !"Cancelled".equals(x.getStatus()) && in.test(x.getSessionDate())).limit(300).forEach(x -> out.add(cs(x)));
        out.sort(Comparator.comparing(o -> (LocalDateTime) o[0]));
        return out;
    }
}
