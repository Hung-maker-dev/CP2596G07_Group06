//-------------------------- MAIN ----------------------------//
//  Filename	:	Lang.java
//  Purpose		:	Text in the language of the current request. English is the main language, Vietnamese comes from vi.properties.
//  Create date	:	21/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Text in the language of the current request. The code always holds the English text; vi.properties holds the Vietnamese one. */
public final class Lang {
    public static final String EN = "en", VI = "vi";
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();
    private static final Properties TEXTS = load();

    private Lang() { }

    /** Set for each request by LangFilter. Work without a request uses English. */
    public static void use(String lang) { CURRENT.set(VI.equals(lang) ? VI : EN); }
    public static void clear() { CURRENT.remove(); }
    public static String current() { String l = CURRENT.get(); return l == null ? EN : l; }
    public static boolean isVietnamese() { return VI.equals(current()); }

    /** The text in the current language. Spaces around it are kept, so parts of a sentence can be joined. */
    public static String t(String english) {
        if (english == null || !isVietnamese()) return english;
        String key = english.strip(), found = TEXTS.getProperty(key);
        if (found == null) return english;
        int start = english.indexOf(key);
        return english.substring(0, start) + found + english.substring(start + key.length());
    }

    /** Readable name of a database code: PendingPayment is shown as "Pending payment" or "Chờ nộp phí". Any other text is returned as it is. */
    public static String code(Object value) {
        if (value == null) return "";
        String s = value.toString(), found = TEXTS.getProperty("code." + s);
        if (found == null) return s;
        if (isVietnamese()) return found;
        if ("true".equals(s)) return "Yes";
        if ("false".equals(s)) return "No";
        if (s.equals(s.toUpperCase())) return s;
        String words = s.replaceAll("([a-z])([A-Z])", "$1 $2");
        return words.charAt(0) + words.substring(1).toLowerCase();
    }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = Lang.class.getResourceAsStream("vi.properties")) {
            if (in == null) throw new IOException("vi.properties is missing");
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return p;
    }
}
