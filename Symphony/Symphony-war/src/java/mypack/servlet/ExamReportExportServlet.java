//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamReportExportServlet.java
//  Purpose		:	UC24.6 Export Exam Reports (Advisor, Admin; protected by AuthFilter /staff/ ): CSV of the candidates and results of one exam.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.servlet;

import mypack.util.AccessService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC24.6 Export Exam Reports (Advisor, Admin; protected by AuthFilter /staff/*): CSV of the candidates and results of one exam. */
@WebServlet("/staff/exam-report-export")
public class ExamReportExportServlet extends HttpServlet {
    @EJB private ExamFacade exams;
    @EJB private AppUserFacade users;
    @EJB private AccessService access;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    private static String q(Object o) { return "\"" + (o == null ? "" : o.toString().replace("\"", "\"\"")) + "\""; }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Exam e; try { e = exams.find(Integer.valueOf(req.getParameter("exam"))); } catch (RuntimeException ex) { e = null; }
        if (e == null) { res.sendError(404); return; }
        if (!access.inScope(users.find(req.getSession().getAttribute("loginUserId")), AccessService.functionOf(req.getServletPath()), e.getBranch())) { res.sendError(403); return; }
        res.setContentType("text/csv;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=exam-report-" + e.getExamID() + ".csv");
        PrintWriter w = res.getWriter(); w.write('\uFEFF'); w.println("RollNumber,FullName,Status,Attendance,Score,SuggestedLevel,Passed");
        for (ExamApplication a : apps.findBy("exam", e)) {
            ExamResult r = results.findBy("application", a).stream().findFirst().orElse(null);
            w.println(String.join(",", q(a.getRollNumber()), q(a.getStudent().getUser().getFullName()), q(a.getStatus()), q(a.getAttendanceStatus()), q(r == null ? "" : r.getScore()), q(r == null ? "" : r.getSuggestedLevel()), q(r == null ? "" : r.getIsPassed())));
        }
    }
}
