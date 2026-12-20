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
- Recompute SHA-256, SHA-384, and SHA-512 digests from caller-supplied canonical bytes.
- Compare digest values using constant-time comparison.
- Unit tests cover round-trip mapping, schema rejection cases, domain invariants, malformed boundary inputs, matching digests, mismatches, and supported algorithms.
- Versioned conformance fixtures include one valid envelope and six invalid cases.

## Integrity verification boundary

`PayloadDigestVerifier` accepts bytes that the caller has already canonicalized
according to the envelope's declared `canonicalizationProfile`. It does not
fetch payloads, interpret the profile, or canonicalize JSON itself. A digest
match confirms byte-level consistency with the supplied digest metadata; it
does not establish source authenticity, provenance, authorization, or truth.

## Not implemented

- Authentication or binding of producer identity to a trusted transport.
- Payload retrieval or canonicalization-profile implementation.
- Provenance assessment or scoped authorization.
- Durable idempotency, receipt persistence, append-only audit storage, or dispatch.

A successful decode or digest match alone does not mean the exchange is trusted,
authorized, or ready for handoff.
