package com.example.legacylab.controller;

import com.example.legacylab.model.RegistryRecordDto;
import com.example.legacylab.service.RegistryLookupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/registry")
public class RegistryLookupController {

    private final RegistryLookupService lookupService;

    public RegistryLookupController(RegistryLookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<RegistryRecordDto> getRecord(
            @PathVariable String code,
            @RequestParam(defaultValue = "false") boolean includeArchived) {
        // Placeholder XML simulating upstream legacy gateway response for local demos
        String simulatedResponse = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:reg="http://example.com/legacy/registry">
                    <soapenv:Body>
                        <reg:LookupRecordResponse>
                            <reg:StatusCode>00</reg:StatusCode>
                            <reg:Record>
                                <reg:Code>%s</reg:Code>
                                <reg:DisplayName>Mario Rossi</reg:DisplayName>
                                <reg:Status>ACTIVE</reg:Status>
                                <reg:UpdatedAt>28/12/2026</reg:UpdatedAt>
                                <reg:Notes></reg:Notes>
                            </reg:Record>
                        </reg:LookupRecordResponse>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(code);

        return ResponseEntity.ok(lookupService.lookupFromRawResponse(code, includeArchived, simulatedResponse));
    }
}
