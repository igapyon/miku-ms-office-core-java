# Upstream Test Mapping

Initial mapping from upstream tests to Java tests.

| Upstream test | Java test |
| --- | --- |
| `tests/opc-helpers.test.js` | Covered by `OfficeCoreTest` OPC helper tests, including XML 1.0 supplementary character preservation, invalid control removal, isolated surrogate rejection, and boundary code points |
| `tests/public-api-surface.test.js` | Covered by compile-time access to public Java classes and documented in `docs/java-public-api-surface.md`; Java does not mirror TypeScript export keys exactly |
| `tests/zip-reproducibility.test.js` | Covered for stable stored ZIP byte parity, deflated ZIP byte parity, UTF-8 flags, and roundtrip behavior by `OfficeCoreTest`; Node async reader shape is documented as a Java policy difference |
| `tests/read-side-proof-of-use.test.js` | Covered by `OfficeCoreTest#loadsPackagePartsContentTypesMediaAndResolvedRelationships` |
| `tests/real-fixtures-package-read.test.js` | Covered by Java resource fixture tests for `word-headings-basic.docx`, `xlsx2md-basic-sample01.xlsx`, and `mikuproject-sample.xlsx` |
| `tests/md2docx-proof-of-use.test.js` | Covered by `OfficeCoreTest#buildsDocxLikePackageShellWithoutDocumentSemanticsInCore` |
| `tests/md2xlsx-proof-of-use.test.js` | Covered by `OfficeCoreTest#buildsXlsxLikePackageShellWithoutWorkbookSemanticsInCore` |
| `tests/release-esm-runtime-shape.test.js` | Not applicable to Java library packaging; browser ESM/IIFE runtime shape belongs to the Node/Web distribution |

Keep this table current when upstream Node tests are added, removed, or renamed.
