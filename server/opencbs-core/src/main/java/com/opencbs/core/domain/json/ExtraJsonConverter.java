package com.opencbs.core.domain.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ExtraJsonConverter implements AttributeConverter<ExtraJson, String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(ExtraJson attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return mapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert ExtraJson to JSON string", e);
        }
    }

    @Override
    public ExtraJson convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }
        try {
            return mapper.readValue(dbData, ExtraJson.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert JSON string to ExtraJson", e);
        }
    }
}
