# Development Status

Initial Java setup is in place.

## Implemented

- Maven Java 8 single-module project structure.
- Low-level ZIP package read/write helpers.
- OPC part path, relationship, and content type helpers.
- Office package helpers for content types, media parts, and relationships.
- XML helper and diagnostic primitives.
- Focused JUnit tests for the first Java API slice.
- Byte-for-byte stored ZIP writer parity check against the upstream Node runtime fixture.
- Maven package output policy for library jar and sources jar without CLI fat jar or distribution zip.
- Read-side proof-of-use coverage for content types, media parts, relationship resolution, and relationship map conversion.
- Real Office fixture package-read coverage for DOCX, miku-xlsx2md XLSX, and mikuproject XLSX fixtures.
- ZIP reproducibility coverage for stored byte parity, deflated byte parity, UTF-8 flags, and roundtrip behavior.
- DOCX-like and XLSX-like package shell proof-of-use tests that keep product-specific conversion semantics out of this core library.
- Java public API surface snapshot in `docs/java-public-api-surface.md`.
- Node/Java parity for XML 1.0 text sanitization, including supplementary
  Unicode characters and invalid surrogate rejection.
- Downstream Java consumer audit for the `0.6.0` sanitizer fix, including the
  additional `miku-md2pptx-java` vendored-jar update target; see
  `docs/xml-sanitizer-unicode-fix.md`.

## Policy Differences

- Async ZIP read equivalent is intentionally not implemented in the core library; see `docs/java-public-api-surface.md`.

## Verification

Use:

```bash
mvn test
```

Last verified: `mvn package` passed on 2026-07-18 with 18 tests, the `0.6.0`
library jar, and the `0.6.0` sources jar.
