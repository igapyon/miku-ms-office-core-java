# XML Sanitizer Supplementary Unicode Fix

Checked on 2026-07-18 against Node upstream `miku-ms-office-core` `v0.6.0`
at commit `5126373` and this Java repository at commit `b78bbc5`.

## Java Change Review

The Java `XmlHelper.sanitizeXmlText` implementation matches the Node contract
and the XML 1.0 `Char` production:

- `#x9`, `#xA`, and `#xD`
- `#x20-#xD7FF`
- `#xE000-#xFFFD`
- `#x10000-#x10FFFF`

The implementation iterates by Unicode code point, preserves supplementary
characters such as emoji and `𠮷`, and removes invalid controls, isolated
UTF-16 surrogates, `U+FFFE`, and `U+FFFF`. The public Java API signatures are
unchanged. The Java artifact version is `0.6.0`.

The implementation and regression tests require no corrective code change
after comparison with the Node `v0.6.0` source and tests.

## Downstream Java Update Targets

The local sibling-repository audit found four Java repositories that vendor
`miku-ms-office-core-java` `0.5.1` and unpack it during Maven builds.

| Repository | Current vendored core | Use of the changed XML helper | Required update |
| --- | --- | --- | --- |
| `miku-md2docx-java` | `0.5.1` | Directly delegates XML escaping to `XmlHelper` | Replace the vendored jar with `0.6.0`, update the Maven property and vendor metadata/digest, then run the focused XML tests and `mvn clean package`. |
| `miku-md2xlsx-java` | `0.5.1` | Has a product-local sanitizer already aligned with the XML 1.0 contract; also vendors the shared core | Replace the vendored jar with `0.6.0`, update the Maven property and vendor metadata/digest, retain the product-level supplementary-character regression, then run `mvn clean package`. |
| `miku-md2pptx-java` | `0.5.1` | Directly uses `XmlHelper` from its OOXML writer | Replace the vendored jar with `0.6.0`, update the Maven property and vendor metadata/digest, add or run supplementary-character XML output coverage, then run `mvn clean package`. |
| `miku-xlsx2md-java` | `0.5.1` | Currently uses shared ZIP APIs rather than `XmlHelper` directly | Replace the vendored jar with `0.6.0` for dependency consistency, update the Maven property and vendor metadata/digest, then run its package-read regressions and `mvn clean package`. |

The Node-side audit document listed only `miku-md2docx-java`,
`miku-md2xlsx-java`, and `miku-xlsx2md-java` as pending vendored-jar updates.
That list is incomplete for Java consumers: `miku-md2pptx-java` also vendors
`0.5.1` and directly uses `XmlHelper`, so it is a required update target.

`mikuproject-java` does not vendor this core jar. Its product-local XML
sanitizer was already aligned with the same contract in local commit
`a393514`, so it is a behavior-parity audit target but not a core-jar
replacement target.

## Update Timing and Procedure

The Java repository currently has `pom.xml` version `0.6.0`, but the local Git
tags contain only `v0.5.1`. Perform the consumer updates after the human-owned
Java `v0.6.0` release jar is published and its digest can be recorded.

For each target repository:

1. Replace `vendor/miku-ms-office-core-java/miku-ms-office-core-0.5.1.jar`
   with the published `miku-ms-office-core-0.6.0.jar`.
2. Change `miku.ms.office.core.version` from `0.5.1` to `0.6.0`.
3. Update the vendor README or equivalent provenance record and SHA-256.
4. Run the repository's focused XML or package regression tests where
   applicable, followed by `mvn clean package`.
5. Confirm that the packaged runtime contains the `0.6.0` shared core classes
   and does not retain the old vendored jar or version record.

Do not copy the locally built jar into consumers as if it were a published
release artifact. Use the published release jar so provenance and digests are
reproducible.
