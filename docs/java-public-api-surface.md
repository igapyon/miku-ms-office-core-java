# Java Public API Surface

This snapshot records the current public Java API surface for
`miku-ms-office-core-java`.

Use this document when comparing upstream Node export changes with Java public
classes and methods. The Java API intentionally uses Java classes, enums,
getters, and value objects instead of mirroring TypeScript export keys exactly.

## Binary IO

- `BinaryIo`
  - `readUint16(byte[] data, int offset)`
  - `readUint32(byte[] data, int offset)`
  - `writeUint16(byte[] buffer, int offset, int value)`
  - `writeUint32(byte[] buffer, int offset, long value)`
  - `concatBytes(List<byte[]> parts)`
  - `asBytes(String data)`
  - `asBytes(byte[] data)`

## Diagnostics

- `DiagnosticSeverity`
  - `INFO`
  - `WARNING`
  - `ERROR`
- `OfficeDiagnostic`
  - constructor `(DiagnosticSeverity severity, String code, String message, String path)`
  - `getSeverity()`
  - `getCode()`
  - `getMessage()`
  - `getPath()`
- `Diagnostics`
  - `createDiagnostic(DiagnosticSeverity severity, String code, String message)`
  - `createDiagnostic(DiagnosticSeverity severity, String code, String message, String path)`

## OPC Helpers

- `OpcPartPaths`
  - `normalizeOpcPartPath(String partPath)`
  - `resolveOpcRelationshipTarget(String sourcePartPath, String target)`
  - `resolveOpcRelationshipTarget(String sourcePartPath, String target, String targetMode)`
  - `compareOpcPartPaths(String a, String b)`
  - `buildOpcRelationshipsPath(String sourcePartPath)`
- `OpcRelationship`
  - constructors `(String id, String type, String target)` and `(String id, String type, String target, String targetMode)`
  - `getId()`
  - `getType()`
  - `getTarget()`
  - `getTargetMode()`
- `OpcRelationships`
  - `parseOpcRelationshipsXml(String xml)`
  - `buildOpcRelationshipsXml(List<OpcRelationship> relationships)`
  - `resolveOpcRelationships(List<OpcRelationship> relationships, String sourcePartPath)`
  - `relationshipArrayToMap(List<OpcRelationship> relationships)`
- `ReadOfficePartRelationshipsOptions`
  - `isResolveTargets()`
  - `setResolveTargets(boolean resolveTargets)`

## Content Types

- `OpcContentTypeDefault`
  - constructor `(String extension, String contentType)`
  - `getExtension()`
  - `getContentType()`
- `OpcContentTypeOverride`
  - constructor `(String partName, String contentType)`
  - `getPartName()`
  - `getContentType()`
- `OpcContentTypes`
  - constructor `(List<OpcContentTypeDefault> defaults, List<OpcContentTypeOverride> overrides)`
  - `getDefaults()`
  - `getOverrides()`
  - `parseOpcContentTypesXml(String xml)`
  - `resolveOpcContentType(OpcContentTypes contentTypes, String partPath)`
  - `buildOpcContentTypesXml(OpcContentTypes contentTypes)`

## Office Packages

- `OfficePackage`
  - constructor `(List<ZipEntry> entries, OpcContentTypes contentTypes, List<OfficeDiagnostic> diagnostics)`
  - `getEntries()`
  - `getContentTypes()`
  - `getDiagnostics()`
- `OfficePackages`
  - `readOfficePackage(byte[] data)`
  - `listOfficeMediaParts(List<ZipEntry> entries)`
  - `readOfficePartRelationships(List<ZipEntry> entries, String sourcePartPath)`
  - `readOfficePartRelationships(List<ZipEntry> entries, String sourcePartPath, ReadOfficePartRelationshipsOptions options)`

## XML Helpers

- `XmlHelper`
  - `escapeXmlText(String value)`
  - `escapeXmlAttribute(String value)`
  - `sanitizeXmlText(String value)`
  - `parseXmlAttributes(String tag)`
  - `decodeXmlEntities(String value)`

`sanitizeXmlText` follows the XML 1.0 `Char` production and matches the Node
core behavior for supplementary Unicode code points, invalid controls,
isolated UTF-16 surrogates, `U+FFFE`, and `U+FFFF`.

## ZIP Packages

- `ZipCompressionMethod`
  - `STORE`
  - `DEFLATE`
- `ZipOrder`
  - `STABLE`
  - `INPUT`
- `ZipEntryInput`
  - constructors `(String path, String data)`, `(String path, byte[] data)`, and `(String path, byte[] data, ZipCompressionMethod compression, Instant modifiedAt)`
  - `getPath()`
  - `getData()`
  - `getCompression()`
  - `getModifiedAt()`
- `ZipEntry`
  - constructor `(String path, byte[] data, ZipCompressionMethod compression, long compressedSize, long uncompressedSize, long crc32, Instant modifiedAt)`
  - `getPath()`
  - `getData()`
  - `getCompression()`
  - `getCompressedSize()`
  - `getUncompressedSize()`
  - `getCrc32()`
  - `getModifiedAt()`
- `ZipReadResult`
  - constructor `(List<ZipEntry> entries, List<OfficeDiagnostic> diagnostics)`
  - `getEntries()`
  - `getDiagnostics()`
- `ZipWriteOptions`
  - `getTimestamp()`
  - `setTimestamp(Instant timestamp)`
  - `getCompression()`
  - `setCompression(ZipCompressionMethod compression)`
  - `getOrder()`
  - `setOrder(ZipOrder order)`
  - `getCompressionLevel()`
  - `setCompressionLevel(int compressionLevel)`
- `ZipPackage`
  - `getDefaultZipEntryTimestamp()`
  - `readZipPackage(byte[] data)`
  - `writeZipPackage(List<ZipEntryInput> entries)`
  - `writeZipPackage(List<ZipEntryInput> entries, ZipWriteOptions options)`
  - `getZipEntry(List<ZipEntry> entries, String entryPath)`
  - `getZipTextEntry(List<ZipEntry> entries, String entryPath)`
  - `upsertZipEntry(List<ZipEntryInput> entries, ZipEntryInput entry)`
  - `deflaterLevelForParity()`

## Async Policy

The upstream Node runtime exposes async ZIP and Office package readers for
browser and injected inflater paths. This Java library currently exposes only
synchronous APIs because Java local package reading is synchronous and no
separate async runtime boundary exists in this core library.

If a future adapter needs async behavior, prefer adding an adapter-level
`CompletableFuture` facade rather than moving asynchronous semantics into the
core package model.
