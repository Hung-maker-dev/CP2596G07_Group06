//-------------------------- MAIN ----------------------------//
//  Filename	:	InquiryPublicMB.java
//  Purpose		:	UC09.1 Send Inquiry (visitor, no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC09.1 Send Inquiry (visitor, no login). */
@Named("inquiryPublicMB")
@ViewScoped
public class InquiryPublicMB implements Serializable {
    @EJB private InquiryFacade inquiryFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private SubjectFacade subjectFacade;
    private String name, Email, phone, message;
    private Branch branch;
    private Subject subject;

    /** ?course= comes from the course page: the course is already chosen. */
    @jakarta.annotation.PostConstruct
    public void init() {
        String id = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("course");
        if (id != null && id.matches("\\d{1,9}")) subject = getSubjects().stream().filter(s -> s.getSubjectID().equals(Integer.valueOf(id))).findFirst().orElse(null);
    }

    private void err(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, null)); }

    public String send() {
        if (!Email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { err(Lang.t("The email is not valid")); return null; }
        if (phone != null && !phone.isBlank() && !phone.matches("^[0-9]{9,11}$")) { err(Lang.t("The phone number must have 9-11 digits")); return null; }
        Inquiry q = new Inquiry();
        q.setFullName(name.trim()); q.setEmail(Email.trim()); q.setPhone(phone == null || phone.isBlank() ? null : phone);
        q.setBranch(branch); q.setSubject(subject); q.setMessage(message.trim());
        inquiryFacade.create(q);
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, Lang.t("Thank you, we will contact you soon"), null));
        name = Email = phone = message = null; branch = null; subject = null;
        return null;
    }
    public List<Branch> getBranches() { return branchFacade.findBy("status", "Active"); }
    public List<Subject> getSubjects() { return subjectFacade.findBy("status", "Published"); }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public String getMessage() { return message; } public void setMessage(String v) { message = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
    public Subject getSubject() { return subject; } public void setSubject(Subject v) { subject = v; }
}
