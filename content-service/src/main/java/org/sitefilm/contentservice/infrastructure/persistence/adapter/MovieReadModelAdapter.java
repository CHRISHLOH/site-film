package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.ContentStatisticsDto;
import org.sitefilm.contentservice.application.dto.movie.MovieDetailsDto;
import org.sitefilm.contentservice.application.dto.movie.MoviePersonDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.port.out.LoadMovieReadModelPort;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentCountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentGenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentStatisticsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.MovieReadMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CareerJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentCountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentGenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentPersonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentStatisticsJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentTranslationJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.GenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.MovieDetailsJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.PersonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.PersonTranslationJpaRepository;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieReadModelAdapter implements LoadMovieReadModelPort {

    private final ContentJpaRepository contentJpaRepository;
    private final ContentTranslationJpaRepository translationJpaRepository;
    private final MovieDetailsJpaRepository movieDetailsJpaRepository;
    private final ContentStatisticsJpaRepository statisticsJpaRepository;
    private final ContentGenreJpaRepository contentGenreJpaRepository;
    private final ContentCountryJpaRepository contentCountryJpaRepository;
    private final ContentPersonJpaRepository contentPersonJpaRepository;
    private final GenreJpaRepository genreJpaRepository;
    private final CountryJpaRepository countryJpaRepository;
    private final CareerJpaRepository careerJpaRepository;
    private final PersonJpaRepository personJpaRepository;
    private final PersonTranslationJpaRepository personTranslationJpaRepository;
    private final MovieReadMapper movieReadMapper;

    @Override
    public Page<MovieSummaryDto> findMovies(int page, int size, String sortBy,
                                             Long genreId, Long countryId, String locale) {
        Pageable pageable = PageRequest.of(page, size, parseSort(sortBy));
        Page<ContentEntity> contents = (genreId != null || countryId != null)
                ? contentJpaRepository.findMoviesWithFilters(ContentType.MOVIE, genreId, countryId, pageable)
                : contentJpaRepository.findByContentType(ContentType.MOVIE, pageable);

        List<Long> contentIds = contents.getContent().stream().map(ContentEntity::getId).toList();
        return new PageImpl<>(buildSummaries(contents.getContent(), contentIds, locale), pageable, contents.getTotalElements());
    }

    @Override
    public MovieDetailsDto findMovieDetails(Long id, String locale) {
        ContentEntity content = contentJpaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movie", id));

        ContentTranslationEntity translation = translationJpaRepository
                .findByIdContentIdAndIdLocale(id, locale).orElse(null);
        MovieDetailsEntity movieDetails = movieDetailsJpaRepository.findByContentId(id).orElse(null);
        ContentStatisticsEntity statistics = statisticsJpaRepository.findByContentId(id).orElse(null);

        List<ContentGenreEntity> genreLinks = contentGenreJpaRepository.findByIdContentId(id);
        List<ContentCountryEntity> countryLinks = contentCountryJpaRepository.findByIdContentId(id);
        List<ContentPersonEntity> personLinks = contentPersonJpaRepository.findByIdContentId(id);

        Set<GenreEntity> genres = loadGenres(genreLinks);
        Set<CountryEntity> countries = loadCountries(countryLinks);
        Map<Long, PersonEntity> personById = loadPersons(personLinks);
        Map<Long, List<PersonTranslationEntity>> translationsByPerson =
                personTranslationJpaRepository.findByIdPersonIdIn(personById.keySet()).stream()
                        .collect(Collectors.groupingBy(t -> t.getId().getPersonId()));
        Map<Long, CareerEntity> careerById = loadCareers(personLinks);

        return movieReadMapper.toDetailsDto(content, translation, movieDetails, statistics,
                genres, countries, personLinks, personById, translationsByPerson, careerById, locale);
    }

    @Override
    public Page<MovieSummaryDto> searchMovies(String query, int page, int size, String locale) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("originalTitle"));
        Page<ContentEntity> contents = contentJpaRepository
                .findByOriginalTitleContainingIgnoreCaseAndContentType(query, ContentType.MOVIE, pageable);
        List<Long> contentIds = contents.getContent().stream().map(ContentEntity::getId).toList();
        return new PageImpl<>(buildSummaries(contents.getContent(), contentIds, locale), pageable, contents.getTotalElements());
    }

    @Override
    public List<MoviePersonDto> findMoviePersons(Long contentId, Long careerId, String locale) {
        contentJpaRepository.findById(contentId)
                .orElseThrow(() -> new EntityNotFoundException("Movie", contentId));

        List<ContentPersonEntity> personLinks = (careerId != null)
                ? contentPersonJpaRepository.findByIdContentIdAndIdCareerId(contentId, careerId)
                : contentPersonJpaRepository.findByIdContentId(contentId);

        Map<Long, PersonEntity> personById = loadPersons(personLinks);
        Map<Long, List<PersonTranslationEntity>> translationsByPerson =
                personTranslationJpaRepository.findByIdPersonIdIn(personById.keySet()).stream()
                        .collect(Collectors.groupingBy(t -> t.getId().getPersonId()));
        Map<Long, CareerEntity> careerById = loadCareers(personLinks);

        return personLinks.stream()
                .map(cp -> movieReadMapper.toMoviePersonDto(cp, personById, translationsByPerson, careerById, locale))
                .toList();
    }

    @Override
    public ContentStatisticsDto findMovieStatistics(Long contentId) {
        ContentStatisticsEntity statistics = statisticsJpaRepository.findByContentId(contentId)
                .orElseThrow(() -> new EntityNotFoundException("Statistics", contentId));
        return movieReadMapper.toStatisticsDto(statistics);
    }

    private List<MovieSummaryDto> buildSummaries(List<ContentEntity> contents, List<Long> contentIds, String locale) {
        Map<Long, ContentTranslationEntity> translations = translationJpaRepository
                .findByIdContentIdInAndIdLocale(contentIds, locale).stream()
                .collect(Collectors.toMap(t -> t.getId().getContentId(), Function.identity()));
        Map<Long, MovieDetailsEntity> details = movieDetailsJpaRepository.findByContentIdIn(contentIds).stream()
                .collect(Collectors.toMap(MovieDetailsEntity::getContentId, Function.identity()));
        Map<Long, ContentStatisticsEntity> stats = statisticsJpaRepository.findByContentIdIn(contentIds).stream()
                .collect(Collectors.toMap(ContentStatisticsEntity::getContentId, Function.identity()));
        Map<Long, List<ContentGenreEntity>> genresByContent = contentGenreJpaRepository.findByIdContentIdIn(contentIds)
                .stream().collect(Collectors.groupingBy(g -> g.getId().getContentId()));

        List<Long> allGenreIds = genresByContent.values().stream().flatMap(List::stream)
                .map(g -> g.getId().getGenreId()).distinct().toList();
        Map<Long, GenreEntity> genreById = genreJpaRepository.findAllById(allGenreIds).stream()
                .collect(Collectors.toMap(GenreEntity::getId, Function.identity()));

        return contents.stream().map(content -> {
            List<ContentGenreEntity> links = genresByContent.getOrDefault(content.getId(), List.of());
            Set<GenreEntity> genres = links.stream()
                    .map(l -> genreById.get(l.getId().getGenreId()))
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toSet());
            return movieReadMapper.toSummaryDto(content,
                    translations.get(content.getId()),
                    details.get(content.getId()),
                    stats.get(content.getId()),
                    genres, locale);
        }).toList();
    }

    private Set<GenreEntity> loadGenres(List<ContentGenreEntity> links) {
        List<Long> ids = links.stream().map(l -> l.getId().getGenreId()).distinct().toList();
        return new HashSet<>(genreJpaRepository.findAllById(ids));
    }

    private Set<CountryEntity> loadCountries(List<ContentCountryEntity> links) {
        List<Long> ids = links.stream().map(l -> l.getId().getCountryId()).distinct().toList();
        return new HashSet<>(countryJpaRepository.findAllById(ids));
    }

    private Map<Long, PersonEntity> loadPersons(List<ContentPersonEntity> links) {
        List<Long> ids = links.stream().map(l -> l.getId().getPersonId()).distinct().toList();
        return personJpaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(PersonEntity::getId, Function.identity()));
    }

    private Map<Long, CareerEntity> loadCareers(List<ContentPersonEntity> links) {
        List<Long> ids = links.stream().map(l -> l.getId().getCareerId()).distinct().toList();
        if (ids.isEmpty()) return new LinkedHashMap<>();
        return careerJpaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(CareerEntity::getId, Function.identity()));
    }

    private Sort parseSort(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "id");
        }
        Sort.Direction direction = sortBy.startsWith("-") ? Sort.Direction.DESC : Sort.Direction.ASC;
        String field = sortBy.startsWith("-") ? sortBy.substring(1) : sortBy;
        return switch (field) {
            case "title" -> Sort.by(direction, "originalTitle");
            case "rating" -> Sort.by(direction, "id");
            default -> Sort.by(direction, "id");
        };
    }
}