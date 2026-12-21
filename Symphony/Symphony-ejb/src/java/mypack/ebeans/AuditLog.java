//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditLog.java
//  Purpose		:	Entity ánh xạ bảng cơ sở dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.ebeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "AuditLog")
public class AuditLog implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LogID")
    private Integer logID;

    @NotNull(message = "Please select: user")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private AppUser user;

    @NotBlank(message = "Action is required")
    @Size(max = 50, message = "Action can have up to 50 characters")
    @Column(name = "Action", nullable = false, length = 50)
    private String action;

    @NotBlank(message = "Table is required")
    @Size(max = 50, message = "Table can have up to 50 characters")
    @Column(name = "EntityName", nullable = false, length = 50)
    private String entityName;

    @Column(name = "EntityID", nullable = true)
    private Integer entityID;

    @Column(name = "OldValue", nullable = true)
    private String oldValue;

    @Column(name = "NewValue", nullable = true)
    private String newValue;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public Integer getLogID() { return logID; }
    public void setLogID(Integer logID) { this.logID = logID; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }
    public Integer getEntityID() { return entityID; }
    public void setEntityID(Integer entityID) { this.entityID = entityID; }
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(logID); }
    @Override public boolean equals(Object o) { if (!(o instanceof AuditLog x)) return false; return Objects.equals(logID, x.logID); }
    @Override public String toString() { return "AuditLog[" + logID + "]"; }
}
