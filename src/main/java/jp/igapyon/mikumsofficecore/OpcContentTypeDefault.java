package jp.igapyon.mikumsofficecore;

public final class OpcContentTypeDefault {
    private final String extension;
    private final String contentType;

    public OpcContentTypeDefault(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    public String getExtension() {
        return extension;
    }

    public String getContentType() {
        return contentType;
    }
}
