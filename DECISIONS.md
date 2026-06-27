---
purpose: ai-agent-decisions
read_when:
  - before_starting_work
  - when_making_decision
  - when_looping_or_repeating_work
update_when:
  - important_decision_is_made
  - option_is_rejected
  - work_is_deferred
---

# Decisions

This file records important decisions for the AI agent.
Read this before making or revisiting decisions, especially when the work seems to loop.

## 2026-06-27: Treat this repository as the Java companion for `miku-ms-office-core`

理由:
The user said they want the Java version of `miku-ms-office-core`. The current repository is `miku-ms-office-core-java`, contains only `LICENSE`, and is clean, so it is suitable for initializing the Java companion/runtime project.

影響:
Before adding implementation files, inspect the upstream or closest sister repository and keep product semantics in the Java core/runtime rather than only in docs or wrapper scripts.

## 2026-06-27: Initialize Java 8 Maven core library without a CLI

理由:
The upstream `miku-ms-office-core` is a low-level package foundation, not a user-facing converter. The Java companion should therefore start as a reusable Maven library that exposes ZIP, OPC, XML, Office package, and diagnostic helpers. A CLI entrypoint would not add product value at this layer yet.

影響:
The initial `pom.xml` builds a Java 8 jar and runs JUnit tests. Release asset, distribution zip, and exact upstream parity workflows remain follow-up items after the Java API stabilizes.

## 2026-06-28: Use the Node version as the primary parity target

理由:
The user wants the Java version to be "basically the same" as the Node version. That is the clearest working target for API shape, behavior, and parity checks while still keeping Java core/runtime boundaries intact.

影響:
When the Java and Node versions diverge, prefer adjusting the Java side to match the Node concepts and behavior unless that would move product semantics into the wrong layer.

## 2026-06-28: Package this repository as a core library, not a CLI distribution

理由:
`miku-ms-office-core` is low-level Office package plumbing and this Java companion has no CLI entrypoint. Sister Java CLI repositories use executable fat jars and distribution zips, but applying that packaging here would imply a user-facing runtime surface that this repository does not own.

影響:
`mvn package` produces the normal library jar and sources jar. Do not add Maven Shade or Assembly distribution zip packaging unless a real CLI or separate runtime surface is introduced later.

## 2026-06-28: Keep Node async reader APIs as a documented Java policy difference

理由:
The Node runtime exposes async ZIP and Office package readers for browser and injected inflater paths. This Java core library reads local package bytes synchronously and has no separate async runtime boundary.

影響:
Do not add `CompletableFuture`-based async APIs to the core package model just to mirror TypeScript export names. If a future adapter needs async behavior, add it at the adapter boundary.
