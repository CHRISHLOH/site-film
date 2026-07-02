package org.sitefilm.contentservice.infrastructure.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.sitefilm.contentservice.domain.enums.Gender;

@Converter
public class GenderConverter implements AttributeConverter<Gender, Short> {
    @Override
    public Short convertToDatabaseColumn(Gender attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public Gender convertToEntityAttribute(Short dbData) {
        return dbData == null ? null : Gender.fromValue(dbData);
    }
}
