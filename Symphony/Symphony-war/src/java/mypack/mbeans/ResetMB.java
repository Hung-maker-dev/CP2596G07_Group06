//-------------------------- MAIN ----------------------------//
//  Filename	:	ResetMB.java
//  Purpose		:	UC02.3 Reset Password: request a token, then set a new password (token valid 30 minutes).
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
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

/** UC02.3 Reset Password: request a token, then set a new password (token valid 30 minutes). */
@Named("resetMB")
@ViewScoped
public class ResetMB implements Serializable {
    @EJB private AppUserFacade users;
    @EJB private LoginTokenFacade tokens;
    private String Email, token, newPw, confirmPw;
    private boolean step2;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    /** Shows the mistake under the field with this client id. */
    private void wrong(String field, String m) { FacesContext.getCurrentInstance().addMessage(field, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, m)); }
    private AppUser byEmail() { return users.findBy("email", Email.trim().toLowerCase()).stream().findFirst().orElse(null); }
    public String request() {
        AppUser u = byEmail();
        if (u != null) { u.setResetToken(UUID.randomUUID().toString().substring(0, 8)); u.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30)); users.edit(u); }
        step2 = true; msg(true, Lang.t("If the email exists, a password reset code has been sent (development: see the ResetToken column in the AppUser table)")); return null;
    }
    public String reset() {
        AppUser u = byEmail();
        if (u == null || u.getResetToken() == null || !u.getResetToken().equals(token.trim()) || u.getResetTokenExpiry().isBefore(LocalDateTime.now())) { wrong("fp:tk", Lang.t("The code is not correct or has expired")); return null; }
        if (!newPw.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { wrong("fp:p1", Lang.t("The new password must have at least 8 characters, with upper-case and lower-case letters and digits")); return null; }
        if (!newPw.equals(confirmPw)) { wrong("fp:p2", Lang.t("The passwords do not match")); return null; }
        u.setPasswordHash(PasswordUtil.hash(newPw)); u.setResetToken(null); u.setResetTokenExpiry(null); users.edit(u); tokens.revokeAll(u);
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        msg(true, Lang.t("Password reset, please log in")); return "/login?faces-redirect=true";
    }
    public boolean isStep2() { return step2; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getToken() { return token; } public void setToken(String v) { token = v; }
    public String getNewPw() { return newPw; } public void setNewPw(String v) { newPw = v; }
    public String getConfirmPw() { return confirmPw; } public void setConfirmPw(String v) { confirmPw = v; }
}
