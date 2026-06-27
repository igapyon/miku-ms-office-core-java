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
- Initial Java 8 Maven library structure has been added.
- Implemented low-level ZIP, OPC path, relationship, content type, Office package, XML helper, and diagnostic classes under `src/main/java/jp/igapyon/mikumsofficecore`.
- Added focused JUnit tests under `src/test/java/jp/igapyon/mikumsofficecore`.
- Added README and docs for miku-soft reference, development status, upstream class mapping, and upstream test mapping.

## Next Action

- Review the initial Java API shape and decide whether to commit it.
- Keep Node-version parity as the default tie-breaker for API and behavior decisions.
- Add deeper parity tests against upstream fixtures after the API shape is accepted.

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

## Watch Outs

- Preserve miku-soft layer boundaries; product behavior should live in the Java core/runtime.
- This initial Java implementation is a library, not a CLI.
- Async ZIP read and byte-for-byte fixture parity are not implemented yet.

## Last Verification

- `mvn test`: BUILD SUCCESS; 8 tests passed on 2026-06-27.
