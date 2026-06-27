package jp.igapyon.mikumsofficecore;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public final class ZipPackage {
    private static final Instant FIXED_TIMESTAMP = Instant.parse("1980-01-01T00:00:00Z");

    private ZipPackage() {
    }

    public static Instant getDefaultZipEntryTimestamp() {
        return FIXED_TIMESTAMP;
    }

    public static ZipReadResult readZipPackage(byte[] data) {
        List<ZipEntry> entries = new ArrayList<ZipEntry>();
        List<OfficeDiagnostic> diagnostics = new ArrayList<OfficeDiagnostic>();
        try {
            ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int length;
                while ((length = zip.read(chunk)) >= 0) {
                    buffer.write(chunk, 0, length);
                }
                byte[] entryData = buffer.toByteArray();
                entries.add(new ZipEntry(
                        OpcPartPaths.normalizeOpcPartPath(entry.getName()),
                        entryData,
                        entry.getMethod() == java.util.zip.ZipEntry.STORED ? ZipCompressionMethod.STORE : ZipCompressionMethod.DEFLATE,
                        entry.getCompressedSize(),
                        entry.getSize() >= 0 ? entry.getSize() : entryData.length,
                        entry.getCrc(),
                        entry.getTime() >= 0 ? Instant.ofEpochMilli(entry.getTime()) : FIXED_TIMESTAMP));
            }
        } catch (IOException | IllegalArgumentException ex) {
            diagnostics.add(Diagnostics.createDiagnostic(
                    DiagnosticSeverity.ERROR,
                    "zip.entry.read_failed",
                    ex.getMessage() == null ? ex.toString() : ex.getMessage()));
        }
        return new ZipReadResult(entries, diagnostics);
    }

    public static byte[] writeZipPackage(List<ZipEntryInput> entries) {
        return writeZipPackage(entries, new ZipWriteOptions());
    }

    public static byte[] writeZipPackage(List<ZipEntryInput> entries, ZipWriteOptions options) {
        List<ZipEntryInput> prepared = new ArrayList<ZipEntryInput>();
        for (ZipEntryInput entry : entries) {
            prepared.add(new ZipEntryInput(
                    OpcPartPaths.normalizeOpcPartPath(entry.getPath()),
                    entry.getData(),
                    entry.getCompression() == null ? options.getCompression() : entry.getCompression(),
                    entry.getModifiedAt() == null ? options.getTimestamp() : entry.getModifiedAt()));
        }

        if (options.getOrder() == ZipOrder.STABLE) {
            Collections.sort(prepared, new Comparator<ZipEntryInput>() {
                @Override
                public int compare(ZipEntryInput left, ZipEntryInput right) {
                    return OpcPartPaths.compareOpcPartPaths(left.getPath(), right.getPath());
                }
            });
        }

        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(buffer, StandardCharsets.UTF_8);
            zip.setLevel(options.getCompressionLevel());
            for (ZipEntryInput entry : prepared) {
                java.util.zip.ZipEntry zipEntry = new java.util.zip.ZipEntry(entry.getPath());
                zipEntry.setTime(entry.getModifiedAt().toEpochMilli());
                if (entry.getCompression() == ZipCompressionMethod.STORE) {
                    CRC32 crc32 = new CRC32();
                    crc32.update(entry.getData());
                    zipEntry.setMethod(java.util.zip.ZipEntry.STORED);
                    zipEntry.setSize(entry.getData().length);
                    zipEntry.setCompressedSize(entry.getData().length);
                    zipEntry.setCrc(crc32.getValue());
                } else {
                    zipEntry.setMethod(java.util.zip.ZipEntry.DEFLATED);
                }
                zip.putNextEntry(zipEntry);
                zip.write(entry.getData());
                zip.closeEntry();
            }
            zip.finish();
            zip.close();
            return buffer.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write ZIP package.", ex);
        }
    }

    public static ZipEntry getZipEntry(List<ZipEntry> entries, String entryPath) {
        String normalized = OpcPartPaths.normalizeOpcPartPath(entryPath);
        for (ZipEntry entry : entries) {
            if (entry.getPath().equals(normalized)) {
                return entry;
            }
        }
        return null;
    }

    public static String getZipTextEntry(List<ZipEntry> entries, String entryPath) {
        ZipEntry entry = getZipEntry(entries, entryPath);
        return entry == null ? null : new String(entry.getData(), StandardCharsets.UTF_8);
    }

    public static List<ZipEntryInput> upsertZipEntry(List<ZipEntryInput> entries, ZipEntryInput entry) {
        String normalized = OpcPartPaths.normalizeOpcPartPath(entry.getPath());
        List<ZipEntryInput> next = new ArrayList<ZipEntryInput>();
        for (ZipEntryInput item : entries) {
            if (!OpcPartPaths.normalizeOpcPartPath(item.getPath()).equals(normalized)) {
                next.add(item);
            }
        }
        next.add(new ZipEntryInput(normalized, entry.getData(), entry.getCompression(), entry.getModifiedAt()));
        return next;
    }

    public static int deflaterLevelForParity() {
        return Deflater.BEST_COMPRESSION;
    }

    static boolean byteArrayEquals(byte[] left, byte[] right) {
        return Arrays.equals(left, right);
    }
}
