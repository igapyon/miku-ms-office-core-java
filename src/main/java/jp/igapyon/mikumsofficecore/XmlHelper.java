package jp.igapyon.mikumsofficecore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class XmlHelper {
    private static final Pattern ATTRIBUTE_PATTERN =
            Pattern.compile("([A-Za-z_][\\w:.-]*)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')");

    private XmlHelper() {
    }

    public static String escapeXmlText(String value) {
        return sanitizeXmlText(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static String escapeXmlAttribute(String value) {
        return escapeXmlText(value)
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    public static String sanitizeXmlText(String value) {
        StringBuilder builder = new StringBuilder();
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            if (codePoint == 0x09 || codePoint == 0x0a || codePoint == 0x0d
                    || (codePoint >= 0x20 && codePoint <= 0xd7ff)
                    || (codePoint >= 0xe000 && codePoint <= 0xfffd)
                    || (codePoint >= 0x10000 && codePoint <= 0x10ffff)) {
                builder.appendCodePoint(codePoint);
            }
            offset += Character.charCount(codePoint);
        }
        return builder.toString();
    }

    public static Map<String, String> parseXmlAttributes(String tag) {
        Map<String, String> attributes = new LinkedHashMap<String, String>();
        Matcher matcher = ATTRIBUTE_PATTERN.matcher(tag);
        while (matcher.find()) {
            String value = matcher.group(2) != null ? matcher.group(2) : matcher.group(3);
            attributes.put(matcher.group(1), decodeXmlEntities(value == null ? "" : value));
        }
        return attributes;
    }

    public static String decodeXmlEntities(String value) {
        return value
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }
}
