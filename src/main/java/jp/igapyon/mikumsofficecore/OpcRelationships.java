package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OpcRelationships {
    private static final Pattern RELATIONSHIP_PATTERN = Pattern.compile("<Relationship\\b([^>]*)/?>");

    private OpcRelationships() {
    }

    public static List<OpcRelationship> parseOpcRelationshipsXml(String xml) {
        List<OpcRelationship> relationships = new ArrayList<OpcRelationship>();
        Matcher matcher = RELATIONSHIP_PATTERN.matcher(xml);
        while (matcher.find()) {
            Map<String, String> attributes = XmlHelper.parseXmlAttributes(matcher.group(1) == null ? "" : matcher.group(1));
            String id = attributes.get("Id");
            String type = attributes.get("Type");
            String target = attributes.get("Target");
            if (id == null || type == null || target == null) {
                continue;
            }
            relationships.add(new OpcRelationship(id, type, target, attributes.get("TargetMode")));
        }
        return relationships;
    }

    public static String buildOpcRelationshipsXml(List<OpcRelationship> relationships) {
        StringBuilder rels = new StringBuilder();
        for (OpcRelationship relationship : relationships) {
            rels.append("<Relationship Id=\"")
                    .append(XmlHelper.escapeXmlAttribute(relationship.getId()))
                    .append("\" Type=\"")
                    .append(XmlHelper.escapeXmlAttribute(relationship.getType()))
                    .append("\" Target=\"")
                    .append(XmlHelper.escapeXmlAttribute(relationship.getTarget()))
                    .append("\"");
            if (relationship.getTargetMode() != null) {
                rels.append(" TargetMode=\"")
                        .append(XmlHelper.escapeXmlAttribute(relationship.getTargetMode()))
                        .append("\"");
            }
            rels.append("/>");
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + rels
                + "</Relationships>";
    }

    public static List<OpcRelationship> resolveOpcRelationships(
            List<OpcRelationship> relationships,
            String sourcePartPath) {
        List<OpcRelationship> resolved = new ArrayList<OpcRelationship>();
        for (OpcRelationship relationship : relationships) {
            resolved.add(new OpcRelationship(
                    relationship.getId(),
                    relationship.getType(),
                    OpcPartPaths.resolveOpcRelationshipTarget(
                            sourcePartPath,
                            relationship.getTarget(),
                            relationship.getTargetMode() == null ? "" : relationship.getTargetMode()),
                    relationship.getTargetMode()));
        }
        return resolved;
    }

    public static Map<String, OpcRelationship> relationshipArrayToMap(List<OpcRelationship> relationships) {
        Map<String, OpcRelationship> byId = new LinkedHashMap<String, OpcRelationship>();
        for (OpcRelationship relationship : relationships) {
            byId.put(relationship.getId(), relationship);
        }
        return byId;
    }
}
