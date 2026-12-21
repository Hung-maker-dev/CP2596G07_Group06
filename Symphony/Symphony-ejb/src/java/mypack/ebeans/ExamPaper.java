//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamPaper.java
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
@Table(name = "ExamPaper")
public class ExamPaper implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PaperID")
    private Integer paperID;

    @NotNull(message = "Please select: course")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SubjectID", nullable = false)
    private Subject subject;

    @NotNull(message = "Please select: exam type")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ExamTypeID", nullable = false)
    private ExamType examType;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title can have up to 150 characters")
    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @Column(name = "IsPublished", nullable = false)
    private Boolean isPublished = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = true)
    private AppUser createdBy;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ExamPaper() {}

    public Integer getPaperID() { return paperID; }
    public void setPaperID(Integer paperID) { this.paperID = paperID; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public ExamType getExamType() { return examType; }
    public void setExamType(ExamType examType) { this.examType = examType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Boolean getIsPublished() { return isPublished; }
    public void setIsPublished(Boolean isPublished) { this.isPublished = isPublished; }
    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(paperID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamPaper x)) return false; return Objects.equals(paperID, x.paperID); }
    @Override public String toString() { return "ExamPaper[" + paperID + "]"; }
}
