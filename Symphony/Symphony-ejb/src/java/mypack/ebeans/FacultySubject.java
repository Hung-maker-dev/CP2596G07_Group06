//-------------------------- MAIN ----------------------------//
//  Filename	:	FacultySubject.java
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
@Table(name = "FacultySubject")
@IdClass(FacultySubject.Pk.class)
public class FacultySubject implements Serializable {

    @Id
    @NotNull(message = "Instructor is required")
    @Column(name = "FacultyID", nullable = false)
    private Integer facultyID;

    @Id
    @NotNull(message = "Course is required")
    @Column(name = "SubjectID", nullable = false)
    private Integer subjectID;

    public FacultySubject() {}

    public Integer getFacultyID() { return facultyID; }
    public void setFacultyID(Integer facultyID) { this.facultyID = facultyID; }
    public Integer getSubjectID() { return subjectID; }
    public void setSubjectID(Integer subjectID) { this.subjectID = subjectID; }

    @Override public int hashCode() { return Objects.hash(facultyID, subjectID); }
    @Override public boolean equals(Object o) { if (!(o instanceof FacultySubject x)) return false; return Objects.equals(facultyID, x.facultyID) && Objects.equals(subjectID, x.subjectID); }
    @Override public String toString() { return "FacultySubject[" + facultyID + "," + subjectID + "]"; }

    public static class Pk implements Serializable {
        public Integer facultyID;
        public Integer subjectID;
        public Pk() {}
        public Pk(Integer facultyID, Integer subjectID) { this.facultyID = facultyID; this.subjectID = subjectID; }
        @Override public int hashCode() { return Objects.hash(facultyID, subjectID); }
        @Override public boolean equals(Object o) { if (!(o instanceof Pk x)) return false; return Objects.equals(facultyID, x.facultyID) && Objects.equals(subjectID, x.subjectID); }
    }
}
