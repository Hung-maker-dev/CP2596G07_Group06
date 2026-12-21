//-------------------------- MAIN ----------------------------//
//  Filename	:	RememberService.java
//  Purpose		:	"Keep me logged in": the cookie of the browser and the log-in without a password
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.*;
import java.util.Arrays;
import mypack.ebeans.AppUser;
import mypack.mbeans.AuthMB;
import mypack.sbeans.LoginTokenFacade;

/** "Keep me logged in": the cookie of the browser and the log-in without a password. */
@ApplicationScoped
public class RememberService {
    private static final String COOKIE = "symphonyLogin";
    private static final int IDLE_SECONDS = 8 * 3600;   // a remembered browser is not logged out after the usual 30 minutes
    @EJB private LoginTokenFacade tokens;
    @Inject private AuthMB auth;

    /** Called after a correct password with the box ticked. */
    public void remember(AppUser user, HttpServletRequest req, HttpServletResponse res) {
        cookie(req, res, tokens.issue(user), LoginTokenFacade.DAYS * 24 * 3600);
        req.getSession().setMaxInactiveInterval(IDLE_SECONDS);
    }

    /** Logs the owner of the cookie in when the request has no logged-in session. */
    public void restore(HttpServletRequest req, HttpServletResponse res) {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("loginUserId") != null) return;
        String value = value(req);
        if (value == null) return;
        AppUser user = tokens.userOf(value);
        if (user == null) { cookie(req, res, "", 0); return; }
        auth.signIn(user, req);
        req.getSession().setMaxInactiveInterval(IDLE_SECONDS);
    }

    /** Called on log out: this browser is forgotten. */
    public void forget(HttpServletRequest req, HttpServletResponse res) {
        String value = value(req);
        if (value == null) return;
        tokens.revoke(value); cookie(req, res, "", 0);
    }

    private static String value(HttpServletRequest req) {
        return req.getCookies() == null ? null : Arrays.stream(req.getCookies()).filter(c -> COOKIE.equals(c.getName())).map(Cookie::getValue).findFirst().orElse(null);
    }
    private static void cookie(HttpServletRequest req, HttpServletResponse res, String value, int seconds) {
        Cookie c = new Cookie(COOKIE, value);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath()); c.setMaxAge(seconds);
        c.setHttpOnly(true); c.setSecure(req.isSecure()); c.setAttribute("SameSite", "Lax");
        res.addCookie(c);
    }
}
