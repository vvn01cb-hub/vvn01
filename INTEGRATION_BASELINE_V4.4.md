# 🦞 Scam Truth V4.4 Integration Baseline

## Source of truth

This project is the single source of truth for scam judgment.
All other projects, terminals, agents, datasets, and tools are adapters or intelligence inputs.
They must not fork or replace the core Judge.

## Terminal rule

All terminals enter through `TerminalIngressService` and then `InputCenter`:

`WEB / API / CARGO_CLI / LINE / MOBILE / DESKTOP / FUTURE_EXTERNAL -> InputCenter -> JudgmentPipeline`

Terminal identity is transport metadata only and must never change judgment.

## Intelligence rule

Cargo AI, datasets, external research, and future AI agents are assistive intelligence only.
They cannot become evidence or a verdict without independent verification and the existing evidence pipeline.

## Learning rule

`CASE -> ANALYSIS -> HUMAN CONFIRMATION -> LEARNING CANDIDATE -> TEST -> OPTIONAL RULE CHANGE`

No automatic production rule mutation.

## Safety rule

Unknown remains Unknown. Risk is not Verdict. AI output is not Evidence. Dataset is not Evidence.
165/reporting actions remain user-confirmed.

## Current terminals

- Spring Boot REST API: `/api/scam/analyze`
- Unified terminal API: `/api/terminals/{channel}/analyze`
- Cargo CLI: `cargo scam ...`
- Future LINE/mobile/desktop terminals: connect only to the unified ingress; do not duplicate judgment logic.
