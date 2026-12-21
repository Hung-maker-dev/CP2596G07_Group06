//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditService.java
//  Purpose		:	Class tiện ích
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import mypack.ebeans.AppUser;
import mypack.ebeans.AuditLog;
import mypack.sbeans.AuditLogFacade;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Stateless
public class AuditService {
    @EJB private AuditLogFacade facade;
    public void log(AppUser user, String action, String entity, Object id, String note) { log(user, action, entity, id, null, note); }
    public void log(AppUser user, String action, String entity, Object id, String oldValue, String newValue) {
        if (user == null) return;
        AuditLog a = new AuditLog(); a.setUser(user); a.setAction(action); a.setEntityName(entity);
        a.setEntityID(id instanceof Integer i ? i : null); a.setOldValue(oldValue); a.setNewValue(newValue); facade.create(a);
    }

    /** Writes an action on an entity; the table name and the id are taken from the entity. */
    public void record(AppUser user, String action, Object entity, String note) {
        String id = entity.toString().replaceAll("^.*\\[(\\d+)]$", "$1");
        log(user, action, entity.getClass().getSimpleName(), id.matches("\\d{1,9}") ? Integer.valueOf(id) : null, note);
    }

    /** Readable properties of an entity, without passwords and secret codes. A linked entity is written as Name[id]. */
    public static Map<String, String> values(Object entity) {
        Map<String, String> out = new TreeMap<>();
        if (entity == null) return out;
        for (Method m : entity.getClass().getMethods()) {
            String n = m.getName();
            if (m.getParameterCount() > 0 || !n.startsWith("get") || n.equals("getClass") || !m.getDeclaringClass().getName().startsWith("mypack.") || n.matches("getPasswordHash|getVerifyCode|getResetToken.*")) continue;
            try { Object v = m.invoke(entity); if (v != null) out.put(n.substring(3), v instanceof BigDecimal b ? b.stripTrailingZeros().toPlainString() : v.toString()); }
            catch (ReflectiveOperationException e) { /* a property that cannot be read is left out */ }
        }
        return out;
    }
    public static String text(Map<String, String> values) { return values.isEmpty() ? null : values.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("; ")); }

    /** Saves only the properties that changed, with the value before and after. Nothing is written when nothing changed. */
    public void logChange(AppUser user, String entity, Object id, Map<String, String> before, Map<String, String> after) {
        Map<String, String> o = new TreeMap<>(), n = new TreeMap<>(); Set<String> keys = new TreeSet<>(before.keySet()); keys.addAll(after.keySet());
        for (String k : keys) if (!Objects.equals(before.get(k), after.get(k))) { o.put(k, before.getOrDefault(k, "-")); n.put(k, after.getOrDefault(k, "-")); }
        if (!n.isEmpty()) log(user, "Update", entity, id, text(o), text(n));
    }
}
