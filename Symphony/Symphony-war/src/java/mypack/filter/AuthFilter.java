//-------------------------- MAIN ----------------------------//
//  Filename	:	AuthFilter.java
//  Purpose		:	Server-side access control for every protected URL: 1) no valid session -> redirect to login (with the wanted page in ?next=); a link copied to another browser has no session; 2) the account is re-checked in the database on each request (locked / deleted / role changed -> session ended); 3) area by role: /admin Admin, /advisor Advisor, /faculty Faculty, /student Student, /staff Admin+Advisor, /profile.xhtml any role; 4) the permission matrix (UC03.7): a non-admin role whose "view" right is cleared for the function is refused (403); 5) protected pages are sent with no-store so the Back button after logout shows noExamng.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.filter;

import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import mypack.ebeans.AppUser;
import mypack.sbeans.AppUserFacade;
import jakarta.inject.Inject;
import mypack.util.AccessService;
import mypack.util.RememberService;

/**
 * Server-side access control for every protected URL:
 * 1) no valid session -> redirect to login (with the wanted page in ?next=); a link copied to another browser has no session;
 * 2) the account is re-checked in the database on each request (locked / deleted / role changed -> session ended);
 * 3) area by role: /admin Admin, /advisor Advisor, /faculty Faculty, /student Student, /staff Admin+Advisor, /profile.xhtml any role;
 * 4) the permission matrix (UC03.7): a non-admin role whose "view" right is cleared for the function is refused (403);
 * 5) protected pages are sent with no-store so the Back button after logout shows noExamng.
 */
@WebFilter(urlPatterns = {"/admin/*", "/advisor/*", "/faculty/*", "/student/*", "/staff/*", "/profile.xhtml", "/calendar.xhtml", "/dashboard.xhtml"})
public class AuthFilter implements Filter {
    @EJB private AppUserFacade users;
    @EJB private AccessService access;
    @Inject private RememberService remember;


    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req; HttpServletResponse p = (HttpServletResponse) res;
        p.setHeader("Cache-Control", "no-store, no-cache, must-revalidate"); p.setHeader("Pragma", "no-cache"); p.setDateHeader("Expires", 0);
        remember.restore(r, p);   // the order of the filters is not fixed, so it is asked here too
        HttpSession s = r.getSession(false);
        Object role = s == null ? null : s.getAttribute("loginRole"), uid = s == null ? null : s.getAttribute("loginUserId");
        if (role == null || uid == null) { toLogin(r, p, null); return; }
        AppUser u = users.find(uid);
        if (u == null || !"Active".equals(u.getStatus()) || !role.equals(u.getRole())) { s.invalidate(); toLogin(r, p, "locked"); return; }
        String path = r.getServletPath(), area = path.split("/")[1];
        boolean ok = area.equals("dashboard.xhtml") || area.equals("profile.xhtml") || area.equals("calendar.xhtml")
                || (area.equals("staff") ? role.equals("Admin") || role.equals("Advisor") : area.equalsIgnoreCase(role.toString()));
        if (!ok) { p.sendError(403); return; }
        if (!access.allowed(u, AccessService.functionOf(path), "View")) { p.sendError(403); return; }
        chain.doFilter(req, res);
    }

    private void toLogin(HttpServletRequest r, HttpServletResponse p, String reason) throws IOException {
        String next = r.getServletPath() + ("GET".equals(r.getMethod()) && r.getQueryString() != null ? "?" + r.getQueryString() : "");
        p.sendRedirect(r.getContextPath() + "/login.xhtml?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8) + (reason == null ? "" : "&reason=" + reason));
    }
}
