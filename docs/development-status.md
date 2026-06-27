# Development Status

Initial Java setup is in place.

## Implemented

- Maven Java 8 single-module project structure.
- Low-level ZIP package read/write helpers.
- OPC part path, relationship, and content type helpers.
- Office package helpers for content types, media parts, and relationships.
- XML helper and diagnostic primitives.
- Focused JUnit tests for the first Java API slice.

## Not Yet Implemented

- Byte-for-byte parity tests against upstream TypeScript fixtures.
- Async ZIP read equivalent; Java currently exposes synchronous runtime APIs.
- Release asset workflow and distribution policy.
- Full upstream test mapping coverage.

## Verification

Use:

```bash
mvn test
```

Last verified: `mvn clean package` passed on 2026-06-28 with 8 tests and a jar build.
