# NIRA ENGINE CONTRACTS V1.0
## Project Data Scanner / VVN01
**Document ID:** PDS-NIRA-CONTRACT-001  
**Version:** 1.0.0  
**Status:** Architecture Contract — Implementation Pending  
**Date:** 2026-12-20

---

## 1. Purpose and normative language

This document defines interoperable contracts for natural-language intent recognition, engine discovery, independent engine self-assessment, authority prechecks, execution-state reporting, and result reconciliation.

The terms MUST, MUST NOT, SHOULD, SHOULD NOT, and MAY are normative requirements.

This document is a design specification. It does not assert that any interface, class, service, engine, test, or deployment has been implemented.

## 2. Core invariants

1. Users MUST NOT need to know or name internal engine identifiers.
2. NIRA coordinates discovery and workflow; it is not a specialist decision-maker or authority issuer.
3. Every candidate engine MUST independently assess its own scope, capability, inputs, limitations, dependencies, readiness, and required authority.
4. Matching, authorization, execution, and completion are separate states and MUST be reported separately.
5. A semantic match MUST NOT grant access or authority.
6. Collaboration MUST NOT expand any engine's authority or cross-department privileges.
7. No engine may claim runtime activity without an authenticated execution event.
8. No task may be reported complete without a verifiable completion result.
9. Unknown, unavailable, unimplemented, unverified, and failed capabilities MUST remain distinguishable.
10. High-impact, irreversible, external, or legally consequential actions require the applicable human authorization and separation-of-duties controls.
11. NIRA MUST preserve user intent, constraints, source provenance, and unresolved ambiguity across task decomposition.
12. Specialist engines retain responsibility for their own specialist conclusions.

## 3. Contract versioning and envelope

All inter-service messages MUST use a versioned envelope.

~~~json
{
  "contract": "pds.engine.v1",
  "schemaVersion": "1.0.0",
  "messageId": "uuid",
  "correlationId": "uuid",
  "causationId": "uuid-or-null",
  "idempotencyKey": "stable-request-key",
  "createdAt": "ISO-8601",
  "producer": {
    "componentId": "NIRA",
    "componentVersion": "1.0.0"
  },
  "payload": {}
}
~~~

Requirements:
- IDs MUST be globally unique within the system's accepted namespace.
- Retries MUST reuse the idempotency key for the same logical operation.
- Consumers MUST reject unsupported major schema versions.
- Consumers MAY accept compatible minor versions only under an explicit compatibility policy.
- Timestamps MUST be timezone-aware.
- Audit records MUST retain the envelope identity and integrity metadata.

## 4. EngineDescriptor contract

Every registered engine MUST publish a descriptor.

~~~json
{
  "engineId": "CIDS",
  "displayName": "Cybersecurity Intelligence & Defense System",
  "domain": "cybersecurity",
  "ownerDepartmentId": "NOD-CYBER",
  "descriptorVersion": "1.0.0",
  "contractVersions": ["pds.engine.v1"],
  "purpose": "Identify and assess cybersecurity threats within authorized scope",
  "userValue": "Explain relevant cyber risks and safe defensive next steps",
  "capabilities": [],
  "supportedIntents": [],
  "excludedIntents": [],
  "acceptedInputTypes": [],
  "producedOutputTypes": [],
  "authorityProfile": {
    "permittedOperations": [],
    "prohibitedOperations": [],
    "humanApprovalClasses": []
  },
  "dependencies": [],
  "limitations": [],
  "dataClassificationCeiling": "declared-policy-value",
  "implementationStatus": "PLANNED",
  "verificationStatus": "NOT_VERIFIED",
  "deploymentStatus": "NOT_DEPLOYED",
  "runtimeHealth": "UNKNOWN",
  "descriptorIntegrity": {
    "digestAlgorithm": "SHA-256",
    "digest": "computed-by-publisher",
    "signature": "publisher-signature"
  }
}
~~~

