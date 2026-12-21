//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamResult.java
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
@Table(name = "ExamResult")
public class ExamResult implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ResultID")
    private Integer resultID;

    @NotNull(message = "Please select: application")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ApplicationID", nullable = false)
    private ExamApplication application;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0", inclusive = true, message = "Score is not valid")
    @Column(name = "Score", nullable = false)
    private BigDecimal score;

    @Size(max = 10, message = "Recommended level can have up to 10 characters")
    @Pattern(regexp = "^(Basic|Advanced)$", message = "Recommended level is not valid")
    @Column(name = "SuggestedLevel", nullable = true, length = 10)
    private String suggestedLevel;

    @Column(name = "IsPassed", nullable = true)
    private Boolean isPassed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EnteredBy", nullable = true)
    private AppUser enteredBy;

    @Size(max = 10, message = "Recheck status can have up to 10 characters")
    @Pattern(regexp = "^(None|Pending|Updated|Rejected)$", message = "Recheck status is not valid")
    @Column(name = "RecheckStatus", nullable = false, length = 10)
    private String recheckStatus = "None";

    @Size(max = 255, message = "Recheck reason can have up to 255 characters")
    @Column(name = "RecheckReason", nullable = true, length = 255)
    private String recheckReason;

    @Column(name = "OldScore", nullable = true)
    private BigDecimal oldScore;

    @Size(max = 255, message = "Recheck note can have up to 255 characters")
    @Column(name = "RecheckNote", nullable = true, length = 255)
    private String recheckNote;

    public ExamResult() {}

    public Integer getResultID() { return resultID; }
    public void setResultID(Integer resultID) { this.resultID = resultID; }
    public ExamApplication getApplication() { return application; }
    public void setApplication(ExamApplication application) { this.application = application; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public String getSuggestedLevel() { return suggestedLevel; }
    public void setSuggestedLevel(String suggestedLevel) { this.suggestedLevel = suggestedLevel; }
    public Boolean getIsPassed() { return isPassed; }
    public void setIsPassed(Boolean isPassed) { this.isPassed = isPassed; }
    public AppUser getEnteredBy() { return enteredBy; }
    public void setEnteredBy(AppUser enteredBy) { this.enteredBy = enteredBy; }
    public String getRecheckStatus() { return recheckStatus; }
    public void setRecheckStatus(String recheckStatus) { this.recheckStatus = recheckStatus; }
    public String getRecheckReason() { return recheckReason; }
    public void setRecheckReason(String recheckReason) { this.recheckReason = recheckReason; }
    public BigDecimal getOldScore() { return oldScore; }
    public void setOldScore(BigDecimal oldScore) { this.oldScore = oldScore; }
    public String getRecheckNote() { return recheckNote; }
    public void setRecheckNote(String recheckNote) { this.recheckNote = recheckNote; }

    @Override public int hashCode() { return Objects.hash(resultID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamResult x)) return false; return Objects.equals(resultID, x.resultID); }
    @Override public String toString() { return "ExamResult[" + resultID + "]"; }
}
