//-------------------------- MAIN ----------------------------//
//  Filename	:	Student.java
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
@Table(name = "Student")
public class Student implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "StudentID")
    private Integer studentID;

    @NotNull(message = "Please select: user")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private AppUser user;

    @NotBlank(message = "Student ID is required")
    @Size(max = 20, message = "Student ID can have up to 20 characters")
    @Column(name = "StudentCode", nullable = false, length = 20)
    private String studentCode;

    @Past(message = "Date of birth cannot be in the future")
    @Column(name = "DateOfBirth", nullable = true)
    private LocalDate dateOfBirth;

    @Size(max = 10, message = "Gender can have up to 10 characters")
    @Pattern(regexp = "^(Male|Female|Other)$", message = "Gender is not valid")
    @Column(name = "Gender", nullable = true, length = 10)
    private String gender;

    @Size(max = 255, message = "Address can have up to 255 characters")
    @Column(name = "Address", nullable = true, length = 255)
    private String address;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Student() {}

    public Integer getStudentID() { return studentID; }
    public void setStudentID(Integer studentID) { this.studentID = studentID; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(studentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Student x)) return false; return Objects.equals(studentID, x.studentID); }
    @Override public String toString() { return "Student[" + studentID + "]"; }
}
