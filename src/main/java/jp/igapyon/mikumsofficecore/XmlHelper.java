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
        for (int index = 0; index < value.length(); index++) {
            char ch = value.charAt(index);
            if (ch == 0x09 || ch == 0x0a || ch == 0x0d
                    || (ch >= 0x20 && ch <= 0xd7ff)
                    || (ch >= 0xe000 && ch <= 0xfffd)) {
                builder.append(ch);
            }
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
