//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamTypeMB.java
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

@Named("examTypeMB")
@ViewScoped
public class ExamTypeMB extends CrudBase<ExamType> {
    @EJB private ExamTypeFacade facade;

    @Override protected AbstractFacade<ExamType> facade() { return facade; }
    @Override protected ExamType create() { return new ExamType(); }
    @Override protected Object idOf(ExamType t) { return t.getExamTypeID(); }
    @Override protected String idField() { return "examTypeID"; }
    @Override protected String[] searchFields() { return new String[]{"typeName"}; }
    @Override protected String[] uniqueField() { return new String[]{"typeName", Lang.t("Exam type name")}; }
    @Override protected Object uniqueValue(ExamType t) { return t.getTypeName(); }
    @Override public List<?> options(String key) {
        return List.of();
    }
}
