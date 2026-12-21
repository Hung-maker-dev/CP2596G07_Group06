//-------------------------- MAIN ----------------------------//
//  Filename	:	OverdueMB.java
//  Purpose		:	UC30.6 Track Overdue Payments (Advisor): reserved enrollments past the payment deadline. Releasing seats is UC13.4.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC30.6 Track Overdue Payments (Advisor): reserved enrollments past the payment deadline. Releasing seats is UC13.4. */
@Named("overdueMB")
@ViewScoped
public class OverdueMB implements Serializable {
    @Inject private AccessMB access;
    @EJB private EnrollmentFacade enrollments;
    private String classCode;
    public List<Enrollment> getRows() {
        String k = classCode == null ? "" : classCode.trim().toLowerCase();
        return access.scope(enrollments.findBy("status", "Reserved"), e -> e.getClazz().getBranch()).stream().filter(e -> e.getPaymentDeadline().isBefore(LocalDateTime.now()))
                .filter(e -> k.isEmpty() || e.getClazz().getClassCode().toLowerCase().contains(k)).sorted(Comparator.comparing(Enrollment::getPaymentDeadline)).toList();
    }
    public String search() { return null; }
    public String getClassCode() { return classCode; } public void setClassCode(String v) { classCode = v; }
}
