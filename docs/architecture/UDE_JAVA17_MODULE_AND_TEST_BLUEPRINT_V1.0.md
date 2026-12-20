# UDE Java 17 Module Interface & Test Blueprint V1.0

- Document ID: UDE-JAVA-002
- Version: 1.0.0
- Status: DESIGN SPECIFICATION — NOT IMPLEMENTED
- Date: 2026-12-20
- Runtime target: Java 17+
- Framework target: framework-neutral core; Spring Boot adapter may be added separately
- Governance: TCGC; least privilege; append-only audit events subject to lawful retention

## 1. Design goals

Define Java-facing module boundaries for UDE without claiming that source code exists. Keep the domain core independent of Spring, persistence vendors, transport, cryptographic provider and downstream projects. Implementations must preserve original payloads and provenance, and must not treat validation as factual truth or authorization.

## 2. Suggested package layout

```text
com.vvn01.ude
  contract       CanonicalContract, ExchangeEnvelope, ContractVersion
  validation     SchemaValidator, ValidationReport, ValidationIssue
  provenance     ProvenanceValidator, ProvenanceReport, SourceReference
  trust          TrustStateManager, TrustRecord, TrustTransition
  mapping        DomainMapper, MappingResult, TransformationRecord
  compatibility  CompatibilityChecker, CompatibilityReport
  handoff        HandoffManager, HandoffRequest, HandoffReceipt
  audit          ExchangeAuditLogger, ExchangeAuditEvent
  policy         PurposePolicy, AuthorizationDecision
  quarantine     QuarantineManager, QuarantineRecord
  ports          Clock, IdGenerator, PayloadHasher, SignatureVerifier,
                 ExchangeStore, AuditStore, RecipientGateway
```

Package names are proposed identifiers, not existing source paths.

## 3. Domain types (minimum contract)

- ExchangeEnvelope: immutable envelope metadata, payload reference/value, schema version, producer, consumer, purpose, classification, expiry, authorization reference, provenance and integrity metadata.
- ValidationReport: exchange ID, contract version, outcome, issues, validator version, evaluated-at timestamp and evidence references.
- ProvenanceReport: source verification result, chain completeness, transformation references, limitations and evidence references.
- TrustRecord: independent trust dimensions, current state labels and append-only transition references.
- CompatibilityReport: producer/consumer contract versions, compatibility level, adapter requirement and blocking reasons.
- HandoffReceipt: exchange ID, recipient, dispatch state, idempotency key, receipt reference and timestamps.
- QuarantineRecord: reason code, preserved artifact reference, digest, custody events and release/rejection status.

All domain types should be immutable (records where suitable), validate invariants at construction, and avoid embedding secrets or unnecessary personal data.

## 4. Port interfaces

The following are interface signatures to guide implementation; they are not executable code currently committed.

```java
public interface CanonicalContract {
    ContractDescriptor describe();
}

public interface SchemaValidator {
    ValidationReport validate(ExchangeEnvelope envelope);
}

public interface ProvenanceValidator {
    ProvenanceReport verify(ExchangeEnvelope envelope);
}

public interface TrustStateManager {
    TrustRecord get(String exchangeId);
    TrustRecord appendTransition(TrustTransition transition);
}

public interface DomainMapper {
    MappingResult map(ExchangeEnvelope source, ContractDescriptor target);
}

public interface CompatibilityChecker {
    CompatibilityReport check(ContractDescriptor producer,
                              ContractDescriptor consumer);
}

public interface HandoffManager {
    HandoffReceipt request(HandoffRequest request);
    HandoffReceipt acknowledge(ReceiptEvidence evidence);
}

public interface ExchangeAuditLogger {
    void append(ExchangeAuditEvent event);
}

public interface QuarantineManager {
    QuarantineRecord quarantine(QuarantineRequest request);
    QuarantineRecord resolve(QuarantineResolution resolution);
}
```

Production implementations must use typed IDs/value objects rather than unvalidated strings where practical. Interface methods must return explicit outcomes; they must not silently swallow validation failures.