The registry MUST distinguish:
- implementation status: PLANNED, IN_DEVELOPMENT, IMPLEMENTED, MAINTENANCE, RETIRED;
- verification status: NOT_VERIFIED, TESTING, VERIFIED, FAILED, EXPIRED;
- deployment status: NOT_DEPLOYED, STAGING, DEPLOYED, ROLLED_BACK;
- runtime health: UNKNOWN, HEALTHY, DEGRADED, UNAVAILABLE, QUARANTINED.

A descriptor is a declaration, not proof of successful operation. Verification and runtime health require independent evidence.

## 5. EngineCapability contract

Capabilities MUST be granular and machine-matchable, while remaining readable to humans.

~~~json
{
  "capabilityId": "CIDS.PHISHING.URL.ANALYSIS",
  "version": "1.0.0",
  "description": "Analyze a supplied URL for phishing indicators",
  "intentExamples": ["Check whether this link may be phishing"],
  "inputSchemaRefs": ["pds.input.url.v1"],
  "outputSchemaRefs": ["pds.output.threat-assessment.v1"],
  "preconditions": ["URL supplied or safely extracted"],
  "limitations": ["A risk signal is not proof of criminal conduct"],
  "operationClass": "READ_ONLY_ANALYSIS",
  "requiredPermissions": ["CASE_DATA_READ"],
  "humanApprovalRequired": false
}
~~~

Capability matching MUST consider semantic intent, input/output compatibility, scope, data classification, constraints, dependencies, and authorization profile. Keyword overlap alone is insufficient.

## 6. IntentRequest contract

~~~json
{
  "requestId": "uuid",
  "userStatement": "Please check whether this message and link are fraudulent",
  "locale": "zh-TW",
  "contextRefs": [],
  "attachments": [],
  "constraints": {
    "readOnly": true,
    "externalNetworkAccess": false,
    "doNotSubmitReports": true
  },
  "requestedOutcome": "risk_explanation_and_safe_next_steps",
  "receivedAt": "ISO-8601"
}
~~~

NIRA MUST preserve the original statement. Any normalized interpretation MUST be stored separately and traceable to the original. Attachments and extracted content MUST carry provenance and classification metadata.

## 7. Intent decomposition and TaskPlan

NIRA decomposes compound requests into atomic tasks. Each task MUST have one clear outcome and explicit boundaries.

~~~json
{
  "planId": "uuid",
  "requestId": "uuid",
  "interpretation": {
    "summary": "Assess a message and its link for possible fraud",
    "assumptions": [],
    "ambiguities": [],
    "confidence": {
      "value": 0.0,
      "methodVersion": "declared-calibration-version",
      "explanation": "human-readable rationale"
    }
  },
  "tasks": [
    {
      "taskId": "uuid",
      "goal": "Analyze the supplied URL for phishing indicators",
      "inputRefs": [],
      "expectedOutput": "threat-assessment",
      "constraints": ["read-only", "no external submission"],
      "dependsOn": []
    }
  ]
}
~~~

Confidence values MUST be calibrated, versioned, and explainable. Thresholds MUST be configured through approved governance policy; implementations MUST NOT rely on undocumented magic numbers. If ambiguity could materially change the task, NIRA MUST ask one focused clarification before proceeding.

## 8. EngineSelfAssessment contract

Each candidate engine MUST return its own assessment. NIRA MUST NOT fabricate or rewrite a specialist assessment as if it came from that engine.

~~~json
{
  "assessmentId": "uuid",
  "engineId": "CIDS",
  "engineVersion": "declared-version",
  "taskId": "uuid",
  "scope": "IN_SCOPE",
  "capabilityIds": ["CIDS.PHISHING.URL.ANALYSIS"],
  "requiredInputs": [],
  "missingInputs": [],
  "limitations": [],
  "dependencies": [],
  "requiredPermissions": ["CASE_DATA_READ"],
  "humanApprovalClasses": [],
  "readiness": "READY",
  "reasoningSummary": "Short, auditable explanation",
  "evidenceRefs": [],
  "assessedAt": "ISO-8601"
}
~~~

