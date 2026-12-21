//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectLevelMB.java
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

@Named("levelMB")
@ViewScoped
public class SubjectLevelMB extends CrudBase<SubjectLevel> {
    @EJB private SubjectLevelFacade facade;
    @EJB private SubjectFacade subjectFacade;

    @Override protected AbstractFacade<SubjectLevel> facade() { return facade; }
    @Override protected SubjectLevel create() { return new SubjectLevel(); }
    @Override protected Object idOf(SubjectLevel t) { return t.getSubjectLevelID(); }
    @Override protected String idField() { return "subjectLevelID"; }
    @Override protected String[] searchFields() { return new String[]{"subject.subjectName","level"}; }

    @Override public List<?> options(String key) {
        if ("subject".equals(key)) return subjectFacade.findAll();
        return List.of();
    }

    @Override protected void beforeSave(SubjectLevel l) {
        for (SubjectLevel o : facade.findBy("subject", l.getSubject()))
            if (o.getLevel().equals(l.getLevel()) && !o.getSubjectLevelID().equals(l.getSubjectLevelID())) throw new IllegalArgumentException(Lang.t("This course already has settings for the level ") + l.getLevel());
        if (l.getMinPlacementScore().compareTo(new java.math.BigDecimal("100")) > 0) throw new IllegalArgumentException(Lang.t("The placement score can be up to 100"));
    }
}
