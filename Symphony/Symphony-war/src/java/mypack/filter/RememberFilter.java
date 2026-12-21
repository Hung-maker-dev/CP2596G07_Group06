//-------------------------- MAIN ----------------------------//
//  Filename	:	RememberFilter.java
//  Purpose		:	Logs a remembered browser in again on every page, the public ones included
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.filter;

import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import mypack.util.RememberService;

/** Logs a remembered browser in again on every page, the public ones included. */
@WebFilter("/*")
public class RememberFilter implements Filter {
    @Inject private RememberService remember;

    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        if (!req.getServletPath().startsWith("/jakarta.faces.resource")) remember.restore(req, (HttpServletResponse) rs);
        chain.doFilter(rq, rs);
    }
}
