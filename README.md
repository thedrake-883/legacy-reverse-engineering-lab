# Legacy Reverse-Engineering Lab

A synthetic, NDA-safe case study demonstrating how to safely analyze, test, and evolve an undocumented legacy integration module without causing production regressions.

> **Disclaimer:** All code, schemas, payloads, and domain logic in this repository are entirely fictional and created for demonstration purposes.

---

## Folder Structure

```text
legacy-reverse-engineering-lab/
├── docs/
│   ├── adr/
│   │   ├── 0001-keep-soap-adapter-behind-facade.md
│   │   └── 0002-characterization-tests-before-refactor.md
│   ├── risk-impact-matrix.md
│   └── legacy-flow-map.md
├── samples/
│   ├── soap-request-sample.xml
│   ├── soap-response-sample.xml
│   └── rest-response-target.json
├── src/
│   ├── main/
│   │   └── java/com/example/legacylab/
│   │       ├── adapter/
│   │       │   └── LegacyRegistrySoapAdapter.java
│   │       ├── controller/
│   │       │   └── RegistryLookupController.java
│   │       ├── model/
│   │       │   └── RegistryRecordDto.java
│   │       └── service/
│   │           └── RegistryLookupService.java
│   └── test/
│       └── java/com/example/legacylab/
│           ├── LegacyRegistryCharacterizationTest.java
│           └── RegistryLookupServiceTest.java
├── pom.xml
└── README.md
```

---

## Problem Statement

Many enterprise systems rely on undocumented legacy integrations (e.g., SOAP/XML services with implicit field mappings, inconsistent null handling, and hidden business rules). Changing these modules blindly leads to silent data corruption or downstream outages.

This lab models a realistic scenario:
- **Upstream:** An external SOAP/XML registry endpoint with quirky status codes and optional fields.
- **Downstream:** An internal REST API consumed by a frontend/backoffice client.
- **Goal:** Map the real behavior, lock it down with characterization tests, evaluate risks, and introduce a clean adapter boundary before refactoring any core logic.

---

## Engineering Approach

1. **Trace & Map (`docs/legacy-flow-map.md`)**  
   Identify entry points, implicit transformations, fallback values, and error-swallowing paths.
2. **Risk / Impact Assessment (`docs/risk-impact-matrix.md`)**  
   Score each change by blast radius, data sensitivity, reversibility, and testability before editing code.
3. **Characterization Tests (`LegacyRegistryCharacterizationTest.java`)**  
   Capture current outputs (including edge cases and quirks) so any unintended behavior drift fails fast.
4. **Incremental Isolation (`docs/adr/`)**  
   Wrap the legacy adapter behind a stable interface and document *why* specific trade-offs were chosen.

---

## Risk / Impact Summary

| Area | Risk | Impact | Mitigation |
| :--- | :--- | :--- | :--- |
| Null/empty XML tags | Silent `NullPointerException` or wrong default | Medium | Characterization tests for missing tags |
| Date & status mapping | Downstream UI breaks on unexpected enum/string | High | Explicit mapping table + fallback logging |
| Error handling | Upstream timeout swallowed as "not found" | High | Distinguish `404` vs `502/504` in adapter boundary |
| Rollback strategy | Bad release breaks live lookups | High | Keep changes behind feature flag / facade |

---

## Running Locally

```bash
# Run tests (characterization + unit)
mvn test

# Start the Spring Boot app
mvn spring-boot:run
```

---

## What This Repository Demonstrates

- Working pragmatically on **undocumented legacy Java codebases**.
- Prioritizing **regression safety and risk/benefit analysis** over premature rewrites.
- Clear written communication via **ADRs, flow maps, and actionable documentation**.
