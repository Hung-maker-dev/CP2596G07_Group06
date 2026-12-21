//-------------------------- MAIN ----------------------------//
//  Filename	:	SystemParameterMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("paramMB")
@ViewScoped
public class SystemParameterMB extends CrudBase<SystemParameter> {
    @EJB private SystemParameterFacade facade;

    @Override protected AbstractFacade<SystemParameter> facade() { return facade; }
    @Override protected SystemParameter create() { return new SystemParameter(); }
    @Override protected Object idOf(SystemParameter t) { return t.getParamKey(); }
    @Override protected String idField() { return "paramKey"; }
    @Override protected String[] searchFields() { return new String[]{"paramKey","description"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }

    /** The own description of a parameter, else what the system uses it for. */
    public String about(SystemParameter p) {
        if (p.getDescription() != null && !p.getDescription().isBlank()) return p.getDescription();
        return switch (p.getParamKey()) {
            case "AbsenceWarningRate" -> Lang.t("A student is marked when the absence rate is above this percentage.");
            case "Currency" -> Lang.t("Currency of all fees.");
            case "ExamIntervalMonths" -> Lang.t("Months between two entrance exams of a course in a branch.");
            case "LabClosingTime" -> Lang.t("Labs close at this time. No time slot can end later.");
            case "LabPackageFeeAfterCourse" -> Lang.t("Price of the lab package after the course has ended.");
            case "LabPackageFeeAtRegistration" -> Lang.t("Price of the lab package during the course.");
            case "PaymentDeadlineDays" -> Lang.t("Number of days used for the payment due date of a seat.");
            case "BackupDir" -> Lang.t("Folder of the backup files on the SQL Server computer.");
            default -> "";
        };
    }

    @Override protected void beforeSave(SystemParameter p) {
        String v = p.getParamValue().trim(); p.setParamValue(v);
        String k = p.getParamKey();
        if (k.matches("ExamIntervalMonths|PaymentDeadlineDays|AbsenceWarningRate|LabPackageFee.*") && !v.matches("^[1-9][0-9]*(\\.[0-9]+)?$")) throw new IllegalArgumentException(Lang.t("The value of ") + k + Lang.t(" must be a number greater than 0"));
        if ("AbsenceWarningRate".equals(k) && Integer.parseInt(v.split("\\.")[0]) > 100) throw new IllegalArgumentException(Lang.t("The absence warning rate can be up to 100%"));
        if ("LabClosingTime".equals(k) && !v.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")) throw new IllegalArgumentException(Lang.t("The closing time must be in the format HH:mm"));
    }
}
