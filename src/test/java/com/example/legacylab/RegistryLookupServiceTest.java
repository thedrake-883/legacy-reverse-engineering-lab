package com.example.legacylab;

import com.example.legacylab.adapter.LegacyRegistrySoapAdapter;
import com.example.legacylab.model.RegistryRecordDto;
import com.example.legacylab.service.RegistryLookupService;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistryLookupServiceTest {

    private final RegistryLookupService service = new RegistryLookupService(new LegacyRegistrySoapAdapter());

    @Test
    void returnsMappedDtoForValidRecordCode() throws Exception {
        String xml = Files.readString(Path.of("samples/soap-response-sample.xml"));

        RegistryRecordDto result = service.lookupFromRawResponse("REG-10492", false, xml);

        assertEquals("REG-10492", result.code());
        assertEquals("ACTIVE", result.status());
    }

    @Test
    void rejectsBlankRecordCode() {
        assertThrows(IllegalArgumentException.class, () -> service.lookupFromRawResponse("   ", false, "<xml/>"));
    }
}
