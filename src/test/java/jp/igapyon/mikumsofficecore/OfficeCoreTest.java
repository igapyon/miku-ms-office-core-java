package jp.igapyon.mikumsofficecore;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OfficeCoreTest {
    private static final long CENTRAL_DIRECTORY_SIGNATURE = 0x02014b50L;
    private static final int ZIP_GENERAL_PURPOSE_FLAG_UTF8 = 0x0800;
    private static final String REL_CORE_PROPERTIES = "http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties";
    private static final String REL_DRAWING = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/drawing";
    private static final String REL_EXTENDED_PROPERTIES = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties";
    private static final String REL_HYPERLINK = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink";
    private static final String REL_IMAGE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/image";
    private static final String REL_NUMBERING = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/numbering";
    private static final String REL_OFFICE_DOCUMENT = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument";
    private static final String REL_STYLES = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles";
    private static final String REL_WORKSHEET = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet";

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
    void loadsPackagePartsContentTypesMediaAndResolvedRelationships() {
        byte[] packageBytes = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("[Content_Types].xml", OpcContentTypes.buildOpcContentTypesXml(new OpcContentTypes(
                        Arrays.asList(
                                new OpcContentTypeDefault("rels", "application/vnd.openxmlformats-package.relationships+xml"),
                                new OpcContentTypeDefault("xml", "application/xml"),
                                new OpcContentTypeDefault("png", "image/png")),
                        Arrays.asList(
                                new OpcContentTypeOverride(
                                        "word/document.xml",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"),
                                new OpcContentTypeOverride(
                                        "xl/workbook.xml",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"),
                                new OpcContentTypeOverride(
                                        "xl/worksheets/sheet1.xml",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"))))),
                new ZipEntryInput("word/_rels/document.xml.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rIdImage", REL_IMAGE, "media/image1.png"),
                        new OpcRelationship("rIdExternal", REL_HYPERLINK, "https://example.com/read-side", "External")))),
                new ZipEntryInput("xl/_rels/workbook.xml.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rIdSheet1", REL_WORKSHEET, "worksheets/sheet1.xml"),
                        new OpcRelationship("rIdStyles", REL_STYLES, "styles.xml")))),
                new ZipEntryInput("word/document.xml", "<w:document/>"),
                new ZipEntryInput("word/media/image1.png", new byte[] {1, 2, 3}),
                new ZipEntryInput("xl/workbook.xml", "<workbook/>"),
                new ZipEntryInput("xl/worksheets/sheet1.xml", "<worksheet/>"),
                new ZipEntryInput("xl/styles.xml", "<styleSheet/>")));

        OfficePackage officePackage = OfficePackages.readOfficePackage(packageBytes);

        assertEquals(0, officePackage.getDiagnostics().size());
        assertNotNull(officePackage.getContentTypes());
        assertEquals("image/png", OpcContentTypes.resolveOpcContentType(officePackage.getContentTypes(), "word/media/image1.png"));
        assertEquals("word/media/image1.png", OfficePackages.listOfficeMediaParts(officePackage.getEntries()).get(0).getPath());

        Map<String, OpcRelationship> docRelationships = OpcRelationships.relationshipArrayToMap(
                OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "word/document.xml"));
        assertRelationship(docRelationships.get("rIdImage"), "rIdImage", REL_IMAGE, "word/media/image1.png", null);
        assertRelationship(docRelationships.get("rIdExternal"), "rIdExternal", REL_HYPERLINK, "https://example.com/read-side", "External");

        Map<String, OpcRelationship> workbookRelationships = OpcRelationships.relationshipArrayToMap(
                OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "xl/workbook.xml"));
        assertRelationship(workbookRelationships.get("rIdSheet1"), "rIdSheet1", REL_WORKSHEET, "xl/worksheets/sheet1.xml", null);
        assertRelationship(workbookRelationships.get("rIdStyles"), "rIdStyles", REL_STYLES, "xl/styles.xml", null);
        assertEquals(0, OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "xl/worksheets/sheet1.xml").size());
    }

    @Test
    void readsRealDocxFixtureAtPackagePlumbingLayer() throws IOException {
        OfficePackage officePackage = OfficePackages.readOfficePackage(readResourceBytes("fixtures/office/word-headings-basic.docx"));

        assertEquals(0, officePackage.getDiagnostics().size());
        assertNotNull(officePackage.getContentTypes());
        assertTrue(hasEntry(officePackage.getEntries(), "word/document.xml"));
        assertEquals(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml",
                OpcContentTypes.resolveOpcContentType(officePackage.getContentTypes(), "word/document.xml"));

        Map<String, OpcRelationship> relationships = OpcRelationships.relationshipArrayToMap(
                OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "word/document.xml"));
        assertRelationship(relationships.get("rId1"), "rId1", REL_NUMBERING, "word/numbering.xml", null);
        assertRelationship(relationships.get("rId2"), "rId2", REL_STYLES, "word/styles.xml", null);
    }

    @Test
    void readsRealXlsxFixtureAtPackagePlumbingLayer() throws IOException {
        OfficePackage officePackage = OfficePackages.readOfficePackage(readResourceBytes("fixtures/office/xlsx2md-basic-sample01.xlsx"));

        assertEquals(0, officePackage.getDiagnostics().size());
        assertNotNull(officePackage.getContentTypes());
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml",
                OpcContentTypes.resolveOpcContentType(officePackage.getContentTypes(), "xl/workbook.xml"));
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml",
                OpcContentTypes.resolveOpcContentType(officePackage.getContentTypes(), "xl/worksheets/sheet1.xml"));

        Map<String, OpcRelationship> relationships = OpcRelationships.relationshipArrayToMap(
                OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "xl/workbook.xml"));
        assertRelationship(relationships.get("rId1"), "rId1", REL_WORKSHEET, "xl/worksheets/sheet1.xml", null);
    }

    @Test
    void readsRealMikuprojectXlsxFixtureAtPackagePlumbingLayer() throws IOException {
        OfficePackage officePackage = OfficePackages.readOfficePackage(readResourceBytes("fixtures/office/mikuproject-sample.xlsx"));

        assertEquals(0, officePackage.getDiagnostics().size());
        assertNotNull(officePackage.getContentTypes());
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml",
                OpcContentTypes.resolveOpcContentType(officePackage.getContentTypes(), "xl/workbook.xml"));

        List<OpcRelationship> relationships = OfficePackages.readOfficePartRelationships(officePackage.getEntries(), "xl/workbook.xml");
        int worksheetIndex = 1;
        for (OpcRelationship relationship : relationships) {
            if (REL_WORKSHEET.equals(relationship.getType())) {
                assertEquals("xl/worksheets/sheet" + worksheetIndex + ".xml", relationship.getTarget());
                worksheetIndex += 1;
            }
        }
        assertEquals(8, worksheetIndex);
    }

    @Test
    void buildsDocxLikePackageShellWithoutDocumentSemanticsInCore() {
        List<ZipEntryInput> imageEntries = Arrays.asList(
                new ZipEntryInput("word/media/image1.gif", new byte[] {1, 2, 3}),
                new ZipEntryInput("word/media/image2.bin", new byte[] {4, 5, 6}));
        String documentRelationships = OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                new OpcRelationship("rIdStyles", REL_STYLES, "styles.xml"),
                new OpcRelationship("rIdNumbering", REL_NUMBERING, "numbering.xml"),
                new OpcRelationship("rId1", REL_HYPERLINK, "https://example.com/path?a=1&b=2", "External"),
                new OpcRelationship("rId2", REL_IMAGE, "media/image1.gif")));

        byte[] packageBytes = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("[Content_Types].xml", buildDocxLikeContentTypesXml(imageEntries)),
                new ZipEntryInput("_rels/.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rId1", REL_OFFICE_DOCUMENT, "word/document.xml")))),
                new ZipEntryInput("docProps/app.xml", "<Properties/>"),
                new ZipEntryInput("docProps/core.xml", "<cp:coreProperties/>"),
                new ZipEntryInput("word/document.xml", "<w:document/>"),
                new ZipEntryInput("word/_rels/document.xml.rels", documentRelationships),
                new ZipEntryInput("word/styles.xml", "<w:styles/>"),
                new ZipEntryInput("word/numbering.xml", "<w:numbering/>"),
                imageEntries.get(0),
                imageEntries.get(1)));
        ZipReadResult readResult = ZipPackage.readZipPackage(packageBytes);

        assertEquals(0, readResult.getDiagnostics().size());
        assertEquals(Arrays.asList(
                "[Content_Types].xml",
                "_rels/.rels",
                "docProps/app.xml",
                "docProps/core.xml",
                "word/_rels/document.xml.rels",
                "word/document.xml",
                "word/media/image1.gif",
                "word/media/image2.bin",
                "word/numbering.xml",
                "word/styles.xml"), entryPaths(readResult.getEntries()));

        String contentTypesXml = ZipPackage.getZipTextEntry(readResult.getEntries(), "[Content_Types].xml");
        assertTrue(contentTypesXml.contains("Default Extension=\"gif\" ContentType=\"image/gif\""));
        assertTrue(contentTypesXml.contains("Default Extension=\"bin\" ContentType=\"application/octet-stream\""));
        assertTrue(contentTypesXml.contains("Override PartName=\"/word/document.xml\""));

        String relsXml = ZipPackage.getZipTextEntry(readResult.getEntries(), "word/_rels/document.xml.rels");
        assertTrue(relsXml.contains("a=1&amp;b=2"));
        List<OpcRelationship> relationships = OpcRelationships.parseOpcRelationshipsXml(relsXml);
        assertRelationship(relationships.get(0), "rIdStyles", REL_STYLES, "styles.xml", null);
        assertRelationship(relationships.get(1), "rIdNumbering", REL_NUMBERING, "numbering.xml", null);
        assertRelationship(relationships.get(2), "rId1", REL_HYPERLINK, "https://example.com/path?a=1&b=2", "External");
        assertRelationship(relationships.get(3), "rId2", REL_IMAGE, "media/image1.gif", null);
    }

    @Test
    void buildsXlsxLikePackageShellWithoutWorkbookSemanticsInCore() {
        byte[] packageBytes = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("[Content_Types].xml", buildXlsxLikeContentTypesXml()),
                new ZipEntryInput("_rels/.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rId1", REL_OFFICE_DOCUMENT, "xl/workbook.xml"),
                        new OpcRelationship("rId2", REL_CORE_PROPERTIES, "docProps/core.xml"),
                        new OpcRelationship("rId3", REL_EXTENDED_PROPERTIES, "docProps/app.xml")))),
                new ZipEntryInput("xl/_rels/workbook.xml.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rId1", REL_WORKSHEET, "worksheets/sheet1.xml"),
                        new OpcRelationship("rId2", REL_WORKSHEET, "worksheets/sheet2.xml"),
                        new OpcRelationship("rId3", REL_STYLES, "styles.xml")))),
                new ZipEntryInput("xl/worksheets/_rels/sheet1.xml.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rId1", REL_DRAWING, "../drawings/drawing1.xml")))),
                new ZipEntryInput("xl/drawings/_rels/drawing1.xml.rels", OpcRelationships.buildOpcRelationshipsXml(Arrays.asList(
                        new OpcRelationship("rId1", REL_IMAGE, "../media/image1.png"),
                        new OpcRelationship("rId2", REL_IMAGE, "../media/image2.jpg")))),
                new ZipEntryInput("xl/workbook.xml", "<workbook/>"),
                new ZipEntryInput("xl/styles.xml", "<styleSheet/>"),
                new ZipEntryInput("xl/worksheets/sheet1.xml", "<worksheet/>"),
                new ZipEntryInput("xl/worksheets/sheet2.xml", "<worksheet/>"),
                new ZipEntryInput("xl/drawings/drawing1.xml", "<xdr:wsDr/>"),
                new ZipEntryInput("docProps/core.xml", "<cp:coreProperties/>"),
                new ZipEntryInput("docProps/app.xml", "<Properties/>"),
                new ZipEntryInput("xl/media/image1.png", new byte[] {1, 2, 3}),
                new ZipEntryInput("xl/media/image2.jpg", new byte[] {4, 5, 6})));
        ZipReadResult readResult = ZipPackage.readZipPackage(packageBytes);

        assertEquals(0, readResult.getDiagnostics().size());
        assertEquals(Arrays.asList(
                "[Content_Types].xml",
                "_rels/.rels",
                "docProps/app.xml",
                "docProps/core.xml",
                "xl/_rels/workbook.xml.rels",
                "xl/drawings/_rels/drawing1.xml.rels",
                "xl/drawings/drawing1.xml",
                "xl/media/image1.png",
                "xl/media/image2.jpg",
                "xl/styles.xml",
                "xl/workbook.xml",
                "xl/worksheets/_rels/sheet1.xml.rels",
                "xl/worksheets/sheet1.xml",
                "xl/worksheets/sheet2.xml"), entryPaths(readResult.getEntries()));

        OpcContentTypes contentTypes = OpcContentTypes.parseOpcContentTypesXml(
                ZipPackage.getZipTextEntry(readResult.getEntries(), "[Content_Types].xml"));
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml",
                OpcContentTypes.resolveOpcContentType(contentTypes, "xl/workbook.xml"));
        assertEquals("image/png", OpcContentTypes.resolveOpcContentType(contentTypes, "xl/media/image1.png"));
        assertEquals("image/jpeg", OpcContentTypes.resolveOpcContentType(contentTypes, "xl/media/image2.jpg"));

        List<OpcRelationship> rootRelationships = OpcRelationships.parseOpcRelationshipsXml(
                ZipPackage.getZipTextEntry(readResult.getEntries(), "_rels/.rels"));
        assertRelationship(rootRelationships.get(0), "rId1", REL_OFFICE_DOCUMENT, "xl/workbook.xml", null);
        assertRelationship(rootRelationships.get(1), "rId2", REL_CORE_PROPERTIES, "docProps/core.xml", null);
        assertRelationship(rootRelationships.get(2), "rId3", REL_EXTENDED_PROPERTIES, "docProps/app.xml", null);

        List<OpcRelationship> drawingRelationships = OpcRelationships.parseOpcRelationshipsXml(
                ZipPackage.getZipTextEntry(readResult.getEntries(), "xl/drawings/_rels/drawing1.xml.rels"));
        assertRelationship(drawingRelationships.get(0), "rId1", REL_IMAGE, "../media/image1.png", null);
        assertRelationship(drawingRelationships.get(1), "rId2", REL_IMAGE, "../media/image2.jpg", null);
    }

    @Test
    void sanitizesXmlTextBeforeEscaping() {
        assertEquals("oktext", XmlHelper.sanitizeXmlText("ok\u0000text"));
        assertEquals("😀 🐇 𠮷野家", XmlHelper.sanitizeXmlText("😀 🐇 𠮷野家"));
        assertEquals("a&lt;&amp;&gt;", XmlHelper.escapeXmlText("a\u0000<&>"));
        assertEquals("😀 🐇 𠮷野家&lt;&amp;&gt;", XmlHelper.escapeXmlText("😀 🐇 𠮷野家<&>"));
        assertEquals("😀 🐇 𠮷野家&quot;&apos;&amp;&lt;&gt;",
                XmlHelper.escapeXmlAttribute("😀 🐇 𠮷野家\"'&<>"));
    }

    @Test
    void keepsOnlyXml10CharacterRanges() {
        String validBoundaries = "\uD7FF\uE000\uFFFD"
                + new String(Character.toChars(0x10000))
                + new String(Character.toChars(0x10ffff));
        assertEquals(validBoundaries, XmlHelper.sanitizeXmlText(validBoundaries));
        assertEquals("beforeafter", XmlHelper.sanitizeXmlText(
                "before" + Character.toString((char) 0xd800) + "after"));
        assertEquals("beforeafter", XmlHelper.sanitizeXmlText(
                "before" + Character.toString((char) 0xdc00) + "after"));
        assertEquals("beforeafter", XmlHelper.sanitizeXmlText(
                "before" + Character.toString((char) 0xfffe)
                        + Character.toString((char) 0xffff) + "after"));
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
    void writesByteForByteStableStoredZipMatchingUpstreamNodeFixture() {
        byte[] zip = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("word/document.xml", "<doc/>"),
                new ZipEntryInput("[Content_Types].xml", "<Types/>"),
                new ZipEntryInput("docProps/core.xml", "<core/>")));
        byte[] upstreamNodeZip = Base64.getDecoder().decode(
                "UEsDBBQAAAgAAAAAIQDHHBc8CAAAAAgAAAATAAAAW0NvbnRlbnRfVHlwZXNdLnhtbDxUeXBlcy8+"
                        + "UEsDBBQAAAgAAAAAIQAqyfo7BwAAAAcAAAARAAAAZG9jUHJvcHMvY29yZS54bWw8Y29yZS8+"
                        + "UEsDBBQAAAgAAAAAIQASAGFUBgAAAAYAAAARAAAAd29yZC9kb2N1bWVudC54bWw8ZG9jLz5Q"
                        + "SwECFAAUAAAIAAAAACEAxxwXPAgAAAAIAAAAEwAAAAAAAAAAAAAAAAAAAAAAW0NvbnRlbnRf"
                        + "VHlwZXNdLnhtbFBLAQIUABQAAAgAAAAAIQAqyfo7BwAAAAcAAAARAAAAAAAAAAAAAAAAADkA"
                        + "AABkb2NQcm9wcy9jb3JlLnhtbFBLAQIUABQAAAgAAAAAIQASAGFUBgAAAAYAAAARAAAAAAAA"
                        + "AAAAAAAAAG8AAAB3b3JkL2RvY3VtZW50LnhtbFBLBQYAAAAAAwADAL8AAACkAAAAAAA=");

        assertArrayEquals(upstreamNodeZip, zip);
    }

    @Test
    void writesByteForByteDeflatedZipMatchingUpstreamNodeFixture() {
        byte[] zip = ZipPackage.writeZipPackage(
                Arrays.asList(
                        new ZipEntryInput("a.txt", "alpha"),
                        new ZipEntryInput("b.txt", BinaryIo.asBytes("beta"), ZipCompressionMethod.STORE, null)),
                new ZipWriteOptions().setCompression(ZipCompressionMethod.DEFLATE));
        byte[] upstreamNodeZip = Base64.getDecoder().decode(
                "UEsDBBQAAAgIAAAAIQBqOeDQBwAAAAUAAAAFAAAAYS50eHRLzCnISAQAUEsDBBQAAAgAAAAA"
                        + "IQBjBJGPBAAAAAQAAAAFAAAAYi50eHRiZXRhUEsBAhQAFAAACAgAAAAhAGo54NAHAAAA"
                        + "BQAAAAUAAAAAAAAAAAAAAAAAAAAAAGEudHh0UEsBAhQAFAAACAAAAAAhAGMEkY8EAAAA"
                        + "BAAAAAUAAAAAAAAAAAAAAAAAKgAAAGIudHh0UEsFBgAAAAACAAIAZgAAAFEAAAAAAA==");

        assertArrayEquals(upstreamNodeZip, zip);

        ZipReadResult result = ZipPackage.readZipPackage(zip);
        assertEquals(0, result.getDiagnostics().size());
        assertEquals("alpha", ZipPackage.getZipTextEntry(result.getEntries(), "a.txt"));
        assertEquals("beta", ZipPackage.getZipTextEntry(result.getEntries(), "b.txt"));
        assertEquals(ZipCompressionMethod.DEFLATE, result.getEntries().get(0).getCompression());
        assertEquals(ZipCompressionMethod.STORE, result.getEntries().get(1).getCompression());
    }

    @Test
    void marksWrittenEntryNamesAsUtf8InLocalAndCentralHeaders() {
        byte[] zip = ZipPackage.writeZipPackage(Arrays.asList(
                new ZipEntryInput("xl/worksheets/表.xml", "<worksheet/>")));
        int centralDirectoryOffset = findSignature(zip, CENTRAL_DIRECTORY_SIGNATURE);

        assertEquals(ZIP_GENERAL_PURPOSE_FLAG_UTF8, BinaryIo.readUint16(zip, 6));
        assertEquals(ZIP_GENERAL_PURPOSE_FLAG_UTF8, BinaryIo.readUint16(zip, centralDirectoryOffset + 8));

        ZipReadResult result = ZipPackage.readZipPackage(zip);
        assertEquals(0, result.getDiagnostics().size());
        assertEquals("xl/worksheets/表.xml", result.getEntries().get(0).getPath());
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

    private static void assertRelationship(
            OpcRelationship relationship,
            String id,
            String type,
            String target,
            String targetMode) {
        assertNotNull(relationship);
        assertEquals(id, relationship.getId());
        assertEquals(type, relationship.getType());
        assertEquals(target, relationship.getTarget());
        assertEquals(targetMode, relationship.getTargetMode());
    }

    private static boolean hasEntry(List<ZipEntry> entries, String path) {
        return ZipPackage.getZipEntry(entries, path) != null;
    }

    private static List<String> entryPaths(List<ZipEntry> entries) {
        java.util.ArrayList<String> paths = new java.util.ArrayList<String>();
        for (ZipEntry entry : entries) {
            paths.add(entry.getPath());
        }
        return paths;
    }

    private static String buildDocxLikeContentTypesXml(List<ZipEntryInput> imageEntries) {
        java.util.LinkedHashMap<String, String> imageContentTypes = new java.util.LinkedHashMap<String, String>();
        imageContentTypes.put("png", "image/png");
        imageContentTypes.put("jpg", "image/jpeg");
        imageContentTypes.put("jpeg", "image/jpeg");
        imageContentTypes.put("gif", "image/gif");
        imageContentTypes.put("webp", "image/webp");
        for (ZipEntryInput image : imageEntries) {
            String path = image.getPath();
            int dotIndex = path.lastIndexOf('.');
            if (dotIndex >= 0 && dotIndex < path.length() - 1) {
                String extension = path.substring(dotIndex + 1).toLowerCase(java.util.Locale.ROOT);
                if (!imageContentTypes.containsKey(extension)) {
                    imageContentTypes.put(extension, "application/octet-stream");
                }
            }
        }

        java.util.ArrayList<OpcContentTypeDefault> defaults = new java.util.ArrayList<OpcContentTypeDefault>();
        defaults.add(new OpcContentTypeDefault("rels", "application/vnd.openxmlformats-package.relationships+xml"));
        defaults.add(new OpcContentTypeDefault("xml", "application/xml"));
        for (Map.Entry<String, String> imageContentType : imageContentTypes.entrySet()) {
            defaults.add(new OpcContentTypeDefault(imageContentType.getKey(), imageContentType.getValue()));
        }

        return OpcContentTypes.buildOpcContentTypesXml(new OpcContentTypes(
                defaults,
                Arrays.asList(
                        new OpcContentTypeOverride(
                                "word/document.xml",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"),
                        new OpcContentTypeOverride(
                                "word/styles.xml",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"),
                        new OpcContentTypeOverride(
                                "word/numbering.xml",
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.numbering+xml"),
                        new OpcContentTypeOverride(
                                "docProps/core.xml",
                                "application/vnd.openxmlformats-package.core-properties+xml"),
                        new OpcContentTypeOverride(
                                "docProps/app.xml",
                                "application/vnd.openxmlformats-officedocument.extended-properties+xml"))));
    }

    private static String buildXlsxLikeContentTypesXml() {
        return OpcContentTypes.buildOpcContentTypesXml(new OpcContentTypes(
                Arrays.asList(
                        new OpcContentTypeDefault("rels", "application/vnd.openxmlformats-package.relationships+xml"),
                        new OpcContentTypeDefault("xml", "application/xml"),
                        new OpcContentTypeDefault("png", "image/png"),
                        new OpcContentTypeDefault("jpg", "image/jpeg")),
                Arrays.asList(
                        new OpcContentTypeOverride(
                                "xl/workbook.xml",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"),
                        new OpcContentTypeOverride(
                                "xl/styles.xml",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"),
                        new OpcContentTypeOverride(
                                "docProps/core.xml",
                                "application/vnd.openxmlformats-package.core-properties+xml"),
                        new OpcContentTypeOverride(
                                "docProps/app.xml",
                                "application/vnd.openxmlformats-officedocument.extended-properties+xml"),
                        new OpcContentTypeOverride(
                                "xl/worksheets/sheet1.xml",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"),
                        new OpcContentTypeOverride(
                                "xl/worksheets/sheet2.xml",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"),
                        new OpcContentTypeOverride(
                                "xl/drawings/drawing1.xml",
                                "application/vnd.openxmlformats-officedocument.drawing+xml"))));
    }

    private static int findSignature(byte[] data, long signature) {
        for (int offset = 0; offset <= data.length - 4; offset += 1) {
            if (BinaryIo.readUint32(data, offset) == signature) {
                return offset;
            }
        }
        throw new AssertionError("ZIP signature was not found: " + Long.toHexString(signature));
    }

    private static byte[] readResourceBytes(String resourcePath) throws IOException {
        InputStream input = OfficeCoreTest.class.getClassLoader().getResourceAsStream(resourcePath);
        assertNotNull(input);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int length;
            while ((length = input.read(buffer)) >= 0) {
                output.write(buffer, 0, length);
            }
            return output.toByteArray();
        } finally {
            input.close();
        }
    }
}
