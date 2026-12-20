# UDE Exchange Envelope Wire Contract v1.0

## 1. Status and scope

This document defines a framework-neutral JSON wire representation for the existing `ExchangeEnvelope` domain record. It is a contract specification, not a serializer implementation, transport implementation, schema registry, or proof of interoperability.

The current `ude-core` module intentionally has no JSON serialization dependency. Adapters may implement this contract using an approved serializer, but must preserve the rules below and provide their own conformance tests.

## 2. Required top-level fields

The JSON object MUST contain exactly the following contract fields unless a future compatible contract revision explicitly defines extensions:

| JSON field | Domain member | JSON type | Rule |
|---|---|---|---|
| contractId | contractId | string | Nonblank; maximum 256 characters |
| schemaVersion | schemaVersion.value | string | Semantic version: major.minor.patch, optional prerelease/build |
| exchangeId | exchangeId | string | Existing ExchangeId validation applies |
| correlationId | correlationId | string | Nonblank; maximum 256 characters |
| idempotencyKey | idempotencyKey | string | Nonblank; maximum 256 characters |
| createdAt | createdAt | string | RFC 3339 timestamp with explicit UTC offset |
| expiresAt | expiresAt | string | RFC 3339 timestamp with explicit UTC offset; later than createdAt |
| producerSystemId | producerSystemId | string | Nonblank; maximum 256 characters |
| consumerSystemId | consumerSystemId | string | Nonblank; maximum 256 characters; distinct from producer |
| purposeCode | purposeCode | string | Nonblank; maximum 256 characters |
| classificationCode | classificationCode | string | Nonblank; maximum 256 characters |
| authorizationRef | authorizationRef | string | Nonblank; maximum 256 characters |
| payloadReference | payloadReference | string | Nonblank; maximum 256 characters |
| payloadIntegrity | payloadIntegrity | object | Required digest metadata object |

Unknown fields MUST be rejected by a strict v1.0 consumer unless an explicit extension mechanism is later approved. Missing required fields MUST be rejected. A consumer MUST NOT silently replace malformed or missing values with defaults.

## 3. payloadIntegrity object

The object MUST contain:

| JSON field | Domain member | JSON type | Rule |
|---|---|---|---|
| algorithm | algorithm | string | One of SHA-256, SHA-384, SHA-512 |
| digestHex | digestHex() | string | Lowercase hexadecimal; exactly 64, 96, or 128 characters for the selected algorithm |
| canonicalizationProfile | canonicalizationProfile | string | Nonblank profile identifier |
| createdAt | createdAt | string | RFC 3339 timestamp with explicit UTC offset |

The wire representation uses hexadecimal text, not a JSON numeric array or platform-specific byte encoding. Decoding MUST validate the algorithm and exact digest length before constructing `PayloadIntegrity`.

## 4. Timestamp rules

Timestamps MUST use RFC 3339 date-time syntax and include an explicit offset. UTC SHOULD be represented with the `Z` suffix. Implementations MUST parse to an instant without discarding the offset semantics.

A serializer SHOULD emit UTC timestamps with a stable fractional-second policy. A consumer MUST NOT infer a local timezone for a timestamp without an offset.

## 5. Example

The following example is illustrative only. Identifiers, authorization references, and payload references are placeholders and do not represent issued credentials or an actual exchange.

```json
{
  "contractId": "example.exchange",
  "schemaVersion": "1.0.0",
  "exchangeId": "EXAMPLE-EXCHANGE-0001",
  "correlationId": "example-correlation-0001",
  "idempotencyKey": "example-idempotency-0001",
  "createdAt": "2026-12-20T03:00:00Z",
  "expiresAt": "2026-12-20T04:00:00Z",
  "producerSystemId": "example-producer",
  "consumerSystemId": "example-consumer",
  "purposeCode": "VALIDATION_EXAMPLE",
  "classificationCode": "INTERNAL_EXAMPLE",
  "authorizationRef": "example-approval-reference",
  "payloadReference": "urn:example:payload:0001",
  "payloadIntegrity": {
    "algorithm": "SHA-256",
    "digestHex": "0000000000000000000000000000000000000000000000000000000000000000",
    "canonicalizationProfile": "CANONICAL_JSON_V1",
    "createdAt": "2026-12-20T03:00:00Z"
  }
}
```

The example digest is a shape placeholder only. It MUST NOT be treated as a valid digest for any payload.

## 6. Serialization is not canonicalization

This wire contract defines field names and value encodings. It does NOT define the canonical byte sequence used to calculate a payload digest.

A future canonicalization profile MUST independently specify at least:
- character encoding (UTF-8);
- object member ordering;
- number normalization;
- string escaping and Unicode normalization policy;
- treatment of null, absent, and optional fields;
- whitespace handling;
- array ordering;
- profile version and test vectors.

The digest MUST be computed over the payload representation specified by its declared canonicalization profile, not over an arbitrary serializer's output. Re-serializing the same logical object with different whitespace or key ordering MUST NOT be assumed to preserve the digest unless the profile guarantees it.

## 7. Validation and failure behavior

Adapters MUST fail closed on malformed JSON, duplicate object member names, unknown required semantics, unsupported schema versions, invalid timestamps, invalid digest encoding, or domain-constructor rejection.

Adapters MUST preserve the original received bytes or a protected evidence reference when audit requirements demand it. Parsed and normalized values MUST NOT replace the original evidence.

A successful parse means only that the envelope was decoded and passed the validations actually performed. It does NOT mean:
- the producer identity is authentic;
- the authorization is valid or unrevoked;
- the payload digest was recomputed and verified;
- provenance is verified;
- the exchange is approved for handoff;
- a handoff was dispatched or completed.

## 8. Compatibility and versioning

Changes to required fields, field meanings, timestamp rules, digest encodings, or validation semantics require a contract version decision and compatibility review. Implementations MUST NOT silently reinterpret an existing v1.0 field.

Any future extension mechanism must define namespace, collision handling, validation, and signing/canonicalization behavior before use.

## 9. Implementation status

As of this contract revision:
- `ExchangeEnvelope` and `PayloadIntegrity` domain types exist.
- The domain module has no JSON serializer dependency.
- No wire serializer/deserializer, JSON Schema, transport endpoint, or cross-implementation conformance suite is claimed as implemented.
- No payload digest recomputation or verification is performed by this document or by parsing alone.

This contract is a design baseline for a future adapter implementation; it is not evidence of a deployed exchange service.
