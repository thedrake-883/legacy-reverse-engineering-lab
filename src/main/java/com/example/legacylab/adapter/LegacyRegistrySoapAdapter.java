package com.example.legacylab.adapter;

import com.example.legacylab.model.RegistryRecordDto;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Facade/Adapter encapsulating undocumented legacy SOAP/XML parsing quirks
 * (e.g., dd/MM/yyyy dates and empty tag-to-null coercion) behind a clean boundary.
 */
@Component
public class LegacyRegistrySoapAdapter {

    private static final DateTimeFormatter LEGACY_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    public String buildSoapRequest(String recordCode, boolean includeArchived, LocalDate requestDate) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:reg="http://example.com/legacy/registry">
                    <soapenv:Header/>
                    <soapenv:Body>
                        <reg:LookupRecordRequest>
                            <reg:RecordCode>%s</reg:RecordCode>
                            <reg:IncludeArchived>%s</reg:IncludeArchived>
                            <reg:RequestDate>%s</reg:RequestDate>
                        </reg:LookupRecordRequest>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(recordCode, includeArchived, requestDate.format(ISO_DATE));
    }

    public RegistryRecordDto parseSoapResponse(String soapXml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(soapXml)));

            String statusCode = readTag(doc, "StatusCode");
            if (!"00".equals(statusCode)) {
                throw new IllegalStateException("Legacy gateway returned non-zero StatusCode: " + statusCode);
            }

            String code = readTag(doc, "Code");
            String displayName = readTag(doc, "DisplayName");
            String status = readTag(doc, "Status");
            String rawDate = readTag(doc, "UpdatedAt");
            String normalizedDate = rawDate != null ? LocalDate.parse(rawDate, LEGACY_DATE).format(ISO_DATE) : null;
            String notes = emptyToNull(readTag(doc, "Notes"));

            return new RegistryRecordDto(code, displayName, status, normalizedDate, notes, "legacy-soap");
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Failed to parse legacy SOAP response", ex);
        }
    }

    private String readTag(Document doc, String localName) {
        NodeList nodes = doc.getElementsByTagNameNS("*", localName);
        if (nodes.getLength() == 0) {
            return null;
        }
        return nodes.item(0).getTextContent();
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
