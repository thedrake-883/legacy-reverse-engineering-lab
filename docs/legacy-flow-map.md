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
