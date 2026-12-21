//-------------------------- MAIN ----------------------------//
//  Filename	:	LibraryVisit.java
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
@Table(name = "LibraryVisit")
public class LibraryVisit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VisitID")
    private Integer visitID;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @Column(name = "VisitTime", nullable = false, updatable = false)
    private LocalDateTime visitTime = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LoggedBy", nullable = true)
    private AppUser loggedBy;

    public LibraryVisit() {}

    public Integer getVisitID() { return visitID; }
    public void setVisitID(Integer visitID) { this.visitID = visitID; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public LocalDateTime getVisitTime() { return visitTime; }
    public AppUser getLoggedBy() { return loggedBy; }
    public void setLoggedBy(AppUser loggedBy) { this.loggedBy = loggedBy; }

    @Override public int hashCode() { return Objects.hash(visitID); }
    @Override public boolean equals(Object o) { if (!(o instanceof LibraryVisit x)) return false; return Objects.equals(visitID, x.visitID); }
    @Override public String toString() { return "LibraryVisit[" + visitID + "]"; }
}
