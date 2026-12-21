//-------------------------- MAIN ----------------------------//
//  Filename	:	ResultPublicMB.java
//  Purpose		:	UC23.1 Check Result by Roll Number (no login): marks, suggested level, fee and last payment date.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC23.1 Check Result by Roll Number (no login): marks, suggested level, fee and last payment date. */
@Named("resultPublicMB")
@ViewScoped
public class ResultPublicMB implements Serializable {
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private SubjectLevelFacade levels;
    @EJB private SystemParameterFacade params;
    private String roll;
    private ExamResult result;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public String search() {
        result = null;
        if (roll == null || !roll.trim().matches("^[A-Za-z0-9]{3,20}$")) { msg(false, Lang.t("The candidate number is not valid")); return null; }
        ExamApplication a = apps.findBy("rollNumber", roll.trim().toUpperCase()).stream().findFirst().orElse(null);
        if (a == null) { msg(false, Lang.t("The candidate number does not exist")); return null; }
        if (!Boolean.TRUE.equals(a.getExam().getResultsPublished())) { msg(false, Lang.t("The result has not been published yet")); return null; }
        result = results.findBy("application", a).stream().findFirst().orElse(null);
        if (result == null) msg(false, Lang.t("There is no result for this candidate number yet"));
        return null;
    }
    public SubjectLevel getLevel() {
        if (result == null || result.getSuggestedLevel() == null) return null;
        return levels.findBy("subject", result.getApplication().getExam().getPaper().getSubject()).stream().filter(l -> l.getLevel().equals(result.getSuggestedLevel())).findFirst().orElse(null);
    }
    public java.time.LocalDate getLastPayDate() {
        if (result == null || result.getApplication().getClazz() == null) return null;
        SystemParameter p = params.find("PaymentDeadlineDays");
        return result.getApplication().getClazz().getStartDate().minusDays(p == null ? 1 : Integer.parseInt(p.getParamValue().trim()));
    }
    public ExamResult getResult() { return result; }
    public String getRoll() { return roll; } public void setRoll(String v) { roll = v; }
}
