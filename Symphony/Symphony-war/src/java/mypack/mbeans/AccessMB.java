//-------------------------- MAIN ----------------------------//
//  Filename	:	AccessMB.java
//  Purpose		:	UC03.7 Rights of the logged-in user on the current page.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import java.util.function.Function;
import mypack.ebeans.Branch;
import mypack.util.AccessService;

/** UC03.7 Rights of the logged-in user on the current page: used by the action check, CrudBase and the staff lists. */
@Named("accessMB")
@RequestScoped
public class AccessMB {
    @EJB private AccessService service;
    @Inject private AuthMB auth;
    private Boolean scoped;

    private String code() {
        FacesContext fc = FacesContext.getCurrentInstance();
        return fc == null || fc.getViewRoot() == null ? null : AccessService.functionOf(fc.getViewRoot().getViewId());
    }
    public boolean can(String right) { return service.allowed(auth.getUser(), code(), right); }
    /** Stops a save when the role may not create (new record) or update (saved record). */
    public void requireSave(boolean isNew) {
        if (!can(isNew ? "Create" : "Update")) throw new IllegalArgumentException(isNew ? Lang.t("Your role is not allowed to create this data.") : Lang.t("Your role is not allowed to update this data."));
    }
    public boolean isScoped() { if (scoped == null) scoped = service.branchScoped(auth.getUser(), code()); return scoped; }
    public boolean inScope(Branch b) { return b == null || !isScoped() || b.equals(auth.getUser().getBranch()); }
    /** Keeps the rows of the user's branch when the role is limited to its branch. */
    public <T> List<T> scope(List<T> rows, Function<T, Branch> branchOf) {
        return isScoped() ? rows.stream().filter(r -> inScope(branchOf.apply(r))).toList() : rows;
    }
}
