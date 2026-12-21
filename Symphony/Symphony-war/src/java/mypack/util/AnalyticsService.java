//-------------------------- MAIN ----------------------------//
//  Filename	:	AnalyticsService.java
//  Purpose		:	UC31.1-31.3 decision-support reports for the Admin. Row 0 of each report is the header.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC31.1-31.3 decision-support reports for the Admin. Row 0 of each report is the header. */
@Stateless
public class AnalyticsService {
    @EJB private InquiryFacade inquiries;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private EnrollmentFacade enrollments;
    @EJB private PaymentFacade payments;
    @EJB private ClassSessionFacade sessions;
    @EJB private RoomFacade rooms;
    @EJB private LabSlotFacade labSlots;
    @EJB private LabBookingFacade labBookings;
    @EJB private FacultyFacade faculties;
    @EJB private ClazzFacade classes;

    private static String[] row(Object... v) { return Arrays.stream(v).map(String::valueOf).toArray(String[]::new); }
    private static String pct(long a, long b) { return b == 0 ? "-" : String.format("%.1f%%", 100.0 * a / b); }

    public List<String[]> report(String type) {
        List<String[]> out = new ArrayList<>();
        switch (type) {
            case "funnel" -> {
                long inq = inquiries.count(), conv = inquiries.findBy("status", "Converted").size();
                long ap = apps.findAll().stream().filter(a -> !"Cancelled".equals(a.getStatus()) && !"Draft".equals(a.getStatus())).count(), ac = apps.findBy("status", "Accepted").size(), rs = results.count();
                List<Enrollment> en = enrollments.findAll(); long all = en.stream().filter(e -> !"Cancelled".equals(e.getStatus())).count(), paid = en.stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).count(), cert = en.stream().filter(e -> "Valid".equals(e.getCertificateStatus())).count();
                out.add(row(Lang.t("Stage"), Lang.t("Quantity"), Lang.t("Compared with the previous stage")));
                out.add(row(Lang.t("Advising requests"), inq, "-")); out.add(row(Lang.t("Converted to candidates"), conv, pct(conv, inq)));
                out.add(row(Lang.t("Exam applications"), ap, "-")); out.add(row(Lang.t("Applications accepted"), ac, pct(ac, ap))); out.add(row(Lang.t("With exam results"), rs, pct(rs, ac)));
                out.add(row(Lang.t("Enrolled (seat held or later)"), all, pct(all, rs))); out.add(row(Lang.t("Tuition paid"), paid, pct(paid, all))); out.add(row(Lang.t("Certificate issued"), cert, pct(cert, paid)));
            }
            case "revenue" -> {
                out.add(row(Lang.t("Month"), Lang.t("Exam fees"), Lang.t("Tuition"), Lang.t("Lab package"), Lang.t("Total (USD)")));
                Map<String, Map<String, BigDecimal>> m = new TreeMap<>();
                for (Payment p : payments.findBy("status", "Confirmed")) if (p.getConfirmedAt() != null) m.computeIfAbsent(p.getConfirmedAt().toString().substring(0, 7), k -> new HashMap<>()).merge(p.getFeeType(), p.getAmount(), BigDecimal::add);
                m.forEach((k, v) -> { BigDecimal a = v.getOrDefault("ExamFee", BigDecimal.ZERO), b = v.getOrDefault("Tuition", BigDecimal.ZERO), c = v.getOrDefault("LabPackage", BigDecimal.ZERO); out.add(row(k, a, b, c, a.add(b).add(c))); });
            }
            case "rooms" -> {
                out.add(row(Lang.t("Branch"), Lang.t("Room"), Lang.t("Type"), Lang.t("Capacity"), Lang.t("Class sessions"), Lang.t("Teaching hours")));
                List<ClassSession> all = sessions.findAll().stream().filter(s -> !"Cancelled".equals(s.getStatus()) && s.getRoom() != null).toList();
                for (Room r : rooms.findAll()) { List<ClassSession> l = all.stream().filter(s -> s.getRoom().equals(r)).toList(); out.add(row(r.getBranch().getBranchName(), r.getRoomName(), r.getRoomType(), r.getCapacity(), l.size(), String.format("%.1f", l.stream().mapToLong(s -> java.time.Duration.between(s.getStartTime(), s.getEndTime()).toMinutes()).sum() / 60.0))); }
            }
            case "labs" -> {
                out.add(row("Lab", Lang.t("Time slot"), Lang.t("Seats offered"), Lang.t("Booked"), Lang.t("Present"), Lang.t("Use rate")));
                List<LabBooking> bs = labBookings.findAll(); Map<Room, List<LabSlot>> g = labSlots.findAll().stream().collect(Collectors.groupingBy(LabSlot::getRoom));
                g.forEach((r, l) -> { List<LabBooking> b = bs.stream().filter(x -> l.contains(x.getLabSlot()) && !"Cancelled".equals(x.getStatus())).toList(); long seats = l.stream().mapToLong(LabSlot::getSeats).sum(); out.add(row(r.getRoomName(), l.size(), seats, b.size(), b.stream().filter(x -> "Attended".equals(x.getStatus())).count(), pct(b.size(), seats))); });
            }
            case "faculty" -> {
                out.add(row(Lang.t("Instructor"), Lang.t("Classes"), Lang.t("Sessions taught"), Lang.t("Teaching hours")));
                List<ClassSession> all = sessions.findAll().stream().filter(s -> !"Cancelled".equals(s.getStatus()) && s.getFaculty() != null).toList();
                for (Faculty f : faculties.findAll()) { List<ClassSession> l = all.stream().filter(s -> s.getFaculty().equals(f)).toList(); out.add(row(f.getUser().getFullName(), classes.findBy("faculty", f).size(), l.size(), String.format("%.1f", l.stream().mapToLong(s -> java.time.Duration.between(s.getStartTime(), s.getEndTime()).toMinutes()).sum() / 60.0))); }
            }
            case "classes" -> {
                out.add(row(Lang.t("Class"), Lang.t("Course"), Lang.t("Capacity"), Lang.t("Enrolled"), Lang.t("Fill rate")));
                List<Enrollment> en = enrollments.findAll().stream().filter(e -> "Reserved".equals(e.getStatus()) || "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).toList();
                classes.findAll().stream().map(c -> new Object[]{c, en.stream().filter(e -> e.getClazz().equals(c)).count()}).sorted((a, b) -> Long.compare((Long) b[1], (Long) a[1]))
                        .forEach(x -> { Clazz c = (Clazz) x[0]; out.add(row(c.getClassCode(), c.getSubject().getSubjectName(), c.getCapacity(), x[1], pct((Long) x[1], c.getCapacity()))); });
            }
            default -> { }
        }
        return out;
    }
}
