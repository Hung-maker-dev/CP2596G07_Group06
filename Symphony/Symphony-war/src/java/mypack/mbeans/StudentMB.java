//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("studentMB")
@ViewScoped
public class StudentMB extends CrudBase<Student> {
    @EJB private StudentFacade facade;

    @Override protected AbstractFacade<Student> facade() { return facade; }
    @Override protected Student create() { return new Student(); }
    @Override protected Object idOf(Student t) { return t.getStudentID(); }
    @Override protected String idField() { return "studentID"; }
    @Override protected Branch branchOf(Student t) { return t.getUser().getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"studentCode","user.fullName","address"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }
}
