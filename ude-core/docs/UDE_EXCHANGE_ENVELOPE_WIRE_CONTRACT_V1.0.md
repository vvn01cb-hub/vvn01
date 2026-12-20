# UDE Exchange Envelope Wire Contract v1.0

Status: Draft contract specification  
Scope: Framework-neutral JSON wire representation for the existing `ExchangeEnvelope` domain record.  
Non-goal: This document does not implement a serializer, transport, schema registry, signature, digest calculation, or dispatch adapter.

## 1. Compatibility and ownership

- The domain model remains independent of HTTP, JSON libraries, databases, and message brokers.
- Adapters own parsing, serialization, transport framing, authentication, and persistence.
- The wire contract does not grant authority. A syntactically valid envelope is not an authorization decision.
- The producer owns the meaning and accuracy of its submitted data; UDE validates contract, provenance, integrity metadata, policy, and handoff preconditions within its configured scope.
- Breaking field meaning or representation requires a new major contract version. Additive fields require a documented compatibility decision and a new minor contract version.
- A receiver must not silently reinterpret an unknown major version.

## 2. JSON representation

The v1 representation is a single JSON object using UTF-8.

| Field | JSON type | Required | Rule |
|---|---|---:|---|
| contractId | string | yes | Nonblank, maximum 256 characters |
| schemaVersion | string | yes | Semantic version: major.minor.patch, optional prerelease/build |
| exchangeId | string | yes | Existing ExchangeId value; domain validation applies |
| correlationId | string | yes | Nonblank, maximum 256 characters |
| idempotencyKey | string | yes | Nonblank, maximum 256 characters |
| createdAt | string | yes | RFC 3339 timestamp with explicit UTC offset |
| expiresAt | string | yes | RFC 3339 timestamp with explicit UTC offset; strictly later than createdAt |
| producerSystemId | string | yes | Nonblank, maximum 256 characters |
| consumerSystemId | string | yes | Nonblank, maximum 256 characters; must differ from producerSystemId |
| purposeCode | string | yes | Nonblank, maximum 256 characters |
| classificationCode | string | yes | Nonblank, maximum 256 characters |
| authorizationRef | string | yes | Nonblank, maximum 256 characters |
| payloadReference | string | yes | Nonblank, maximum 256 characters; opaque reference, not inline payload |
| payloadIntegrity | object | yes | See section 3 |

All required fields must be present and non-null. Empty strings, whitespace-only strings, and values exceeding the stated bounds are invalid. The adapter must reject duplicate JSON object member names. The v1 adapter must reject unknown fields unless a later compatibility profile explicitly permits them; it must never silently discard fields that participate in authorization, integrity, or routing.

## 3. Payload integrity object

`payloadIntegrity` contains:

| Field | JSON type | Required | Rule |
|---|---|---:|---|
| algorithm | string | yes | One of SHA-256, SHA-384, SHA-512 |
| digestHex | string | yes | Lowercase hexadecimal; exactly 64, 96, or 128 characters respectively |
| canonicalizationProfile | string | yes | Nonblank identifier of the payload canonicalization profile |
| createdAt | string | yes | RFC 3339 timestamp with explicit UTC offset |

The digest bytes represented by `digestHex` are 32 bytes for SHA-256, 48 bytes for SHA-384, and 64 bytes for SHA-512. Hexadecimal text length is not digest bit length.

The wire contract carries digest metadata only. The receiver must independently obtain the referenced payload, apply the declared canonicalization profile, recompute the digest, and compare it using a constant-time comparison where appropriate before treating the payload as integrity-verified. A matching digest does not prove source identity, truthfulness, legality, or authorization.

## 4. Timestamp rules

- Timestamps must be RFC 3339 strings with an explicit offset; UTC `Z` is recommended.
- Normalize timestamps to an instant for comparisons; do not compare timestamp strings lexicographically.
- Reject timestamps that cannot be parsed or are outside the supported runtime range.
- The envelope is time-valid only when `createdAt <= evaluatedAt < expiresAt`.
- Clock source, maximum permitted clock skew, and trusted time attestation are deployment policy, not inferred from the timestamp text.

