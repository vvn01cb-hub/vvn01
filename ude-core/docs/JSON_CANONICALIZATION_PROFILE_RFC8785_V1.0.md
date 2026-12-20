# JSON Canonicalization Profile Decision — RFC 8785 v1.0

## Status

Design contract only. This document does not claim that a production JCS canonicalizer exists, and it does not activate or alias any existing profile identifier.

Proposed exact profile identifier for a future conforming adapter:

`JCS_RFC8785_V1`

The existing identifier `CANONICAL_JSON_V1` remains unchanged until a compatibility and migration decision is explicitly approved. Implementations MUST NOT treat the two identifiers as interchangeable.

## Normative basis

The proposed profile is the JSON Canonicalization Scheme (JCS), RFC 8785:
https://www.rfc-editor.org/rfc/rfc8785.html

The implementation MUST conform to RFC 8785 and its I-JSON input constraints. This includes:

- Reject duplicate object property names before information is lost by parsing.
- Reject invalid Unicode, including unpaired/lone surrogate code points.
- Require JSON numbers to be representable as IEEE 754 binary64 values; applications requiring larger integer precision should represent those values as strings.
- Preserve parsed string data exactly; do not apply Unicode normalization.
- Emit no insignificant whitespace.
- Serialize primitive values using the ECMAScript-compatible JCS rules.
- Sort object property names recursively by unsigned UTF-16 code units, independent of locale.
- Preserve array element order while canonicalizing objects contained in arrays.
- Reject NaN and positive/negative infinity.

## Adapter implementation requirements

A future Java 17 adapter implementing `CanonicalizationPort` MUST:

1. Expose exactly `JCS_RFC8785_V1` from `profileId()`.
2. Parse with duplicate-property detection enabled at every object depth.
3. Validate I-JSON constraints before serialization.
4. Use a conforming ECMAScript-compatible binary64 number serializer; ordinary Jackson serialization alone MUST NOT be assumed to satisfy JCS number formatting.
5. Sort property names by UTF-16 code units, not locale, Unicode code points, or UTF-8 byte order.
6. Preserve Unicode strings without normalization and reject invalid surrogate sequences.
7. Return deterministic UTF-8 canonical JSON bytes.
8. Reject malformed JSON, unsupported values, and resource-exhaustion inputs using bounded input/depth/size policies defined by the hosting application.
9. Avoid mutating caller-owned byte arrays or parsed structures.
10. Be tested against RFC 8785 Appendix B number vectors and Appendix A canonicalization examples, plus negative tests for duplicate names, invalid Unicode, malformed JSON, unsupported numeric values and nested objects/arrays.

## Required conformance and regression tests

The implementation is not production-ready until tests demonstrate:

- Property-order independence for nested objects.
- Array-order preservation.
- Exact escaping of control characters, quotation marks and reverse solidus.
- No Unicode normalization (canonically equivalent but differently encoded strings remain distinct).
- UTF-16 code-unit property sorting, including supplementary-plane edge cases.
- Exact number rendering for exponent boundaries, negative zero, rounding boundaries and RFC Appendix B vectors.
- Duplicate-key rejection at root and nested levels.
- Rejection of lone surrogates and non-I-JSON numeric values.
- Stable output across repeated runs and supported Java runtimes.
- Cross-checks against an independent RFC 8785 implementation or official test vectors.

## Security and compatibility boundary

A successful digest check proves only that the supplied bytes, canonicalized under the declared profile, match the supplied digest metadata. It does not establish who created the payload, whether the source is authorized, whether the payload is factually true, or whether the digest metadata itself is trustworthy.

A profile change is a compatibility event. It requires a new profile identifier, explicit migration policy, retained verification support for historical records, and regression tests. Never silently reinterpret historical digests under a new profile.

## Current implementation status

- `CanonicalizationPort`: interface exists.
- `PayloadDigestVerifier`: profile matching and digest recomputation exist.
- `ResolvedPayloadIntegrityVerifier`: resolver-backed verification orchestration exists.
- Production RFC 8785 canonicalizer: NOT IMPLEMENTED.
- Production payload resolver and its authorization/storage controls: NOT IMPLEMENTED.
- The identity canonicalizer in tests is a fixture only and MUST NOT be used for production JSON canonicalization.