Allowed scope values:
- IN_SCOPE
- OUT_OF_SCOPE
- PARTIAL
- NEEDS_INPUT
- BLOCKED

Allowed readiness values:
- READY
- READY_WITH_LIMITATIONS
- WAITING_FOR_INPUT
- WAITING_FOR_DEPENDENCY
- NOT_IMPLEMENTED
- NOT_VERIFIED
- UNAVAILABLE
- QUARANTINED

An OUT_OF_SCOPE response MUST NOT be overridden by NIRA. A PARTIAL response may be used only for the explicitly supported portion.

## 9. EngineMatch and collaboration roles

~~~json
{
  "taskId": "uuid",
  "engineId": "CIDS",
  "capabilityIds": ["CIDS.PHISHING.URL.ANALYSIS"],
  "role": "PRIMARY",
  "matchScore": {
    "value": 0.0,
    "methodVersion": "declared-method",
    "factors": []
  },
  "selfAssessmentRef": "assessment-id"
}
~~~

Roles:
- PRIMARY: owns the specialist task output.
- COLLABORATOR: provides a bounded supporting capability.
- OVERSIGHT: independently reviews within its declared remit.

No role grants additional permissions. A match score is prioritization evidence, not authorization, truth, or quality certification. NIRA MUST retain rejected candidates and concise exclusion reasons in the audit trail where policy permits.

## 10. AuthorityDecision contract

~~~json
{
  "decisionId": "uuid",
  "taskId": "uuid",
  "decision": "ALLOW",
  "scope": ["CIDS.PHISHING.URL.ANALYSIS"],
  "principal": "authenticated-principal-reference",
  "policyVersion": "policy-version",
  "purpose": "user-requested-read-only-analysis",
  "dataClassification": "declared-classification",
  "humanApprovalRef": null,
  "validUntil": "ISO-8601",
  "reasonCodes": [],
  "decidedAt": "ISO-8601"
}
~~~

Allowed decisions: ALLOW, DENY, REQUIRE_HUMAN_APPROVAL, REQUIRE_MORE_INFORMATION.

Authorization MUST be task-specific, purpose-bound, time-bounded, and least-privilege. It MUST be evaluated by the designated policy/authority service, not inferred from an engine match or model response. Human approval MUST be attributable to an authenticated human and recorded separately. An AI-generated statement MUST NOT be accepted as human approval.

## 11. ExecutionEvent and state machine

~~~json
{
  "eventId": "uuid",
  "taskId": "uuid",
  "engineId": "CIDS",
  "executionId": "uuid",
  "state": "RUNNING",
  "eventType": "EXECUTION_STARTED",
  "occurredAt": "ISO-8601",
  "actor": "authenticated-service-identity",
  "evidenceRefs": [],
  "errorCode": null
}
~~~

Canonical task states:
- RECEIVED
- UNDERSTOOD
- DECOMPOSED
- MATCHED
- SELF_ASSESSED
- AUTHORIZED
- BLOCKED
- READY
- RUNNING
- COMPLETED
- PARTIAL
- FAILED
- QUARANTINED
- CANCELLED

Only authenticated services may emit execution lifecycle events for their own execution. Only the designated human-approval service may emit a verified human approval event. State transitions MUST be validated; invalid transitions MUST be rejected and audited.

A task MUST NOT move to RUNNING without valid authorization and satisfied preconditions. A task MUST NOT move to COMPLETED without output references, integrity metadata, and a completion result. Partial outputs MUST use PARTIAL, not COMPLETED.

## 12. UnifiedResponse contract

