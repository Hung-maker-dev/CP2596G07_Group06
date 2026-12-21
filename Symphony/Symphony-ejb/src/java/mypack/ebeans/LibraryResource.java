//-------------------------- MAIN ----------------------------//
//  Filename	:	LibraryResource.java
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
@Table(name = "LibraryResource")
public class LibraryResource implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ResourceID")
    private Integer resourceID;

    @NotNull(message = "Please select: branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title can have up to 200 characters")
    @Column(name = "Title", nullable = false, length = 200)
    private String title;

    @Size(max = 100, message = "Author can have up to 100 characters")
    @Column(name = "Author", nullable = true, length = 100)
    private String author;

    @Size(max = 50, message = "Category can have up to 50 characters")
    @Column(name = "Category", nullable = true, length = 50)
    private String category;

    @NotBlank(message = "Material type is required")
    @Size(max = 15, message = "Material type can have up to 15 characters")
    @Pattern(regexp = "^(Book|Journal|Document|Media)$", message = "Material type is not valid")
    @Column(name = "ResourceType", nullable = false, length = 15)
    private String resourceType;

    @Size(max = 100, message = "Location can have up to 100 characters")
    @Column(name = "Location", nullable = true, length = 100)
    private String location;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Active|Inactive)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Active";

    public LibraryResource() {}

    public Integer getResourceID() { return resourceID; }
    public void setResourceID(Integer resourceID) { this.resourceID = resourceID; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public int hashCode() { return Objects.hash(resourceID); }
    @Override public boolean equals(Object o) { if (!(o instanceof LibraryResource x)) return false; return Objects.equals(resourceID, x.resourceID); }
    @Override public String toString() { return "LibraryResource[" + resourceID + "]"; }
}
