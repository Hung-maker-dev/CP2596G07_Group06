//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamApplicationMB.java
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

@Named("appReviewMB")
@ViewScoped
public class ExamApplicationMB extends CrudBase<ExamApplication> {
    @EJB private ExamApplicationFacade facade;

    @Override protected AbstractFacade<ExamApplication> facade() { return facade; }
    @Override protected ExamApplication create() { return new ExamApplication(); }
    @Override protected Object idOf(ExamApplication t) { return t.getApplicationID(); }
    @Override protected String idField() { return "applicationID"; }
    @Override protected Branch branchOf(ExamApplication t) { return t.getExam().getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","exam.title","rollNumber","status"}; }

    @Override protected java.util.Comparator<ExamApplication> order() { return waitingFirst(p -> isWaiting(p), ExamApplication::getCreatedAt, ExamApplication::getApplicationID); }

    @Override public List<?> options(String key) {
        return List.of();
    }

    private static boolean isWaiting(ExamApplication a) { return "PendingPayment".equals(a.getStatus()); }
    /** New applications without a decision, shown in their own table above the others. */
    public List<ExamApplication> getWaiting() { return list.stream().filter(ExamApplicationMB::isWaiting).toList(); }
    public List<ExamApplication> getProcessed() { return list.stream().filter(a -> !isWaiting(a)).toList(); }
    /** State of the exam fee: Free, Confirmed (ready to accept), Pending (confirm the payment first) or Unpaid. */
    public String feeState(ExamApplication a) { return feeStates.computeIfAbsent(a.getApplicationID(), id -> findFeeState(a)); }
    private final java.util.Map<Integer, String> feeStates = new java.util.HashMap<>();
    @Override public String reload() { feeStates.clear(); return super.reload(); }
    private String findFeeState(ExamApplication a) {
        if (a.getExam().getExamType().getExamFee().signum() == 0) return "Free";
        List<Payment> paid = payments.findBy("application", a);
        if (paid.stream().anyMatch(p -> "Confirmed".equals(p.getStatus()))) return "Confirmed";
        return paid.stream().anyMatch(p -> "Pending".equals(p.getStatus())) ? "Pending" : "Unpaid";
    }

    @Inject private AuthMB auth;
    @EJB private PaymentFacade payments;
    @Override protected void beforeSave(ExamApplication a) {
        if (!"PendingPayment".equals(a.getStatus())) throw new IllegalArgumentException(Lang.t("Only applications waiting for payment can be processed"));
        if (a.getRejectReason() == null || a.getRejectReason().isBlank()) throw new IllegalArgumentException(Lang.t("Please enter the rejection reason"));
        a.setStatus("Rejected"); a.setReviewedBy(auth.getUser());
    }
    public String accept(ExamApplication i) {
        ExamApplication a = facade.find(i.getApplicationID());
        if (!"PendingPayment".equals(a.getStatus())) { msg(false, Lang.t("This application is not waiting for payment")); return null; }
        if (a.getExam().getExamType().getExamFee().signum() > 0 && payments.findBy("application", a).stream().noneMatch(p -> "Confirmed".equals(p.getStatus()))) {
            msg(false, Lang.t("The exam fee has not been confirmed yet (confirm it in Confirm payments)")); return null;
        }
        a.setStatus("Accepted"); a.setReviewedBy(auth.getUser()); a.setRollNumber(String.format("R%03d%05d", a.getExam().getExamID(), a.getApplicationID()));
        if (a.getExamSession() != null) {
            java.util.Set<Integer> taken = facade.findBy("examSession", a.getExamSession()).stream().filter(x -> "Accepted".equals(x.getStatus())).map(ExamApplication::getSeatNumber).collect(java.util.stream.Collectors.toSet());
            int seat = 1; while (taken.contains(seat)) seat++;
            a.setSeatNumber(seat);
        }
        facade.edit(a); audit("Accept", a, "RollNumber=" + a.getRollNumber()); msg(true, Lang.t("Accepted, candidate number ") + a.getRollNumber()); reload(); return null;
    }
}
