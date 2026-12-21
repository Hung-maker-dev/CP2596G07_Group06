//-------------------------- MAIN ----------------------------//
//  Filename	:	DailyReconciliationMB.java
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

@Named("reconMB")
@ViewScoped
public class DailyReconciliationMB extends CrudBase<DailyReconciliation> {
    @EJB private DailyReconciliationFacade facade;
    @EJB private BranchFacade branchFacade;

    @Override protected AbstractFacade<DailyReconciliation> facade() { return facade; }
    @Override protected DailyReconciliation create() { return new DailyReconciliation(); }
    @Override protected Object idOf(DailyReconciliation t) { return t.getReconID(); }
    @Override protected String idField() { return "reconID"; }
    @Override protected Branch branchOf(DailyReconciliation t) { return t.getBranch(); }
    @Override protected String[] searchFields() { return new String[]{"note","branch.branchName"}; }

    @Override public List<?> options(String key) {
        if ("branch".equals(key)) return branchFacade.findAll();
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private PaymentFacade payments;
    @Override protected void beforeSave(DailyReconciliation r) {
        if (r.getReconDate().isAfter(java.time.LocalDate.now())) throw new IllegalArgumentException(Lang.t("The reconciliation date cannot be in the future"));
        if (r.getReconID() == null && facade.findBy("branch", r.getBranch()).stream().anyMatch(x -> x.getReconDate().equals(r.getReconDate()))) throw new IllegalArgumentException(Lang.t("This branch has already been reconciled for that day"));
        java.math.BigDecimal sum = payments.findBy("branch", r.getBranch()).stream().filter(p -> "Confirmed".equals(p.getStatus()) && p.getConfirmedAt() != null && p.getConfirmedAt().toLocalDate().equals(r.getReconDate()))
                .map(Payment::getAmount).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        r.setSystemTotal(sum); r.setDifference(r.getActualCashTotal().add(r.getActualBankTotal()).subtract(sum)); r.setCreatedBy(auth.getUser());
    }
}
