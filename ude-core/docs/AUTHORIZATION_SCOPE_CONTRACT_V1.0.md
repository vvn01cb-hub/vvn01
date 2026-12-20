# UDE Authorization Scope Contract v1.0

## Purpose

Prevent an approval reference from being treated as sufficient authorization by itself. An approval must be bound to the exact exchange dimensions that can be derived by the UDE core, and policy-specific action constraints must be checked by a trusted authorization adapter.

## Core-enforced envelope binding

Before invoking `AuthorizationPolicyPort`, `ExchangePreflightService` requires:

1. An approval object is present.
2. `approval.approvalId` exactly matches `envelope.authorizationRef`.
3. The approval is currently valid: not revoked, not before its approval time and before its expiry time.
4. The approval purpose equals `envelope.purposeCode`.
5. The approval payload digest equals `envelope.payloadIntegrity.digestHex()`.
6. The approval recipient equals `envelope.consumerSystemId`.

A failure blocks preflight and the policy port is not called.

## Authorization adapter responsibilities

The core invokes the authorization-policy adapter only after contract, time-window, schema, provenance and payload-digest prerequisites have all passed. If any technical prerequisite fails, the policy adapter is not called and preflight records `AUTHORIZATION_NOT_EVALUATED_PREREQUISITE_FAILED`.

The adapter must independently verify:

- Authenticity and issuer authority of the approval evidence.
- Identity and status of the approving human.
- The approval action class and whether it covers the requested operation.
- Current revocation status and policy version.
- Separation-of-duties, dual-control and any organization-specific legal requirements.
- That the approval has not been replayed outside its intended exchange and scope.

The adapter must fail closed when the identity provider, approval evidence, revocation source or policy service is unavailable. It must not infer approval from a matching ID, trust label, source provenance or successful schema validation.

## Current implementation boundary

The core enforces the six envelope-binding checks above and delegates issuer authenticity, identity, action class, revocation-source freshness and policy-specific controls to `AuthorizationPolicyPort`. No concrete identity provider, approval-signature verifier, revocation service or enterprise policy adapter is included.

A successful preflight is only a readiness assessment. It does not dispatch data or constitute an external legal or organizational authorization beyond the evidence and policy checks supplied by the configured adapter.
