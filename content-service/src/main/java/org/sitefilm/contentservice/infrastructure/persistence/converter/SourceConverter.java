package org.sitefilm.contentservice.infrastructure.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.sitefilm.contentservice.domain.enums.Source;

@Converter
public class SourceConverter implements AttributeConverter<Source, Short> {
    @Override
    public Short convertToDatabaseColumn(Source attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public Source convertToEntityAttribute(Short dbData) {
        return dbData == null ? null : Source.fromValue(dbData);
    }
}
