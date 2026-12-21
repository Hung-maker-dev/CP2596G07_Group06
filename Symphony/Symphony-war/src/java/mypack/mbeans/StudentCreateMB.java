//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentCreateMB.java
//  Purpose		:	UC04.1 Create Student Record (Advisor, Admin): creates the login account and the student profile.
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
import java.io.Serializable;
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

/** UC04.1 Create Student Record (Advisor, Admin): creates the login account and the student profile. */
@Named("studentNewMB")
@ViewScoped
public class StudentCreateMB implements Serializable {
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    @Inject private AccessMB access;
    @EJB private AppUserFacade users;
    @EJB private StudentFacade students;
    @EJB private BranchFacade branches;
    private String name, Email, phone, address, gender, password;
    private LocalDate dob;
    private Branch branch;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public String save() {
        try {
            if (dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.of(1940, 1, 1))) { msg(false, Lang.t("The date of birth is not valid (it cannot be in the future)")); return null; }
            if (!password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { msg(false, Lang.t("The initial password must have at least 8 characters, with upper-case and lower-case letters and digits")); return null; }
            String e = Email.trim().toLowerCase();
            if (users.existsBy("email", e, "userID", null)) { msg(false, Lang.t("This email already exists")); return null; }
            if (access.isScoped() && branch == null) branch = auth.getUser().getBranch();
            if (!access.inScope(branch)) { msg(false, Lang.t("You can only work with the data of your own branch.")); return null; }
            AppUser u = new AppUser(); u.setEmail(e); u.setFullName(name.trim()); u.setPhone(phone); u.setRole("Student"); u.setBranch(branch);
            u.setPasswordHash(PasswordUtil.hash(password)); u.setIsEmailVerified(true); users.create(u);
            Student s = new Student(); s.setUser(u); s.setStudentCode("SV" + String.format("%06d", u.getUserID()));
            s.setDateOfBirth(dob); s.setGender(gender); s.setAddress(address); students.create(s);
            audit.record(auth.getUser(), "Create", s, AuditService.text(AuditService.values(s)));
            msg(true, Lang.t("Student profile created: ") + s.getStudentCode());
            name = Email = phone = address = gender = password = null; dob = null; branch = null;
        } catch (Exception ex) { Throwable t = ex; while (t.getCause() != null) t = t.getCause(); msg(false, Lang.t("Could not save: ") + t.getMessage()); }
        return null;
    }
    public List<Branch> getBranches() { return access.scope(branches.findBy("status", "Active"), b -> b); }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public String getAddress() { return address; } public void setAddress(String v) { address = v; }
    public String getGender() { return gender; } public void setGender(String v) { gender = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public LocalDate getDob() { return dob; } public void setDob(LocalDate v) { dob = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
}
