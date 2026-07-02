package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.domain.dictionary.Career;
import org.sitefilm.contentservice.domain.dictionary.Country;
import org.sitefilm.contentservice.domain.dictionary.Genre;
import org.sitefilm.contentservice.domain.dictionary.Language;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.LanguageEntity;

@Mapper(componentModel = "spring")
public interface DictionaryWriteMapper {

    GenreEntity toGenreEntity(Genre genre);

    CountryEntity toCountryEntity(Country country);

    CareerEntity toCareerEntity(Career career);

    LanguageEntity toLanguageEntity(Language language);

    default Genre toDomain(GenreEntity entity) {
        if (entity == null) return null;
        return new Genre(entity.getId(), entity.getExternalId(), entity.getTranslations());
    }

    default Country toDomain(CountryEntity entity) {
        if (entity == null) return null;
        return new Country(entity.getId(), entity.getIso31661(), entity.getTranslations());
    }

    default Career toDomain(CareerEntity entity) {
        if (entity == null) return null;
        return new Career(entity.getId(), entity.getType(), entity.getTranslations());
    }

    default Language toDomain(LanguageEntity entity) {
        if (entity == null) return null;
        return new Language(entity.getId(), entity.getIso6391(), entity.getTranslations());
    }
}