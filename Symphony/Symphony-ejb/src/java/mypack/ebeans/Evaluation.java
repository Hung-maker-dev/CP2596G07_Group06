//-------------------------- MAIN ----------------------------//
//  Filename	:	Evaluation.java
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
@Table(name = "Evaluation")
public class Evaluation implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EvaluationID")
    private Integer evaluationID;

    @NotNull(message = "Please select: enrollment")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EnrollmentID", nullable = false)
    private Enrollment enrollment;

    @NotNull(message = "Course rating is required")
    @Min(value = 1, message = "Course rating must be at least 1")
    @Max(value = 5, message = "Course rating can be at most 5")
    @Column(name = "CourseRating", nullable = false)
    private Short courseRating;

    @NotNull(message = "Instructor rating is required")
    @Min(value = 1, message = "Instructor rating must be at least 1")
    @Max(value = 5, message = "Instructor rating can be at most 5")
    @Column(name = "FacultyRating", nullable = false)
    private Short facultyRating;

    @NotNull(message = "Facilities rating is required")
    @Min(value = 1, message = "Facilities rating must be at least 1")
    @Max(value = 5, message = "Facilities rating can be at most 5")
    @Column(name = "FacilityRating", nullable = false)
    private Short facilityRating;

    @Column(name = "Comment", nullable = true)
    private String comment;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Evaluation() {}

    public Integer getEvaluationID() { return evaluationID; }
    public void setEvaluationID(Integer evaluationID) { this.evaluationID = evaluationID; }
    public Enrollment getEnrollment() { return enrollment; }
    public void setEnrollment(Enrollment enrollment) { this.enrollment = enrollment; }
    public Short getCourseRating() { return courseRating; }
    public void setCourseRating(Short courseRating) { this.courseRating = courseRating; }
    public Short getFacultyRating() { return facultyRating; }
    public void setFacultyRating(Short facultyRating) { this.facultyRating = facultyRating; }
    public Short getFacilityRating() { return facilityRating; }
    public void setFacilityRating(Short facilityRating) { this.facilityRating = facilityRating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(evaluationID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Evaluation x)) return false; return Objects.equals(evaluationID, x.evaluationID); }
    @Override public String toString() { return "Evaluation[" + evaluationID + "]"; }
}
