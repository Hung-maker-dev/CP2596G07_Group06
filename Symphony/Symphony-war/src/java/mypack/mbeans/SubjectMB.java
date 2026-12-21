//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("subjectMB")
@ViewScoped
public class SubjectMB extends CrudBase<Subject> {
    @EJB private SubjectFacade facade;

    @Override protected AbstractFacade<Subject> facade() { return facade; }
    @Override protected Subject create() { return new Subject(); }
    @Override protected Object idOf(Subject t) { return t.getSubjectID(); }
    @Override protected String idField() { return "subjectID"; }
    @Override protected String[] searchFields() { return new String[]{"subjectCode","subjectName","category"}; }
    @Override protected String[] uniqueField() { return new String[]{"subjectCode", Lang.t("Course code")}; }
    @Override protected Object uniqueValue(Subject t) { return t.getSubjectCode(); }
    @Override public List<?> options(String key) {
        return List.of();
    }
}
