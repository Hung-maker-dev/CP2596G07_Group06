//-------------------------- MAIN ----------------------------//
//  Filename	:	InquiryMB.java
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

@Named("inquiryMB")
@ViewScoped
public class InquiryMB extends CrudBase<Inquiry> {
    @EJB private InquiryFacade facade;
    @EJB private AppUserFacade advisorFacade;

    @Override protected AbstractFacade<Inquiry> facade() { return facade; }
    @Override protected Inquiry create() { return new Inquiry(); }
    @Override protected Object idOf(Inquiry t) { return t.getInquiryID(); }
    @Override protected String idField() { return "inquiryID"; }
    @Override protected Branch branchOf(Inquiry t) { return t.getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"fullName","email","status"}; }

    @Override protected java.util.Comparator<Inquiry> order() { return waitingFirst(p -> "New".equals(p.getStatus()), Inquiry::getCreatedAt, Inquiry::getInquiryID); }

    @Override public List<?> options(String key) {
        if ("advisor".equals(key)) return advisorFacade.findBy("role", "Advisor");
        return List.of();
    }

    @EJB private StudentFacade studentFacade;
    @Override protected void beforeSave(Inquiry q) { if (q.getAssignedTo() != null && "New".equals(q.getStatus())) q.setStatus("Assigned"); }
    public String convert(Inquiry i) {
        try {
            Inquiry c = facade.find(i.getInquiryID());
            if (c.getStudent() != null) { msg(false, Lang.t("This request has already been converted to a candidate")); return null; }
            String em = c.getEmail().trim().toLowerCase();
            if (advisorFacade.existsBy("email", em, "userID", null)) { msg(false, Lang.t("This email already has an account")); return null; }
            String pw = "Symphony@" + String.format("%04d", new java.security.SecureRandom().nextInt(10000));
            AppUser u = new AppUser(); u.setEmail(em); u.setFullName(c.getFullName()); u.setPhone(c.getPhone()); u.setRole("Student"); u.setBranch(c.getBranch());
            u.setPasswordHash(PasswordUtil.hash(pw)); u.setIsEmailVerified(true); advisorFacade.create(u);
            Student s = new Student(); s.setUser(u); s.setStudentCode("SV" + String.format("%06d", u.getUserID())); studentFacade.create(s);
            c.setStudent(s); c.setStatus("Converted"); facade.edit(c); audit("Convert", c, "Student=" + s.getStudentCode());
            msg(true, Lang.t("Candidate profile created. Temporary password: ") + pw);
        } catch (Exception e) { Throwable t = e; while (t.getCause() != null) t = t.getCause(); msg(false, Lang.t("The conversion failed: ") + t.getMessage()); }
        reload(); return null;
    }
}
