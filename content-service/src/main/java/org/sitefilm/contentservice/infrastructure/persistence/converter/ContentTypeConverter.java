package org.sitefilm.contentservice.infrastructure.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.sitefilm.contentservice.domain.enums.ContentType;

@Converter
public class ContentTypeConverter implements AttributeConverter<ContentType, Short> {
    @Override
    public Short convertToDatabaseColumn(ContentType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public ContentType convertToEntityAttribute(Short dbData) {
        return dbData == null ? null : ContentType.fromValue(dbData);
    }
}
