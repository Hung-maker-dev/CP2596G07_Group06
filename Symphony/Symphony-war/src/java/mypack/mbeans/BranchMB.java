//-------------------------- MAIN ----------------------------//
//  Filename	:	BranchMB.java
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

@Named("branchMB")
@ViewScoped
public class BranchMB extends CrudBase<Branch> {
    @EJB private BranchFacade facade;

    @Override protected AbstractFacade<Branch> facade() { return facade; }
    @Override protected Branch create() { return new Branch(); }
    @Override protected Object idOf(Branch t) { return t.getBranchID(); }
    @Override protected String idField() { return "branchID"; }
    @Override protected String[] searchFields() { return new String[]{"branchName","address"}; }
    @Override protected String[] uniqueField() { return new String[]{"branchName", Lang.t("Branch name")}; }
    @Override protected Object uniqueValue(Branch t) { return t.getBranchName(); }
    @Override public List<?> options(String key) {
        return List.of();
    }
}
