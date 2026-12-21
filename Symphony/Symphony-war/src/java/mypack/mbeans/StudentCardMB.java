//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentCardMB.java
//  Purpose		:	UC04.6 View Digital Student ID.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import mypack.ebeans.Student;
import mypack.sbeans.StudentFacade;

/** UC04.6 View Digital Student ID. */
@Named("cardMB")
@RequestScoped
public class StudentCardMB {
    @EJB private StudentFacade students;
    @Inject private AuthMB auth;
    public Student getStudent() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    /** Photo of the logged-in student, uploaded in My Profile; null when there is none. */
    public String getPhotoSrc() {
        Student s = getStudent();
        String url = s == null ? null : s.getUser().getPhotoUrl();
        if (url == null) return null;
        return url.matches("https?://.*") ? url : "/user-photo?id=" + s.getUser().getUserID();   // h:graphicImage adds the context path
    }
}
