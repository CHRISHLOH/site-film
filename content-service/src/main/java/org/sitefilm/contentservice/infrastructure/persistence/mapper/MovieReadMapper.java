package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.ContentStatisticsDto;
import org.sitefilm.contentservice.application.dto.movie.MovieDetailsDto;
import org.sitefilm.contentservice.application.dto.movie.MoviePersonDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentStatisticsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MovieReadMapper {

    private final DictionaryReadMapper dictionaryReadMapper;

    public MovieSummaryDto toSummaryDto(ContentEntity content,
                                         ContentTranslationEntity translation,
                                         MovieDetailsEntity movieDetails,
                                         ContentStatisticsEntity statistics,
                                         Set<GenreEntity> genres,
                                         String locale) {
        Set<GenreDto> genreDtos = genres == null ? Set.of()
                : genres.stream().map(g -> dictionaryReadMapper.toGenreDto(g, locale)).collect(Collectors.toSet());
        return new MovieSummaryDto(
                content.getId(),
                translation != null && translation.getTitle() != null ? translation.getTitle() : content.getOriginalTitle(),
                content.getOriginalTitle(),
                content.getPosterUrl(),
                movieDetails != null ? movieDetails.getReleaseDate() : null,
                movieDetails != null ? movieDetails.getDuration() : null,
                statistics != null ? statistics.getAverageRating() : null,
                genreDtos
        );
    }

    public MovieDetailsDto toDetailsDto(ContentEntity content,
                                        ContentTranslationEntity translation,
                                        MovieDetailsEntity movieDetails,
                                        ContentStatisticsEntity statistics,
                                        Set<GenreEntity> genres,
                                        Set<CountryEntity> countries,
                                        List<ContentPersonEntity> persons,
                                        Map<Long, PersonEntity> personById,
                                        Map<Long, List<PersonTranslationEntity>> translationsByPerson,
                                        Map<Long, CareerEntity> careerById,
                                        String locale) {
        Set<GenreDto> genreDtos = genres == null ? Set.of()
                : genres.stream().map(g -> dictionaryReadMapper.toGenreDto(g, locale)).collect(Collectors.toSet());
        Set<CountryDto> countryDtos = countries == null ? Set.of()
                : countries.stream().map(c -> dictionaryReadMapper.toCountryDto(c, locale)).collect(Collectors.toSet());
        List<MoviePersonDto> personDtos = persons == null ? List.of()
                : persons.stream().map(cp -> toMoviePersonDto(cp, personById, translationsByPerson, careerById, locale)).toList();

        return new MovieDetailsDto(
                content.getId(),
                translation != null && translation.getTitle() != null ? translation.getTitle() : content.getOriginalTitle(),
                content.getOriginalTitle(),
                translation != null ? translation.getDescription() : null,
                translation != null ? translation.getPlotSummary() : null,
                content.getPosterUrl(),
                movieDetails != null ? movieDetails.getReleaseDate() : null,
                movieDetails != null ? movieDetails.getDuration() : null,
                content.getStatus() != null ? content.getStatus().name() : null,
                content.getAgeRating(),
                statistics != null ? statistics.getAverageRating() : null,
                genreDtos,
                countryDtos,
                personDtos,
                toStatisticsDto(statistics)
        );
    }

    public MoviePersonDto toMoviePersonDto(ContentPersonEntity cp,
                                           Map<Long, PersonEntity> personById,
                                           Map<Long, List<PersonTranslationEntity>> translationsByPerson,
                                           Map<Long, CareerEntity> careerById,
                                           String locale) {
        PersonEntity person = personById == null ? null : personById.get(cp.getId().getPersonId());
        PersonTranslationEntity translation = null;
        if (person != null && translationsByPerson != null) {
            List<PersonTranslationEntity> ts = translationsByPerson.getOrDefault(person.getId(), List.of());
            translation = ts.stream().filter(t -> t.getId().getLocale().equals(locale)).findFirst().orElse(null);
        }
        CareerEntity career = careerById == null ? null : careerById.get(cp.getId().getCareerId());
        String careerName = career != null
                ? dictionaryReadMapper.localizedName(career.getTranslations(), locale) : null;
        return new MoviePersonDto(
                person != null ? person.getId() : null,
                translation != null ? translation.getLocaleName() : (person != null ? person.getOriginalName() : null),
                person != null ? person.getOriginalName() : null,
                cp.getCharacterName(),
                careerName,
                person != null ? person.getPhotoUrl() : null
        );
    }

    public ContentStatisticsDto toStatisticsDto(ContentStatisticsEntity statistics) {
        if (statistics == null) return null;
        return new ContentStatisticsDto(
                statistics.getVotesCount(),
                statistics.getAverageRating(),
                statistics.getImdbRating(),
                statistics.getKinopoiskRating()
        );
    }
}