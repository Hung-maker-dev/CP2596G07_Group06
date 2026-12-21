//-------------------------- MAIN ----------------------------//
//  Filename	:	Assignment.java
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
@Table(name = "Assignment")
public class Assignment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AssignmentID")
    private Integer assignmentID;

    @NotNull(message = "Please select: class")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ClassID", nullable = false)
    private Clazz clazz;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title can have up to 150 characters")
    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @Column(name = "Description", nullable = true)
    private String description;

    @Size(max = 255, message = "Attachment can have up to 255 characters")
    @Column(name = "AttachmentUrl", nullable = true, length = 255)
    private String attachmentUrl;

    @NotNull(message = "Due date is required")
    @Column(name = "DueDate", nullable = false)
    private LocalDateTime dueDate;

    @NotNull(message = "Please select: creator")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CreatedBy", nullable = false)
    private Faculty createdBy;

    public Assignment() {}

    public Integer getAssignmentID() { return assignmentID; }
    public void setAssignmentID(Integer assignmentID) { this.assignmentID = assignmentID; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public Faculty getCreatedBy() { return createdBy; }
    public void setCreatedBy(Faculty createdBy) { this.createdBy = createdBy; }

    @Override public int hashCode() { return Objects.hash(assignmentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Assignment x)) return false; return Objects.equals(assignmentID, x.assignmentID); }
    @Override public String toString() { return "Assignment[" + assignmentID + "]"; }
}
