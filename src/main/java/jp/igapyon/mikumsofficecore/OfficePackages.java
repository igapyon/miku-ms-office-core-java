package jp.igapyon.mikumsofficecore;

import java.util.ArrayList;
import java.util.List;

public final class OfficePackages {
    private OfficePackages() {
    }

    public static OfficePackage readOfficePackage(byte[] data) {
        ZipReadResult zip = ZipPackage.readZipPackage(data);
        return buildOfficePackageFromZipReadResult(zip.getEntries(), zip.getDiagnostics());
    }

    public static List<ZipEntry> listOfficeMediaParts(List<ZipEntry> entries) {
        List<ZipEntry> media = new ArrayList<ZipEntry>();
        for (ZipEntry entry : entries) {
            if (OpcPartPaths.normalizeOpcPartPath(entry.getPath()).contains("/media/")) {
                media.add(entry);
            }
        }
        return media;
    }

    public static List<OpcRelationship> readOfficePartRelationships(
            List<ZipEntry> entries,
            String sourcePartPath) {
        return readOfficePartRelationships(entries, sourcePartPath, new ReadOfficePartRelationshipsOptions());
    }

    public static List<OpcRelationship> readOfficePartRelationships(
            List<ZipEntry> entries,
            String sourcePartPath,
            ReadOfficePartRelationshipsOptions options) {
        String relsXml = ZipPackage.getZipTextEntry(entries, OpcPartPaths.buildOpcRelationshipsPath(sourcePartPath));
        if (relsXml == null) {
            return new ArrayList<OpcRelationship>();
        }
        List<OpcRelationship> relationships = OpcRelationships.parseOpcRelationshipsXml(relsXml);
        return options.isResolveTargets()
                ? OpcRelationships.resolveOpcRelationships(relationships, sourcePartPath)
                : relationships;
    }

    private static OfficePackage buildOfficePackageFromZipReadResult(
            List<ZipEntry> entries,
            List<OfficeDiagnostic> zipDiagnostics) {
        List<OfficeDiagnostic> diagnostics = new ArrayList<OfficeDiagnostic>(zipDiagnostics);
        String contentTypesXml = ZipPackage.getZipTextEntry(entries, "[Content_Types].xml");
        OpcContentTypes contentTypes = null;

        if (contentTypesXml == null) {
            diagnostics.add(Diagnostics.createDiagnostic(
                    DiagnosticSeverity.WARNING,
                    "opc.content_types.missing",
                    "The package does not contain [Content_Types].xml.",
                    "[Content_Types].xml"));
        } else {
            contentTypes = OpcContentTypes.parseOpcContentTypesXml(contentTypesXml);
        }

        return new OfficePackage(entries, contentTypes, diagnostics);
    }
}
