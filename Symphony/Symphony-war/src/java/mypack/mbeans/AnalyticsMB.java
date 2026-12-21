//-------------------------- MAIN ----------------------------//
//  Filename	:	AnalyticsMB.java
//  Purpose		:	UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import mypack.util.Chart;
import mypack.util.Lang;
import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import mypack.util.AnalyticsService;
import mypack.sbeans.*;
import java.math.BigDecimal;

/** UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link. */
@Named("analyticsMB")
@ViewScoped
public class AnalyticsMB implements Serializable {
    @EJB private AnalyticsService service;
    @EJB private EnrollmentFacade enrollments;
    @EJB private ExamResultFacade examResults;
    @EJB private PaymentFacade payments;
    @EJB private LabBookingFacade labBookings;
    @EJB private LabSlotFacade labSlots;
    @EJB private InquiryFacade inquiries;
    private List<Object[]> months;
    private String type = "funnel";
    public List<SelectItem> getTypes() {
        return List.of(new SelectItem("funnel", Lang.t("Admissions funnel: advising → exam → enrollment → certificate")), new SelectItem("revenue", Lang.t("Revenue by month")), new SelectItem("classes", Lang.t("Class fill rate")),
                new SelectItem("rooms", Lang.t("Classroom use")), new SelectItem("labs", Lang.t("Lab use")), new SelectItem("faculty", Lang.t("Instructor teaching load")));
    }
    public List<String[]> getRows() { return service.report(type); }
    public long getEnrolledCount() { return enrollments.findAll().stream().filter(e -> "Enrolled".equals(e.getStatus()) || "Completed".equals(e.getStatus())).count(); }
    public long getApplicationCount() { return enrollments.findAll().stream().filter(e -> !"Cancelled".equals(e.getStatus())).count(); }
    public long getPassedCount() { return examResults.findAll().stream().filter(r -> Boolean.TRUE.equals(r.getIsPassed())).count(); }
    /** Results that have a pass or fail (final exams); entrance results only suggest a level. */
    public long getResultCount() { return examResults.findAll().stream().filter(r -> r.getIsPassed() != null).count(); }
    public long getInquiryCount() { return inquiries.count(); }
    public String getConversionRate() { return percent(inquiries.findBy("status", "Converted").size(), getInquiryCount()); }
    public String getLabUse() { return percent(getLabBookings(), getLabSeats()); }
    private static String percent(long part, long total) { return total == 0 ? "0.0%" : String.format(java.util.Locale.US, "%.1f%%", 100.0 * part / total); }

    /** Last six months: label, tuition, other fees, bar height of both (px, highest month = 200). */
    public List<Object[]> getMonths() {
        if (months != null) return months;
        java.time.YearMonth first = java.time.YearMonth.now().minusMonths(5);
        BigDecimal[][] sum = new BigDecimal[6][2];
        for (BigDecimal[] s : sum) java.util.Arrays.fill(s, BigDecimal.ZERO);
        for (mypack.ebeans.Payment p : payments.findBy("status", "Confirmed")) {
            if (p.getConfirmedAt() == null || p.getAmount() == null) continue;
            long i = first.until(java.time.YearMonth.from(p.getConfirmedAt()), java.time.temporal.ChronoUnit.MONTHS);
            if (i >= 0 && i < 6) { int k = "Tuition".equals(p.getFeeType()) ? 0 : 1; sum[(int) i][k] = sum[(int) i][k].add(p.getAmount()); }
        }
        double max = 1;
        for (BigDecimal[] s : sum) max = Math.max(max, s[0].add(s[1]).doubleValue());
        months = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) months.add(new Object[]{first.plusMonths(i).format(java.time.format.DateTimeFormatter.ofPattern("MM/yyyy")), sum[i][0], sum[i][1], Math.round(200 * sum[i][0].doubleValue() / max), Math.round(200 * sum[i][1].doubleValue() / max)});
        return months;
    }
    public String getPassRate() { long c = getPassedCount(), t = getResultCount(); return t == 0 ? "0.0%" : String.format(java.util.Locale.US, "%.1f%%", 100.0 * c / t); }
    public BigDecimal getConfirmedRevenue() { return payments.findBy("status", "Confirmed").stream().map(p -> p.getAmount()).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public long getLabSeats() { return labSlots.findAll().stream().mapToLong(s -> s.getSeats()).sum(); }
    public long getLabBookings() { return labBookings.findAll().stream().filter(b -> !"Cancelled".equals(b.getStatus())).count(); }
    public String show() { return null; }
    public String getType() { return type; } public void setType(String t) { type = t; }
    /** Chart of the chosen report, from the same rows as its table. */
    public List<Chart> getCharts() {
        List<String[]> rows = getRows();
        if (rows.size() < 2) return List.of();
        String title = getTypes().stream().filter(t -> t.getValue().equals(type)).map(SelectItem::getLabel).findFirst().orElse("");
        return switch (type) {
            case "revenue" -> {
                Chart c = new Chart(title, rows.get(0)[2], rows.get(0)[1], rows.get(0)[3]).columns().money();
                rows.stream().skip(1).forEach(r -> c.add(r[0], Chart.number(r[2]), Chart.number(r[1]), Chart.number(r[3]))); yield List.of(c.everyMonth());
            }
            case "classes" -> List.of(Chart.of(title, rows, 0, 4).scale("%", 100).top(15));
            case "rooms" -> {
                Chart c = new Chart(title + " - " + rows.get(0)[5]); rows.stream().skip(1).forEach(r -> c.add(r[1] + " - " + r[0], Chart.number(r[5]))); yield List.of(c.top(15));
            }
            case "labs" -> List.of(Chart.of(title, rows, 0, 5).scale("%", 100).top(15));
            case "faculty" -> List.of(Chart.of(title + " - " + rows.get(0)[3], rows, 0, 3).top(15));
            default -> List.of(Chart.of(title, rows, 0, 1));
        };
    }
}
