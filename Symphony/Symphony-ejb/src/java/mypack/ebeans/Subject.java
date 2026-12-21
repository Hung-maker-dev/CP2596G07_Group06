//-------------------------- MAIN ----------------------------//
//  Filename	:	Subject.java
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
@Table(name = "Subject")
public class Subject implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SubjectID")
    private Integer subjectID;

    @NotBlank(message = "Course code is required")
    @Size(max = 20, message = "Course code can have up to 20 characters")
    @Column(name = "SubjectCode", nullable = false, length = 20)
    private String subjectCode;

    @NotBlank(message = "Course name is required")
    @Size(max = 150, message = "Course name can have up to 150 characters")
    @Column(name = "SubjectName", nullable = false, length = 150)
    private String subjectName;

    @Size(max = 50, message = "Category can have up to 50 characters")
    @Column(name = "Category", nullable = true, length = 50)
    private String category;

    @Column(name = "Description", nullable = true)
    private String description;

    @Column(name = "Topics", nullable = true)
    private String topics;

    @Column(name = "Roadmap", nullable = true)
    private String roadmap;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Draft|Published|Archived)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Draft";

    public Subject() {}

    public Integer getSubjectID() { return subjectID; }
    public void setSubjectID(Integer subjectID) { this.subjectID = subjectID; }
    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTopics() { return topics; }
    public void setTopics(String topics) { this.topics = topics; }
    public String getRoadmap() { return roadmap; }
    public void setRoadmap(String roadmap) { this.roadmap = roadmap; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(subjectID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Subject x)) return false; return Objects.equals(subjectID, x.subjectID); }
    @Override public String toString() { return "Subject[" + subjectID + "]"; }
}
