//-------------------------- MAIN ----------------------------//
//  Filename	:	Faculty.java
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
@Table(name = "Faculty")
public class Faculty implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FacultyID")
    private Integer facultyID;

    @NotNull(message = "Please select: user")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private AppUser user;

    @Size(max = 255, message = "Expertise can have up to 255 characters")
    @Column(name = "Expertise", nullable = true, length = 255)
    private String expertise;

    @Size(max = 10, message = "Teaching status can have up to 10 characters")
    @Pattern(regexp = "^(Active|OnLeave|Inactive)$", message = "Teaching status is not valid")
    @Column(name = "TeachingStatus", nullable = false, length = 10)
    private String teachingStatus = "Active";

    public Faculty() {}

    public Integer getFacultyID() { return facultyID; }
    public void setFacultyID(Integer facultyID) { this.facultyID = facultyID; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }
    public String getTeachingStatus() { return teachingStatus; }
    public void setTeachingStatus(String teachingStatus) { this.teachingStatus = teachingStatus; }

    @Override public int hashCode() { return Objects.hash(facultyID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Faculty x)) return false; return Objects.equals(facultyID, x.facultyID); }
    @Override public String toString() { return "Faculty[" + facultyID + "]"; }
}
