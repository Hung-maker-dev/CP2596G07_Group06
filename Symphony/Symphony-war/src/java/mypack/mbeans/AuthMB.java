//-------------------------- MAIN ----------------------------//
//  Filename	:	AuthMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import mypack.ebeans.AppUser;
import mypack.ebeans.Student;
import mypack.sbeans.AppUserFacade;
import mypack.sbeans.StudentFacade;
import mypack.util.PasswordUtil;
import mypack.util.RememberService;

@Named("authMB")
@SessionScoped
public class AuthMB implements Serializable {
    @EJB private AppUserFacade userFacade;
    @EJB private StudentFacade studentFacade;
    @Inject private RememberService remember;

    private String Email, password;
    private String regName, regEmail, regPhone, regPassword, regConfirm, verifyCode;
    private boolean awaitingVerify, keep;
    private AppUser user;

    private void error(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, null)); }
    /** Shows the mistake under the field with this client id. */
    private void error(String field, String m) { FacesContext.getCurrentInstance().addMessage(field, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, m)); }
    private void info(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, m, null)); }

    private static final java.util.Map<String, long[]> FAILS = new java.util.concurrent.ConcurrentHashMap<>();
    private String next, reason;

    private static String home(String role) { return "/dashboard?faces-redirect=true"; }

    public String login() {
        String key = Email.trim().toLowerCase();
        long now = System.currentTimeMillis();
        long[] f = FAILS.computeIfAbsent(key, k -> new long[2]);
        if (f[1] != 0 && now > f[1]) { f[0] = 0; f[1] = 0; }
        if (f[0] >= 5) { error(Lang.t("Too many failed attempts, please try again in 10 minutes")); return null; }
        AppUser u = userFacade.findBy("email", key).stream().findFirst().orElse(null);
        if (u == null || !PasswordUtil.verify(password, u.getPasswordHash())) {
            f[0]++; if (f[0] >= 5) f[1] = now + 600_000;
            error("loginForm:em", ""); error("loginForm:pw", Lang.t("The email or password is not correct")); return null;
        }
        if ("Locked".equals(u.getStatus())) { error(Lang.t("This account is locked")); return null; }
        if (!Boolean.TRUE.equals(u.getIsEmailVerified())) { error(Lang.t("The email has not been confirmed yet")); return null; }
        FAILS.remove(key);
        password = null;
        jakarta.faces.context.ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpServletRequest req = (HttpServletRequest) ec.getRequest();
        signIn(u, req);
        if (keep) remember.remember(u, req, (HttpServletResponse) ec.getResponse());
        String n = next; next = null;
        if (n != null && (n.equals("/profile.xhtml") || n.matches("^/(admin|staff|advisor|faculty|student)/[\\w/.-]+\\.xhtml(\\?[\\w=&.%-]*)?$"))) {
            String area = n.split("/")[1];
            if (n.startsWith("/profile") || ("staff".equals(area) ? ("Admin".equals(u.getRole()) || "Advisor".equals(u.getRole())) : area.equalsIgnoreCase(u.getRole()))) {
                try { ec.redirect(ec.getRequestContextPath() + n); } catch (java.io.IOException e) { return home(u.getRole()); }
                return null;
            }
        }
        return home(u.getRole());
    }

    /** Puts the user in the session, after a correct password or from a remembered browser. */
    public void signIn(AppUser u, HttpServletRequest req) {
        HttpSession hs = req.getSession(true);
        req.changeSessionId();   // prevents session fixation
        user = u;
        hs.setAttribute("loginRole", u.getRole()); hs.setAttribute("loginUserId", u.getUserID());
    }

    /** Called before the login page renders: a logged-in user goes straight to the home page of the role. */
    public void redirectIfLoggedIn() throws java.io.IOException {
        if (user == null) return;
        jakarta.faces.context.ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.redirect(ec.getRequestContextPath() + "/dashboard.xhtml");
    }
    public String getNext() { return next; } public void setNext(String n) { next = n; }
    public String getReason() { return reason; } public void setReason(String r) { reason = r; }

    public String logout() {
        jakarta.faces.context.ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        remember.forget((HttpServletRequest) ec.getRequest(), (HttpServletResponse) ec.getResponse());
        ec.invalidateSession();
        return "/login?faces-redirect=true";
    }

    public String register() {
        String e = regEmail.trim().toLowerCase();
        if (!e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { error("fr:em", Lang.t("The email is not valid")); return null; }
        if (!regPhone.matches("^[0-9]{9,11}$")) { error("fr:ph", Lang.t("The phone number must have 9-11 digits")); return null; }
        if (!regPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { error("fr:p1", Lang.t("The password must have at least 8 characters, with upper-case and lower-case letters and digits")); return null; }
        if (!regPassword.equals(regConfirm)) { error("fr:p2", Lang.t("The passwords do not match")); return null; }
        if (userFacade.existsBy("email", e, "userID", null)) { error("fr:em", Lang.t("This email is already registered")); return null; }
        AppUser u = new AppUser();
        u.setEmail(e); u.setFullName(regName.trim()); u.setPhone(regPhone); u.setRole("Student");
        u.setPasswordHash(PasswordUtil.hash(regPassword)); u.setIsEmailVerified(false);
        u.setVerifyCode(String.format("%06d", new java.security.SecureRandom().nextInt(1_000_000)));
        userFacade.create(u);
        awaitingVerify = true;
        info(Lang.t("A confirmation code has been sent to your email (development: see the VerifyCode column in the AppUser table)"));
        return null;
    }

    public String verify() {
        AppUser u = userFacade.findBy("email", regEmail.trim().toLowerCase()).stream().findFirst().orElse(null);
        if (u == null || u.getVerifyCode() == null || !u.getVerifyCode().equals(verifyCode.trim())) { error("fv:vc", Lang.t("The confirmation code is not correct")); return null; }
        u.setIsEmailVerified(true); u.setVerifyCode(null); userFacade.edit(u);
        Student s = new Student();
        s.setUser(u);
        s.setStudentCode("SV" + String.format("%06d", u.getUserID()));
        studentFacade.create(s);
        awaitingVerify = false;
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        info(Lang.t("Your email is confirmed, please log in"));
        return "/login?faces-redirect=true";
    }

    /** The home page is for visitors: a signed-in user goes to the own dashboard. */
    public String home() { return isLoggedIn() ? "/dashboard?faces-redirect=true" : null; }
    public boolean isLoggedIn() { return user != null; }
    public boolean hasRole(String... roles) { if (user == null) return false; for (String r : roles) if (r.equals(user.getRole())) return true; return false; }
    public void refresh(AppUser u) { user = u; }
    public AppUser getUser() { return user; }
    public boolean isAwaitingVerify() { return awaitingVerify; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public boolean isKeep() { return keep; } public void setKeep(boolean v) { keep = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public String getRegName() { return regName; } public void setRegName(String v) { regName = v; }
    public String getRegEmail() { return regEmail; } public void setRegEmail(String v) { regEmail = v; }
    public String getRegPhone() { return regPhone; } public void setRegPhone(String v) { regPhone = v; }
    public String getRegPassword() { return regPassword; } public void setRegPassword(String v) { regPassword = v; }
    public String getRegConfirm() { return regConfirm; } public void setRegConfirm(String v) { regConfirm = v; }
    public String getVerifyCode() { return verifyCode; } public void setVerifyCode(String v) { verifyCode = v; }
}
