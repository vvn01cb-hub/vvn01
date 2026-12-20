# UDE Quarantine Custody Contract v1.0

## Lifecycle

The domain state machine is:

- `OPEN -> UNDER_REVIEW`
- `OPEN -> EXPIRED`
- `UNDER_REVIEW -> RELEASED`
- `UNDER_REVIEW -> REJECTED`
- `UNDER_REVIEW -> EXPIRED`

Terminal states (`RELEASED`, `REJECTED`, `EXPIRED`) cannot be reopened. A transition must carry an actor identifier, occurrence time, reason code and evidence reference. Release, rejection and expiry transitions require the corresponding reason-code prefix.

## Immutable snapshot invariants

`QuarantineRecord` is an immutable snapshot. Validation-reference and custody-event collections are defensively copied. Custody events must be non-null and ordered by nondecreasing occurrence time. Equal timestamps are permitted; the current model does not define a separate monotonic event sequence.

Each custody event carries an actor, action code, artifact-digest reference and evidence reference. The record preserves an artifact reference and digest alongside the triggering validation references.

## Important authorization boundary

The current `QuarantineTransitionPolicy` performs domain-state and evidence-field validation only. A reason-code prefix such as `RELEASE_APPROVED_...` is a syntactic marker; it is NOT proof that an authorized human approved the release. The actor string is NOT authenticated by this policy.

A production release workflow MUST separately authenticate the actor, check an explicit release permission, bind the approval to the exact quarantine ID and preserved artifact digest, record the approval evidence, and atomically persist the transition and audit event. If identity, permission, approval evidence, or persistence is unavailable or ambiguous, release MUST fail closed.

The current `QuarantineRepository` is a persistence port only. No durable database adapter, append-only custody log, transaction boundary, compare-and-set versioning, retention enforcement, or independent artifact store is implemented here. A production adapter MUST prevent silent overwrite/deletion, enforce optimistic concurrency or equivalent serialization, and preserve custody history across recovery.

## Non-claims

This contract does not establish artifact authenticity, source trust, legal admissibility, or factual truth. A digest supports integrity comparison only. Quarantine status is a workflow control, not a verdict.
