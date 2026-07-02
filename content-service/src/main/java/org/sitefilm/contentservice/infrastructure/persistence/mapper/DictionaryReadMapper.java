package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.application.dto.dictionary.LanguageDto;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.LanguageEntity;

import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface DictionaryReadMapper {

    String DEFAULT_LOCALE = "en-US";

    @Mapping(target = "name", expression = "java(localizedName(entity.getTranslations(), locale))")
    GenreDto toGenreDto(GenreEntity entity, String locale);

    @Mapping(target = "isoCode", expression = "java(entity.getIso31661())")
    @Mapping(target = "name", expression = "java(localizedName(entity.getTranslations(), locale))")
    CountryDto toCountryDto(CountryEntity entity, String locale);

    @Mapping(target = "name", expression = "java(localizedName(entity.getTranslations(), locale))")
    CareerDto toCareerDto(CareerEntity entity, String locale);

    @Mapping(target = "isoCode", expression = "java(entity.getIso6391())")
    @Mapping(target = "name", expression = "java(localizedName(entity.getTranslations(), locale))")
    LanguageDto toLanguageDto(LanguageEntity entity, String locale);

    default List<GenreDto> toGenreDtoList(List<GenreEntity> entities, String locale) {
        if (entities == null) return null;
        return entities.stream().map(e -> toGenreDto(e, locale)).toList();
    }

    default List<CountryDto> toCountryDtoList(List<CountryEntity> entities, String locale) {
        if (entities == null) return null;
        return entities.stream().map(e -> toCountryDto(e, locale)).toList();
    }

    default List<CareerDto> toCareerDtoList(List<CareerEntity> entities, String locale) {
        if (entities == null) return null;
        return entities.stream().map(e -> toCareerDto(e, locale)).toList();
    }

    default List<LanguageDto> toLanguageDtoList(List<LanguageEntity> entities, String locale) {
        if (entities == null) return null;
        return entities.stream().map(e -> toLanguageDto(e, locale)).toList();
    }

    @Named("localizedName")
    default String localizedName(Map<String, String> translations, String locale) {
        if (translations == null || translations.isEmpty()) {
            return null;
        }
        String name = translations.get(locale);
        if (name == null) {
            name = translations.get(DEFAULT_LOCALE);
        }
        if (name == null) {
            name = translations.values().iterator().next();
        }
        return name;
    }
}