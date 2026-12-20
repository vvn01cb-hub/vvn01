# UDE Trust State Boundary Contract v1.0

## Purpose

Keep trust observations separate from identity authentication, authorization and execution permission.

## Independent trust dimensions

`TrustRecord` represents source identity, content validation, authorization, dispute and human approval as separate state dimensions. These states MUST NOT be collapsed into a single trust score or treated as interchangeable.

## Transition policy boundary

`TrustTransitionPolicy` checks only whether a proposed state transition is allowed and whether its audit metadata is present. It requires an actor identifier, timestamp, reason code and evidence reference.

Reason-code prefixes such as `SOURCE_`, `CONTENT_` and `HUMAN_` are classification markers. They are not cryptographic proof, identity verification, source authentication, evidence validation or authorization. In particular, a `HUMAN_` prefix MUST NOT be treated as proof that a real authorized human approved an action.

## Authorization remains independent

A state transition to `HUMAN_APPROVED` does not grant permission to dispatch, disclose, modify or otherwise act on an exchange. A trusted `AuthorizationPolicyPort` adapter must independently verify approval evidence authenticity, issuer authority, approving-person identity and status, action class, policy version, revocation, replay scope and required separation-of-duties or dual-control rules.

The envelope-bound approval checks in `AUTHORIZATION_SCOPE_CONTRACT_V1.0.md` remain mandatory. Matching IDs, trust states, evidence labels or successful validation are not substitutes for authorization.

## Fail-closed requirements

If the identity provider, approval evidence verifier, revocation service or policy engine is unavailable, the adapter must deny authorization. Unknown or unavailable evidence must never be upgraded to verified or approved. The core trust transition policy itself cannot override or replace the authorization adapter.

## Current implementation boundary

The trust state model and transition policy are implemented in the framework-neutral UDE core. No concrete identity provider, approval signature verifier, revocation service or enterprise authorization adapter is included. The current implementation is therefore a domain guard, not a production identity or authorization system.
