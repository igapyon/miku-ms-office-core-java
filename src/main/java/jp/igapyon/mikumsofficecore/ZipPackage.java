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
import java.util.zip.DeflaterOutputStream;
import java.util.zip.ZipInputStream;

public final class ZipPackage {
    private static final Instant FIXED_TIMESTAMP = Instant.parse("1980-01-01T00:00:00Z");
    private static final long CENTRAL_DIRECTORY_SIGNATURE = 0x02014b50L;
    private static final long LOCAL_FILE_SIGNATURE = 0x04034b50L;
    private static final long EOCD_SIGNATURE = 0x06054b50L;
    private static final int ZIP_GENERAL_PURPOSE_FLAG_UTF8 = 0x0800;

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

        List<byte[]> localParts = new ArrayList<byte[]>();
        List<byte[]> centralParts = new ArrayList<byte[]>();
        int offset = 0;

        for (ZipEntryInput entry : prepared) {
            byte[] nameBytes = entry.getPath().getBytes(StandardCharsets.UTF_8);
            int method = entry.getCompression() == ZipCompressionMethod.STORE ? 0 : 8;
            byte[] compressed = entry.getCompression() == ZipCompressionMethod.STORE
                    ? entry.getData()
                    : deflateRaw(entry.getData(), options.getCompressionLevel());
            long crc = crc32(entry.getData());
            int dosTime = toDosTime(entry.getModifiedAt());
            int dosDate = toDosDate(entry.getModifiedAt());

            byte[] localHeader = new byte[30 + nameBytes.length];
            BinaryIo.writeUint32(localHeader, 0, LOCAL_FILE_SIGNATURE);
            BinaryIo.writeUint16(localHeader, 4, 20);
            BinaryIo.writeUint16(localHeader, 6, ZIP_GENERAL_PURPOSE_FLAG_UTF8);
            BinaryIo.writeUint16(localHeader, 8, method);
            BinaryIo.writeUint16(localHeader, 10, dosTime);
            BinaryIo.writeUint16(localHeader, 12, dosDate);
            BinaryIo.writeUint32(localHeader, 14, crc);
            BinaryIo.writeUint32(localHeader, 18, compressed.length);
            BinaryIo.writeUint32(localHeader, 22, entry.getData().length);
            BinaryIo.writeUint16(localHeader, 26, nameBytes.length);
            BinaryIo.writeUint16(localHeader, 28, 0);
            System.arraycopy(nameBytes, 0, localHeader, 30, nameBytes.length);
            localParts.add(localHeader);
            localParts.add(compressed);

            byte[] centralHeader = new byte[46 + nameBytes.length];
            BinaryIo.writeUint32(centralHeader, 0, CENTRAL_DIRECTORY_SIGNATURE);
            BinaryIo.writeUint16(centralHeader, 4, 20);
            BinaryIo.writeUint16(centralHeader, 6, 20);
            BinaryIo.writeUint16(centralHeader, 8, ZIP_GENERAL_PURPOSE_FLAG_UTF8);
            BinaryIo.writeUint16(centralHeader, 10, method);
            BinaryIo.writeUint16(centralHeader, 12, dosTime);
            BinaryIo.writeUint16(centralHeader, 14, dosDate);
            BinaryIo.writeUint32(centralHeader, 16, crc);
            BinaryIo.writeUint32(centralHeader, 20, compressed.length);
            BinaryIo.writeUint32(centralHeader, 24, entry.getData().length);
            BinaryIo.writeUint16(centralHeader, 28, nameBytes.length);
            BinaryIo.writeUint16(centralHeader, 30, 0);
            BinaryIo.writeUint16(centralHeader, 32, 0);
            BinaryIo.writeUint16(centralHeader, 34, 0);
            BinaryIo.writeUint16(centralHeader, 36, 0);
            BinaryIo.writeUint32(centralHeader, 38, 0);
            BinaryIo.writeUint32(centralHeader, 42, offset);
            System.arraycopy(nameBytes, 0, centralHeader, 46, nameBytes.length);
            centralParts.add(centralHeader);

            offset += localHeader.length + compressed.length;
        }

        byte[] centralDirectory = BinaryIo.concatBytes(centralParts);
        byte[] end = new byte[22];
        BinaryIo.writeUint32(end, 0, EOCD_SIGNATURE);
        BinaryIo.writeUint16(end, 4, 0);
        BinaryIo.writeUint16(end, 6, 0);
        BinaryIo.writeUint16(end, 8, prepared.size());
        BinaryIo.writeUint16(end, 10, prepared.size());
        BinaryIo.writeUint32(end, 12, centralDirectory.length);
        BinaryIo.writeUint32(end, 16, offset);
        BinaryIo.writeUint16(end, 20, 0);

        List<byte[]> zipParts = new ArrayList<byte[]>(localParts);
        zipParts.add(centralDirectory);
        zipParts.add(end);
        return BinaryIo.concatBytes(zipParts);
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

    private static byte[] deflateRaw(byte[] data, int compressionLevel) {
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            Deflater deflater = new Deflater(compressionLevel, true);
            DeflaterOutputStream output = new DeflaterOutputStream(buffer, deflater);
            output.write(data);
            output.finish();
            output.close();
            deflater.end();
            return buffer.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to deflate ZIP entry.", ex);
        }
    }

    private static long crc32(byte[] data) {
        CRC32 crc32 = new CRC32();
        crc32.update(data);
        return crc32.getValue();
    }

    private static int toDosTime(Instant instant) {
        java.time.ZonedDateTime dateTime = instant.atZone(java.time.ZoneOffset.UTC);
        return (dateTime.getHour() << 11) | (dateTime.getMinute() << 5) | (dateTime.getSecond() / 2);
    }

    private static int toDosDate(Instant instant) {
        java.time.ZonedDateTime dateTime = instant.atZone(java.time.ZoneOffset.UTC);
        int year = Math.max(1980, dateTime.getYear());
        return ((year - 1980) << 9) | (dateTime.getMonthValue() << 5) | dateTime.getDayOfMonth();
    }

    static boolean byteArrayEquals(byte[] left, byte[] right) {
        return Arrays.equals(left, right);
    }
}
