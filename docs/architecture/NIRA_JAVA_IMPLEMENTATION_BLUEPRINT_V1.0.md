# NIRA JAVA IMPLEMENTATION BLUEPRINT V1.0
## Project Data Scanner / VVN01
**Document ID:** PDS-NIRA-JAVA-001  
**Version:** 1.0.0  
**Status:** Implementation Blueprint — Source Integration Pending  
**Target:** Java 17+, Spring Boot  
**Date:** 2026-12-20

---

## 1. Purpose and boundary

This document maps the NIRA Engine Contracts V1.0 into a proposed Java 17 / Spring Boot implementation structure.

It is an implementation blueprint only. The repository was inspected on 2026-12-20 and its default branch contained only README.md and two architecture documents. No Java source tree, Gradle/Maven build files, or test sources were present in that repository snapshot. Therefore, no source code is claimed to have been implemented, compiled, tested, or deployed by this document.

The actual V4.5.3 source archive must be inspected before package names, existing interfaces, dependencies, or integration points are finalized.

## 2. Architectural placement

NIRA is an orchestration boundary above specialist engines. It does not replace the existing VVN01 specialist flow:

ScamInputController → InputCenter → FiveEvidenceEngine / ThreeLensEngine / Scam DNA Engine / Risk Engine / Routing Engine → JudgeEngine → ResultGenerator → CaseRepository.

NIRA accepts natural-language user needs and discovers applicable capabilities. For VVN01 requests, it may route bounded tasks into the existing InputCenter entry point after authorization and contract validation. It MUST NOT bypass the established core entry point or directly mutate case records.

## 3. Proposed package layout

~~~text
src/main/java/
  <verified-existing-base-package>/
    nira/
      api/
        NiraController
        IntentRequestDto
        UnifiedResponseDto
      application/
        NiraApplicationService
        IntentWorkflow
        TaskPlanFactory
        UnifiedResponseAssembler
      intent/
        IntentUnderstandingPort
        IntentDecomposer
        IntentClarificationPolicy
      registry/
        EngineCapabilityRegistry
        EngineDescriptorProvider
        RegistrySnapshot
        RegistryValidator
      matching/
        CapabilityMatcher
        EngineCandidate
        EngineMatchPolicy
        CollaborationPlanner
      spi/
        SpecialistEngine
        EngineSelfAssessment
        EngineExecutionRequest
        EngineExecutionResult
      governance/
        AuthorityDecisionPort
        AuthorizationPrecheck
        HumanApprovalVerifier
      execution/
        TaskDispatcher
        ExecutionStateMachine
        ExecutionEventPublisher
        IdempotencyStore
      audit/
        NiraAuditPort
        ProvenanceReference
        AuditEvent
      response/
        EngineStatusView
        TaskStatusView
        UnfulfilledRequirement
    shared/
      contract/
      security/
      observability/
~~~

Package names are provisional. During source integration, retain the repository's established base package and avoid duplicate abstractions.

## 4. Core Java interfaces

The following signatures are illustrative contracts. They are not represented as committed Java source files.

### 4.1 SpecialistEngine

~~~java
public interface SpecialistEngine {
    EngineDescriptor descriptor();

    EngineSelfAssessment assess(EngineTask task);

    EngineExecutionResult execute(
        EngineExecutionRequest request,
        AuthorizationGrant authorization
    );
}
~~~

Rules:
- Each engine owns its descriptor and self-assessment.
- NIRA may validate but MUST NOT forge an engine assessment.
- Execution accepts a task-scoped authorization grant, not a broad administrator token.
- An engine MUST reject expired, mismatched, or out-of-scope grants.

### 4.2 EngineCapabilityRegistry

~~~java
public interface EngineCapabilityRegistry {
    RegistrySnapshot snapshot();

    Optional<EngineDescriptor> findEngine(String engineId);

    List<CapabilityMatch> discover(IntentTask task);
}
~~~

The registry is a discovery index, not an authority service. It MUST expose descriptor version, verification status, deployment status, and runtime health separately.

### 4.3 AuthorityDecisionPort

~~~java
public interface AuthorityDecisionPort {
    AuthorizationDecision evaluate(AuthorizationRequest request);
}
~~~

