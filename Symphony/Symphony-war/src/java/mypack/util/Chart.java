//-------------------------- MAIN ----------------------------//
//  Filename	:	Chart.java
//  Purpose		:	One chart of a report: bars that lie down for names, or columns for months and ranges. Drawn by WEB-INF/charts.xhtml from the numbers of the database.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** One chart of a report: bars that lie down for names, or columns for months and ranges. Drawn by WEB-INF/charts.xhtml from the numbers of the database. */
public class Chart implements Serializable {
    private final String title;
    private final List<String> series = new ArrayList<>();
    private List<Bar> bars = new ArrayList<>();
    private String unit = "", note;
    private boolean columns, money;
    private double max;

    public Chart(String title, String... series) { this.title = title; this.series.addAll(List.of(series)); }

    /** Standing columns, for a series of months or ranges. */
    public Chart columns() { columns = true; return this; }
    /** The numbers are amounts of money. */
    public Chart money() { money = true; return this; }
    /** Text after each number and the value of a full bar, for example "%" and 100. */
    public Chart scale(String unit, double max) { this.unit = unit; this.max = max; return this; }
    /** Adds a bar; several values are stacked. A value that is not a number means "no data". */
    public Chart add(String label, double... values) { bars.add(new Bar(label, values)); return this; }
    public Chart addAll(List<Map.Entry<String, Long>> rows) { rows.forEach(r -> add(Lang.code(r.getKey()), r.getValue())); return this; }
    /** Adds the months that have no record, so that the time between two columns is always the same. */
    public Chart everyMonth() {
        if (bars.size() < 2 || !bars.stream().allMatch(b -> b.label.matches("\\d{4}-\\d\\d"))) return this;
        List<Bar> all = new ArrayList<>();
        java.time.YearMonth next = java.time.YearMonth.parse(bars.get(0).label);
        for (Bar b : bars) {
            for (; next.isBefore(java.time.YearMonth.parse(b.label)); next = next.plusMonths(1)) all.add(new Bar(next.toString(), 0));
            all.add(b); next = next.plusMonths(1);
        }
        bars = all; return this;
    }
    /** Leaves out the names that have no data yet. */
    public Chart known() { bars.removeIf(b -> Double.isNaN(b.total)); return this; }
    /** Keeps the highest bars only, the highest first. */
    public Chart top(int size) {
        int all = bars.size();
        bars.sort(Comparator.comparingDouble((Bar b) -> Double.isNaN(b.total) ? -1 : b.total).reversed());
        if (all > size) { bars = new ArrayList<>(bars.subList(0, size)); note = Lang.t("The highest ") + size + Lang.t(" of ") + all + "."; }
        return this;
    }

    /** Chart of a report whose row 0 is the header; the text may be "66.7%" or "-". */
    public static Chart of(String title, List<String[]> rows, int label, int value) {
        Chart c = new Chart(title);
        for (int i = 1; i < rows.size(); i++) c.add(rows.get(i)[label], number(rows.get(i)[value]));
        return c;
    }
    /** The number of a report cell; "-" gives NaN. */
    public static double number(String text) {
        try { return Double.parseDouble(text.replace("%", "").replace(',', '.').trim()); } catch (NumberFormatException e) { return Double.NaN; }
    }

    private double full() { return max > 0 ? max : bars.stream().mapToDouble(b -> b.total).filter(v -> !Double.isNaN(v)).max().orElse(0); }
    private String text(double v) {
        if (Double.isNaN(v)) return "-";
        NumberFormat f = NumberFormat.getInstance(money && Lang.isVietnamese() ? Locale.of("vi", "VN") : Locale.US);
        f.setMaximumFractionDigits(2); f.setGroupingUsed(money);
        return f.format(v) + unit;
    }

    public String getTitle() { return title; }
    public String getNote() { return note; }
    public boolean isColumns() { return columns; }
    public List<String> getSeries() { return series; }
    public boolean isLegend() { return series.size() > 1; }
    public List<Bar> getBars() { return bars; }
    /** False when every value is missing or zero, so there is nothing to draw. */
    public boolean isDrawn() { return bars.stream().anyMatch(b -> b.total > 0); }

    /** A bar with its stacked parts. */
    public class Bar implements Serializable {
        private final String label;
        private final double[] values;
        private final double total;
        Bar(String label, double... values) { this.label = label; this.values = values; double t = 0; for (double v : values) t += v; total = t; }
        public String getLabel() { return label; }
        public String getText() { return text(total); }
        public List<Part> getParts() {
            List<Part> out = new ArrayList<>(); double full = full();
            for (int i = 0; i < values.length; i++) if (values[i] > 0 && full > 0) out.add(new Part(i + 1, Math.min(100, 100 * values[i] / full), (i < series.size() ? series.get(i) : label) + ": " + text(values[i])));
            return out;
        }
    }

    /** A coloured part of a bar: colour number, size in percent and the text shown under the pointer. */
    public static class Part implements Serializable {
        private final int tone; private final double size; private final String tip;
        Part(int tone, double size, String tip) { this.tone = tone; this.size = size; this.tip = tip; }
        public int getTone() { return tone; }
        public String getSize() { return String.format(Locale.US, "%.2f%%", size); }
        public String getTip() { return tip; }
    }
}
