//-------------------------- MAIN ----------------------------//
//  Filename	:	FileStore.java
//  Purpose		:	Stores files uploaded from the user's computer under one folder (system property symphony.upload.dir) after validating type and size.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/** Stores files uploaded from the user's computer under one folder (system property symphony.upload.dir) after validating type and size. */
public final class FileStore {
    public static final long MAX_BYTES = 10L * 1024 * 1024;
    public static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    public static final String IMAGE_ACCEPT = ".png,.jpg,.jpeg";
    public static final String PROOF_ACCEPT = ".pdf,.png,.jpg,.jpeg";
    public static final String ACCEPT = ".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt,.zip,.png,.jpg,.jpeg,.java,.sql";
    private static final Set<String> EXT = Set.of("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt", "zip", "png", "jpg", "jpeg", "java", "sql");
    private FileStore() { }

    public static Path dir() throws IOException {
        return Files.createDirectories(Paths.get(System.getProperty("symphony.upload.dir", System.getProperty("java.io.tmpdir") + "/symphony-uploads")));
    }

    /** Validates and saves the part; returns the stored name. Throws IllegalArgumentException with a user-friendly message. */
    public static String save(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) throw new IllegalArgumentException(Lang.t("Please choose a file from your computer"));
        if (part.getSize() > MAX_BYTES) throw new IllegalArgumentException(Lang.t("The file is larger than the maximum of 10 MB"));
        String name = Paths.get(part.getSubmittedFileName()).getFileName().toString().replaceAll("[^\\w.\\- ]", "_");
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
        if (!EXT.contains(ext)) throw new IllegalArgumentException(Lang.t("This file format is not supported (allowed: ") + ACCEPT + ")");
        String stored = UUID.randomUUID().toString().substring(0, 8) + "_" + name;
        try (InputStream in = part.getInputStream()) { Files.copy(in, dir().resolve(stored)); }
        return stored;
    }

    /** Stores a PNG or JPEG after checking both its extension and file signature. */
    public static String saveImage(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) throw new IllegalArgumentException(Lang.t("Please choose an image from your computer"));
        if (part.getSize() > MAX_IMAGE_BYTES) throw new IllegalArgumentException(Lang.t("The image is larger than the maximum of 5 MB"));
        String original = Paths.get(part.getSubmittedFileName()).getFileName().toString().replaceAll("[^\\w.\\- ]", "_");
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase();
        if (!Set.of("png", "jpg", "jpeg").contains(ext)) throw new IllegalArgumentException(Lang.t("Only PNG or JPEG images are accepted"));

        String storedName = original.length() > 170 ? original.substring(original.length() - 170) : original;
        String stored = UUID.randomUUID().toString().substring(0, 8) + "_" + storedName;
        try (InputStream in = part.getInputStream()) {
            byte[] header = in.readNBytes(8);
            boolean png = header.length == 8 && (header[0] & 0xff) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                    && header[4] == 0x0d && header[5] == 0x0a && header[6] == 0x1a && header[7] == 0x0a;
            boolean jpeg = header.length >= 3 && (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
            if (!("png".equals(ext) && png) && !(("jpg".equals(ext) || "jpeg".equals(ext)) && jpeg)) throw new IllegalArgumentException(Lang.t("The file is not a valid PNG or JPEG image"));
            Path target = dir().resolve(stored);
            try (var out = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                out.write(header);
                in.transferTo(out);
            }
        }
        return stored;
    }

    /** Stores a payment receipt or transfer proof from the supported document and image formats. */
    public static String saveProof(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) return null;
        if (part.getSize() > MAX_IMAGE_BYTES) throw new IllegalArgumentException(Lang.t("The payment proof is larger than the maximum of 5 MB"));
        String original = Paths.get(part.getSubmittedFileName()).getFileName().toString().replaceAll("[^\\w.\\- ]", "_");
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase();
        if (!Set.of("pdf", "png", "jpg", "jpeg").contains(ext)) throw new IllegalArgumentException(Lang.t("The payment proof must be a PDF, PNG, or JPEG file"));
        String storedName = original.length() > 170 ? original.substring(original.length() - 170) : original;
        String stored = UUID.randomUUID().toString().substring(0, 8) + "_" + storedName;
        try (InputStream in = part.getInputStream()) {
            byte[] header = in.readNBytes(8);
            boolean pdf = "pdf".equals(ext) && header.length >= 5 && header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F' && header[4] == '-';
            boolean png = "png".equals(ext) && header.length == 8 && (header[0] & 0xff) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G' && header[4] == 0x0d && header[5] == 0x0a && header[6] == 0x1a && header[7] == 0x0a;
            boolean jpeg = ("jpg".equals(ext) || "jpeg".equals(ext)) && header.length >= 3 && (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
            if (!(pdf || png || jpeg)) throw new IllegalArgumentException(Lang.t("The file content does not match the payment proof format"));
            try (var out = Files.newOutputStream(dir().resolve(stored), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                out.write(header);
                in.transferTo(out);
            }
        }
        return stored;
    }
    public static Path path(String stored) throws IOException {
        if (stored == null || stored.isBlank()) return null;
        Path p = dir().resolve(stored).normalize();
        if (!p.startsWith(dir().normalize()) || !Files.isRegularFile(p)) return null;
        return p;
    }
    public static void delete(String stored) { if (stored == null || stored.isBlank()) return; try { Path p = path(stored); if (p != null) Files.deleteIfExists(p); } catch (IOException e) { /* ignore */ } }
    public static String displayName(String stored) { return stored == null ? "" : stored.substring(stored.indexOf('_') + 1); }
}