Fail closed for protected operations if the policy service is unavailable. A capability match MUST never be treated as authorization.

### 4.4 IntentUnderstandingPort

~~~java
public interface IntentUnderstandingPort {
    IntentInterpretation interpret(IntentRequest request);
}
~~~

The implementation MUST preserve the original user statement and store normalized interpretation separately. Material ambiguity pauses execution for clarification.

### 4.5 NiraAuditPort

~~~java
public interface NiraAuditPort {
    void append(AuditEvent event);

    List<AuditEventReference> findByCorrelationId(String correlationId);
}
~~~

Audit writes MUST be append-oriented and tamper-evident under the selected storage design. Sensitive payloads SHOULD be referenced by controlled identifiers and integrity digests rather than copied into general logs.

## 5. Suggested immutable domain records

Prefer Java records for immutable message/domain values where appropriate. Validate all external input at the boundary.

~~~java
public record IntentRequest(
    String requestId,
    String originalStatement,
    String locale,
    List<String> contextRefs,
    RequestConstraints constraints,
    Instant receivedAt
) {}

public record EngineTask(
    String taskId,
    String requestId,
    String goal,
    List<String> inputRefs,
    List<String> expectedOutputTypes,
    List<String> constraints,
    List<String> dependsOn
) {}

public record EngineSelfAssessment(
    String assessmentId,
    String engineId,
    String taskId,
    ScopeDecision scope,
    List<String> capabilityIds,
    List<String> missingInputs,
    List<String> limitations,
    ReadinessState readiness,
    List<String> requiredPermissions,
    String reasoningSummary,
    Instant assessedAt
) {}

public record ExecutionEvent(
    String eventId,
    String correlationId,
    String taskId,
    String engineId,
    String executionId,
    TaskState state,
    String eventType,
    Instant occurredAt
) {}
~~~

Use explicit enums for scope, readiness, task state, and authorization decision. Do not use free-form strings for security-critical state transitions.

## 6. Workflow orchestration

Proposed application flow:

1. Validate request envelope and assign correlation/idempotency identifiers.
2. Preserve the original user statement and authorized input references.
3. Interpret intent and detect material ambiguity.
4. Decompose compound requests into atomic tasks.
5. Discover capability candidates from the registry.
6. Request independent self-assessments from candidate engines.
7. Exclude out-of-scope, quarantined, unverified, or incompatible candidates according to approved policy.
8. Build a bounded collaboration plan.
9. Evaluate task-specific authority and human-approval requirements.
10. Dispatch only authorized, ready tasks.
11. Validate execution events and state transitions.
12. Reconcile output references, evidence, limitations, and unfulfilled requirements.
13. Assemble a user-facing response with truthful per-engine status.
14. Append audit references for the full request lifecycle.

No step may silently convert a failed, unavailable, or partial task into success.

## 7. Spring Boot integration boundaries

Suggested adapters:
- REST controller: request validation and response mapping only.
- Application service: workflow coordination, not specialist judgment.
- Registry adapter: load signed/versioned descriptors from an approved source.
- Engine adapters: call specialist engines through declared interfaces.
- Governance adapter: connect to the designated authorization policy service.
- Audit adapter: append lifecycle and provenance events.
- Persistence adapter: store workflow state and idempotency keys.

Avoid placing matching, authorization, and execution logic inside a REST controller.

## 8. State machine implementation

Use a centralized transition policy with explicit allowed transitions. Example:

~~~java
public interface TaskStateTransitionPolicy {
    boolean isAllowed(TaskState current, TaskState next);

    void validateTransition(
        TaskState current,
        TaskState next,
        TransitionContext context
    );
}
~~~

The transition validator MUST verify:
- required predecessor state;
- authenticated event producer;
- valid authorization for RUNNING;
- verified human approval where required;
- output and integrity references for COMPLETED;
- partial-result metadata for PARTIAL;
- quarantine status and dispatch lock for QUARANTINED.

Do not expose a generic endpoint that lets clients set arbitrary task states.

## 9. Security and isolation requirements

