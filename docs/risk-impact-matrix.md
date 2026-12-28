# Risk & Impact Matrix — Legacy SOAP-to-REST Adapter

## Context
This matrix assesses the risks of modifying or refactoring an undocumented legacy integration layer (SOAP/XML external gateway wrapped into an internal REST endpoint) before introducing behavioral changes.

## Risk Assessment Table

| Component / Area | Change Type | Likelihood | Impact | Blast Radius | Mitigation Strategy | Rollback Plan |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **XML Payload Mapping** | Structural refactoring | High | High | Downstream consumers relying on exact field formatting (e.g., dates, nulls, empty strings) | Lock current input/output behavior with JUnit characterization tests before editing | Revert commit / feature flag toggle back to legacy parser |
| **Error & Fault Handling** | Exception translation (SOAP Fault → HTTP) | Medium | High | API clients handling specific legacy status codes or error payloads | Capture real/synthetic SOAP fault samples and verify exact HTTP status mapping | Keep legacy fallback exception handler behind config flag |
| **Timeout & Retry Logic** | Configuration adjustment | Medium | Medium | Upstream gateway load and thread pool saturation | Load-test with bounded timeouts and disable blind retries on non-idempotent calls | Restore original timeout properties via environment config |
| **Silent Data Truncation / Encoding** | Charset & numeric precision cleanup | Low | High | Financial/reporting records with edge-case characters or decimals | Add edge-case unit tests (UTF-8 special chars, BigDecimal rounding, nulls) | Restore previous DTO serialization logic |

## Pre-Release Checklist
- [ ] All characterization tests pass against the untouched legacy code (baseline green).
- [ ] Refactoring preserves 100% of existing edge-case contracts unless explicitly versioned.
- [ ] Rollback procedure tested locally via configuration toggle or clean revert commit.
- [ ] Logging added at integration boundaries (without exposing PII or sensitive payloads).
