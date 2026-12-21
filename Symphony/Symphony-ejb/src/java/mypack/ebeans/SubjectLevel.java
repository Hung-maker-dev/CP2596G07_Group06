//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectLevel.java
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
@Table(name = "SubjectLevel")
public class SubjectLevel implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SubjectLevelID")
    private Integer subjectLevelID;

    @NotNull(message = "Please select: course")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SubjectID", nullable = false)
    private Subject subject;

    @NotBlank(message = "Level is required")
    @Size(max = 10, message = "Level can have up to 10 characters")
    @Pattern(regexp = "^(Basic|Advanced)$", message = "Level is not valid")
    @Column(name = "Level", nullable = false, length = 10)
    private String level;

    @NotNull(message = "Tuition is required")
    @DecimalMin(value = "0", inclusive = false, message = "Tuition is not valid")
    @Column(name = "TuitionFee", nullable = false)
    private BigDecimal tuitionFee;

    @NotNull(message = "Duration (months) is required")
    @Min(value = 1, message = "Duration (months) must be at least 1")
    @Column(name = "DurationMonths", nullable = false)
    private Integer durationMonths;

    @DecimalMin(value = "0", inclusive = true, message = "Minimum placement score is not valid")
    @Column(name = "MinPlacementScore", nullable = false)
    private BigDecimal minPlacementScore = new BigDecimal("0");

    @NotNull(message = "Effective date is required")
    @Column(name = "EffectiveDate", nullable = false)
    private LocalDate effectiveDate;

    public SubjectLevel() {}

    public Integer getSubjectLevelID() { return subjectLevelID; }
    public void setSubjectLevelID(Integer subjectLevelID) { this.subjectLevelID = subjectLevelID; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public BigDecimal getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    public BigDecimal getMinPlacementScore() { return minPlacementScore; }
    public void setMinPlacementScore(BigDecimal minPlacementScore) { this.minPlacementScore = minPlacementScore; }
    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; }

    @Override public int hashCode() { return Objects.hash(subjectLevelID); }
    @Override public boolean equals(Object o) { if (!(o instanceof SubjectLevel x)) return false; return Objects.equals(subjectLevelID, x.subjectLevelID); }
    @Override public String toString() { return "SubjectLevel[" + subjectLevelID + "]"; }
}
