//-------------------------- MAIN ----------------------------//
//  Filename	:	LangFilter.java
//  Purpose		:	Reads the language of the visitor from a cookie. ?lang=vi or ?lang=en on any page changes it.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;
import mypack.util.Lang;

/** Reads the language of the visitor from a cookie. ?lang=vi or ?lang=en on any page changes it. */
@WebFilter("/*")
public class LangFilter implements Filter {
    private static final String COOKIE = "lang";

    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        String query = req.getQueryString();
        if ("GET".equals(req.getMethod()) && query != null) {
            String wanted = Arrays.stream(query.split("&")).filter(p -> p.equals("lang=vi") || p.equals("lang=en")).map(p -> p.substring(5)).reduce((a, b) -> b).orElse(null);
            if (wanted != null) {
                Cookie c = new Cookie(COOKIE, wanted);
                c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath()); c.setMaxAge(365 * 24 * 3600); c.setHttpOnly(true); c.setAttribute("SameSite", "Lax");
                res.addCookie(c);
                String rest = Arrays.stream(query.split("&")).filter(p -> !p.startsWith("lang=")).collect(Collectors.joining("&"));
                res.sendRedirect(req.getContextPath() + req.getServletPath() + (rest.isEmpty() ? "" : "?" + rest)); return;
            }
        }
        Lang.use(req.getCookies() == null ? Lang.EN : Arrays.stream(req.getCookies()).filter(c -> COOKIE.equals(c.getName())).map(Cookie::getValue).findFirst().orElse(Lang.EN));
        try { chain.doFilter(rq, rs); } finally { Lang.clear(); }
    }
}
