//-------------------------- MAIN ----------------------------//
//  Filename	:	ContentItem.java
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
@Table(name = "ContentItem")
public class ContentItem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ContentID")
    private Integer contentID;

    @NotBlank(message = "Content type is required")
    @Size(max = 10, message = "Content type can have up to 10 characters")
    @Pattern(regexp = "^(AboutUs|WhyJoin|HowToJoin|News|Banner|FAQ)$", message = "Content type is not valid")
    @Column(name = "ContentType", nullable = false, length = 10)
    private String contentType;

    @Size(max = 100, message = "Category can have up to 100 characters")
    @Column(name = "Category", nullable = true, length = 100)
    private String category;

    @NotBlank(message = "English title is required")
    @Size(max = 200, message = "English title can have up to 200 characters")
    @Column(name = "TitleEn", nullable = false, length = 200)
    private String titleEn;

    @Size(max = 200, message = "Vietnamese title can have up to 200 characters")
    @Column(name = "TitleVi", nullable = true, length = 200)
    private String titleVi;

    @Column(name = "BodyEn", nullable = true)
    private String bodyEn;

    @Column(name = "BodyVi", nullable = true)
    private String bodyVi;

    @Size(max = 255, message = "Image can have up to 255 characters")
    @Column(name = "ImageUrl", nullable = true, length = 255)
    private String imageUrl;

    @Min(value = 0, message = "Display order must be at least 0")
    @Column(name = "DisplayOrder", nullable = false)
    private Integer displayOrder = 0;

    @Size(max = 10, message = "Status can have up to 10 characters")
    @Pattern(regexp = "^(Draft|Published)$", message = "Status is not valid")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Draft";

    @Column(name = "PublishedAt", nullable = true)
    private LocalDateTime publishedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = true)
    private AppUser createdBy;

    public ContentItem() {}

    public Integer getContentID() { return contentID; }
    public void setContentID(Integer contentID) { this.contentID = contentID; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }
    public String getTitleVi() { return titleVi; }
    public void setTitleVi(String titleVi) { this.titleVi = titleVi; }
    public String getBodyEn() { return bodyEn; }
    public void setBodyEn(String bodyEn) { this.bodyEn = bodyEn; }
    public String getBodyVi() { return bodyVi; }
    public void setBodyVi(String bodyVi) { this.bodyVi = bodyVi; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public AppUser getCreatedBy() { return createdBy; }
    public void setCreatedBy(AppUser createdBy) { this.createdBy = createdBy; }

    @Override public int hashCode() { return Objects.hash(contentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ContentItem x)) return false; return Objects.equals(contentID, x.contentID); }
    @Override public String toString() { return "ContentItem[" + contentID + "]"; }
}
