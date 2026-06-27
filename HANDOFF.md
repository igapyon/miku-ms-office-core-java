---
purpose: ai-agent-handoff
read_when:
  - before_resuming_work
  - before_handing_off_work
  - when_context_is_missing
update_when:
  - work_is_paused
  - handoff_summary_changes
  - verification_status_changes
---

# Handoff

This file summarizes the current working state for the next human or AI agent.
Keep it concise. Do not use this as a full work log or a replacement for `TODO.md` and `DECISIONS.md`.

## Current State

- Repository `miku-ms-office-core-java` is on branch `devel-tiga0627xea`.
- User wants the Java version of `miku-ms-office-core`.
- Primary goal is to make the Java version match the Node version's structure and behavior as closely as practical.
- Local upstream/sister repo `../miku-ms-office-core` was inspected on branch `devel-tiga0625vaj`.
- Initial Java 8 Maven library structure is in place.
- Implemented low-level ZIP, OPC path, relationship, content type, Office package, XML helper, and diagnostic classes under `src/main/java/jp/igapyon/mikumsofficecore`.
- Added focused JUnit tests under `src/test/java/jp/igapyon/mikumsofficecore`.
- ZIP writer now has a byte-for-byte stored ZIP parity test against the upstream Node runtime fixture.
- ZIP writer also has byte-for-byte deflated ZIP parity and UTF-8 flag coverage.
- Added read-side proof-of-use, real Office fixture package-read, and DOCX/XLSX package shell boundary tests.
- Added `docs/java-public-api-surface.md` as the Java public API surface snapshot.
- Node async reader APIs are documented as a Java core-library policy difference rather than mirrored in the core API.
- Release/distribution policy is decided: normal library jar and sources jar only; no executable fat jar or distribution zip while this repository has no CLI entrypoint.
- Added README and docs for miku-soft reference, development status, upstream class mapping, and upstream test mapping.

## Next Action

- Keep Node-version parity as the default tie-breaker for API and behavior decisions.
- When upstream Node tests change, update `docs/upstream-test-mapping.md` and either add Java coverage or document the Java policy difference.

## Relevant Files

- `GOAL.md`: current objective and completion conditions.
- `TODO.md`: active tasks and blockers.
- `DECISIONS.md`: important decisions and reasons.
- `HANDOFF.md`: compact resume state.
- `LICENSE`: existing repository license.
- `pom.xml`: Java 8 Maven build.
- `README.md`: repository role, scope, build command, and docs index.
- `docs/development-status.md`: implementation and follow-up status.
- `docs/upstream-class-mapping.md`: TypeScript-to-Java source mapping.
- `docs/upstream-test-mapping.md`: upstream-to-Java test mapping.
- `docs/java-public-api-surface.md`: Java public API snapshot for Node API comparison.

## Watch Outs

- Preserve miku-soft layer boundaries; product behavior should live in the Java core/runtime.
- This initial Java implementation is a library, not a CLI.
- Async ZIP read is intentionally not implemented in the Java core library; see `docs/java-public-api-surface.md`.

## Last Verification

- `mvn package`: BUILD SUCCESS; 17 tests passed, `target/miku-ms-office-core-0.1.0-SNAPSHOT.jar` built, and `target/miku-ms-office-core-0.1.0-SNAPSHOT-sources.jar` built on 2026-06-28.
