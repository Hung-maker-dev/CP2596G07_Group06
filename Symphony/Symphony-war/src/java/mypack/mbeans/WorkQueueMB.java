//-------------------------- MAIN ----------------------------//
//  Filename	:	WorkQueueMB.java
//  Purpose		:	UC09, UC13, UC21, UC23, UC30 Numbers of records that wait for an advisor (menu and dashboard).
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.AccessService;

/** Records that wait for an advisor: UC21 applications, UC30 payments and overdue tuition, UC09 inquiries, UC23 rechecks. */
@Named("workQueueMB")
@RequestScoped
public class WorkQueueMB {
    @EJB private ExamApplicationFacade applicationFacade;
    @EJB private PaymentFacade paymentFacade;
    @EJB private InquiryFacade inquiryFacade;
    @EJB private ExamResultFacade resultFacade;
    @EJB private EnrollmentFacade enrollmentFacade;
    @EJB private AccessService service;
    @Inject private AuthMB auth;
    private Long applications, payments, inquiries, rechecks, overdue;

    /** Counts only the branch of the advisor when the function is limited to the own branch, like the list pages do. */
    private <T> long count(String page, List<T> rows, Function<T, Branch> branchOf) {
        if (!service.branchScoped(auth.getUser(), AccessService.functionOf(page))) return rows.size();
        return rows.stream().filter(row -> branchOf.apply(row) == null || branchOf.apply(row).equals(auth.getUser().getBranch())).count();
    }
    public long getApplications() {
        if (applications == null) applications = count("/advisor/applications.xhtml", applicationFacade.findBy("status", "PendingPayment"), a -> a.getExam().getBranch());
        return applications;
    }
    public long getPayments() {
        if (payments == null) payments = count("/advisor/payments.xhtml", paymentFacade.findBy("status", "Pending"), Payment::getBranch);
        return payments;
    }
    public long getInquiries() {
        if (inquiries == null) inquiries = count("/advisor/inquiries.xhtml", inquiryFacade.findBy("status", "New"), Inquiry::getBranch);
        return inquiries;
    }
    public long getRechecks() {
        if (rechecks == null) rechecks = count("/advisor/rechecks.xhtml", resultFacade.findBy("recheckStatus", "Pending"), r -> r.getApplication().getExam().getBranch());
        return rechecks;
    }
    public long getOverdue() {
        if (overdue == null) overdue = count("/advisor/overdue.xhtml", enrollmentFacade.findBy("status", "Reserved").stream().filter(e -> e.getPaymentDeadline().isBefore(LocalDateTime.now())).toList(), e -> e.getClazz().getBranch());
        return overdue;
    }
}
