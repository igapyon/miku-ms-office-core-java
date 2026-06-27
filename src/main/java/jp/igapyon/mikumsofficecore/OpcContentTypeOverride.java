package jp.igapyon.mikumsofficecore;

public final class OpcContentTypeOverride {
    private final String partName;
    private final String contentType;

    public OpcContentTypeOverride(String partName, String contentType) {
        this.partName = OpcPartPaths.normalizeOpcPartPath(partName);
        this.contentType = contentType;
    }

    public String getPartName() {
        return partName;
    }

    public String getContentType() {
        return contentType;
    }
}
