//-------------------------- MAIN ----------------------------//
//  Filename	:	PayTuitionMB.java
//  Purpose		:	UC30.2 Pay Tuition Fees and UC30.3 View Payment History and Receipts (Student).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import mypack.util.AuditService;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC30.2 Pay Tuition Fees and UC30.3 View Payment History and Receipts (Student). */
@Named("payMyMB")
@ViewScoped
public class PayTuitionMB implements Serializable {
    @EJB private StudentFacade students;
    @EJB private EnrollmentFacade enrollments;
    @EJB private PaymentFacade payments;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Enrollment enrollment;
    private String method = "Cash", ref, bank;
    private transient Part proofFile;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    public List<Enrollment> getPayable() {
        Student s = me(); if (s == null) return List.of();
        return enrollments.findBy("student", s).stream().filter(e -> "Reserved".equals(e.getStatus())).toList();
    }
    public List<Payment> getHistory() {
        Student s = me(); if (s == null) return List.of();
        return payments.findBy("student", s).stream().sorted(Comparator.comparing(Payment::getPaymentID).reversed()).toList();
    }
    public String submit() {
        Student s = me();
        if (s == null || enrollment == null) { msg(false, Lang.t("Please select the enrollment to pay for")); return null; }
        Enrollment e = enrollments.find(enrollment.getEnrollmentID());
        if (!e.getStudent().equals(s) || !"Reserved".equals(e.getStatus())) { msg(false, Lang.t("This enrollment cannot be paid")); return null; }
        if (!e.getPaymentDeadline().isAfter(LocalDateTime.now())) { msg(false, Lang.t("The tuition deadline has passed (tuition is due at least 1 day before the class starts)")); return null; }
        if (payments.findBy("enrollment", e).stream().anyMatch(p -> "Pending".equals(p.getStatus()) || "Confirmed".equals(p.getStatus()))) { msg(false, Lang.t("This enrollment already has a payment that is pending or confirmed")); return null; }
        boolean needRef = !"Cash".equals(method);
        if (needRef && (ref == null || ref.isBlank() || bank == null || bank.isBlank())) { msg(false, Lang.t("A DD/cheque payment needs a reference number and a bank name")); return null; }
        if (ref != null && !ref.isBlank() && !ref.matches("^[A-Za-z0-9-]{3,50}$")) { msg(false, Lang.t("The reference number can only contain letters, digits, and hyphens (3-50 characters)")); return null; }
        Payment p = new Payment(); p.setStudent(s); p.setBranch(e.getClazz().getBranch()); p.setFeeType("Tuition"); p.setEnrollment(e);
        p.setAmount(e.getTuitionFee()); p.setMethod(method); p.setReferenceNo(ref == null || ref.isBlank() ? null : ref); p.setBankName(bank == null || bank.isBlank() ? null : bank);
        String storedProof = null;
        try { storedProof = FileStore.saveProof(proofFile); p.setProofUrl(storedProof); payments.create(p); audit.record(auth.getUser(), "Create", p, "FeeType=" + p.getFeeType() + "; Amount=" + p.getAmount()); }
        catch (IOException | RuntimeException ex) { FileStore.delete(storedProof); msg(false, Lang.t("The payment proof could not be sent: ") + ex.getMessage()); return null; }
        enrollment = null; ref = bank = null; proofFile = null; method = "Cash";
        msg(true, Lang.t("Payment details sent, waiting for an advisor to confirm")); return null;
    }
    public Enrollment getEnrollment() { return enrollment; } public void setEnrollment(Enrollment v) { enrollment = v; }
    public String getMethod() { return method; } public void setMethod(String v) { method = v; }
    public String getRef() { return ref; } public void setRef(String v) { ref = v; }
    public String getBank() { return bank; } public void setBank(String v) { bank = v; }
    public Part getProofFile() { return proofFile; } public void setProofFile(Part v) { proofFile = v; }
    public String getProofAccept() { return FileStore.PROOF_ACCEPT; }
}
