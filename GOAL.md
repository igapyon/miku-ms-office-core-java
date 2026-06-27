---
purpose: ai-agent-goal
read_when:
  - before_starting_work
  - before_finishing_work
  - when_scope_is_unclear
update_when:
  - goal_changes
  - done_conditions_change
  - stop_conditions_change
---

# Goal

This file defines what the AI agent is trying to accomplish.
Read this before starting work, before deciding that work is complete, and whenever scope becomes unclear.

## Objective

Continue the Java version of `miku-ms-office-core` in this repository, following miku-soft conventions and matching the Node version's structure and behavior as the primary target, while preserving behavior parity with the upstream/core project where practical.

## Done

- The role and scope of `miku-ms-office-core-java` are documented.
- The closest sister repository or upstream reference for `miku-ms-office-core` has been inspected, and the Node version is the primary parity reference.
- A Java/Maven project structure is created or updated for the agreed Java runtime/core role.
- Node-version follow-up work is tracked in `TODO.md`, especially upstream test mapping, read-side proof-of-use coverage, real fixture coverage, ZIP reproducibility parity, async API policy, Java public API surface tracking, and product-boundary proof-of-use checks.
- README, TODO, decisions, and handoff notes reflect the current implementation state.
- Relevant build or test commands pass, or any unrun verification is clearly recorded.

## Stop

- The upstream `miku-ms-office-core` source or expected Java API scope cannot be identified.
- The Node version and Java version cannot be aligned to the same public concepts without breaking the Java core/runtime boundary.
- A design choice would create product semantics in the wrong layer instead of the Java core/runtime.
- `TODO.md` の `Retry Log` に同じ原因の失敗が3回記録された
