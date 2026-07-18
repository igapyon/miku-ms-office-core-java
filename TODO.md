---
purpose: ai-agent-todo
read_when:
  - before_starting_work
  - during_work
  - before_finishing_work
update_when:
  - task_status_changes
  - new_task_is_found
  - blocker_is_found
  - repeated_failure_is_found
---

# Todo

This file tracks the active tasks, blockers, and repeated failures for the AI agent.
Use `HANDOFF.md` for compact resume notes for the next human or agent.

## AI Agent Current Tasks

This section tracks active work items for AI agents.
Update this section while working. Do not rewrite unrelated TODO items.

### Tasks

- [x] Inspect the upstream or sister `miku-ms-office-core` repository.
- [x] Identify the Java layer ownership: core/runtime, CLI adapter, Maven packaging, tests, and docs.
- [x] Set the Node version as the primary parity target for the Java companion.
- [x] Create or update the Java/Maven project skeleton for `miku-ms-office-core-java`.
- [x] Document repository operation and miku-soft reference notes.
- [x] Run relevant build/tests and record verification.
- [x] Add byte-for-byte parity checks against upstream TypeScript fixtures when the Java API shape stabilizes.
- [x] Decide release asset and distribution policy for this Java core library.
- [x] Expand `docs/upstream-test-mapping.md` to cover every current upstream Node test file.
- [x] Add Java read-side proof-of-use tests for package parts, content types, media listing, relationship resolution, and relationship map conversion.
- [x] Add Java tests that read real upstream Office fixtures: `word-headings-basic.docx`, `xlsx2md-basic-sample01.xlsx`, and `mikuproject-sample.xlsx`.
- [x] Complete ZIP reproducibility parity coverage for deflated entries, UTF-8 name flags, and any byte-level differences from the Node runtime that should be preserved or documented.
- [x] Decide and document the Java policy for Node async APIs such as `readZipPackageAsync` and `readOfficePackageAsync`.
- [x] Add a Java public API surface snapshot or equivalent documentation so Node API changes can be compared against Java public classes and methods.
- [x] Add Java proof-of-use tests for DOCX/XLSX package-building boundaries without introducing product-specific document conversion semantics into this core library.
- [x] Review the Node `v0.6.0` XML sanitizer update against the Java implementation and record the downstream Java update targets.
- [ ] After the human-owned Java `v0.6.0` release is published, update the vendored core jar in `miku-md2docx-java`, `miku-md2xlsx-java`, `miku-md2pptx-java`, and `miku-xlsx2md-java`; see `docs/xml-sanitizer-unicode-fix.md`.

### Blockers

- None.

### Retry Log

Use this section only when the same task or error is repeated.
If the same failure appears 3 times, stop and ask the user.

- None.