~~~json
{
  "requestId": "uuid",
  "overallStatus": "PARTIAL",
  "userFacingSummary": "The supplied link was assessed; one requested item remains unavailable.",
  "tasks": [
    {
      "taskId": "uuid",
      "status": "COMPLETED",
      "engines": [
        {
          "engineId": "CIDS",
          "role": "PRIMARY",
          "capabilityIds": ["CIDS.PHISHING.URL.ANALYSIS"],
          "implementationStatus": "IMPLEMENTED",
          "verificationStatus": "VERIFIED",
          "deploymentStatus": "DEPLOYED",
          "runtimeHealth": "HEALTHY",
          "executionState": "COMPLETED"
        }
      ],
      "outputRefs": [],
      "limitations": [],
      "evidenceRefs": []
    }
  ],
  "unfulfilledRequirements": [],
  "requiredUserActions": [],
  "auditRef": "audit-record-reference"
}
~~~

NIRA MUST show, for every relevant engine:
- why it was selected and its role;
- the exact capability/submodule used or proposed;
- scope assessment and limitations;
- implementation, verification, deployment, and runtime status separately;
- whether it was merely matched, authorized, started, or completed;
- evidence/output references and any blockers.

Do not display a green/complete state for a merely matched or planned engine. Do not conceal missing capabilities or partial results.

## 13. Error and blocker codes

| Code | Meaning | Required behavior |
|---|---|---|
| INTENT_AMBIGUOUS | User intent materially ambiguous | Ask focused clarification |
| NO_CAPABILITY_MATCH | No registered capability fits | Explain capability gap |
| ENGINE_OUT_OF_SCOPE | Engine declines specialist scope | Exclude that engine |
| AUTHORITY_DENIED | Policy denies operation | Stop affected operation |
| INPUT_MISSING | Required input absent | Request minimum necessary input |
| DEPENDENCY_UNAVAILABLE | Required dependency unavailable | Block or provide safe partial result |
| ENGINE_QUARANTINED | Engine isolated | Do not dispatch tasks to it |
| CONTRACT_VERSION_MISMATCH | Incompatible contract | Reject message and audit |
| EXECUTION_FAILED | Execution failed | Preserve error evidence |
| PARTIAL_RESULT | Some tasks did not complete | Report completed and unfulfilled parts |
| HUMAN_APPROVAL_REQUIRED | Human approval required | Pause until verified approval |
| PROVENANCE_INSUFFICIENT | Source lineage insufficient | Mark uncertainty; do not elevate trust |
| POLICY_UNAVAILABLE | Authority policy service unavailable | Fail closed for protected operations |

## 14. DESTROYER circuit-breaker contract

DESTROYER is an emergency containment mechanism, not a data destruction tool or department commander.

Permitted actions, when supported by validated policy and evidence:
- revoke or suspend the affected execution token/session;
- isolate the narrow affected component or task path;
- block new dispatches to the affected component;
- preserve logs, descriptors, configuration versions, hashes, and dependency context;
- protect unaffected services and evidence stores;
- notify the accountable human governance owner and independent oversight.

DESTROYER MUST NOT delete evidence, erase data, rewrite governance policy, permanently retire an engine, or broaden a shutdown beyond the demonstrated risk scope. Suspected anomalies and confirmed breaches MUST be distinguished. Recovery requires independent review, integrity checks, and the applicable human approval. DESTROYER actions themselves MUST be tamper-evident and independently monitored.

## 15. Audit, provenance, and privacy

Every request, interpretation, decomposition, candidate match, self-assessment, authorization decision, execution event, output, and state transition MUST be traceable through correlation IDs.

Audit records SHOULD include:
- actor/service identity and authorization context;
- policy and contract versions;
- input/output references and cryptographic digests;
- source provenance and transformations;
- timestamps and state transitions;
- reasons for inclusion, exclusion, denial, and partial completion.

Do not copy sensitive payloads into general audit logs when references and integrity digests are sufficient. Apply data minimization, retention policy, access controls, and lawful purpose limitations.

