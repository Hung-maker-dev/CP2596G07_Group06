//-------------------------- MAIN ----------------------------//
//  Filename	:	LoginTokenFacade.java
//  Purpose		:	Creates, checks and removes the tokens of browsers that stay logged in
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.AppUser;
import mypack.ebeans.LoginToken;

/** Tokens of browsers that stay logged in. The cookie holds "selector:secret"; the database holds only the hash of the secret. */
@Stateless
public class LoginTokenFacade extends AbstractFacade<LoginToken> {
    public static final int DAYS = 30;

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public LoginTokenFacade() { super(LoginToken.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    /** Creates a token and returns the value for the cookie. Tokens that are too old are removed at the same time. */
    public String issue(AppUser user) {
        em.createQuery("DELETE FROM LoginToken t WHERE t.expiresAt < :now").setParameter("now", LocalDateTime.now()).executeUpdate();
        String selector = random(12), secret = random(32);
        LoginToken t = new LoginToken();
        t.setUser(em.getReference(AppUser.class, user.getUserID()));
        t.setSelector(selector); t.setValidatorHash(hash(secret)); t.setExpiresAt(LocalDateTime.now().plusDays(DAYS));
        create(t);
        return selector + ":" + secret;
    }

    /** The active user a cookie belongs to, or null when the cookie is wrong, too old or the account may not log in. */
    public AppUser userOf(String cookie) {
        LoginToken t = byCookie(cookie);
        if (t == null || t.getExpiresAt().isBefore(LocalDateTime.now())) return null;
        AppUser u = em.find(AppUser.class, t.getUser().getUserID());
        return u != null && "Active".equals(u.getStatus()) && Boolean.TRUE.equals(u.getIsEmailVerified()) ? u : null;
    }

    /** Forgets one browser (log out). */
    public void revoke(String cookie) { LoginToken t = byCookie(cookie); if (t != null) em.remove(t); }

    /** Forgets every browser of a user (password changed, account locked). */
    public void revokeAll(AppUser user) {
        em.createQuery("DELETE FROM LoginToken t WHERE t.user.userID = :id").setParameter("id", user.getUserID()).executeUpdate();
    }

    private LoginToken byCookie(String cookie) {
        String[] p = cookie == null ? new String[0] : cookie.split(":");
        if (p.length != 2) return null;
        LoginToken t = findBy("selector", p[0]).stream().findFirst().orElse(null);
        return t != null && MessageDigest.isEqual(hash(p[1]).getBytes(StandardCharsets.US_ASCII), t.getValidatorHash().getBytes(StandardCharsets.US_ASCII)) ? t : null;
    }
    private static String random(int bytes) {
        byte[] b = new byte[bytes]; new SecureRandom().nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
    private static String hash(String secret) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
