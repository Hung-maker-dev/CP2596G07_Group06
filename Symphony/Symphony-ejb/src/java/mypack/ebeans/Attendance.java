//-------------------------- MAIN ----------------------------//
//  Filename	:	Attendance.java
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
@Table(name = "Attendance")
public class Attendance implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AttendanceID")
    private Integer attendanceID;

    @NotNull(message = "Please select: class session")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SessionID", nullable = false)
    private ClassSession session;

    @NotNull(message = "Please select: student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotBlank(message = "Status is required")
    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Present|Absent|Late|Excused)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status;

    @Size(max = 255, message = "Note can have up to 255 characters")
    @Column(name = "Note", nullable = true, length = 255)
    private String note;

    public Attendance() {}

    public Integer getAttendanceID() { return attendanceID; }
    public void setAttendanceID(Integer attendanceID) { this.attendanceID = attendanceID; }
    public ClassSession getSession() { return session; }
    public void setSession(ClassSession session) { this.session = session; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    @Override public int hashCode() { return Objects.hash(attendanceID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Attendance x)) return false; return Objects.equals(attendanceID, x.attendanceID); }
    @Override public String toString() { return "Attendance[" + attendanceID + "]"; }
}
