# Upstream Class Mapping

Initial mapping from `../miku-ms-office-core/src/ts` to Java classes.

| Upstream TypeScript file | Java class |
| --- | --- |
| `binary-io.ts` | `jp.igapyon.mikumsofficecore.BinaryIo` |
| `diagnostics.ts` | `DiagnosticSeverity`, `OfficeDiagnostic`, `Diagnostics` |
| `opc-part-path.ts` | `OpcPartPaths` |
| `xml-helper.ts` | `XmlHelper` |
| `opc-relationships.ts` | `OpcRelationship`, `OpcRelationships` |
| `opc-content-types.ts` | `OpcContentTypes`, `OpcContentTypeDefault`, `OpcContentTypeOverride` |
| `office-package.ts` | `OfficePackage`, `OfficePackages`, `ReadOfficePartRelationshipsOptions` |
| `zip-package.ts` | `ZipPackage`, `ZipEntry`, `ZipEntryInput`, `ZipReadResult`, `ZipWriteOptions` |
| `crc32.ts` | Internal implementation inside `ZipPackage` |

The Java code keeps upstream vocabulary where practical but uses Java-friendly
types and immutable value objects.
