# Legacy Flow Map — SOAP-to-REST Integration

## Overview
This document maps the end-to-end execution path of the undocumented legacy integration to make dependencies, failure points, and side effects explicit before refactoring.

## End-to-End Request Flow

```text
[Client / Downstream Service]
            │
            ▼  (HTTP/JSON)
   [REST Controller]
            │
            ▼
  [LegacyGatewayFacade]  ◄── Seam for characterization tests & rollback flag
            │
            ▼
    [SOAP/XML Adapter]   ◄── Legacy mapping, date formatting, null coercion
            │
            ▼  (HTTP/XML)
 [External Legacy Gateway]
```

## Key Integration Steps & Observed Quirks

1. **Inbound REST Request Validation**
   * Accepts JSON payload; missing optional fields are occasionally passed as `""` instead of `null`.
2. **Facade & Request Mapping**
   * Converts internal DTOs into the legacy XML request structure.
   * Dates are formatted using a fixed legacy pattern expected by the upstream gateway.
3. **Outbound SOAP Call**
   * Synchronous HTTP call with legacy timeout defaults.
   * Non-idempotent operations must not be blindly retried.
4. **Response & Fault Translation**
   * **Happy path:** Parses XML response back into the internal DTO.
   * **Known quirk:** Empty XML tags are treated differently depending on the downstream field (empty string vs. `null`).
   * **SOAP Faults:** Translated into specific HTTP status codes; changing these mappings can break existing API clients.

## Known Failure Points & Edge Cases
* Upstream timeouts returning malformed or truncated XML.
* Special UTF-8 characters inside legacy text fields.
* Numeric precision / decimal rounding differences between XML string values and `BigDecimal`.
* Silent fallback behavior when optional upstream elements are omitted.
