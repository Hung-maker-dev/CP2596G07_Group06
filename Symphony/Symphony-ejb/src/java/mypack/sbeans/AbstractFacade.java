//-------------------------- MAIN ----------------------------//
//  Filename	:	AbstractFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import mypack.util.Lang;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractFacade<T> {

    private final Class<T> entityClass;
    public AbstractFacade(Class<T> entityClass) { this.entityClass = entityClass; }
    protected abstract EntityManager getEntityManager();

    public void create(T e) { getEntityManager().persist(e); }
    /** Creates the record and gives it its id at once, for a method that then stores rows that point to it. */
    public void createWithId(T e) { getEntityManager().persist(e); getEntityManager().flush(); }
    public T edit(T e) { return getEntityManager().merge(e); }
    public void remove(T e) { EntityManager em = getEntityManager(); em.remove(em.merge(e)); }
    public T find(Object id) { return getEntityManager().find(entityClass, id); }

    public List<T> findAll() {
        return getEntityManager().createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass).getResultList();
    }
    public List<T> findRange(int[] range) {
        return getEntityManager().createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                .setFirstResult(range[0]).setMaxResults(range[1] - range[0] + 1).getResultList();
    }
    public int count() {
        return getEntityManager().createQuery("SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e", Long.class).getSingleResult().intValue();
    }

    /** Number of rows in other tables that still reference the row (blocks deletion). */
    public long countReferences(Object id) { return 0; }

    protected long cnt(String jpql, Object id) {
        return getEntityManager().createQuery(jpql, Long.class).setParameter("id", id).getSingleResult();
    }

    /** Returns null when deleted, otherwise a message explaining why it cannot be deleted. */
    public String deleteSafely(Object id) {
        T e = find(id);
        if (e == null) return Lang.t("This record no longer exists");
        long n = countReferences(id);
        if (n > 0) return Lang.t("Cannot delete: ") + n + Lang.t(" related records still use it");
        remove(e);
        return null;
    }

    public List<T> findBy(String field, Object value) {
        return getEntityManager().createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e WHERE e." + field + " = :v", entityClass)
                .setParameter("v", value).getResultList();
    }

    public boolean existsBy(String field, Object value, String idField, Object excludeId) {
        String q = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e WHERE e." + field + " = :v"
                + (excludeId != null ? " AND e." + idField + " <> :id" : "");
        TypedQuery<Long> t = getEntityManager().createQuery(q, Long.class).setParameter("v", value);
        if (excludeId != null) t.setParameter("id", excludeId);
        return t.getSingleResult() > 0;
    }

    public List<T> search(String keyword, int first, int max, String... fields) {
        String w = java.util.Arrays.stream(fields).map(f -> "LOWER(e." + f + ") LIKE :k").collect(Collectors.joining(" OR "));
        TypedQuery<T> t = getEntityManager().createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e" + (keyword == null || keyword.isBlank() ? "" : " WHERE " + w), entityClass);
        if (keyword != null && !keyword.isBlank()) t.setParameter("k", "%" + keyword.trim().toLowerCase() + "%");
        return t.setFirstResult(first).setMaxResults(max).getResultList();
    }
}
