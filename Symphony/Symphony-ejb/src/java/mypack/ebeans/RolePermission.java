//-------------------------- MAIN ----------------------------//
//  Filename	:	RolePermission.java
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
@Table(name = "RolePermission")
@IdClass(RolePermission.Pk.class)
public class RolePermission implements Serializable {

    @Id
    @NotBlank(message = "Role is required")
    @Size(max = 10, message = "Role can have up to 10 characters")
    @Pattern(regexp = "^(Student|Faculty|Advisor|Admin)$", message = "Role is not valid")
    @Column(name = "Role", nullable = false, length = 10)
    private String role;

    @Id
    @NotBlank(message = "Function code is required")
    @Size(max = 10, message = "Function code can have up to 10 characters")
    @Column(name = "FunctionCode", nullable = false, length = 10)
    private String functionCode;

    @Column(name = "CanView", nullable = false)
    private Boolean canView = false;

    @Column(name = "CanCreate", nullable = false)
    private Boolean canCreate = false;

    @Column(name = "CanUpdate", nullable = false)
    private Boolean canUpdate = false;

    @Column(name = "CanDelete", nullable = false)
    private Boolean canDelete = false;

    @Column(name = "BranchScoped", nullable = false)
    private Boolean branchScoped = true;

    public RolePermission() {}

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getFunctionCode() { return functionCode; }
    public void setFunctionCode(String functionCode) { this.functionCode = functionCode; }
    public Boolean getCanView() { return canView; }
    public void setCanView(Boolean canView) { this.canView = canView; }
    public Boolean getCanCreate() { return canCreate; }
    public void setCanCreate(Boolean canCreate) { this.canCreate = canCreate; }
    public Boolean getCanUpdate() { return canUpdate; }
    public void setCanUpdate(Boolean canUpdate) { this.canUpdate = canUpdate; }
    public Boolean getCanDelete() { return canDelete; }
    public void setCanDelete(Boolean canDelete) { this.canDelete = canDelete; }
    public Boolean getBranchScoped() { return branchScoped; }
    public void setBranchScoped(Boolean branchScoped) { this.branchScoped = branchScoped; }

    @Override public int hashCode() { return Objects.hash(role, functionCode); }
    @Override public boolean equals(Object o) { if (!(o instanceof RolePermission x)) return false; return Objects.equals(role, x.role) && Objects.equals(functionCode, x.functionCode); }
    @Override public String toString() { return "RolePermission[" + role + "," + functionCode + "]"; }

    public static class Pk implements Serializable {
        public String role;
        public String functionCode;
        public Pk() {}
        public Pk(String role, String functionCode) { this.role = role; this.functionCode = functionCode; }
        @Override public int hashCode() { return Objects.hash(role, functionCode); }
        @Override public boolean equals(Object o) { if (!(o instanceof Pk x)) return false; return Objects.equals(role, x.role) && Objects.equals(functionCode, x.functionCode); }
    }
}
