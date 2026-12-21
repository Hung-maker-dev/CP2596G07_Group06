//-------------------------- MAIN ----------------------------//
//  Filename	:	PaymentMB.java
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

@Named("payMB")
@ViewScoped
public class PaymentMB extends CrudBase<Payment> {
    @EJB private PaymentFacade facade;

    @Override protected AbstractFacade<Payment> facade() { return facade; }
    @Override protected Payment create() { return new Payment(); }
    @Override protected Object idOf(Payment t) { return t.getPaymentID(); }
    @Override protected String idField() { return "paymentID"; }
    @Override protected Branch branchOf(Payment t) { return t.getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","feeType","status","receiptNo","referenceNo"}; }

    @Override protected java.util.Comparator<Payment> order() { return waitingFirst(p -> "Pending".equals(p.getStatus()), Payment::getSubmittedAt, Payment::getPaymentID); }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private PaymentWorkflow workflow;
    @Override protected void beforeSave(Payment p) {
        if (!"Pending".equals(p.getStatus())) throw new IllegalArgumentException(Lang.t("Only payments waiting for confirmation can be processed"));
        if (p.getRejectReason() == null || p.getRejectReason().isBlank()) throw new IllegalArgumentException(Lang.t("Please enter the rejection reason"));
        p.setStatus("Rejected"); p.setConfirmedBy(auth.getUser()); p.setConfirmedAt(java.time.LocalDateTime.now());
    }
    public String confirm(Payment i) {
        try {
            Payment p = workflow.confirm(i.getPaymentID(), auth.getUser());
            audit("Confirm", p, "Amount=" + p.getAmount() + "; ReceiptNo=" + p.getReceiptNo());
            msg(true, Lang.t("Confirmed, receipt number ") + p.getReceiptNo());
        } catch (Exception ex) {
            Throwable cause = ex; while (cause.getCause() != null) cause = cause.getCause();   // the container wraps the message in an EJBException
            msg(false, Lang.t("Could not confirm: ") + cause.getMessage());
        }
        reload(); return null;
    }
}
