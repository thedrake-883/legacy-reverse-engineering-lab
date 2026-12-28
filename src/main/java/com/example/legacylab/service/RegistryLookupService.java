package com.example.legacylab.service;

import com.example.legacylab.adapter.LegacyRegistrySoapAdapter;
import com.example.legacylab.model.RegistryRecordDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class RegistryLookupService {

    private final LegacyRegistrySoapAdapter soapAdapter;

    public RegistryLookupService(LegacyRegistrySoapAdapter soapAdapter) {
        this.soapAdapter = soapAdapter;
    }

    /**
     * Looks up a registry record by delegating to the legacy SOAP adapter seam.
     * In production, the raw SOAP XML would be fetched over HTTP using the built request.
     */
    public RegistryRecordDto lookupFromRawResponse(String recordCode, boolean includeArchived, String soapResponseXml) {
        if (recordCode == null || recordCode.isBlank()) {
            throw new IllegalArgumentException("recordCode must not be blank");
        }
        // Build request to validate outgoing legacy contract format
        soapAdapter.buildSoapRequest(recordCode, includeArchived, LocalDate.now());
        return soapAdapter.parseSoapResponse(soapResponseXml);
    }
}
