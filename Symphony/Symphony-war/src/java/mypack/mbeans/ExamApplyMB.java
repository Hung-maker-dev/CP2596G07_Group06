//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamApplyMB.java
//  Purpose		:	UC21.1 Apply for Exam, UC21.2 Submit Exam Fee Payment Details, UC21.3 Track Application Status (Student).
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
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC21.1 Apply for Exam, UC21.2 Submit Exam Fee Payment Details, UC21.3 Track Application Status (Student). */
@Named("examApplyMB")
@ViewScoped
public class ExamApplyMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamClassFacade examClasses;
    @EJB private ExamSessionFacade sessions;
    @EJB private ExamApplicationFacade apps;
    @EJB private PaymentFacade payments;
    @EJB private StudentFacade students;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Exam exam;
    private ExamSession session;
    private ExamApplication target;
    private String method = "Cash", ref, bank;
    private transient Part proofFile;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    private static boolean live(ExamApplication a) { return !"Cancelled".equals(a.getStatus()) && !"Rejected".equals(a.getStatus()); }

    public List<Exam> getOpenExams() {
        Student s = me(); if (s == null) return List.of();
        LocalDateTime now = LocalDateTime.now();
        Set<Integer> applied = apps.findBy("student", s).stream().filter(ExamApplyMB::live).map(a -> a.getExam().getExamID()).collect(Collectors.toSet());
        return exams.findBy("status", "Open").stream().filter(e -> e.getRegistrationStart() != null && e.getRegistrationEnd() != null && !now.isBefore(e.getRegistrationStart()) && !now.isAfter(e.getRegistrationEnd()) && !applied.contains(e.getExamID())).toList();
    }
    public long left(ExamSession x) { return x.getCapacity() - apps.findBy("examSession", x).stream().filter(ExamApplyMB::live).count(); }
    public List<ExamSession> getSessions() { return exam == null ? List.of() : sessions.findBy("exam", exam).stream().filter(x -> left(x) > 0).toList(); }
    public List<ExamApplication> getMine() {
        Student s = me(); if (s == null) return List.of();
        return apps.findBy("student", s).stream().sorted(Comparator.comparing(ExamApplication::getApplicationID).reversed()).toList();
    }
    public List<ExamApplication> getPayable() { return getMine().stream().filter(a -> "PendingPayment".equals(a.getStatus())).toList(); }

    public String apply() {
        Student s = me();
        if (s == null || exam == null) { msg(false, Lang.t("Please select an exam")); return null; }
        Exam e = exam.getExamID() == null ? null : exams.find(exam.getExamID()); LocalDateTime now = LocalDateTime.now();
        if (e == null || !"Open".equals(e.getStatus()) || e.getRegistrationStart() == null || e.getRegistrationEnd() == null
                || now.isBefore(e.getRegistrationStart()) || now.isAfter(e.getRegistrationEnd())) { msg(false, Lang.t("This exam is outside its registration period")); return null; }
        List<ExamApplication> old = apps.findBy("student", s).stream().filter(a -> a.getExam().equals(e)).toList();
        if (old.stream().anyMatch(ExamApplyMB::live)) { msg(false, Lang.t("You have already registered for this exam")); return null; }
        // A class may have several registration rounds. A live application in any linked
        // round reserves this student's place in that class and must not be duplicated.
        Set<Integer> linkedClasses = examClasses.findBy("examID", e.getExamID()).stream()
                .map(ExamClass::getClassID).collect(Collectors.toSet());
        boolean alreadyAppliedToClass = apps.findBy("student", s).stream().filter(ExamApplyMB::live)
                .anyMatch(a -> examClasses.findBy("examID", a.getExam().getExamID()).stream()
                        .anyMatch(link -> linkedClasses.contains(link.getClassID())));
        if (!linkedClasses.isEmpty() && alreadyAppliedToClass) {
            msg(false, Lang.t("You have already registered for this class")); return null;
        }
        if ("Offline".equals(e.getMode()) && session == null) { msg(false, Lang.t("Please select an exam session")); return null; }
        if ("Offline".equals(e.getMode())) {
            ExamSession selectedSession = session == null || session.getExamSessionID() == null ? null : sessions.find(session.getExamSessionID());
            if (selectedSession == null || selectedSession.getExam() == null || !e.equals(selectedSession.getExam())) { msg(false, Lang.t("The exam session does not belong to the selected exam")); return null; }
            session = selectedSession;
            if (left(selectedSession) <= 0) { msg(false, Lang.t("The exam session is full")); return null; }
        } else if (session != null) { msg(false, Lang.t("An online exam does not use exam sessions in a room")); return null; }
        ExamApplication a = old.isEmpty() ? new ExamApplication() : old.get(0);
        a.setExam(e); a.setStudent(s); a.setClazz(null); a.setExamSession(session); a.setRejectReason(null); a.setReviewedBy(null); a.setStatus("PendingPayment"); a.setCreatedAt(now);
        if (a.getApplicationID() == null) apps.create(a); else a = apps.edit(a);
        if (e.getExamType().getExamFee().signum() == 0) {
            a.setStatus("Accepted"); a.setRollNumber(String.format("R%03d%05d", e.getExamID(), a.getApplicationID())); apps.edit(a);
            msg(true, Lang.t("This exam is free: accepted, candidate number ") + a.getRollNumber());
        } else msg(true, Lang.t("Application sent. Please pay the exam fee of ") + e.getExamType().getExamFee() + " USD");
        exam = null; session = null; return null;
    }

    public String pay() {
        Student s = me();
        if (s == null || target == null) { msg(false, Lang.t("Please select the application to pay for")); return null; }
        ExamApplication a = apps.find(target.getApplicationID());
        if (!a.getStudent().equals(s) || !"PendingPayment".equals(a.getStatus())) { msg(false, Lang.t("The fee for this application cannot be paid")); return null; }
        if (payments.findBy("application", a).stream().anyMatch(p -> "Pending".equals(p.getStatus()) || "Confirmed".equals(p.getStatus()))) { msg(false, Lang.t("There is already a payment that is pending or confirmed")); return null; }
        if (!"Cash".equals(method) && (ref == null || ref.isBlank() || bank == null || bank.isBlank())) { msg(false, Lang.t("A DD/cheque payment needs a reference number and a bank")); return null; }
        if (ref != null && !ref.isBlank() && !ref.matches("^[A-Za-z0-9-]{3,50}$")) { msg(false, Lang.t("The reference number can only contain letters, digits, and hyphens (3-50 characters)")); return null; }
        Payment p = new Payment(); p.setStudent(s); p.setBranch(a.getExam().getBranch()); p.setFeeType("ExamFee"); p.setApplication(a);
        p.setAmount(a.getExam().getExamType().getExamFee()); p.setMethod(method); p.setReferenceNo(ref == null || ref.isBlank() ? null : ref); p.setBankName(bank == null || bank.isBlank() ? null : bank);
        String storedProof = null;
        try { storedProof = FileStore.saveProof(proofFile); p.setProofUrl(storedProof); payments.create(p); audit.record(auth.getUser(), "Create", p, "FeeType=" + p.getFeeType() + "; Amount=" + p.getAmount()); }
        catch (IOException | RuntimeException ex) { FileStore.delete(storedProof); msg(false, Lang.t("The payment proof could not be sent: ") + ex.getMessage()); return null; }
        target = null; ref = bank = null; proofFile = null; method = "Cash"; msg(true, Lang.t("Payment details sent, waiting for an advisor to confirm")); return null;
    }

    public String cancel(ExamApplication x) {
        ExamApplication a = apps.find(x.getApplicationID());
        if (!a.getStudent().equals(me()) || !"PendingPayment".equals(a.getStatus()) || payments.findBy("application", a).stream().anyMatch(p -> "Confirmed".equals(p.getStatus()))) { msg(false, Lang.t("This application cannot be cancelled")); return null; }
        a.setStatus("Cancelled"); apps.edit(a); msg(true, Lang.t("Application cancelled")); return null;
    }
    public Exam getExam() { return exam; } public void setExam(Exam v) { exam = v; session = null; }
    public ExamSession getSession() { return session; } public void setSession(ExamSession v) { session = v; }
    public ExamApplication getTarget() { return target; } public void setTarget(ExamApplication v) { target = v; }
    public String getMethod() { return method; } public void setMethod(String v) { method = v; }
    public String getRef() { return ref; } public void setRef(String v) { ref = v; }
    public String getBank() { return bank; } public void setBank(String v) { bank = v; }
    public Part getProofFile() { return proofFile; } public void setProofFile(Part v) { proofFile = v; }
    public String getProofAccept() { return FileStore.PROOF_ACCEPT; }
}