## 16. Reference workflow example

User says: “請幫我確認這個連結是不是釣魚網站，並說明訊息有沒有詐騙疑點。”

Expected behavior:
1. NIRA understands the request without requiring the user to name CIDS or VVN01.
2. NIRA decomposes it into URL security analysis and message/scam-pattern analysis.
3. CIDS independently assesses URL analysis; VVN01 independently assesses scam evidence analysis.
4. EIN MAY be considered only if external intelligence lookup is requested, authorized, available, and necessary.
5. Each engine declares its own scope, inputs, limitations, readiness, and required permissions.
6. Authority precheck applies read-only, privacy, and network-access constraints.
7. Only authorized tasks are dispatched.
8. Unified response reports each engine's distinct capability and actual execution state.
9. A risk indicator is explained as a signal, not a definitive legal finding.

## 17. Minimum contract and acceptance tests

1. Natural-language requests work without engine names.
2. Paraphrased requests resolve to equivalent capabilities when semantics match.
3. Compound requests are decomposed into traceable atomic tasks.
4. Each engine supplies its own self-assessment.
5. Out-of-scope engines are not dispatched.
6. Partial capability is reported as PARTIAL.
7. Missing inputs cause NEEDS_INPUT / INPUT_MISSING.
8. Matching never bypasses authorization.
9. Denied tasks never enter RUNNING.
10. Human approval cannot be fabricated by an AI response.
11. A planned engine is never represented as implemented.
12. An implemented but unverified engine is never represented as verified.
13. A deployed but unhealthy engine is never represented as healthy.
14. A matched task is never represented as executed.
15. A started task is never represented as completed.
16. Partial outputs remain PARTIAL.
17. Unsupported major schema versions are rejected.
18. Duplicate idempotency keys do not cause duplicate side effects.
19. DESTROYER isolation is scoped, logged, and evidence-preserving.
20. No-match and policy-unavailable conditions fail honestly and safely.
21. Cross-department collaboration cannot grant lateral authority.
22. Audit records link request through output and preserve provenance.

## 18. Java 17 / Spring Boot implementation mapping (planned)

Suggested package boundaries, subject to source-tree inspection:

- `nira.api`: request/response DTOs and REST boundary.
- `nira.intent`: intent understanding and task decomposition interfaces.
- `registry.api`: EngineDescriptor and EngineCapability contracts.
- `registry.service`: capability discovery and version compatibility.
- `engine.spi`: EngineProvider and self-assessment interfaces.
- `routing`: candidate matching and collaboration planning.
- `governance.api`: authority decision interface and policy references.
- `execution`: dispatch orchestration and execution-state validation.
- `audit`: provenance, event, and integrity records.
- `response`: unified response assembly and gap reporting.

Use immutable request/assessment records where appropriate, Bean Validation for boundary checks, explicit enums for states, and interface-based adapters for independent engines. Persistence, messaging, authentication, cryptographic signing, and policy enforcement MUST be selected only after inspecting the actual repository and threat model.

## 19. Release gates

A future implementation is not releasable until:
- source integration is complete and reviewed;
- contract schemas validate against representative payloads;
- unit, integration, security, authorization, and failure-path tests pass;
- cross-engine isolation and non-interference tests pass;
- audit/provenance integrity is verified;
- platform-specific build and packaging checks pass;
- release artifacts and checksums are generated and independently verified.

## 20. Change control

Changes to these contracts require:
1. a versioned proposal and rationale;
2. compatibility and security impact assessment;
3. independent review by relevant governance and specialist owners;
4. accountable human approval under TCGC;
5. migration plan and regression tests;
6. immutable change history and rollback plan.

No engine, NIRA included, may unilaterally amend the governing contract or grant itself new authority.

---

**End of document.**  
**Implementation status:** Not implemented or tested by this document's creation. This file records the architecture contract only.
