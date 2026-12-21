//-------------------------- MAIN ----------------------------//
//  Filename	:	QuestionOption.java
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
@Table(name = "QuestionOption")
public class QuestionOption implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OptionID")
    private Integer optionID;

    @NotNull(message = "Please select: question")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "QuestionID", nullable = false)
    private Question question;

    @NotBlank(message = "Answer text is required")
    @Size(max = 500, message = "Answer text can have up to 500 characters")
    @Column(name = "OptionText", nullable = false, length = 500)
    private String optionText;

    @Column(name = "IsCorrect", nullable = false)
    private Boolean isCorrect = false;

    @NotNull(message = "Order is required")
    @Min(value = 1, message = "Order must be at least 1")
    @Column(name = "SortOrder", nullable = false)
    private Integer sortOrder;

    public QuestionOption() {}

    public Integer getOptionID() { return optionID; }
    public void setOptionID(Integer optionID) { this.optionID = optionID; }
    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    @Override public int hashCode() { return Objects.hash(optionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof QuestionOption x)) return false; return Objects.equals(optionID, x.optionID); }
    @Override public String toString() { return "QuestionOption[" + optionID + "]"; }
}
