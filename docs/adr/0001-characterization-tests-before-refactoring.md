# ADR 0001: Introduce Characterization Tests Before Refactoring

## Status
Accepted

## Context
The target module integrates with an undocumented legacy SOAP service and exposes an internal REST API. No up-to-date functional specification or automated test suite exists. Refactoring directly for readability or modern patterns carries a high risk of breaking subtle, undocumented contracts that downstream systems rely on.

## Decision
Before modifying any production code or extracting new abstractions, we will write a suite of **characterization tests** (JUnit 5) that lock down the current observable behavior—including quirks, null-handling rules, and error mappings—using sanitized XML/JSON fixtures.

## Alternatives Considered
* **Direct rewrite from scratch:** Rejected due to high regression risk without complete domain specifications.
* **Manual QA only:** Rejected as slow, non-repeatable, and prone to missing edge cases during future changes.

## Consequences
* **Positive:** Creates a fast, reliable safety net; documents actual system behavior in executable form; lowers cognitive load and deployment risk.
* **Negative / Trade-offs:** Temporarily preserves legacy quirks (even suboptimal ones) until downstream consumers are audited and a versioned change is approved.
