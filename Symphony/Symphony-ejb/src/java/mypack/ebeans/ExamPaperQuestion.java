//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamPaperQuestion.java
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
@Table(name = "ExamPaperQuestion")
@IdClass(ExamPaperQuestion.Pk.class)
public class ExamPaperQuestion implements Serializable {

    @Id
    @NotNull(message = "Exam paper is required")
    @Column(name = "PaperID", nullable = false)
    private Integer paperID;

    @Id
    @NotNull(message = "Question is required")
    @Column(name = "QuestionID", nullable = false)
    private Integer questionID;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0", inclusive = false, message = "Score is not valid")
    @Column(name = "Mark", nullable = false)
    private BigDecimal mark;

    @NotNull(message = "Order is required")
    @Min(value = 1, message = "Order must be at least 1")
    @Column(name = "SortOrder", nullable = false)
    private Integer sortOrder;

    public ExamPaperQuestion() {}

    public Integer getPaperID() { return paperID; }
    public void setPaperID(Integer paperID) { this.paperID = paperID; }
    public Integer getQuestionID() { return questionID; }
    public void setQuestionID(Integer questionID) { this.questionID = questionID; }
    public BigDecimal getMark() { return mark; }
    public void setMark(BigDecimal mark) { this.mark = mark; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    @Override public int hashCode() { return Objects.hash(paperID, questionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamPaperQuestion x)) return false; return Objects.equals(paperID, x.paperID) && Objects.equals(questionID, x.questionID); }
    @Override public String toString() { return "ExamPaperQuestion[" + paperID + "," + questionID + "]"; }

    public static class Pk implements Serializable {
        public Integer paperID;
        public Integer questionID;
        public Pk() {}
        public Pk(Integer paperID, Integer questionID) { this.paperID = paperID; this.questionID = questionID; }
        @Override public int hashCode() { return Objects.hash(paperID, questionID); }
        @Override public boolean equals(Object o) { if (!(o instanceof Pk x)) return false; return Objects.equals(paperID, x.paperID) && Objects.equals(questionID, x.questionID); }
    }
}
