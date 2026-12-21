//-------------------------- MAIN ----------------------------//
//  Filename	:	SystemParameter.java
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
@Table(name = "SystemParameter")
public class SystemParameter implements Serializable {

    @Id
    @NotBlank(message = "Parameter key is required")
    @Size(max = 50, message = "Parameter key can have up to 50 characters")
    @Column(name = "ParamKey", nullable = false, length = 50)
    private String paramKey;

    @NotBlank(message = "Value is required")
    @Size(max = 100, message = "Value can have up to 100 characters")
    @Column(name = "ParamValue", nullable = false, length = 100)
    private String paramValue;

    @Size(max = 255, message = "Description can have up to 255 characters")
    @Column(name = "Description", nullable = true, length = 255)
    private String description;

    public SystemParameter() {}

    public String getParamKey() { return paramKey; }
    public void setParamKey(String paramKey) { this.paramKey = paramKey; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override public int hashCode() { return Objects.hash(paramKey); }
    @Override public boolean equals(Object o) { if (!(o instanceof SystemParameter x)) return false; return Objects.equals(paramKey, x.paramKey); }
    @Override public String toString() { return "SystemParameter[" + paramKey + "]"; }
}
