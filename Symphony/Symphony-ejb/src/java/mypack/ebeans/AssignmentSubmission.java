//-------------------------- MAIN ----------------------------//
//  Filename	:	AssignmentSubmission.java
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
@Table(name = "AssignmentSubmission")
public class AssignmentSubmission implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SubmissionID")
    private Integer submissionID;

    @NotNull(message = "Please select: assignment")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AssignmentID", nullable = false)
    private Assignment assignment;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotBlank(message = "File is required")
    @Size(max = 255, message = "File can have up to 255 characters")
    @Column(name = "FileUrl", nullable = false, length = 255)
    private String fileUrl;

    @Column(name = "SubmittedAt", nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @DecimalMin(value = "0", inclusive = true, message = "Score is not valid")
    @Column(name = "Grade", nullable = true)
    private BigDecimal grade;

    @Column(name = "Feedback", nullable = true)
    private String feedback;

    @Column(name = "GradedAt", nullable = true)
    private LocalDateTime gradedAt;

    public AssignmentSubmission() {}

    public Integer getSubmissionID() { return submissionID; }
    public void setSubmissionID(Integer submissionID) { this.submissionID = submissionID; }
    public Assignment getAssignment() { return assignment; }
    public void setAssignment(Assignment assignment) { this.assignment = assignment; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public BigDecimal getGrade() { return grade; }
    public void setGrade(BigDecimal grade) { this.grade = grade; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public LocalDateTime getGradedAt() { return gradedAt; }
    public void setGradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; }

    @Override public int hashCode() { return Objects.hash(submissionID); }
    @Override public boolean equals(Object o) { if (!(o instanceof AssignmentSubmission x)) return false; return Objects.equals(submissionID, x.submissionID); }
    @Override public String toString() { return "AssignmentSubmission[" + submissionID + "]"; }
}
