//-------------------------- MAIN ----------------------------//
//  Filename	:	Exam.java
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
@Table(name = "Exam")
public class Exam implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ExamID")
    private Integer examID;

    @NotNull(message = "Please select: exam type")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ExamTypeID", nullable = false)
    private ExamType examType;

    @NotNull(message = "Please select: exam paper")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PaperID", nullable = false)
    private ExamPaper paper;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title can have up to 150 characters")
    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @NotBlank(message = "Exam format is required")
    @Size(max = 10, message = "Exam format can have up to 10 characters")
    @Pattern(regexp = "^(Online|Offline)$", message = "Exam format is not valid")
    @Column(name = "Mode", nullable = false, length = 10)
    private String mode;

    @Column(name = "RegistrationStart", nullable = true)
    private LocalDateTime registrationStart;

    @Column(name = "RegistrationEnd", nullable = true)
    private LocalDateTime registrationEnd;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Draft|Open|Closed|Finished)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Draft";

    @Column(name = "ResultsPublished", nullable = false)
    private Boolean resultsPublished = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = true)
    private AppUser createdBy;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "IsAdaptive", nullable = false)
    private Boolean isAdaptive = false;

    @Min(value = 1, message = "Minimum questions must be at least 1")
    @Column(name = "MinItems", nullable = false)
    private Integer minItems = 5;

    @Min(value = 1, message = "Maximum questions must be at least 1")
    @Column(name = "MaxItems", nullable = false)
    private Integer maxItems = 20;

    @DecimalMin(value = "0", inclusive = false, message = "Target error (SE) is not valid")
    @Column(name = "TargetSE", nullable = false)
    private BigDecimal targetSE = new BigDecimal("0.35");

    @Size(max = 10, message = "Estimation method can have up to 10 characters")
    @Pattern(regexp = "^(EAP|MLE)$", message = "Estimation method is not valid")
    @Column(name = "Estimator", nullable = false, length = 10)
    private String estimator = "EAP";

    public Exam() {}

    public Integer getExamID() { return examID; }
    public void setExamID(Integer examID) { this.examID = examID; }
    public ExamType getExamType() { return examType; }
    public void setExamType(ExamType examType) { this.examType = examType; }
    public ExamPaper getPaper() { return paper; }
    public void setPaper(ExamPaper paper) { this.paper = paper; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public LocalDateTime getRegistrationStart() { return registrationStart; }
    public void setRegistrationStart(LocalDateTime registrationStart) { this.registrationStart = registrationStart; }
    public LocalDateTime getRegistrationEnd() { return registrationEnd; }
    public void setRegistrationEnd(LocalDateTime registrationEnd) { this.registrationEnd = registrationEnd; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getResultsPublished() { return resultsPublished; }
    public void setResultsPublished(Boolean resultsPublished) { this.resultsPublished = resultsPublished; }
    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Boolean getIsAdaptive() { return isAdaptive; }
    public void setIsAdaptive(Boolean isAdaptive) { this.isAdaptive = isAdaptive; }
    public Integer getMinItems() { return minItems; }
    public void setMinItems(Integer minItems) { this.minItems = minItems; }
    public Integer getMaxItems() { return maxItems; }
    public void setMaxItems(Integer maxItems) { this.maxItems = maxItems; }
    public BigDecimal getTargetSE() { return targetSE; }
    public void setTargetSE(BigDecimal targetSE) { this.targetSE = targetSE; }
    public String getEstimator() { return estimator; }
    public void setEstimator(String estimator) { this.estimator = estimator; }

    @Override public int hashCode() { return Objects.hash(examID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Exam x)) return false; return Objects.equals(examID, x.examID); }
    @Override public String toString() { return "Exam[" + examID + "]"; }
}