- Authenticate users and service identities at system boundaries.
- Enforce least privilege and task-scoped grants.
- Validate descriptor signatures and contract versions.
- Protect against replay, duplicate dispatch, and idempotency collisions.
- Treat attachments, URLs, messages, and external content as untrusted data.
- Prevent prompt-injection content from changing system policy or engine permissions.
- Keep department data and write permissions separated.
- Require independent review for cross-department disputes and high-impact actions.
- Keep DESTROYER actions narrow, evidence-preserving, auditable, and recoverable only through governed review.
- Never allow NIRA or a specialist engine to approve its own privilege expansion.

## 10. Error mapping

Map contract errors to stable application error codes, not raw exception text:

| Condition | Error code | HTTP guidance |
|---|---|---|
| Invalid request envelope | INVALID_REQUEST | 400 |
| Materially ambiguous intent | INTENT_AMBIGUOUS | 200 with clarification state |
| No matching capability | NO_CAPABILITY_MATCH | 200 with gap report |
| Missing required input | INPUT_MISSING | 200 with input request |
| Authority denied | AUTHORITY_DENIED | 403 |
| Human approval required | HUMAN_APPROVAL_REQUIRED | 202 / pending |
| Dependency unavailable | DEPENDENCY_UNAVAILABLE | 503 or partial response |
| Contract version mismatch | CONTRACT_VERSION_MISMATCH | 409 |
| Idempotency conflict | IDEMPOTENCY_CONFLICT | 409 |
| Engine quarantined | ENGINE_QUARANTINED | 503 |
| Execution failed | EXECUTION_FAILED | 500 with safe error reference |

HTTP mapping is provisional and must be reviewed against the actual API conventions and security model. Never expose stack traces, secrets, or internal policy details to the user.

## 11. Test strategy

### Unit tests
- Intent normalization preserves original statement.
- Decomposition produces stable, traceable task IDs.
- Capability matcher checks semantics and declared constraints.
- Self-assessment scope is not overwritten by NIRA.
- State transition policy rejects invalid transitions.
- Unified response reports status dimensions independently.

### Integration tests
- Natural-language request discovers multiple specialist engines.
- Out-of-scope engine is not dispatched.
- Authorization denial blocks execution.
- Human approval is accepted only from verified approval evidence.
- Duplicate idempotency key does not duplicate side effects.
- Dependency failure produces BLOCKED or PARTIAL as appropriate.
- Audit trail links request, plan, assessment, authorization, execution, and outputs.

### Security tests
- Prompt injection cannot alter authority or policy.
- Forged engine descriptor signature is rejected.
- Expired/replayed authorization grant is rejected.
- Cross-department access is denied without explicit delegated authority.
- Quarantined engine cannot receive new tasks.
- DESTROYER isolation preserves evidence and limits blast radius.

### Regression tests
- Existing Five Evidence, Three Lens, Scam DNA, Risk, Routing, JudgeEngine, ResultGenerator, and CaseRepository behavior remains unchanged unless a separately approved change explicitly requires it.
- Existing positive and negative VVN01 smoke tests remain part of the release gate.

## 12. Integration sequence after source archive is available

1. Inventory source files, packages, build system, dependencies, licenses, and tests.
2. Establish a clean baseline build and test report before modifications.
3. Map existing VVN01 interfaces to NIRA ports; do not duplicate working core logic.
4. Implement registry and descriptor validation.
5. Implement engine SPI adapters and self-assessment.
6. Implement intent workflow and capability matching.
7. Integrate authorization, execution-state validation, and audit.
8. Add DESTROYER containment adapter only after threat-model and policy review.
9. Run regression, security, integration, and platform build matrix.
10. Package release artifacts with checksums and a machine-readable build manifest.

If the baseline build fails, preserve the failure output and isolate the cause before making unrelated changes.

## 13. Definition of done

NIRA implementation may be called complete only when:
- actual source files are committed;
- all engine adapters map to verified capabilities;
- authorization and state transitions are enforced in code;
- required tests pass from a clean checkout;
- existing VVN01 regression tests pass;
- audit and provenance behavior is verified;
- platform build artifacts and checksums are produced;
- a release manifest records source revision, toolchain, tests, and artifact digests.

A document, interface proposal, successful Git commit, or passing isolated unit test alone is not sufficient to claim end-to-end completion.

---

**End of document.**  
**Implementation status:** Blueprint only. No Java implementation, compilation, test execution, or deployment is claimed.
