//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamAnswer.java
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
@Table(name = "ExamAnswer")
@IdClass(ExamAnswer.Pk.class)
public class ExamAnswer implements Serializable {

    @Id
    @NotNull(message = "Application is required")
    @Column(name = "ApplicationID", nullable = false)
    private Integer applicationID;

    @Id
    @NotNull(message = "Question is required")
    @Column(name = "QuestionID", nullable = false)
    private Integer questionID;

    @Size(max = 100, message = "Selected answers can have up to 100 characters")
    @Column(name = "SelectedOptionIds", nullable = true, length = 100)
    private String selectedOptionIds;

    @Column(name = "IsCorrect", nullable = true)
    private Boolean isCorrect;

    @DecimalMin(value = "0", inclusive = true, message = "Score awarded is not valid")
    @Column(name = "MarkAwarded", nullable = true)
    private BigDecimal markAwarded;

    @Column(name = "SortOrder", nullable = true)
    private Integer sortOrder;

    @Column(name = "ThetaAfter", nullable = true)
    private BigDecimal thetaAfter;

    public ExamAnswer() {}

    public Integer getApplicationID() { return applicationID; }
    public void setApplicationID(Integer applicationID) { this.applicationID = applicationID; }
    public Integer getQuestionID() { return questionID; }
    public void setQuestionID(Integer questionID) { this.questionID = questionID; }
    public String getSelectedOptionIds() { return selectedOptionIds; }
    public void setSelectedOptionIds(String selectedOptionIds) { this.selectedOptionIds = selectedOptionIds; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public BigDecimal getMarkAwarded() { return markAwarded; }
    public void setMarkAwarded(BigDecimal markAwarded) { this.markAwarded = markAwarded; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public BigDecimal getThetaAfter() { return thetaAfter; }
    public void setThetaAfter(BigDecimal thetaAfter) { this.thetaAfter = thetaAfter; }

    @Override public int hashCode() { return Objects.hash(applicationID, questionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamAnswer x)) return false; return Objects.equals(applicationID, x.applicationID) && Objects.equals(questionID, x.questionID); }
    @Override public String toString() { return "ExamAnswer[" + applicationID + "," + questionID + "]"; }

    public static class Pk implements Serializable {
        public Integer applicationID;
        public Integer questionID;
        public Pk() {}
        public Pk(Integer applicationID, Integer questionID) { this.applicationID = applicationID; this.questionID = questionID; }
        @Override public int hashCode() { return Objects.hash(applicationID, questionID); }
        @Override public boolean equals(Object o) { if (!(o instanceof Pk x)) return false; return Objects.equals(applicationID, x.applicationID) && Objects.equals(questionID, x.questionID); }
    }
    /** True when the option is one of the chosen ones (ids are stored as "12" or "12,14"). */
    public boolean isSelected(Integer optionId) { return selectedOptionIds != null && java.util.Arrays.asList(selectedOptionIds.split(",")).contains(String.valueOf(optionId)); }
}
