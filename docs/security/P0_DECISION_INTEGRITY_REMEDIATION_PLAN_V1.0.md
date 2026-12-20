# P0 Decision Integrity Remediation Plan V1.0

**Status:** Source-audited remediation plan and acceptance-test specification. No core judgment policy has been changed.
**Branch:** `work/pds-vvn01-parallel-remediation-2026-12-20`
**Baseline commit:** `d806bbee865a2f62575b50241adffa39321fdac7`

## 1. Confirmed source-level findings

### V-24 — text claims can clear source uncertainty without independent verification
- `UnknownEngine` currently treats phrases such as 「官方網站」/「官方App」 as enough to avoid adding the unknown 「真實官方來源尚未確認」.
- `CounterEvidenceEngine` records a warning when text mentions an official channel, but its insufficiency flag is based on the number and prefix of findings. A single self-asserted official-channel finding can therefore produce `insufficientIndependentCounterEvidence=false`.
- `FiveEvidenceEngine` can emit a SUPPORT source item from an input-text claim about an official channel. The item uses the legacy constructor, which defaults to `UNKNOWN/UNVERIFIED/false`; however, `ConfidenceEngine` currently ignores those status/provenance fields.
- These are source-level logic gaps. They do not prove exploitation or establish that any specific message is fraudulent.

### V-26 — unverified evidence contributes to confidence
- `ConfidenceEngine` weights evidence by strength and confidence but does not filter on `EvidenceItem.status`, `sourceType`, or `independentlyVerified`.
- Existing V-26 test remains disabled pending explicit evidence-confidence policy approval.

### Routing confidence/unknown gap
- `RoutingEngine.route` accepts only a risk-level string.
- `JudgeEngine` computes confidence, but the current routing call path does not pass confidence, unknown coverage, counter-evidence sufficiency or governance state into routing.
- Therefore the current LOW-risk-to-AUTO path cannot account for these dimensions. The required routing contract and decision thresholds must be approved before changing behavior.

## 2. Immediate safe work completed by this plan

- Add disabled V-24 acceptance tests that precisely capture three invariants:
  1. Text mentioning an official website must not resolve source uncertainty.
  2. A self-asserted official announcement is not independent counter-evidence.
  3. Inviting the recipient to verify is not itself independent counter-evidence.
- Keep tests disabled until the trusted-source verification contract and evidence policy are approved. This keeps CI green without pretending the defect is fixed.
- Preserve existing V-26 disabled acceptance test.
- No changes to risk weights, confidence thresholds, AUTO eligibility, routing behavior, JudgeEngine or Five Evidence policy are authorized by this plan.

## 3. Required design decisions before implementation

1. Define trusted-source verification inputs and outputs, trust anchors, freshness, source ownership, outage behavior and provenance.
2. Define when an evidence item can be VERIFIED and which independent actor/adapter may set that status.
3. Define confidence treatment for OBSERVED, VERIFIED, UNVERIFIED and CONTRADICTED evidence, including legacy items.
4. Define routing contract fields: risk, confidence, unknown coverage, counter-evidence sufficiency, governance/verification health and explicit fail-closed behavior.
5. Define approved routing table and thresholds with human decision-owner sign-off. Do not infer policy from current implementation.
6. Add end-to-end tests proving unverified text, AI outputs and unavailable verification services cannot increase confidence or unlock AUTO routing.

## 4. Acceptance gates

- No claim is upgraded from UNVERIFIED to VERIFIED based solely on user-provided text, keywords, URL appearance, search snippets or AI output.
- Verification-service outage or stale source data fails closed and preserves unknowns.
- Counter-evidence requires independent, provenance-backed verification; absence of counter-evidence is not proof of fraud or safety.
- Confidence and routing consume only policy-approved evidence states and all required uncertainty dimensions.
- AUTO cannot be selected while required verification/governance dimensions are missing or unknown, according to the approved policy.
- All decision inputs, source provenance, policy version and route rationale are auditable.
- Unit, integration, adversarial and regression tests pass on the exact remediation commit before acceptance.

## 5. Explicitly not done

- No source-level fix to V-24/V-26 or routing behavior.
- No changes to Five Evidence, RiskEngine weights, ConfidenceEngine formula, RoutingEngine thresholds or JudgeEngine authority.
- No trusted-source connector, production database, new service, external account or production deployment created.
- No policy approval is implied by this document.
