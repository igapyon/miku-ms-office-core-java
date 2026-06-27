package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OpcContentTypes {
    private static final Pattern DEFAULT_PATTERN = Pattern.compile("<Default\\b([^>]*)/?>");
    private static final Pattern OVERRIDE_PATTERN = Pattern.compile("<Override\\b([^>]*)/?>");

    private final List<OpcContentTypeDefault> defaults;
    private final List<OpcContentTypeOverride> overrides;

    public OpcContentTypes(List<OpcContentTypeDefault> defaults, List<OpcContentTypeOverride> overrides) {
        this.defaults = Collections.unmodifiableList(new ArrayList<OpcContentTypeDefault>(defaults));
        this.overrides = Collections.unmodifiableList(new ArrayList<OpcContentTypeOverride>(overrides));
    }

    public List<OpcContentTypeDefault> getDefaults() {
        return defaults;
    }

    public List<OpcContentTypeOverride> getOverrides() {
        return overrides;
    }

    public static OpcContentTypes parseOpcContentTypesXml(String xml) {
        List<OpcContentTypeDefault> defaults = new ArrayList<OpcContentTypeDefault>();
        List<OpcContentTypeOverride> overrides = new ArrayList<OpcContentTypeOverride>();

        Matcher defaultMatcher = DEFAULT_PATTERN.matcher(xml);
        while (defaultMatcher.find()) {
            Map<String, String> attributes = XmlHelper.parseXmlAttributes(defaultMatcher.group(1) == null ? "" : defaultMatcher.group(1));
            String extension = attributes.get("Extension");
            String contentType = attributes.get("ContentType");
            if (extension != null && contentType != null) {
                defaults.add(new OpcContentTypeDefault(extension, contentType));
            }
        }

        Matcher overrideMatcher = OVERRIDE_PATTERN.matcher(xml);
        while (overrideMatcher.find()) {
            Map<String, String> attributes = XmlHelper.parseXmlAttributes(overrideMatcher.group(1) == null ? "" : overrideMatcher.group(1));
            String partName = attributes.get("PartName");
            String contentType = attributes.get("ContentType");
            if (partName != null && contentType != null) {
                overrides.add(new OpcContentTypeOverride(partName, contentType));
            }
        }

        return new OpcContentTypes(defaults, overrides);
    }

    public static String resolveOpcContentType(OpcContentTypes contentTypes, String partPath) {
        String normalized = OpcPartPaths.normalizeOpcPartPath(partPath);
        for (OpcContentTypeOverride override : contentTypes.getOverrides()) {
            if (override.getPartName().equals(normalized)) {
                return override.getContentType();
            }
        }

        String extension = "";
        int dotIndex = normalized.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = normalized.substring(dotIndex + 1);
        }
        for (OpcContentTypeDefault item : contentTypes.getDefaults()) {
            if (item.getExtension().equals(extension)) {
                return item.getContentType();
            }
        }
        return null;
    }

    public static String buildOpcContentTypesXml(OpcContentTypes contentTypes) {
        StringBuilder builder = new StringBuilder();
        builder.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        builder.append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">");
        for (OpcContentTypeDefault item : contentTypes.getDefaults()) {
            builder.append("<Default Extension=\"")
                    .append(XmlHelper.escapeXmlAttribute(item.getExtension()))
                    .append("\" ContentType=\"")
                    .append(XmlHelper.escapeXmlAttribute(item.getContentType()))
                    .append("\"/>");
        }
        for (OpcContentTypeOverride item : contentTypes.getOverrides()) {
            builder.append("<Override PartName=\"/")
                    .append(XmlHelper.escapeXmlAttribute(OpcPartPaths.normalizeOpcPartPath(item.getPartName())))
                    .append("\" ContentType=\"")
                    .append(XmlHelper.escapeXmlAttribute(item.getContentType()))
                    .append("\"/>");
        }
        builder.append("</Types>");
        return builder.toString();
    }
}
