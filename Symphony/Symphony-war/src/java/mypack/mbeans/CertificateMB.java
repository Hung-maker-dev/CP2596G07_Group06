//-------------------------- MAIN ----------------------------//
//  Filename	:	CertificateMB.java
//  Purpose		:	UC15.5 Issue or Reissue Certificate, UC15.6 Revoke (Admin); UC15.7 Download (Student, printable); UC15.8 Verify (public).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC15.5 Issue or Reissue Certificate, UC15.6 Revoke (Admin); UC15.7 Download (Student, printable); UC15.8 Verify (public). */
@Named("certMB")
@ViewScoped
public class CertificateMB implements java.io.Serializable {
    @EJB private ClazzFacade classes;
    @EJB private EnrollmentFacade enrollments;
    @EJB private StudentFacade students;
    @EJB private CourseReportService report;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private Clazz cls;
    private String reason, code;
    private Integer id;

    private void msg(boolean ok, String m) { jakarta.faces.context.FacesContext.getCurrentInstance().addMessage(null, new jakarta.faces.application.FacesMessage(ok ? jakarta.faces.application.FacesMessage.SEVERITY_INFO : jakarta.faces.application.FacesMessage.SEVERITY_ERROR, m, null)); }
    public List<Clazz> getClasses() { return classes.findAll().stream().sorted(Comparator.comparing(Clazz::getClassCode)).toList(); }
    public List<Object[]> getRows() {
        if (cls == null) return List.of();
        return enrollments.findBy("clazz", cls).stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).sorted(Comparator.comparing(e -> e.getStudent().getStudentCode())).map(e -> new Object[]{e, report.finalResult(e.getStudent(), cls)}).toList();
    }
    private String newCode() { String c; do { c = "SYM-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); } while (enrollments.existsBy("certificateCode", c, "enrollmentID", null)); return c; }
    private Enrollment mine(Enrollment x) { Enrollment e = enrollments.find(x.getEnrollmentID()); return auth.hasRole("Admin") && cls != null && e.getClazz().equals(cls) ? e : null; }

    public String issue(Enrollment x, boolean again) {
        Enrollment e = mine(x); if (e == null) { msg(false, Lang.t("Not valid")); return null; }
        ExamResult fr = report.finalResult(e.getStudent(), e.getClazz());
        if (fr == null || !Boolean.TRUE.equals(fr.getIsPassed())) { msg(false, Lang.t("The student has not passed the final exam")); return null; }
        if (!again && e.getCertificateCode() != null) { msg(false, Lang.t("The student already has a certificate, use Reissue instead")); return null; }
        if (again && e.getCertificateCode() == null) { msg(false, Lang.t("The student has no certificate to reissue")); return null; }
        e.setCertificateCode(newCode()); e.setCertificateStatus("Valid"); e.setCertificateIssuedAt(LocalDate.now()); e.setCertificateRevokeReason(null); e.setStatus("Completed"); enrollments.edit(e);
        audit.log(auth.getUser(), again ? "Reissue" : "Issue", "Certificate", e.getEnrollmentID(), e.getCertificateCode()); msg(true, Lang.t("Certificate issued: ") + e.getCertificateCode()); return null;
    }
    public String revoke(Enrollment x) {
        Enrollment e = mine(x);
        if (e == null || !"Valid".equals(e.getCertificateStatus())) { msg(false, Lang.t("Only a valid certificate can be revoked")); return null; }
        if (reason == null || reason.trim().length() < 5 || reason.length() > 255) { msg(false, Lang.t("The reason for revoking must have 5 to 255 characters")); return null; }
        e.setCertificateStatus("Revoked"); e.setCertificateRevokeReason(reason.trim()); enrollments.edit(e); audit.log(auth.getUser(), "Revoke", "Certificate", e.getEnrollmentID(), reason.trim()); reason = null; msg(true, Lang.t("Certificate revoked")); return null;
    }
    public List<Enrollment> getMine() { Student s = students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); return s == null ? List.of() : enrollments.findBy("student", s).stream().filter(e -> e.getCertificateCode() != null).toList(); }
    /** Printable certificate: the owner (valid only) or an Admin. */
    public Enrollment getCert() {
        if (id == null) return null; Enrollment e = enrollments.find(id);
        if (e == null || !"Valid".equals(e.getCertificateStatus())) return null;
        return auth.hasRole("Admin") || e.getStudent().getUser().equals(auth.getUser()) ? e : null;
    }
    /** Public verification. */
    public Enrollment getFound() { return code == null || code.isBlank() ? null : enrollments.findBy("certificateCode", code.trim().toUpperCase()).stream().findFirst().orElse(null); }
    public String verify() { if (code == null || !code.trim().matches("^[A-Za-z0-9-]{6,30}$")) { msg(false, Lang.t("The certificate code is not valid")); code = null; } return null; }
    public Clazz getCls() { return cls; } public void setCls(Clazz c) { cls = c; }
    public String getReason() { return reason; } public void setReason(String r) { reason = r; }
    public String getCode() { return code; } public void setCode(String c) { code = c; }
    public Integer getId() { return id; } public void setId(Integer i) { id = i; }
}
