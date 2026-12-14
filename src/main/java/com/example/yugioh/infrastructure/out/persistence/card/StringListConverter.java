package com.example.yugioh.infrastructure.out.persistence.card;


import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {

    private static final String SEPARATOR = ",";

    @Override
    public String convertToDatabaseColumn(List<String> list) {
        return (list == null || list.isEmpty()) ? null : String.join(SEPARATOR, list);
    }

    @Override
    public List<String> convertToEntityAttribute(String value) {
        return (value == null || value.isBlank())
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(value.split(SEPARATOR)));
    }
}