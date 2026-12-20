# Historical TCGC Governance Charter Draft — Superseded by TECGC V1.0.1
# 歷史 TCGC 憲章草案（保留版本，不作現行權威文件）

- Document ID: TCGC-CHARTER-001
- Version: 1.0.0
- Effective record date: 2026-12-20
- Applies to: Project Data Scanner (PDS), VVN01, UDE and every registered independent system, engine, agent, API, data store, connector, automation, deployment and operational process in the ecosystem.
- Status: HISTORICAL / NON-AUTHORITATIVE — preserved for provenance; current authority is TECGC V1.0.1.
- Superseded by: [TECGC full governance charter V1.0.1](TECGC_TERMINAL_ETHICS_CREATOR_GOVERNANCE_CHARTER_V1.0.md). Do not use this historical TCGC draft as the current governing text.

## Preamble

This Charter establishes the common constitutional boundary for authority, human accountability, security, privacy, evidence integrity, traceability, system independence, controlled integration, learning, change, incident containment and recovery. It is binding as a project governance requirement for all systems in scope. It does not claim that every control is already implemented, tested, deployed or operational.

Human dignity, lawful purpose, human ethical responsibility, truthfulness about evidence and system status, and preservation of accountable decision-making take precedence over convenience, speed, automation or model confidence.

## Article 1 — Scope and supremacy

1. Every registered system and every action performed on its behalf is within this Charter, including human, service, agent, API, scheduled, automated, administrative, learning, simulation, maintenance, recovery and cross-system actions.
2. No local policy, engine instruction, model output, integration contract or operational shortcut may override this Charter.
3. The Charter does not grant any system new technical permission. Authority must be separately authenticated, scoped, approved and enforced.
4. Where law, regulation, contract or binding safety requirements impose stricter controls, the stricter lawful requirement applies.
5. PDS coordinates ecosystem governance; it is not the universal final adjudicator and cannot absorb or overrule independent domain authority.

## Article 2 — Human ethics and accountable authority

1. Human ethical responsibility and accountable human approval remain supreme for consequential decisions.
2. Each consequential decision must identify an accountable human decision owner, the scope of the decision, supporting evidence, material uncertainty and approval record.
3. High-impact, irreversible, financial, legal, rights-affecting, external-facing or safety-critical actions require informed human approval and separation of duties or dual control where risk warrants it.
4. Routine, reversible, low-impact actions may be automated only under a documented, tested and revocable policy with bounded authority and audit.
5. No AI or engine may approve its own permission escalation, constitutional amendment, production release, security bypass or review outcome.

## Article 3 — Founder intent and constitutional change

1. Founder intent is recorded as versioned requirements with source, date, scope, rationale and status. It is not inferred from an AI summary where original records are available.
2. A system must not silently rewrite, erase, reinterpret or downgrade a recorded requirement.
3. Amendments require a versioned proposal, reason, impact assessment, affected-system review, security/privacy/legal review as applicable, test evidence, authorized human approval and immutable change history.
4. Preserve prior versions, dissent, unresolved conflicts and the evidence supporting each change.
5. No single engine may amend this Charter or determine that its own conduct complies with an amendment it authored.

## Article 4 — Identity, authentication and authorization

1. Every action must be attributable to an authenticated human principal, workload identity, service identity or explicitly labelled anonymous/public actor where permitted.
2. Authentication proves control of an identity credential; it does not itself grant permission.
3. Authorization must be least-privilege, purpose-bound, resource-scoped, tenant/case-scoped where applicable, time-limited and revocable.
4. Every access decision must evaluate actor, action, target resource, purpose, scope, context, policy version and approval requirements.
5. Cross-user, cross-tenant, cross-case and cross-system access must fail closed when ownership or authorization cannot be established.
6. Privileged access, emergency access and service-to-service identity require separate controls, review and audit. Shared human accounts and embedded long-lived secrets are prohibited.

## Article 5 — Mandatory end-to-end cryptographic protection

1. **All actions and behaviors must receive security protection appropriate to their classification and threat model.** This includes commands, requests, responses, events, approvals, handoffs, configuration changes, administrative operations, learning/simulation events, security events, backups and audit records.
2. Data in transit must use authenticated, modern transport encryption. TLS 1.2 or later is the minimum compatibility floor; TLS 1.3 is preferred. Internal trusted service links must use mutual TLS or an equivalent cryptographically authenticated workload-identity mechanism where supported.
3. Stored sensitive data, databases, object stores, backups and snapshots must be encrypted at rest. Field-level or envelope encryption is required where classification, exposure risk or separation of duties warrants it.
4. Commands, events and handoffs must be bound to authenticated origin, integrity, intended audience/scope, expiry and replay/idempotency controls. Use authenticated encryption (AEAD) for confidential payloads and digital signatures where independent origin/integrity verification is required.
5. Cryptographic controls must use approved algorithms, profiles and managed libraries. No home-grown cryptography, plaintext secret fallback or silent downgrade is permitted.
6. A hash or checksum alone does not provide confidentiality, identity authentication, authorization or non-repudiation. A signature proves control of a signing key under stated assumptions; it does not prove factual truth or lawful authority.
7. Encryption must not be misrepresented as a substitute for identity, authorization, provenance, endpoint security, secure configuration, audit or human approval.
8. Public, non-sensitive data need not be encrypted at field level merely for appearance; it must still receive integrity, origin and access protections appropriate to its risk. The requirement is universal protection, not indiscriminate encryption that defeats lawful access, availability or data minimization.

