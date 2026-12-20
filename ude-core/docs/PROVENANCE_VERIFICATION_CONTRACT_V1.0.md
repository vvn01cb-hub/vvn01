# UDE Provenance Verification Contract v1.0

## Purpose

Represent the origin and transformation history of exchanged artifacts without treating a source locator or a structurally valid record as proof of authenticity.

## Evidence model

- `SourceReference` identifies an opaque source locator, source system and collector. It is a pointer to evidence, not proof that the source is genuine.
- `TransformationRecord` records an actor/process, operation, time, and input/output digest references.
- `ProvenanceMetadata` groups sources, collection method/time, transformations and parent artifact references.
- `ProvenanceReport` records separate outcomes for source verification, chain completeness and integrity, plus verifier method/version, evidence references and limitations.

## Implemented structural assessment

`ProvenanceStructureValidator` performs only deterministic metadata checks:

- metadata is present;
- at least one source reference exists;
- source reference IDs are unique;
- parent artifact references are unique;
- transformation timestamps are nondecreasing in the supplied transformation-list order.

A structurally complete result means only that these limited metadata-shape checks passed. It MUST NOT be converted into `ProvenanceOutcome.VERIFIED`.

## What structural validation does not prove

It does not authenticate source systems or collectors, dereference external evidence, prove custody, validate signatures, recalculate referenced artifact digests, prove that a transformation actually occurred, establish causal continuity between transformations, or establish factual truth.

## Requirements for a production provenance adapter

A production adapter must define and verify, as applicable:

1. Source identity binding and authentication method.
2. Collector identity and collection authority.
3. Evidence-reference resolution and immutable retention.
4. Artifact digest recalculation against retrieved bytes.
5. Transformation actor/process identity, input/output linkage and execution evidence.
6. Chain completeness, missing-parent handling and disputed-source handling.
7. Verifier implementation/version, evidence references and explicit limitations.
8. Revocation, key rotation, timestamp trust and failure handling.

Each dimension must be independently reported. Missing, unavailable or disputed evidence must never be silently upgraded to VERIFIED. A production adapter must not infer authorization from provenance.

## Current implementation boundary

The structural validator is implemented in the framework-neutral core. No concrete source registry, evidence retrieval adapter, signature verifier, trusted timestamp service, transformation attestation service or external provenance provider is implemented. The preflight service requires all three provenance report dimensions to be VERIFIED before it can report readiness, but only a trusted production adapter can responsibly issue those assessments.


## Exchange binding boundary

The exchange envelope currently carries a payload reference and integrity metadata, but does not embed `ProvenanceMetadata`. A provenance assessor therefore must not infer provenance from envelope fields. The framework-neutral core now defines `ProvenanceMetadataResolverPort` to retrieve metadata by the exact `ExchangeId`.

Resolver requirements:

- Return metadata only for the exact requested exchange identifier.
- Return an empty result when no matching metadata exists; absence is incomplete, never verified.
- Treat returned metadata as untrusted input and pass it through structural assessment.
- Do not treat successful lookup as source authentication or proof of custody.
- A resolver implementation must define its persistence consistency and access-control guarantees before production use.

This port defines the missing binding boundary only. It is not a persistence adapter and does not implement the provenance assessment itself.


## Implemented structural assessment adapter

`StructuralProvenanceAssessmentAdapter` resolves metadata through `ProvenanceMetadataResolverPort`, checks the explicit `BoundProvenanceMetadata.exchangeId` against the envelope exchange ID, and runs the structural validator.

Its outcome is intentionally conservative:

- Missing metadata, a mismatched exchange binding or resolver failure yields `INCOMPLETE` for all three dimensions.
- Structurally invalid metadata yields `INCOMPLETE` chain completeness.
- Structurally complete metadata still yields `NOT_VERIFIED` for source verification, chain completeness and integrity.
- The adapter never emits `VERIFIED` and does not claim to authenticate evidence references.

This is a framework-neutral reference adapter for safe preflight behavior, not a production source-authentication implementation. A production implementation must replace or augment it with independently verifiable source, custody, transformation and digest evidence.
