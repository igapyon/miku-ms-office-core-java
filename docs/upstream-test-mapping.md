# Upstream Test Mapping

Initial mapping from upstream tests to Java tests.

| Upstream test | Java test |
| --- | --- |
| `tests/opc-helpers.test.js` | `OfficeCoreTest` |
| `tests/public-api-surface.test.js` | Covered by compile-time access to public Java classes; no exact export-key test yet |
| `tests/zip-reproducibility.test.js` | Partially covered by `OfficeCoreTest#writesZipEntriesInStableOrder` |

Additional upstream fixture and parity tests should be added after the initial
Java API shape stabilizes.