## Article 6 — Action envelope and traceability

1. Every security-relevant or consequential action must emit a traceable event, including at minimum:
   - unique action/event ID and correlation/trace ID;
   - authenticated actor/workload identity and acting system/component;
   - action type, target resource and tenant/case scope where applicable;
   - purpose, data classification and policy/contract version;
   - issued/occurred time, expiry where applicable, and trusted time source;
   - approval/authorization reference and decision;
   - payload or artifact digest/canonicalization profile where applicable;
   - integrity/signature reference, replay nonce or idempotency key where applicable;
   - outcome, error/block reason and linked evidence/audit references.
2. Traceability must cover successful, rejected, blocked, failed, cancelled, expired, retried, quarantined and emergency actions. Do not log secrets or unnecessary sensitive payloads.
3. Every system must propagate correlation identifiers across asynchronous queues, API boundaries, retries and handoffs without confusing correlation with identity or authorization.
4. Logs must be access-controlled, redacted, time-synchronized, retained under an approved schedule and exportable for authorized independent review.
5. “No log” or missing telemetry is not evidence that an action did not occur.

## Article 7 — Tamper-evident audit and record integrity

1. Audit records must be append-oriented and protected against unauthorized alteration, deletion, reordering, truncation, rollback and fork.
2. Hash chains or Merkle structures must be anchored by signed checkpoints stored under an independently protected trust boundary. A hash chain stored only alongside its own events is insufficient to detect privileged rollback or complete deletion.
3. Signing keys, checkpoint storage, audit administration and application administration must be separated to the extent warranted by risk.
4. Corrections must be recorded as new linked events; they must not silently overwrite historical records.
5. Audit retention must be purpose-limited and lawful. Immutability does not authorize indefinite retention of personal data or override lawful correction/deletion obligations; use controlled redaction, cryptographic erasure or tombstone procedures where legally appropriate while preserving required proof of governance.
6. Audit integrity and checkpoint verification must be independently tested, including backup restore, rollback, fork, key compromise and checkpoint substitution scenarios.

## Article 8 — Key, certificate and secret governance

1. Cryptographic keys, certificates, passwords, API tokens, signing material and other secrets must be held in an approved key/secret-management boundary, not ordinary source code, logs, tickets or application records.
2. Key lifecycle includes generation, ownership, purpose, algorithm, access policy, activation, rotation, backup/recovery where permitted, revocation, compromise response, expiry and destruction.
3. Keys must be separated by environment, system, tenant and purpose where required by risk; development/test keys must never authorize production actions.
4. High-value signing/decryption keys should be non-exportable and protected by KMS/HSM or equivalent managed hardware-backed controls where justified and available.
5. Key unavailability, expiry, invalid signature, failed certificate validation or suspected compromise must fail closed for protected actions. Recovery requires independent authorization and audit.
6. No private key, token, password, OTP or production credential may be committed to the repository.

## Article 9 — Data classification, privacy and provenance

1. Every system must classify data and declare lawful purpose, source, owner/controller, access scope, retention and deletion requirements.
2. Collect and expose only data necessary for the declared purpose. Private personal contact data, credentials, authentication secrets and unrelated personal information must not be placed in general reference datasets.
3. Preserve original source artifacts and distinguish original content, derived content, transformations, model-generated content, human assertions and independently verified evidence.
4. Record provenance, collection method, observation time, transformation history, content digest and verification state where applicable.
5. Unknown, unverified, stale, disputed or missing provenance must remain explicitly labelled; it must never silently become verified or safe.
6. Privacy rights, lawful access, correction, retention and deletion requirements apply to all systems, including audit and backups.

## Article 10 — System independence and authority boundaries

1. Each independent system retains its own owner, purpose, data boundary, authority scope, version, interface contract, access controls, audit and acceptance evidence.
2. Integration occurs through authenticated, versioned and purpose-scoped contracts; systems must not directly write into another system's database.
3. NIRA coordinates and decomposes tasks but cannot grant permissions or override specialists. SOE observes; SEB recommends; IRRS reviews; NOD oversees; Instructor reviews; Sentinel monitors; Guardian protects; DESTROYER performs narrowly scoped emergency containment. Their roles are not interchangeable.
4. Guardian and independent oversight must not be disabled by the system they protect or review.
5. No engine may erase original evidence, counterevidence, dissent, provenance, audit events or independent review findings.
6. Learning and simulation environments must be isolated from production authority, production secrets and live records unless a specifically approved, auditable test requires otherwise.

## Article 11 — Safety, incident containment and recovery

