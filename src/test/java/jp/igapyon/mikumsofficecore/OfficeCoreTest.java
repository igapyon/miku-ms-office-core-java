package jp.igapyon.mikumsofficecore;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class OfficeCoreTest {
    @Test
    void normalizesPartPathsAndResolvesRelationshipTargets() {
        assertEquals("word/document.xml", OpcPartPaths.normalizeOpcPartPath("/word/./media/../document.xml"));
        assertEquals("word/media/image1.png", OpcPartPaths.resolveOpcRelationshipTarget("word/document.xml", "media/image1.png"));
        assertEquals("docProps/core.xml", OpcPartPaths.resolveOpcRelationshipTarget("word/document.xml", "/docProps/core.xml"));
        assertEquals("https://example.invalid/file", OpcPartPaths.resolveOpcRelationshipTarget("word/document.xml", "https://example.invalid/file"));
        assertEquals("https://example.invalid/file", OpcPartPaths.resolveOpcRelationshipTarget("word/document.xml", "https://example.invalid/file", "External"));
        assertEquals("xl/_rels/workbook.xml.rels", OpcPartPaths.buildOpcRelationshipsPath("xl/workbook.xml"));
    }

    @Test
    void parsesRelationshipAndContentTypeXmlAtLowLevelPackageLayer() {
        List<OpcRelationship> relationships = OpcRelationships.parseOpcRelationshipsXml(
                "<Relationships>"
                        + "<Relationship Id=\"rId1\" Type=\"image\" Target=\"media/image1.png\"/>"
                        + "<Relationship Id=\"rId2\" Type=\"external\" Target=\"https://example.invalid\" TargetMode=\"External\"/>"
                        + "</Relationships>");

        assertEquals(2, relationships.size());
        assertEquals("rId1", relationships.get(0).getId());
        assertEquals("media/image1.png", relationships.get(0).getTarget());
        assertEquals("External", relationships.get(1).getTargetMode());

        OpcContentTypes contentTypes = OpcContentTypes.parseOpcContentTypesXml(
                "<Types>"
                        + "<Default Extension=\"png\" ContentType=\"image/png\"/>"
                        + "<Override PartName=\"/word/document.xml\" ContentType=\"application/doc+xml\"/>"
                        + "</Types>");

        assertEquals("application/doc+xml", OpcContentTypes.resolveOpcContentType(contentTypes, "word/document.xml"));
        assertEquals("image/png", OpcContentTypes.resolveOpcContentType(contentTypes, "word/media/image1.png"));
    }

    @Test
    void buildsPackageXmlHelpersWithoutProductSemantics() {
        String relationshipsXml = OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                new OpcRelationship("rId1", "officeDocument", "xl/workbook.xml"),
                new OpcRelationship("rId2", "external", "https://example.invalid/?a=1&b=2", "External")));
        List<OpcRelationship> relationships = OpcRelationships.parseOpcRelationshipsXml(relationshipsXml);
        assertEquals("xl/workbook.xml", relationships.get(0).getTarget());
        assertEquals("https://example.invalid/?a=1&b=2", relationships.get(1).getTarget());

        String contentTypesXml = OpcContentTypes.buildOpcContentTypesXml(new OpcContentTypes(
                Arrays.asList(new OpcContentTypeDefault("xml", "application/xml")),
                Arrays.asList(new OpcContentTypeOverride("xl/workbook.xml", "application/workbook+xml"))));
        OpcContentTypes parsed = OpcContentTypes.parseOpcContentTypesXml(contentTypesXml);
        assertEquals("application/workbook+xml", OpcContentTypes.resolveOpcContentType(parsed, "xl/workbook.xml"));
    }

    @Test
    void readsOfficePackageWithoutInterpretingDocumentMeaning() {
        byte[] zip = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("[Content_Types].xml", "<Types><Default Extension=\"png\" ContentType=\"image/png\"/></Types>"),
                new ZipEntryInput("word/media/image1.png", new byte[] {1, 2, 3})));
        OfficePackage officePackage = OfficePackages.readOfficePackage(zip);

        assertEquals(0, officePackage.getDiagnostics().size());
        assertNotNull(officePackage.getContentTypes());
        assertEquals("png", officePackage.getContentTypes().getDefaults().get(0).getExtension());
        assertEquals("word/media/image1.png", OfficePackages.listOfficeMediaParts(officePackage.getEntries()).get(0).getPath());
    }

    @Test
    void sanitizesXmlTextBeforeEscaping() {
        assertEquals("oktext", XmlHelper.sanitizeXmlText("ok\u0000text"));
        assertEquals("a&lt;&amp;&gt;", XmlHelper.escapeXmlText("a\u0000<&>"));
    }

    @Test
    void readsAndWritesZipEntries() {
        byte[] zip = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("b.txt", "B"),
                new ZipEntryInput("a.txt", "A")));
        ZipReadResult result = ZipPackage.readZipPackage(zip);

        assertEquals(0, result.getDiagnostics().size());
        assertEquals("a.txt", result.getEntries().get(0).getPath());
        assertEquals("b.txt", result.getEntries().get(1).getPath());
        assertEquals("A", ZipPackage.getZipTextEntry(result.getEntries(), "a.txt"));
    }

    @Test
    void upsertsZipEntryByNormalizedPath() {
        List<ZipEntryInput> entries = ZipPackage.upsertZipEntry(
                Arrays.asList(new ZipEntryInput("/word/document.xml", "old")),
                new ZipEntryInput("word/./document.xml", "new"));

        assertEquals(1, entries.size());
        assertEquals("word/document.xml", entries.get(0).getPath());
        assertArrayEquals("new".getBytes(StandardCharsets.UTF_8), entries.get(0).getData());
    }

    @Test
    void missingContentTypesProducesWarning() {
        byte[] zip = ZipPackage.writeZipPackage(Arrays.asList(new ZipEntryInput("word/document.xml", "<w:document/>")));
        OfficePackage officePackage = OfficePackages.readOfficePackage(zip);

        assertNull(officePackage.getContentTypes());
        assertEquals("opc.content_types.missing", officePackage.getDiagnostics().get(0).getCode());
    }
}
