# UDE JSON Adapter

This module is the JSON boundary adapter for the UDE v1 exchange envelope.
It depends on `ude-core-domain`; the core domain remains independent of JSON
libraries and transport frameworks.

## Implemented

- Encode and decode the v1 `ExchangeEnvelope` JSON representation.
- Execute the Draft 2020-12 JSON Schema bundled in `ude-core` before domain mapping.
- Keep the JSON Schema validator dependency isolated to this adapter; `ude-core` remains framework-neutral.
- Reject duplicate object member names.
- Reject unknown fields and non-object envelope/integrity values.
- Enforce required nonblank string fields through mapping and domain constructors.
- Require explicit RFC 3339 timestamp offsets and validate the timestamp shape.
- Enforce a 1 Mi-character JSON document limit.
- Enforce lowercase hexadecimal digest lengths and algorithm-specific byte lengths.
- Recompute SHA-256, SHA-384, and SHA-512 digests from canonical bytes.
- Bind profile-aware verification to an exact, versioned `CanonicalizationPort.profileId()`.
- Reject profile mismatches and empty canonicalizer output.
- Compare digest values using constant-time comparison.
- Calculate SHA-256 idempotency request fingerprints from caller-supplied canonical request bytes with exact profile matching.
- Unit tests cover round-trip mapping, schema rejection cases, domain invariants, malformed boundary inputs, matching digests, mismatches, supported algorithms, profile binding, and deterministic request-fingerprint calculation.
- Versioned conformance fixtures include one valid envelope and six invalid cases.

## Integrity verification boundary

`CanonicalizationPort` is a core-domain SPI. A concrete adapter must implement
a named, versioned profile and deterministic canonicalization. The verifier
checks that the selected profile identifier exactly matches the envelope
metadata before digest comparison. No concrete JSON canonicalizer is included
yet; the test identity canonicalizer is only a test double, not a production
canonicalization algorithm.

A digest match confirms byte-level consistency with the supplied digest
metadata. It does not establish source authenticity, provenance, authorization,
or truth. Payload retrieval and profile implementation remain separate tasks.

## Not implemented

- Authentication or binding of producer identity to a trusted transport.
- A production canonicalization profile implementation.
- Payload retrieval, provenance assessment, or scoped authorization adapters.
- A concrete canonical request serialization profile.
- Durable idempotency storage, receipt persistence, append-only audit storage, or dispatch.

A successful decode or digest match alone does not mean the exchange is trusted,
authorized, or ready for handoff.
