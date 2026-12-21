//-------------------------- MAIN ----------------------------//
//  Filename	:	ErrorPageServlet.java
//  Purpose		:	Page for errors: no permission, page not found, page open for too long, server error.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.servlet;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import mypack.util.Lang;

/** Error page in the language of the visitor. It uses no template and no database, so it also works when those fail. */
@WebServlet("/error-page")
public class ErrorPageServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String FILES = "/jakarta.faces.resource/";

    @Override protected void service(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Cookie[] all = req.getCookies();
        Lang.use(all == null ? Lang.EN : Arrays.stream(all).filter(c -> "lang".equals(c.getName())).map(Cookie::getValue).findFirst().orElse(Lang.EN));
        try { write(req, res); } finally { Lang.clear(); }
    }

    private void write(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Object code = req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object uri = req.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        Object type = req.getAttribute(RequestDispatcher.ERROR_EXCEPTION_TYPE);
        boolean expired = type instanceof Class<?> t && "ViewExpiredException".equals(t.getSimpleName());
        int status = expired ? 200 : code instanceof Integer c ? c : 404;
        boolean retry = expired || status >= 500;
        String title, text;
        if (expired) { title = "This page was open for too long"; text = "Nothing was sent. Open the page again and repeat the last step."; }
        else if (status == 403) { title = "You do not have access to this page"; text = "Your account cannot open this function. Ask an administrator if you need it."; }
        else if (status == 404) { title = "We cannot find this page"; text = "The address may be wrong, or the page was moved."; }
        else { title = "Something went wrong on our side"; text = "Your last step may not have been saved. Try again in a few minutes."; }

        String root = req.getContextPath(), home = root + "/index.xhtml";
        String first = retry ? link(uri == null ? home : uri.toString(), "Open the page again", "btn accent") : link(home, "Home page", "btn accent");
        String second = retry ? link(home, "Home page", "btn sec") : link("javascript:history.back()", "Go back", "btn sec");
        res.setStatus(status);
        res.setContentType("text/html;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        res.getWriter().write("<!DOCTYPE html><html lang=\"" + Lang.current() + "\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + Lang.t(title) + " - Symphony Limited</title>"
                + "<link rel=\"icon\" href=\"" + root + FILES + "images/favicon.png.xhtml\"><link rel=\"stylesheet\" href=\"" + root + FILES + "css/symphony.css.xhtml?v=30\"></head>"
                + "<body><main class=\"error-page\"><img src=\"" + root + FILES + "images/logo.png.xhtml\" width=\"56\" height=\"56\" alt=\"Symphony Limited\">"
                + "<h1>" + Lang.t(title) + "</h1><p>" + Lang.t(text) + "</p><div class=\"cta-row\">" + first + second + "</div></main></body></html>");
    }

    private static String link(String href, String text, String style) {
        String safe = href.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
        return "<a class=\"" + style + "\" href=\"" + safe + "\">" + Lang.t(text) + "</a>";
    }
}
