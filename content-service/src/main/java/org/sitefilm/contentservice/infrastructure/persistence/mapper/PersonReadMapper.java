package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.person.PersonDetailsDto;
import org.sitefilm.contentservice.application.dto.person.PersonSummaryDto;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentStatisticsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PersonReadMapper {

    private final DictionaryReadMapper dictionaryReadMapper;
    private final MovieReadMapper movieReadMapper;

    public PersonSummaryDto toSummaryDto(PersonEntity person, List<PersonTranslationEntity> translations,
                                          Set<CareerEntity> careers, String locale) {
        PersonTranslationEntity translation = pickTranslation(translations, locale);
        Set<CareerDto> careerDtos = careers == null ? Set.of()
                : careers.stream().map(c -> dictionaryReadMapper.toCareerDto(c, locale)).collect(Collectors.toSet());
        return new PersonSummaryDto(
                person.getId(),
                translation != null && translation.getLocaleName() != null ? translation.getLocaleName() : person.getOriginalName(),
                person.getOriginalName(),
                person.getPhotoUrl(),
                careerDtos
        );
    }

    public PersonDetailsDto toDetailsDto(PersonEntity person, List<PersonTranslationEntity> translations,
                                         Set<CareerEntity> careers, List<MovieSummaryDto> filmography,
                                         String locale) {
        PersonTranslationEntity translation = pickTranslation(translations, locale);
        Set<CareerDto> careerDtos = careers == null ? Set.of()
                : careers.stream().map(c -> dictionaryReadMapper.toCareerDto(c, locale)).collect(Collectors.toSet());
        return new PersonDetailsDto(
                person.getId(),
                translation != null && translation.getLocaleName() != null ? translation.getLocaleName() : person.getOriginalName(),
                person.getOriginalName(),
                translation != null ? translation.getBiography() : null,
                person.getBirthDate(),
                person.getDeathDate(),
                person.getGender() != null ? person.getGender().name() : null,
                person.getPhotoUrl(),
                person.getBirthPlace(),
                careerDtos,
                filmography == null ? Set.of() : Set.copyOf(filmography)
        );
    }

    public MovieSummaryDto toMovieSummary(ContentEntity content, ContentTranslationEntity translation,
                                          MovieDetailsEntity movieDetails, ContentStatisticsEntity statistics,
                                          Set<GenreEntity> genres, String locale) {
        return movieReadMapper.toSummaryDto(content, translation, movieDetails, statistics, genres, locale);
    }

    private PersonTranslationEntity pickTranslation(List<PersonTranslationEntity> translations, String locale) {
        if (translations == null) return null;
        return translations.stream().filter(t -> t.getId().getLocale().equals(locale)).findFirst().orElse(null);
    }
}