//-------------------------- MAIN ----------------------------//
//  Filename	:	SheetReader.java
//  Purpose		:	Reads the first sheet of an .xlsx file or a .csv file forsen by the user (UC17.4, UC23.4). Row 0 is the header.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.servlet.http.Part;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Reads the first sheet of an .xlsx file or a .csv file forsen by the user (UC17.4, UC23.4). Row 0 is the header. */
public final class SheetReader {
    private SheetReader() { }
    public static final long MAX_BYTES = 5L * 1024 * 1024;

    public static List<String[]> read(Part p) throws IOException, Exception {
        if (p == null || p.getSize() == 0 || p.getSubmittedFileName() == null) throw new IllegalArgumentException(Lang.t("Please choose an Excel (.xlsx) or CSV file from your computer"));
        if (p.getSize() > MAX_BYTES) throw new IllegalArgumentException(Lang.t("The file is larger than 5 MB"));
        String n = p.getSubmittedFileName().toLowerCase();
        try (InputStream in = p.getInputStream()) {
            if (n.endsWith(".xlsx")) return xlsx(in);
            if (n.endsWith(".csv")) return csv(in);
        } catch (IOException | RuntimeException e) { if (e instanceof IllegalArgumentException) throw (IllegalArgumentException) e; throw new IllegalArgumentException(Lang.t("The file could not be read, please check its format")); }
        throw new IllegalArgumentException(Lang.t("Only .xlsx or .csv files are supported"));
    }

    private static List<String[]> csv(InputStream in) throws IOException {
        List<String[]> out = new ArrayList<>(); BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)); String line; boolean first = true;
        while ((line = r.readLine()) != null) {
            if (first) { line = line.replace("\uFEFF", ""); first = false; }
            if (line.isBlank()) continue;
            List<String> cells = new ArrayList<>(); StringBuilder b = new StringBuilder(); boolean q = false; char sep = line.contains(";") && !line.contains(",") ? ';' : ',';
            for (int i = 0; i < line.length(); i++) { char c = line.charAt(i);
                if (c == '"') { if (q && i + 1 < line.length() && line.charAt(i + 1) == '"') { b.append('"'); i++; } else q = !q; }
                else if (c == sep && !q) { cells.add(b.toString().trim()); b.setLength(0); } else b.append(c); }
            cells.add(b.toString().trim()); out.add(cells.toArray(new String[0]));
        }
        return out;
    }

    private static List<String[]> xlsx(InputStream in) throws Exception {
        byte[] shared = null, sheet = null; long total = 0;
        try (ZipInputStream z = new ZipInputStream(in)) {
            ZipEntry e;
            while ((e = z.getNextEntry()) != null) {
                String n = e.getName(); if (!n.equals("xl/sharedStrings.xml") && !n.equals("xl/worksheets/sheet1.xml")) continue;
                ByteArrayOutputStream bo = new ByteArrayOutputStream(); byte[] buf = new byte[8192]; int k;
                while ((k = z.read(buf)) > 0) { total += k; if (total > 20L * 1024 * 1024) throw new IllegalArgumentException(Lang.t("The file is too large")); bo.write(buf, 0, k); }
                if (n.endsWith("sharedStrings.xml")) shared = bo.toByteArray(); else sheet = bo.toByteArray();
            }
        }
        if (sheet == null) throw new IllegalArgumentException(Lang.t("The first sheet was not found in the Excel file"));
        List<String> ss = new ArrayList<>();
        if (shared != null) { NodeList si = doc(shared).getElementsByTagName("si"); for (int i = 0; i < si.getLength(); i++) { StringBuilder b = new StringBuilder(); NodeList t = ((Element) si.item(i)).getElementsByTagName("t"); for (int j = 0; j < t.getLength(); j++) b.append(t.item(j).getTextContent()); ss.add(b.toString()); } }
        List<String[]> out = new ArrayList<>(); NodeList rows = doc(sheet).getElementsByTagName("row");
        for (int i = 0; i < rows.getLength(); i++) {
            NodeList cs = ((Element) rows.item(i)).getElementsByTagName("c"); TreeMap<Integer, String> m = new TreeMap<>();
            for (int j = 0; j < cs.getLength(); j++) {
                Element c = (Element) cs.item(j); String ref = c.getAttribute("r"); int col = 0; for (char ch : ref.toCharArray()) { if (!Character.isLetter(ch)) break; col = col * 26 + (Character.toUpperCase(ch) - 'A' + 1); }
                NodeList v = c.getElementsByTagName("v"); String val = v.getLength() == 0 ? c.getElementsByTagName("t").getLength() > 0 ? c.getElementsByTagName("t").item(0).getTextContent() : "" : v.item(0).getTextContent();
                if ("s".equals(c.getAttribute("t")) && !val.isEmpty()) val = ss.get(Integer.parseInt(val));
                m.put(col - 1, val.trim());
            }
            if (m.isEmpty()) continue;
            String[] row = new String[m.lastKey() + 1]; Arrays.fill(row, ""); m.forEach((k, x) -> row[k] = x); out.add(row);
        }
        return out;
    }
    private static Document doc(byte[] b) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance(); f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(b));
    }
}
