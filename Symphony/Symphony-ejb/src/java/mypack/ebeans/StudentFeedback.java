//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentFeedback.java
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
@Table(name = "StudentFeedback")
public class StudentFeedback implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FeedbackID")
    private Integer feedbackID;

    @NotNull(message = "Please select: class")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ClassID", nullable = false)
    private Clazz clazz;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotNull(message = "Please select: instructor")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FacultyID", nullable = false)
    private Faculty faculty;

    @NotBlank(message = "Feedback type is required")
    @Size(max = 10, message = "Feedback type can have up to 10 characters")
    @Pattern(regexp = "^(Comment|Final)$", message = "Feedback type is not valid")
    @Column(name = "FeedbackType", nullable = false, length = 10)
    private String feedbackType;

    @Column(name = "Content", nullable = true)
    private String content;

    @Column(name = "ImprovementAreas", nullable = true)
    private String improvementAreas;

    @Column(name = "ExtraPractice", nullable = true)
    private String extraPractice;

    @Column(name = "RecommendedMaterials", nullable = true)
    private String recommendedMaterials;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public StudentFeedback() {}

    public Integer getFeedbackID() { return feedbackID; }
    public void setFeedbackID(Integer feedbackID) { this.feedbackID = feedbackID; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }
    public String getFeedbackType() { return feedbackType; }
    public void setFeedbackType(String feedbackType) { this.feedbackType = feedbackType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getImprovementAreas() { return improvementAreas; }
    public void setImprovementAreas(String improvementAreas) { this.improvementAreas = improvementAreas; }
    public String getExtraPractice() { return extraPractice; }
    public void setExtraPractice(String extraPractice) { this.extraPractice = extraPractice; }
    public String getRecommendedMaterials() { return recommendedMaterials; }
    public void setRecommendedMaterials(String recommendedMaterials) { this.recommendedMaterials = recommendedMaterials; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(feedbackID); }
    @Override public boolean equals(Object o) { if (!(o instanceof StudentFeedback x)) return false; return Objects.equals(feedbackID, x.feedbackID); }
    @Override public String toString() { return "StudentFeedback[" + feedbackID + "]"; }
}
