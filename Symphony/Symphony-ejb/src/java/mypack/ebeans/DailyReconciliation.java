//-------------------------- MAIN ----------------------------//
//  Filename	:	DailyReconciliation.java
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
@Table(name = "DailyReconciliation")
public class DailyReconciliation implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReconID")
    private Integer reconID;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotNull(message = "Reconciliation date is required")
    @Column(name = "ReconDate", nullable = false)
    private LocalDate reconDate;

    @NotNull(message = "System total is required")
    @DecimalMin(value = "0", inclusive = true, message = "System total is not valid")
    @Column(name = "SystemTotal", nullable = false)
    private BigDecimal systemTotal;

    @NotNull(message = "Actual cash is required")
    @DecimalMin(value = "0", inclusive = true, message = "Actual cash is not valid")
    @Column(name = "ActualCashTotal", nullable = false)
    private BigDecimal actualCashTotal;

    @NotNull(message = "Actual bank amount is required")
    @DecimalMin(value = "0", inclusive = true, message = "Actual bank amount is not valid")
    @Column(name = "ActualBankTotal", nullable = false)
    private BigDecimal actualBankTotal;

    @NotNull(message = "Difference is required")
    @Column(name = "Difference", nullable = false)
    private BigDecimal difference;

    @Size(max = 255, message = "Note can have up to 255 characters")
    @Column(name = "Note", nullable = true, length = 255)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = true)
    private AppUser createdBy;

    public DailyReconciliation() {}

    public Integer getReconID() { return reconID; }
    public void setReconID(Integer reconID) { this.reconID = reconID; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public LocalDate getReconDate() { return reconDate; }
    public void setReconDate(LocalDate reconDate) { this.reconDate = reconDate; }
    public BigDecimal getSystemTotal() { return systemTotal; }
    public void setSystemTotal(BigDecimal systemTotal) { this.systemTotal = systemTotal; }
    public BigDecimal getActualCashTotal() { return actualCashTotal; }
    public void setActualCashTotal(BigDecimal actualCashTotal) { this.actualCashTotal = actualCashTotal; }
    public BigDecimal getActualBankTotal() { return actualBankTotal; }
    public void setActualBankTotal(BigDecimal actualBankTotal) { this.actualBankTotal = actualBankTotal; }
    public BigDecimal getDifference() { return difference; }
    public void setDifference(BigDecimal difference) { this.difference = difference; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }

    @Override public int hashCode() { return Objects.hash(reconID); }
    @Override public boolean equals(Object o) { if (!(o instanceof DailyReconciliation x)) return false; return Objects.equals(reconID, x.reconID); }
    @Override public String toString() { return "DailyReconciliation[" + reconID + "]"; }
}
