package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import mypack.ebeans.AppUser;
import mypack.ebeans.Enrollment;
import mypack.ebeans.Payment;
import mypack.sbeans.EnrollmentFacade;
import mypack.sbeans.PaymentFacade;

/** Keeps payment confirmation and tuition enrollment in one container transaction. */
@Stateless
public class PaymentWorkflow {
    @EJB private PaymentFacade payments;
    @EJB private EnrollmentFacade enrollments;

    public Payment confirm(Integer paymentId, AppUser actor) {
        Payment payment = payments.find(paymentId);
        if (payment == null || !"Pending".equals(payment.getStatus())) {
            throw new IllegalStateException(Lang.t("The payment does not exist or has already been processed"));
        }

        LocalDateTime now = LocalDateTime.now();
        if ("Tuition".equals(payment.getFeeType())) {
            Enrollment enrollment = payment.getEnrollment();
            if (enrollment == null || !"Reserved".equals(enrollment.getStatus())) {
                throw new IllegalStateException(Lang.t("The enrollment no longer has a held seat"));
            }
            enrollment.setStatus("Enrolled");
            enrollment.setEnrolledAt(now);
            enrollments.edit(enrollment);
        }

        if ("ExamFee".equals(payment.getFeeType()) && (payment.getApplication() == null || !"PendingPayment".equals(payment.getApplication().getStatus()))) {
            throw new IllegalStateException(Lang.t("The exam application was cancelled or rejected; please reject this payment"));
        }

        payment.setStatus("Confirmed");
        payment.setConfirmedBy(actor);
        payment.setConfirmedAt(now);
        payment.setReceiptNo("RC" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%05d", payment.getPaymentID()));
        payment.setReceiptIssuedAt(now);
        return payments.edit(payment);
    }
}
