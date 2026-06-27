package jp.igapyon.mikumsofficecore;

public final class OpcRelationship {
    private final String id;
    private final String type;
    private final String target;
    private final String targetMode;

    public OpcRelationship(String id, String type, String target) {
        this(id, type, target, null);
    }

    public OpcRelationship(String id, String type, String target, String targetMode) {
        this.id = id;
        this.type = type;
        this.target = target;
        this.targetMode = targetMode;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    public String getTargetMode() {
        return targetMode;
    }
}
