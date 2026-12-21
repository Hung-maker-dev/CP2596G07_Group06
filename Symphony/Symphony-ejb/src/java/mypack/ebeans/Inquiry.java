//-------------------------- MAIN ----------------------------//
//  Filename	:	Inquiry.java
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
@Table(name = "Inquiry")
public class Inquiry implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "InquiryID")
    private Integer inquiryID;

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name can have up to 100 characters")
    @Column(name = "FullName", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email can have up to 100 characters")
    @Email(message = "The email is not valid")
    @Column(name = "Email", nullable = false, length = 100)
    private String email;

    @Size(max = 20, message = "Phone can have up to 20 characters")
    @Pattern(regexp = "^[0-9]{9,11}$", message = "The phone number must have 9-11 digits")
    @Column(name = "Phone", nullable = true, length = 20)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BranchID", nullable = true)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SubjectID", nullable = true)
    private Subject subject;

    @NotBlank(message = "Message is required")
    @Column(name = "Message", nullable = false)
    private String message;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(New|Assigned|Following|Converted|Closed)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "New";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AssignedTo", nullable = true)
    private AppUser assignedTo;

    @Column(name = "FollowUpNote", nullable = true)
    private String followUpNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "StudentID", nullable = true)
    private Student student;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Inquiry() {}

    public Integer getInquiryID() { return inquiryID; }
    public void setInquiryID(Integer inquiryID) { this.inquiryID = inquiryID; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public AppUser getAssignedTo() { return assignedTo; }
    public void setAssignedTo(AppUser assignedTo) { this.assignedTo = assignedTo; }
    public String getFollowUpNote() { return followUpNote; }
    public void setFollowUpNote(String followUpNote) { this.followUpNote = followUpNote; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(inquiryID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Inquiry x)) return false; return Objects.equals(inquiryID, x.inquiryID); }
    @Override public String toString() { return "Inquiry[" + inquiryID + "]"; }
}
