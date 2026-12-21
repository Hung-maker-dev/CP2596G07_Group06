//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentExportServlet.java
//  Purpose		:	UC04.5 Export Student Records (CSV that opens in Excel). Protected by AuthFilter (/staff/ ).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.servlet;

import mypack.sbeans.AppUserFacade;
import mypack.ebeans.AppUser;
import mypack.util.AccessService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import mypack.ebeans.Student;
import mypack.sbeans.StudentFacade;

/** UC04.5 Export Student Records (CSV that opens in Excel). Protected by AuthFilter (/staff/*). */
@WebServlet("/staff/students-export")
public class StudentExportServlet extends HttpServlet {
    @EJB private StudentFacade students;
    @EJB private AppUserFacade users;
    @EJB private AccessService access;
    private static String q(Object o) { return "\"" + (o == null ? "" : o.toString().replace("\"", "\"\"")) + "\""; }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/csv;charset=UTF-8"); res.setHeader("Content-Disposition", "attachment; filename=students.csv");
        PrintWriter w = res.getWriter(); w.write('\uFEFF'); w.println("StudentCode,FullName,Email,Phone,DateOfBirth,Gender,Branch,Status");
        AppUser me = users.find(req.getSession().getAttribute("loginUserId"));
        String code = AccessService.functionOf(req.getServletPath());
        for (Student s : students.findAll()) if (access.inScope(me, code, s.getUser().getBranch()))
            w.println(String.join(",", q(s.getStudentCode()), q(s.getUser().getFullName()), q(s.getUser().getEmail()), q(s.getUser().getPhone()), q(s.getDateOfBirth()), q(s.getGender()),
                    q(s.getUser().getBranch() == null ? "" : s.getUser().getBranch().getBranchName()), q(s.getStatus())));
    }
}
