//-------------------------- MAIN ----------------------------//
//  Filename	:	ProfileMB.java
//  Purpose		:	UC03.1 Manage Profile (all roles): personal data and password.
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
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;
import mypack.util.FileStore;

/** UC03.1 Manage Profile (all roles): personal data and password. */
@Named("profileMB")
@ViewScoped
public class ProfileMB implements Serializable {
    @EJB private AppUserFacade users;
    @EJB private LoginTokenFacade tokens;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private AppUser u;
    private transient Part photoFile;
    private String oldPw, newPw, confirmPw;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    @jakarta.annotation.PostConstruct public void init() { u = users.find(auth.getUser().getUserID()); }
    public String save() {
        if (u.getFullName() == null || u.getFullName().isBlank()) { msg(false, Lang.t("The full name is required")); return null; }
        if (u.getPhone() != null && !u.getPhone().isBlank() && !u.getPhone().matches("^[0-9]{9,11}$")) { msg(false, Lang.t("The phone number must have 9-11 digits")); return null; }
        if (u.getPhone() != null && u.getPhone().isBlank()) u.setPhone(null);
        String oldPhoto = u.getPhotoUrl(), newPhoto = null;
        try {
            if (photoFile != null && photoFile.getSize() > 0) { newPhoto = FileStore.saveImage(photoFile); u.setPhotoUrl(newPhoto); }
            u = users.edit(u); auth.refresh(u);
        } catch (IOException | RuntimeException ex) {
            FileStore.delete(newPhoto); u.setPhotoUrl(oldPhoto); msg(false, Lang.t("The profile photo could not be updated: ") + ex.getMessage()); return null;
        }
        if (newPhoto != null && oldPhoto != null && !oldPhoto.equals(newPhoto)) FileStore.delete(oldPhoto);
        photoFile = null; msg(true, Lang.t("Profile updated")); return null;
    }
    public String changePassword() {
        if (!PasswordUtil.verify(oldPw, u.getPasswordHash())) { msg(false, Lang.t("The current password is not correct")); return null; }
        if (!newPw.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { msg(false, Lang.t("The new password must have at least 8 characters, with upper-case and lower-case letters and digits")); return null; }
        if (!newPw.equals(confirmPw)) { msg(false, Lang.t("The passwords do not match")); return null; }
        u.setPasswordHash(PasswordUtil.hash(newPw)); u = users.edit(u); tokens.revokeAll(u); oldPw = newPw = confirmPw = null; audit.record(auth.getUser(), "ChangePassword", u, null); msg(true, Lang.t("Password changed")); return null;
    }
    public AppUser getU() { return u; }
    public Part getPhotoFile() { return photoFile; } public void setPhotoFile(Part v) { photoFile = v; }
    public String getPhotoAccept() { return FileStore.IMAGE_ACCEPT; }
    public String getPhotoSrc() {
        if (u == null || u.getPhotoUrl() == null) return null;
        if (u.getPhotoUrl().startsWith("https://") || u.getPhotoUrl().startsWith("http://")) return u.getPhotoUrl();
        return "/user-photo?id=" + u.getUserID();
    }
    public String getOldPw() { return oldPw; } public void setOldPw(String v) { oldPw = v; }
    public String getNewPw() { return newPw; } public void setNewPw(String v) { newPw = v; }
    public String getConfirmPw() { return confirmPw; } public void setConfirmPw(String v) { confirmPw = v; }
}
