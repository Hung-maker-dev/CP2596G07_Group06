//-------------------------- MAIN ----------------------------//
//  Filename	:	Question.java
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
@Table(name = "Question")
public class Question implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "QuestionID")
    private Integer questionID;

    @NotNull(message = "Please select: course")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SubjectID", nullable = false)
    private Subject subject;

    @Size(max = 100, message = "Topic can have up to 100 characters")
    @Column(name = "Topic", nullable = true, length = 100)
    private String topic;

    @NotBlank(message = "Question type is required")
    @Size(max = 15, message = "Question type can have up to 15 characters")
    @Pattern(regexp = "^(SingleChoice|MultiChoice|TrueFalse)$", message = "Question type is not valid")
    @Column(name = "QuestionType", nullable = false, length = 15)
    private String questionType;

    @NotBlank(message = "Difficulty is required")
    @Size(max = 10, message = "Difficulty can have up to 10 characters")
    @Pattern(regexp = "^(Easy|Medium|Hard)$", message = "Difficulty is not valid")
    @Column(name = "Difficulty", nullable = false, length = 10)
    private String difficulty;

    @NotBlank(message = "Content is required")
    @Column(name = "Content", nullable = false)
    private String content;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = true)
    private AppUser createdBy;

    @DecimalMin(value = "0", inclusive = false, message = "IRT a is not valid")
    @Column(name = "IrtA", nullable = false)
    private BigDecimal irtA = new BigDecimal("1");

    @DecimalMin(value = "-4", inclusive = true, message = "IRT b is not valid")
    @DecimalMax(value = "4", message = "IRT b can be at most 4")
    @Column(name = "IrtB", nullable = false)
    private BigDecimal irtB = new BigDecimal("0");

    @DecimalMin(value = "0", inclusive = true, message = "IRT c is not valid")
    @DecimalMax(value = "0.5", message = "IRT c can be at most 0.5")
    @Column(name = "IrtC", nullable = false)
    private BigDecimal irtC = new BigDecimal("0.25");

    public Question() {}

    public Integer getQuestionID() { return questionID; }
    public void setQuestionID(Integer questionID) { this.questionID = questionID; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }
    public BigDecimal getIrtA() { return irtA; }
    public void setIrtA(BigDecimal irtA) { this.irtA = irtA; }
    public BigDecimal getIrtB() { return irtB; }
    public void setIrtB(BigDecimal irtB) { this.irtB = irtB; }
    public BigDecimal getIrtC() { return irtC; }
    public void setIrtC(BigDecimal irtC) { this.irtC = irtC; }

    @Override public int hashCode() { return Objects.hash(questionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Question x)) return false; return Objects.equals(questionID, x.questionID); }
    @Override public String toString() { return "Question[" + questionID + "]"; }
}
