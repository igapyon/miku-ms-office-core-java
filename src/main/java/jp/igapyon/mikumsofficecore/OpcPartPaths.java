package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OpcPartPaths {
    private OpcPartPaths() {
    }

    public static String normalizeOpcPartPath(String partPath) {
        String withoutHash = partPath.split("#", 2)[0];
        String raw = withoutHash.replace('\\', '/').replaceFirst("^/+", "");
        List<String> parts = new ArrayList<String>();

        for (String part : raw.split("/")) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }
            if ("..".equals(part)) {
                if (parts.isEmpty()) {
                    throw new IllegalArgumentException("OPC part path escapes package root: " + partPath);
                }
                parts.remove(parts.size() - 1);
                continue;
            }
            parts.add(part);
        }

        if (parts.isEmpty()) {
            throw new IllegalArgumentException("OPC part path is empty: " + partPath);
        }
        return join(parts, "/");
    }

    public static String resolveOpcRelationshipTarget(String sourcePartPath, String target) {
        return resolveOpcRelationshipTarget(sourcePartPath, target, "");
    }

    public static String resolveOpcRelationshipTarget(String sourcePartPath, String target, String targetMode) {
        if ("external".equals(targetMode.toLowerCase(Locale.ROOT))) {
            return target;
        }
        if (target.matches("(?i)^[a-z][a-z0-9+.-]*:.*")) {
            return target;
        }
        if (target.startsWith("/")) {
            return normalizeOpcPartPath(target);
        }

        String source = normalizeOpcPartPath(sourcePartPath);
        int slashIndex = source.lastIndexOf('/');
        String sourceDirectory = slashIndex < 0 ? "" : source.substring(0, slashIndex);
        return normalizeOpcPartPath(sourceDirectory.isEmpty() ? target : sourceDirectory + "/" + target);
    }

    public static int compareOpcPartPaths(String a, String b) {
        return a.compareTo(b);
    }

    public static String buildOpcRelationshipsPath(String sourcePartPath) {
        String source = normalizeOpcPartPath(sourcePartPath);
        int slashIndex = source.lastIndexOf('/');
        String directory = slashIndex < 0 ? "" : source.substring(0, slashIndex);
        String fileName = slashIndex < 0 ? source : source.substring(slashIndex + 1);
        return directory.isEmpty() ? "_rels/" + fileName + ".rels" : directory + "/_rels/" + fileName + ".rels";
    }

    private static String join(List<String> values, String separator) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < values.size(); index++) {
            if (index > 0) {
                builder.append(separator);
            }
            builder.append(values.get(index));
        }
        return builder.toString();
    }
}