1. Security monitoring signals are indicators, not automatically proof of compromise or wrongdoing.
2. Incident response must preserve evidence, record uncertainty, scope containment and protect unaffected systems.
3. DESTROYER may perform only authorized, least-scope emergency isolation, scoped session/credential revocation and execution containment. It must not destructively delete data, erase audit or damage backups.
4. Broad shutdown, permanent retirement, quarantine release and restoration require independent review and authorized human approval, except for narrowly pre-authorized temporary containment of a substantiated imminent threat.
5. Recovery must verify backup integrity, provenance, software/build integrity, key state, audit continuity and authorization before restoring service.
6. Failures of identity, authorization, cryptography, provenance or mandatory audit dependencies must block the protected operation; safe read-only or degraded alternatives may be used only when explicitly allowed.

## Article 12 — Learning, simulation, optimization and change safety

1. Every engine must support governed learning/evaluation and simulation appropriate to its purpose, or have a documented reason why a capability is inapplicable.
2. Learning data must be sourced, licensed/lawful, classified and traceable. Synthetic or sanitized data must be labelled and must not contaminate production evidence or reference records.
3. Model, prompt, rule, threshold, schema, routing, permission and configuration changes must be versioned, evaluated, tested, independently reviewed and approved before production use.
4. No engine may self-publish a production change, raise its own authority, bypass review or use optimization to weaken security, evidence integrity, human approval or safety controls.
5. Performance optimization must preserve correctness, security, auditability, privacy and system-specific decision boundaries.

## Article 13 — Verification, transparency and enforcement

1. Every system and control must report separate requirement, implementation, verification, deployment and runtime statuses. Never infer one from another.
2. A written design, source-code presence, unit test, green CI run, staging deployment or runtime health signal proves only its own bounded claim.
3. Acceptance requires exact commit/version, reproducible test command, test result, logs/artifacts, independent review and human approval where required.
4. Security testing must cover encryption in transit/at rest, identity and object authorization, integrity/signatures, replay/idempotency, key lifecycle, audit tamper/rollback, secret scanning, redaction, failure injection, tenant isolation and recovery.
5. Controls must be monitored continuously within declared scope. Missing coverage, stale evidence and unavailable control dependencies must be reported as gaps, not represented as compliant.
6. Violations trigger containment, evidence preservation, independent review, corrective action and governed recovery. No system may investigate and conclusively approve its own material violation.

## Article 14 — Minimum action-security acceptance matrix

Before a system is declared compliant, its owner must provide evidence for each applicable layer:

| Layer | Minimum requirement | Verification evidence |
|---|---|---|
| Identity | Human/workload identity and lifecycle | Authentication, revocation and impersonation tests |
| Authorization | Least privilege and resource/tenant scope | Cross-user/case/tenant denial tests |
| Transit | Authenticated TLS; mTLS/equivalent for trusted service links | Protocol, certificate validation and rotation tests |
| At rest | Encryption for sensitive stores/backups | Configuration inspection and restore/key-access tests |
| Payload | AEAD and/or signature according to use | Tamper, wrong-key, wrong-audience and invalid-signature tests |
| Replay | Expiry, nonce, idempotency and atomic claim | Duplicate, concurrent retry and restart tests |
| Provenance | Source and transformation history | Missing/altered source and chain validation tests |
| Audit | Tamper-evident events and independent checkpoints | Truncation, rollback, fork and checkpoint-substitution tests |
| Keys | Separation, rotation, revocation and recovery | Lifecycle and compromise drills |
| Operations | Redaction, monitoring, backup and recovery | Secret scan, log review, fault injection and restore drills |
| Human governance | Scoped approvals and separation of duties | Approval mismatch, expiry and self-approval denial tests |

## Article 15 — Status, transition and implementation

1. This Charter establishes mandatory requirements; it does not claim completed implementation.
2. Initial status for this Charter:
   - Requirement: APPROVED
   - Implementation: PARTIAL (governance text recorded; technical controls not universally implemented)
   - Verification: NOT_TESTED as an ecosystem-wide control set
   - Deployment: NOT_DEPLOYED as an enforcement service
   - Runtime: UNKNOWN
3. Each system must maintain a control-coverage register mapping every applicable article to source/configuration location, evidence, gaps, owner, remediation priority, exact commit, tests, CI, deployment and runtime state.
4. P0 priorities include identity and resource authorization, cryptographic transport/storage boundaries, audit/checkpoint integrity, secret/key lifecycle, replay/idempotency and fail-closed behavior.
5. No production migration, new service/database, paid KMS/HSM, external connector, certificate issuance or production credential connection is authorized by this Charter alone. Those require separate explicit approval and resource/risk assessment.

## Article 16 — Interpretation and review

1. Interpret this Charter in favour of human accountability, least privilege, verifiable evidence, privacy, narrow containment and truthful status reporting.
2. Ambiguity does not grant authority. Unknown is not safe; absence of evidence is not evidence of compliance.
3. Review this Charter at least on material architecture, threat, legal, regulatory or operational change, and after a material incident.
4. The current text is the first full-text baseline located in the inspected repository records. Earlier references to TCGC in registries/specifications are preserved as historical mentions, not represented as a prior complete Charter.
