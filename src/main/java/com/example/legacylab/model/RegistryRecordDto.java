package com.example.legacylab.model;

public record RegistryRecordDto(
        String code,
        String displayName,
        String status,
        String updatedAt,
        String notes,
        String source
) {
}
