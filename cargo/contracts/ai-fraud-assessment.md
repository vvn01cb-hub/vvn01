# Cargo AI Fraud Intelligence Contract — V4.4

## Role
Cargo AI is an **assistive intelligence layer** for emerging scam-pattern research, adversarial testing, evidence-review assistance, and learning.

It does not replace the local Evidence-First Judge.

## Hard boundaries
- AI output != Evidence
- AI output != Verdict
- Dataset != Evidence
- Unknown != Safe
- Risk != Verdict
- Human confirmation is required before any production rule change.
- `AUTO_APPLY=false`.
- 165/reporting actions remain user-confirmed.

## Allowed outputs
1. Emerging scam patterns / candidate Scam DNA signals
2. Adversarial test cases that challenge current rules
3. Evidence gaps and questions requiring independent verification
4. Learning diffs and rule candidates

## Required output fields
- `status`
- `emergingPatterns[]`
- `adversarialGaps[]`
- `researchQuestions[]`
- `assistiveOnly=true`
- `independentlyVerified=false` unless independently verified outside the model

## Learning gate
`CASE -> AI ASSISTANCE -> HUMAN REVIEW -> TEST -> RULE CANDIDATE -> OPTIONAL APPLY`

AI must never write its own uncertain output directly into the production evidence store.
