//-------------------------- MAIN ----------------------------//
//  Filename	:	EnrollmentMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("enrollMB")
@ViewScoped
public class EnrollmentMB extends CrudBase<Enrollment> {
    @EJB private EnrollmentFacade facade;
    @EJB private ClazzFacade clazzFacade;

    @Override protected AbstractFacade<Enrollment> facade() { return facade; }
    @Override protected Enrollment create() { return new Enrollment(); }
    @Override protected Object idOf(Enrollment t) { return t.getEnrollmentID(); }
    @Override protected String idField() { return "enrollmentID"; }
    @Override protected Branch branchOf(Enrollment t) { return t.getClazz().getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","clazz.classCode","status"}; }

    @Override protected java.util.Comparator<Enrollment> order() { return waitingFirst(p -> "Reserved".equals(p.getStatus()), Enrollment::getReservedAt, Enrollment::getEnrollmentID); }

    @Override public List<?> options(String key) {
        if ("clazz".equals(key)) return clazzFacade.findBy("status", "Open");
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private SubjectLevelFacade levels;
    @EJB private SystemParameterFacade params;
    @Override protected void beforeSave(Enrollment e) {
        Clazz c = e.getClazz();
        if (!"Reserved".equals(e.getStatus())) throw new IllegalArgumentException(Lang.t("Only enrollments with a held seat can be changed"));
        if (!"Open".equals(c.getStatus())) throw new IllegalArgumentException(Lang.t("Students can only be placed in a class that is open for registration"));
        long used = facade.findBy("clazz", c).stream().filter(x -> !x.getEnrollmentID().equals(e.getEnrollmentID()) && ("Reserved".equals(x.getStatus()) || "Enrolled".equals(x.getStatus()))).count();
        if (used >= c.getCapacity()) throw new IllegalArgumentException(Lang.t("The class is full"));
        SubjectLevel l = levels.findBy("subject", c.getSubject()).stream().filter(x -> x.getLevel().equals(c.getLevel())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException(Lang.t("Tuition is not set up for this level of the course")));
        e.setTuitionFee(l.getTuitionFee()); e.setConfirmedBy(auth.getUser());
        SystemParameter days = params.find("PaymentDeadlineDays");
        e.setPaymentDeadline(c.getStartDate().atStartOfDay().minusDays(days == null ? 1 : Integer.parseInt(days.getParamValue().trim())));
    }
    public String cancel(Enrollment e) {
        Enrollment c = facade.find(e.getEnrollmentID());
        if (!"Reserved".equals(c.getStatus())) { msg(false, Lang.t("Only enrollments with a held seat can be cancelled")); return null; }
        c.setStatus("Cancelled"); facade.edit(c); audit("Cancel", c, "Status=Cancelled"); reload(); return null;
    }
    public String cancelOverdue() {
        int n = 0;
        for (Enrollment e : access.scope(facade.findBy("status", "Reserved"), this::branchOf)) if (e.getPaymentDeadline().isBefore(java.time.LocalDateTime.now())) { e.setStatus("Cancelled"); facade.edit(e); audit("Cancel", e, "Payment deadline passed"); n++; }
        msg(true, Lang.t("Released ") + n + Lang.t(" overdue seat(s)")); reload(); return null;
    }
}
