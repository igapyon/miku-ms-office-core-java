package jp.igapyon.mikumsofficecore;

public final class ReadOfficePartRelationshipsOptions {
    private boolean resolveTargets = true;

    public boolean isResolveTargets() {
        return resolveTargets;
    }

    public ReadOfficePartRelationshipsOptions setResolveTargets(boolean resolveTargets) {
        this.resolveTargets = resolveTargets;
        return this;
    }
}
