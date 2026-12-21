//-------------------------- MAIN ----------------------------//
//  Filename	:	HallTicketMB.java
//  Purpose		:	UC21.4 Download Acknowledgement and Hall Ticket (printable; only the owner of an accepted application).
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
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC21.4 Download Acknowledgement and Hall Ticket (printable; only the owner of an accepted application). */
@Named("ticketMB")
@jakarta.enterprise.context.RequestScoped
public class HallTicketMB {
    @EJB private ExamApplicationFacade apps;
    @Inject private AuthMB auth;
    private Integer id;
    public ExamApplication getApp() {
        if (id == null) return null;
        ExamApplication a = apps.find(id);
        if (a == null || !"Accepted".equals(a.getStatus()) || !a.getStudent().getUser().equals(auth.getUser())) return null;
        return a;
    }
    /** Accepted applications of the student, newest first. */
    public List<ExamApplication> getList() {
        return apps.findBy("status", "Accepted").stream().filter(a -> a.getStudent().getUser().equals(auth.getUser()))
                .sorted(Comparator.comparing(ExamApplication::getApplicationID).reversed()).toList();
    }
    public Integer getId() { return id; } public void setId(Integer v) { id = v; }
}
