//-------------------------- MAIN ----------------------------//
//  Filename	:	LangMB.java
//  Purpose		:	English / Vietnamese texts for the pages (UC05.1, UC06.1, UC07.1). English is the main language.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.stream.Collectors;
import mypack.util.Lang;

/** English / Vietnamese texts for the pages (UC05.1, UC06.1, UC07.1). English is the main language. */
@Named("langMB")
@RequestScoped
public class LangMB {
    /** Text of a page. The English text is the key. */
    public String tr(String english) { return Lang.t(english); }
    /** The same, for a text inside a JavaScript string. */
    public String js(String english) { return Lang.t(english).replace("\\", "\\\\").replace("'", "\\'"); }
    /** Date and time as 2026-12-21 18:30; any other value is returned as text. */
    public String time(Object value) {
        return value instanceof java.time.LocalDateTime t ? t.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : value == null ? "" : value.toString();
    }
    /** An amount of money with separators and without empty decimals: 593,525 in English and 593.525 in Vietnamese. */
    public String money(Object value) {
        if (value == null || value.toString().isBlank()) return "";
        java.text.NumberFormat f = java.text.NumberFormat.getInstance(Lang.isVietnamese() ? java.util.Locale.of("vi", "VN") : java.util.Locale.US);
        java.math.BigDecimal n;
        try { n = new java.math.BigDecimal(value.toString().trim()); } catch (NumberFormatException e) { return value.toString(); }
        f.setMinimumFractionDigits(n.stripTrailingZeros().scale() > 0 ? 2 : 0); f.setMaximumFractionDigits(2);
        return f.format(n);
    }
    /** Readable name of a status, role, level or other database code. */
    public String code(Object value) { return Lang.code(value); }
    /** Picks the Vietnamese text when the language is Vietnamese and it exists, otherwise the English one. */
    public String pick(String en, String vi) { return Lang.isVietnamese() && vi != null && !vi.isBlank() ? vi : en; }
    public boolean isEnglish() { return !Lang.isVietnamese(); }
    public String getLang() { return Lang.current(); }
    /** Address of the current page in another language. */
    public String link(String lang) {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        HttpServletRequest req = (HttpServletRequest) ec.getRequest();
        String q = req.getQueryString();
        String rest = q == null ? "" : Arrays.stream(q.split("&")).filter(p -> !p.isEmpty() && !p.startsWith("lang=")).map(p -> p + "&").collect(Collectors.joining());
        return req.getContextPath() + req.getServletPath() + "?" + rest + "lang=" + lang;
    }
}
