# miku-ms-office-core-java

`miku-ms-office-core-java` is the Java companion for
[`miku-ms-office-core`](https://github.com/igapyon/miku-ms-office-core).

It provides low-level Microsoft Office package plumbing for Java-based
miku-soft runtimes. It is not a general Office library and does not implement
DOCX, XLSX, PPTX, MS Project, or Markdown conversion semantics.

## Scope

This repository owns Java implementations of product-neutral package helpers:

- ZIP package reading and writing
- reproducible ZIP entry timestamp defaults
- OPC part path normalization and relationship target resolution
- OPC relationships and `[Content_Types].xml` parsing/building
- Office package assembly helpers
- XML escaping, entity decoding, and small attribute parsing
- structured diagnostics

Product-specific document interpretation and conversion policy remain in the
individual miku-soft product repositories.

## Upstream Reference

The initial Java structure was derived from the local sister repository
`../miku-ms-office-core` on branch `devel-tiga0625vaj`.

The upstream TypeScript package exposes the low-level API summarized in
`../miku-ms-office-core/docs/api-reference.md`. This Java repository keeps the
same conceptual modules while using Java-friendly class names and static helper
methods.

## Requirements

- Java 8 or later
- Maven, when building from source

## Build

```bash
mvn test
```

## Repository Notes

`workplace/` is for local scratch checkouts and generated verification material.
Only `workplace/.gitkeep` is tracked.

Shared miku-soft references are linked from
[`docs/miku-soft-reference.md`](docs/miku-soft-reference.md); they are not
copied into this repository.

## Documents

- [docs/development-status.md](docs/development-status.md)
- [docs/miku-soft-reference.md](docs/miku-soft-reference.md)
- [docs/upstream-class-mapping.md](docs/upstream-class-mapping.md)
- [docs/upstream-test-mapping.md](docs/upstream-test-mapping.md)
- [TODO.md](TODO.md)

## License

Apache License 2.0. See [LICENSE](LICENSE).