## 5. Idempotency and replay

The durable idempotency scope is the tuple:

`(exchangeId, consumerSystemId, idempotencyKey)`

The receiving adapter must enforce a unique constraint atomically in durable storage. A repeated tuple with the same canonical request fingerprint returns the original recorded outcome/receipt; a repeated tuple with a different fingerprint is a conflict and must be rejected and audited. A process-local map or Java value-object equality is not sufficient for cross-process or restart-safe replay protection.

A receipt means the receiving boundary recorded the handoff outcome. It does not prove downstream business completion or exactly-once delivery.

## 6. Security and privacy requirements

- Authenticate the sending system independently of envelope fields.
- Derive the effective producer identity from the authenticated channel and compare it with `producerSystemId`; never trust a self-asserted ID alone.
- Resolve `payloadReference` through an allow-listed adapter. Prevent arbitrary filesystem, internal-network, or cloud-metadata access; enforce size, content-type, timeout, and tenant boundaries.
- Do not place secrets, access tokens, personal data, or raw payload content in identifiers or logs.
- Apply purpose limitation, classification handling, retention, and access controls before payload retrieval.
- Treat every field and referenced payload as untrusted input.
- Authorization must bind to the actual exchange, recipient, purpose, action, payload digest, and validity window. A nonblank `authorizationRef` is only a reference, not proof of approval.

## 7. Validation sequence at the adapter boundary

1. Enforce transport size and UTF-8 constraints.
2. Parse JSON while rejecting duplicate keys and malformed values.
3. Validate the v1 field set and primitive types.
4. Map values into domain value objects; reject mapping failures.
5. Authenticate producer identity and compare it with the envelope.
6. Resolve and verify payload integrity and provenance using authorized adapters.
7. Evaluate scoped approval and policy.
8. Apply durable idempotency before dispatch.
9. Record append-only audit evidence and issue a receipt.
10. Dispatch only after all required checks pass.

The sequence above is a normative processing contract, not a claim that these adapters or persistence guarantees are implemented in the current UDE module.

## 8. Illustrative JSON shape

```json
{
  "contractId": "example.exchange",
  "schemaVersion": "1.0.0",
  "exchangeId": "EXAMPLE-EXCHANGE-ID",
  "correlationId": "example-correlation",
  "idempotencyKey": "example-idempotency-key",
  "createdAt": "2026-12-20T00:00:00Z",
  "expiresAt": "2026-12-20T01:00:00Z",
  "producerSystemId": "system-a",
  "consumerSystemId": "system-b",
  "purposeCode": "EXAMPLE_PURPOSE",
  "classificationCode": "INTERNAL",
  "authorizationRef": "approval-reference",
  "payloadReference": "opaque://adapter-managed-reference",
  "payloadIntegrity": {
    "algorithm": "SHA-256",
    "digestHex": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
    "canonicalizationProfile": "CANONICAL_JSON_V1",
    "createdAt": "2026-12-20T00:00:00Z"
  }
}
```

This example is illustrative only. The sample identifiers, digest, and payload reference are not credentials, valid approvals, or evidence.

## 9. Implementation boundary and acceptance criteria

This specification is complete as a documentation artifact only. Implementation remains outstanding:

- Select and approve a concrete JSON parser/serializer in an adapter module.
- Add a versioned JSON Schema or equivalent executable schema.
- Add valid/invalid wire fixtures, duplicate-key tests, timestamp boundary tests, and domain mapping tests.
- Implement authenticated producer binding and safe payload-reference resolution.
- Implement durable atomic idempotency, conflict handling, receipt persistence, and append-only audit storage.
- Verify payload digest and provenance against retrieved bytes.
- Add adapter integration tests and security tests.

Acceptance requires all fixtures and adapter tests to pass on the target Java 17+ build. Passing domain tests alone does not satisfy wire-contract acceptance.
