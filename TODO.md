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
- [ ] Add byte-for-byte parity checks against upstream TypeScript fixtures when the Java API shape stabilizes.
- [ ] Decide release asset and distribution policy for this Java core library.

### Blockers

- None.

### Retry Log

Use this section only when the same task or error is repeated.
If the same failure appears 3 times, stop and ask the user.

- None.
