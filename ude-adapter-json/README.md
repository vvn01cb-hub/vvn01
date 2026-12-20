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
- Unit tests cover round-trip mapping, schema rejection cases, domain invariants, and malformed boundary inputs.
- Versioned conformance fixtures include one valid envelope and six invalid cases.

## Not implemented

- Authentication or binding of producer identity to a trusted transport.
- Payload retrieval, canonicalization, or digest recomputation.
- Provenance assessment or scoped authorization.
- Durable idempotency, receipt persistence, append-only audit storage, or dispatch.

A successful decode means only that the JSON document passed this adapter's
JSON Schema and domain-mapping checks. It does not mean the exchange is trusted,
authorized, integrity-verified, or ready for handoff.
