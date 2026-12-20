# Authorization Adapter Fail-Closed Default v1.0

## Decision

UDE provides `DenyAllAuthorizationPolicyAdapter` as a safe default when no trusted authorization provider has been configured.

The adapter implements `AuthorizationPolicyPort` and rejects every authorization evaluation with the stable code `UDE-AUTH-UNCONFIGURED`. It never creates, interprets, upgrades or grants an approval.

## Why this exists

A missing identity provider, approval-evidence verifier, revocation service or enterprise policy engine must not accidentally become an allow decision. A structurally valid `ScopedApproval` is not proof of issuer authenticity or human identity.

## Wiring requirements

- The application composition root MUST explicitly select the authorization adapter.
- Until a reviewed provider exists, deployments MUST use the deny-all adapter; the preflight constructor without an authorization provider already selects it.
- A production allow-capable adapter requires documented identity assurance, approval signature/evidence validation, action-class binding, current revocation checks, policy-version enforcement, separation-of-duties controls and replay protection.
- The action class must be bound to the actual operation being requested. The current `AuthorizationPolicyPort` signature does not carry a separate requested-action argument; this limitation must be resolved before implementing an allow-capable adapter.
- Provider outage, stale revocation data, invalid evidence, unknown identity or policy uncertainty MUST deny.
- A successful authorization check remains separate from handoff dispatch and durable audit persistence.

## Tests

The unit tests prove that the default adapter denies both an empty request and a request containing a structurally valid approval object. They do not prove enterprise identity, signature, revocation or legal-policy integration.
