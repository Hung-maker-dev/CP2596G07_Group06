//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamClass.java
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
@Table(name = "ExamClass")
@IdClass(ExamClass.Pk.class)
public class ExamClass implements Serializable {

    @Id
    @NotNull(message = "Exam is required")
    @Column(name = "ExamID", nullable = false)
    private Integer examID;

    @Id
    @NotNull(message = "Class is required")
    @Column(name = "ClassID", nullable = false)
    private Integer classID;

    public ExamClass() {}

    public Integer getExamID() { return examID; }
    public void setExamID(Integer examID) { this.examID = examID; }
    public Integer getClassID() { return classID; }
    public void setClassID(Integer classID) { this.classID = classID; }

    @Override public int hashCode() { return Objects.hash(examID, classID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamClass x)) return false; return Objects.equals(examID, x.examID) && Objects.equals(classID, x.classID); }
    @Override public String toString() { return "ExamClass[" + examID + "," + classID + "]"; }

    public static class Pk implements Serializable {
        public Integer examID;
        public Integer classID;
        public Pk() {}
        public Pk(Integer examID, Integer classID) { this.examID = examID; this.classID = classID; }
        @Override public int hashCode() { return Objects.hash(examID, classID); }
        @Override public boolean equals(Object o) { if (!(o instanceof Pk x)) return false; return Objects.equals(examID, x.examID) && Objects.equals(classID, x.classID); }
    }
}
