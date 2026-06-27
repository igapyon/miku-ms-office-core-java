package jp.igapyon.mikumsofficecore;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class BinaryIo {
    private BinaryIo() {
    }

    public static int readUint16(byte[] data, int offset) {
        return (data[offset] & 0xff) | ((data[offset + 1] & 0xff) << 8);
    }

    public static long readUint32(byte[] data, int offset) {
        return ((long) data[offset] & 0xff)
                | (((long) data[offset + 1] & 0xff) << 8)
                | (((long) data[offset + 2] & 0xff) << 16)
                | (((long) data[offset + 3] & 0xff) << 24);
    }

    public static void writeUint16(byte[] buffer, int offset, int value) {
        buffer[offset] = (byte) (value & 0xff);
        buffer[offset + 1] = (byte) ((value >>> 8) & 0xff);
    }

    public static void writeUint32(byte[] buffer, int offset, long value) {
        buffer[offset] = (byte) (value & 0xff);
        buffer[offset + 1] = (byte) ((value >>> 8) & 0xff);
        buffer[offset + 2] = (byte) ((value >>> 16) & 0xff);
        buffer[offset + 3] = (byte) ((value >>> 24) & 0xff);
    }

    public static byte[] concatBytes(List<byte[]> parts) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            output.write(part, 0, part.length);
        }
        return output.toByteArray();
    }

    public static byte[] asBytes(String data) {
        return data.getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] asBytes(byte[] data) {
        return data;
    }
}
