//-------------------------- MAIN ----------------------------//
//  Filename	:	AppUserMB.java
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

@Named("userMB")
@ViewScoped
public class AppUserMB extends CrudBase<AppUser> {
    @EJB private AppUserFacade facade;
    @EJB private BranchFacade branchFacade;
    @EJB private mypack.sbeans.LoginTokenFacade tokens;

    @Override protected AbstractFacade<AppUser> facade() { return facade; }
    @Override protected AppUser create() { return new AppUser(); }
    @Override protected Object idOf(AppUser t) { return t.getUserID(); }
    @Override protected String idField() { return "userID"; }
    @Override protected String[] searchFields() { return new String[]{"fullName","email","phone"}; }
    @Override protected String[] uniqueField() { return new String[]{"email", "Email"}; }
    @Override protected Object uniqueValue(AppUser t) { return t.getEmail(); }
    @Override public List<?> options(String key) {
        if ("branch".equals(key)) return branchFacade.findAll();
        return List.of();
    }

    @Inject private AuthMB auth;
    @Override protected void beforeSave(AppUser u) {
        if (u.getUserID() != null) return;
        if (initialPassword == null || !initialPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) throw new IllegalArgumentException(Lang.t("The initial password must have at least 8 characters, with upper-case and lower-case letters and digits"));
        u.setPasswordHash(PasswordUtil.hash(initialPassword)); u.setIsEmailVerified(true); u.setEmail(u.getEmail().trim().toLowerCase());
    }
    public String toggleLock(AppUser u) {
        if (u.getUserID().equals(auth.getUser().getUserID())) { msg(false, Lang.t("You cannot lock the account you are signed in with")); return null; }
        AppUser c = facade.find(u.getUserID()); c.setStatus("Locked".equals(c.getStatus()) ? "Active" : "Locked"); facade.edit(c); tokens.revokeAll(c); audit("Locked".equals(c.getStatus()) ? "Lock" : "Unlock", c, c.getEmail()); reload(); return null;
    }
}