## 5. Application service orchestration

Proposed application service sequence:

1. Authenticate producer and recipient service identities.
2. Validate envelope and contract version.
3. Check purpose, classification, expiry and recipient binding.
4. Verify canonical payload digest.
5. Validate provenance and transformation lineage.
6. Run schema and compatibility checks.
7. Evaluate authorization independently from data validation.
8. Persist validation/audit events.
9. Quarantine or reject blocked exchanges.
10. Dispatch only when all required gates pass.
11. Verify recipient receipt.
12. Reconcile dispatch, receipt and processing as separate lifecycle states.

A successful method return must not be reported as downstream business completion.

## 6. Error model

Use stable machine-readable codes, for example:

- UDE-ENV-001: malformed envelope
- UDE-SCH-002: unsupported schema version
- UDE-INT-003: payload digest mismatch
- UDE-PRV-004: provenance incomplete or unverifiable
- UDE-PUR-005: purpose not permitted
- UDE-AUT-006: authorization missing, invalid or expired
- UDE-CMP-007: incompatible contract
- UDE-IDM-008: idempotency conflict
- UDE-RCP-009: recipient receipt not verified
- UDE-QTN-010: exchange quarantined

Errors exposed to callers must not reveal secrets, private keys, internal stack traces or sensitive payload fragments.

## 7. Test blueprint

### Unit tests
- Envelope rejects missing IDs, unsupported versions and invalid timestamps.
- Digest verification detects payload mutation.
- Canonicalization is deterministic across supported implementations.
- Schema validator distinguishes syntax/schema failures from provenance failures.
- SOURCE_VERIFIED never implies CONTENT_VALIDATED.
- CONTENT_VALIDATED never implies factual truth or HUMAN_APPROVED.
- HUMAN_APPROVED is bound to actor, purpose, digest, recipient, action class and expiry.
- DISPUTED and REJECTED block ordinary handoff.
- Trust transitions are append-only and require evidence.
- Mapping preserves original artifact reference and records every transformation.
- Compatibility checker rejects incompatible major versions and unapproved coercion.
- Idempotent retries do not repeat side effects; conflicting key reuse is rejected.

### Integration tests
- Producer authentication and recipient binding.
- Expired authorization blocks dispatch.
- Digest mismatch enters quarantine and preserves received artifact.
- Downstream timeout produces retry-pending without duplicate dispatch.
- Receipt acknowledgement is correlated to the correct exchange.
- Audit events are written for accepted, rejected, quarantined and dispatched exchanges.
- Persistence failure fails closed for protected handoff paths.

### Security tests
- Replay attempts are rejected or safely deduplicated.
- Forged signatures and untrusted keys are rejected.
- Cross-tenant or cross-recipient access is denied.
- Prompt-injection content in payload cannot alter policies or permissions.
- Secret and personal-data leakage is absent from logs and error messages.
- Authorization bypass, trust-state spoofing and audit tampering are tested.
- Dependency and build provenance checks are included in CI.

### Contract tests
- PDS producer contract compatibility.
- VVN01 consumer contract compatibility.
- Backward/forward compatibility for explicitly supported minor versions.
- Unknown fields and enum values follow documented strictness policy.
- Contract examples validate against the published schema.

## 8. Release gates

A UDE release cannot be marked TESTED until unit, integration, security and contract tests execute against the actual implementation and results are retained. It cannot be marked VERIFIED until independent review confirms evidence and reproducibility. It cannot be marked DEPLOYED until deployment evidence exists.

## 9. Open implementation decisions

- Select JSON Schema or another schema technology and pin its version.
- Select canonical JSON algorithm and publish test vectors.
- Select signature format and key lifecycle through governed KMS/HSM.
- Select persistence model and lawful retention/deletion rules.
- Define authentication mechanism and service identity issuer.
- Define retry/outbox strategy and idempotency retention.
- Define supported contract compatibility policy.
- Define data classification mapping across PDS, UDE and VVN01.

These decisions must be resolved before production implementation. No cryptographic algorithm, key length or compliance certification is implied by this blueprint.
