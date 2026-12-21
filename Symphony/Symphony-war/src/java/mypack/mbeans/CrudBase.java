//-------------------------- MAIN ----------------------------//
//  Filename	:	CrudBase.java
//  Purpose		:	Generic list / search / create / update / delete used by the simple management pages.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import mypack.ebeans.Branch;
import mypack.util.AuditService;
import mypack.sbeans.AbstractFacade;

/** Generic list / search / create / update / delete used by the simple management pages. */
public abstract class CrudBase<T> implements Serializable {
    protected T item;
    protected List<T> list;
    protected String keyword, initialPassword;
    private boolean saveFailed;
    @Inject protected AccessMB access;
    @Inject private AuthMB currentUser;
    @Inject private AuditService auditTrail;

    protected abstract AbstractFacade<T> facade();
    protected abstract T create();
    protected abstract Object idOf(T t);
    protected abstract String idField();
    protected abstract String[] searchFields();
    protected String[] uniqueField() { return null; }          // {property, label}
    protected Object uniqueValue(T t) { return null; }
    protected void beforeSave(T t) { }
    /** Runs after the record is stored (it has its id), for the rows of related tables. */
    protected void afterSave(T t) { }
    /** Order of the list; null keeps the order of the database. */
    protected Comparator<T> order() { return null; }
    /** Records that wait for a decision first, then the newest records first. */
    protected static <E> Comparator<E> waitingFirst(java.util.function.Predicate<E> waiting, java.util.function.Function<E, java.time.LocalDateTime> time, java.util.function.Function<E, Integer> id) {
        return Comparator.comparing((E e) -> !waiting.test(e)).thenComparing(time, Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(id, Comparator.reverseOrder());
    }
    /** Branch that owns the record; null when the record has no branch. */
    protected Branch branchOf(T t) { return null; }

    private boolean inScope(T t) { try { return access.inScope(branchOf(t)); } catch (NullPointerException e) { return true; } }   // a link of a new record is still empty
    /** Writes an action other than create, update and delete to the audit log. */
    protected void audit(String action, T t, String note) { Object id = idOf(t); auditTrail.log(currentUser.getUser(), action, t.getClass().getSimpleName(), id, note); }
    public List<?> options(String key) { return List.of(); }

    @PostConstruct public void init() { item = create(); reload(); }

    protected void msg(boolean ok, String m) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null));
    }

    public String reload() {
        Comparator<T> order = order();
        if (order == null && !access.isScoped()) { list = facade().search(keyword, 0, 500, searchFields()); return null; }
        java.util.stream.Stream<T> rows = facade().search(keyword, 0, Integer.MAX_VALUE, searchFields()).stream().filter(this::inScope);   // sorted before the limit, so a waiting record is never cut off
        list = (order == null ? rows : rows.sorted(order)).limit(500).toList();
        return null;
    }

    public String save() {
        saveFailed = true;
        try {
            boolean isNew = idOf(item) == null || facade().find(idOf(item)) == null;
            access.requireSave(isNew);
            T old = isNew ? null : facade().find(idOf(item));
            if (!inScope(item) || (old != null && !inScope(old))) throw new IllegalArgumentException(Lang.t("You can only work with the data of your own branch."));
            Map<String, String> before = AuditService.values(old);
            String[] u = uniqueField();
            Object v = u == null ? null : uniqueValue(item);
            if (u != null && v != null && facade().existsBy(u[0], v, idField(), idOf(item))) { msg(false, u[1] + Lang.t(" already exists")); return null; }
            beforeSave(item);
            T saved = item;
            if (idOf(item) == null) facade().create(item); else saved = facade().edit(item);
            String entity = saved.getClass().getSimpleName();
            if (isNew) auditTrail.log(currentUser.getUser(), "Create", entity, idOf(saved), AuditService.text(AuditService.values(saved)));
            else auditTrail.logChange(currentUser.getUser(), entity, idOf(saved), before, AuditService.values(saved));
            afterSave(saved);
            msg(true, Lang.t("Saved successfully")); item = create(); initialPassword = null; saveFailed = false; reload();
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (Exception e) { Throwable c = e; while (c.getCause() != null) c = c.getCause(); msg(false, Lang.t("Could not save: ") + c.getMessage()); }
        return null;
    }

    public String edit(T t) { saveFailed = false; item = facade().find(idOf(t)); return null; }
    public String reset() { saveFailed = false; item = create(); initialPassword = null; return null; }
    public String delete(T t) {
        if (!inScope(t)) { msg(false, Lang.t("You can only work with the data of your own branch.")); return null; }
        String before = AuditService.text(AuditService.values(t)), entity = t.getClass().getSimpleName(), err = facade().deleteSafely(idOf(t));
        if (err == null) auditTrail.log(currentUser.getUser(), "Delete", entity, idOf(t), before, null);
        msg(err == null, err == null ? Lang.t("Deleted successfully") : err); reload(); return null;
    }

    /** True when the form shows a stored record. */
    public boolean isEditing() { return item != null && idOf(item) != null; }
    /** The page shows the form while a record is edited or the last save was refused. */
    public boolean isFormOpen() { return isEditing() || saveFailed || FacesContext.getCurrentInstance().isValidationFailed(); }
    public T getItem() { return item; }
    public List<T> getList() { return list; }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
    public String getInitialPassword() { return initialPassword; } public void setInitialPassword(String p) { initialPassword = p; }
}
