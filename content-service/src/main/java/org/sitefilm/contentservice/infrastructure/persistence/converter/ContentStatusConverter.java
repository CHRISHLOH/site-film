package org.sitefilm.contentservice.infrastructure.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.sitefilm.contentservice.domain.enums.ContentStatus;

@Converter
public class ContentStatusConverter implements AttributeConverter<ContentStatus, Short> {
    @Override
    public Short convertToDatabaseColumn(ContentStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public ContentStatus convertToEntityAttribute(Short dbData) {
        return dbData == null ? null : ContentStatus.fromValue(dbData);
    }
}
