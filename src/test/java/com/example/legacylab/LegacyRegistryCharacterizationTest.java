package com.example.legacylab;

import com.example.legacylab.adapter.LegacyRegistrySoapAdapter;
import com.example.legacylab.model.RegistryRecordDto;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Characterization tests locking down observable legacy SOAP adapter behavior
 * (date format normalization, empty tag -> null coercion, non-zero status handling).
 */
class LegacyRegistryCharacterizationTest {

    private final LegacyRegistrySoapAdapter adapter = new LegacyRegistrySoapAdapter();

    @Test
    void parsesLegacySampleResponseAndNormalizesQuirks() throws Exception {
        String xml = Files.readString(Path.of("samples/soap-response-sample.xml"));

        RegistryRecordDto dto = adapter.parseSoapResponse(xml);

        assertEquals("REG-10492", dto.code());
        assertEquals("Mario Rossi", dto.displayName());
        assertEquals("ACTIVE", dto.status());
        assertEquals("2026-12-28", dto.updatedAt());
        assertNull(dto.notes(), "Empty <reg:Notes> tag must be coerced to null");
        assertEquals("legacy-soap", dto.source());
    }

    @Test
    void rejectsNonZeroLegacyStatusCode() {
        String errorXml = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:reg="http://example.com/legacy/registry">
                    <soapenv:Body>
                        <reg:LookupRecordResponse>
                            <reg:StatusCode>99</reg:StatusCode>
                        </reg:LookupRecordResponse>
                    </soapenv:Body>
                </soapenv:Envelope>
                """;

        assertThrows(IllegalStateException.class, () -> adapter.parseSoapResponse(errorXml));
    }
}
