package jp.igapyon.mikumsofficecore;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

public final class ZipEntryInput {
    private final String path;
    private final byte[] data;
    private final ZipCompressionMethod compression;
    private final Instant modifiedAt;

    public ZipEntryInput(String path, String data) {
        this(path, data.getBytes(StandardCharsets.UTF_8), null, null);
    }

    public ZipEntryInput(String path, byte[] data) {
        this(path, data, null, null);
    }

    public ZipEntryInput(String path, byte[] data, ZipCompressionMethod compression, Instant modifiedAt) {
        this.path = path;
        this.data = data;
        this.compression = compression;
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

    public Instant getModifiedAt() {
        return modifiedAt;
    }
}
