//-------------------------- MAIN ----------------------------//
//  Filename	:	LoginToken.java
//  Purpose		:	Entity of the table LoginToken: one browser that stays logged in
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.ebeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/** One browser that stays logged in. Only the hash of the secret in the cookie is stored. */
@Entity
@Table(name = "LoginToken")
public class LoginToken implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TokenID")
    private Integer tokenID;

    @NotNull(message = "Please select: user")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private AppUser user;

    @NotBlank(message = "Selector is required")
    @Size(max = 32, message = "Selector can have up to 32 characters")
    @Column(name = "Selector", nullable = false, length = 32)
    private String selector;

    @NotBlank(message = "Hash is required")
    @Size(max = 64, message = "Hash can have up to 64 characters")
    @Column(name = "ValidatorHash", nullable = false, length = 64)
    private String validatorHash;

    @NotNull(message = "Expiry time is required")
    @Column(name = "ExpiresAt", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LoginToken() {}

    public Integer getTokenID() { return tokenID; }
    public void setTokenID(Integer tokenID) { this.tokenID = tokenID; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public String getSelector() { return selector; }
    public void setSelector(String selector) { this.selector = selector; }
    public String getValidatorHash() { return validatorHash; }
    public void setValidatorHash(String validatorHash) { this.validatorHash = validatorHash; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hashCode(tokenID); }
    @Override public boolean equals(Object o) { return o instanceof LoginToken t && tokenID != null && tokenID.equals(t.tokenID); }
    @Override public String toString() { return "LoginToken[" + tokenID + "]"; }
}
