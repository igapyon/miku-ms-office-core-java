package jp.igapyon.mikumsofficecore;

import java.time.Instant;

public final class ZipWriteOptions {
    private Instant timestamp = ZipPackage.getDefaultZipEntryTimestamp();
    private ZipCompressionMethod compression = ZipCompressionMethod.STORE;
    private ZipOrder order = ZipOrder.STABLE;
    private int compressionLevel = 9;

    public Instant getTimestamp() {
        return timestamp;
    }

    public ZipWriteOptions setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public ZipCompressionMethod getCompression() {
        return compression;
    }

    public ZipWriteOptions setCompression(ZipCompressionMethod compression) {
        this.compression = compression;
        return this;
    }

    public ZipOrder getOrder() {
        return order;
    }

    public ZipWriteOptions setOrder(ZipOrder order) {
        this.order = order;
        return this;
    }

    public int getCompressionLevel() {
        return compressionLevel;
    }

    public ZipWriteOptions setCompressionLevel(int compressionLevel) {
        this.compressionLevel = compressionLevel;
        return this;
    }
}
