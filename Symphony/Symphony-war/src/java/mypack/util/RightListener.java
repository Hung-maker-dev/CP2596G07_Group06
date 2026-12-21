//-------------------------- MAIN ----------------------------//
//  Filename	:	RightListener.java
//  Purpose		:	UC03.7 Checks the create, update or delete right before a page action runs.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.ActionSource2;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ActionListener;
import java.util.Map;
import java.util.Set;
import mypack.mbeans.AccessMB;

/** UC03.7 Every button action passes here: the method name decides which right of the permission matrix is needed. */
public class RightListener implements ActionListener {
    private static final Set<String> READ = Set.of("reload", "reset", "edit", "search", "select", "show", "pick", "preview", "open", "view", "refresh", "run",
            "login", "logout", "register", "verify", "setVi", "setEn", "changePassword");
    private static final Set<String> CREATE = Set.of("create", "upload", "importFile", "issue", "backup", "book", "buy", "apply", "pay", "request", "requestRecheck",
            "send", "start", "submit", "convert", "saveComment", "log");
    private static final Set<String> DELETE = Set.of("delete", "deleteAll");
    /** Methods whose name alone is not enough. */
    private static final Map<String, String> SPECIAL = Map.of("resultEntryMB.save", "Create", "studentNewMB.save", "Create", "assignMB.save", "Update",
            "paperEditMB.save", "Update", "reviewMB.save", "Update", "profileMB.save", "Read");

    private final ActionListener next;
    public RightListener(ActionListener next) { this.next = next; }

    /** Right needed by "#{bean.method(args)}"; an unknown method is treated as an update. */
    public static String rightOf(String expression) {
        String e = expression.replaceAll("^#\\{\\s*|\\s*}$", "").replaceAll("\\(.*", "");
        String method = e.substring(e.lastIndexOf('.') + 1);
        if (SPECIAL.containsKey(e)) return SPECIAL.get(e);
        if (READ.contains(method)) return "Read";
        if (CREATE.contains(method)) return "Create";
        if (DELETE.contains(method)) return "Delete";
        return "save".equals(method) ? "Save" : "Update";
    }

    @Override public void processAction(ActionEvent event) {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (event.getComponent() instanceof ActionSource2 source && source.getActionExpression() != null) {
            String right = rightOf(source.getActionExpression().getExpressionString());
            if (!"Read".equals(right) && !fc.getApplication().evaluateExpressionGet(fc, "#{accessMB}", AccessMB.class).can(right)) {
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, Lang.t("Your role is not allowed to perform this action."), null));
                fc.renderResponse(); return;
            }
        }
        next.processAction(event);
    }
}
