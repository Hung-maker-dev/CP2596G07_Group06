//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditLogFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import mypack.ebeans.AppUser;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.AuditLog;

@Stateless
public class AuditLogFacade extends AbstractFacade<AuditLog> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public AuditLogFacade() { super(AuditLog.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    /** Newest entries first; an empty filter is ignored. The end date is included. */
    public List<AuditLog> filter(LocalDate from, LocalDate to, Integer userId, String action, String keyword, int max) {
        String q = "SELECT e FROM AuditLog e WHERE 1 = 1";
        Map<String, Object> p = new HashMap<>();
        if (from != null) { q += " AND e.createdAt >= :f"; p.put("f", from.atStartOfDay()); }
        if (to != null) { q += " AND e.createdAt < :t"; p.put("t", to.plusDays(1).atStartOfDay()); }
        if (userId != null) { q += " AND e.user.userID = :u"; p.put("u", userId); }
        if (action != null && !action.isBlank()) { q += " AND e.action = :a"; p.put("a", action); }
        if (keyword != null && !keyword.isBlank()) { q += " AND (LOWER(e.entityName) LIKE :k OR LOWER(e.oldValue) LIKE :k OR LOWER(e.newValue) LIKE :k)"; p.put("k", "%" + keyword.trim().toLowerCase() + "%"); }
        TypedQuery<AuditLog> t = em.createQuery(q + " ORDER BY e.logID DESC", AuditLog.class);
        p.forEach(t::setParameter);
        return t.setMaxResults(max).getResultList();
    }
    public List<String> actions() { return em.createQuery("SELECT DISTINCT e.action FROM AuditLog e ORDER BY e.action", String.class).getResultList(); }
    public List<AppUser> actors() { return em.createQuery("SELECT u FROM AppUser u WHERE EXISTS (SELECT a FROM AuditLog a WHERE a.user = u) ORDER BY u.fullName", AppUser.class).getResultList(); }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        return c;
    }
}
