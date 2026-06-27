package jp.igapyon.mikumsofficecore;

import java.time.Instant;

public final class ZipEntry {
    private final String path;
    private final byte[] data;
    private final ZipCompressionMethod compression;
    private final long compressedSize;
    private final long uncompressedSize;
    private final long crc32;
    private final Instant modifiedAt;

    public ZipEntry(String path, byte[] data, ZipCompressionMethod compression,
            long compressedSize, long uncompressedSize, long crc32, Instant modifiedAt) {
        this.path = path;
        this.data = data;
        this.compression = compression;
        this.compressedSize = compressedSize;
        this.uncompressedSize = uncompressedSize;
        this.crc32 = crc32;
        this.modifiedAt = modifiedAt;
    }

    public String getPath() {
        return path;
    }

    public byte[] getData() {
        return data;
    }

    public ZipCompressionMethod getCompression() {
        return compression;
    }

    public long getCompressedSize() {
        return compressedSize;
    }

    public long getUncompressedSize() {
        return uncompressedSize;
    }

    public long getCrc32() {
        return crc32;
    }

    public Instant getModifiedAt() {
        return modifiedAt;
    }
}
