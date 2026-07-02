package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.person.PersonDetailsDto;
import org.sitefilm.contentservice.application.dto.person.PersonSummaryDto;
import org.sitefilm.contentservice.application.port.out.LoadPersonReadModelPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CareerEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentGenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentStatisticsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.PersonReadMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CareerJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentGenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentPersonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentStatisticsJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentTranslationJpaRepository;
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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonReadModelAdapter implements LoadPersonReadModelPort {

    private final PersonJpaRepository personJpaRepository;
    private final PersonTranslationJpaRepository personTranslationJpaRepository;
    private final ContentPersonJpaRepository contentPersonJpaRepository;
    private final ContentJpaRepository contentJpaRepository;
    private final ContentTranslationJpaRepository contentTranslationJpaRepository;
    private final MovieDetailsJpaRepository movieDetailsJpaRepository;
    private final ContentStatisticsJpaRepository contentStatisticsJpaRepository;
    private final ContentGenreJpaRepository contentGenreJpaRepository;
    private final GenreJpaRepository genreJpaRepository;
    private final CareerJpaRepository careerJpaRepository;
    private final PersonReadMapper personReadMapper;

    @Override
    public Page<PersonSummaryDto> findPersons(int page, int size, String search, String locale) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("originalName"));
        Page<PersonEntity> persons = (search != null && !search.isBlank())
                ? personJpaRepository.findByOriginalNameContainingIgnoreCase(search, pageable)
                : personJpaRepository.findAll(pageable);

        List<Long> personIds = persons.getContent().stream().map(PersonEntity::getId).toList();
        Map<Long, List<PersonTranslationEntity>> translationsByPerson =
                personTranslationJpaRepository.findByIdPersonIdIn(personIds).stream()
                        .collect(Collectors.groupingBy(t -> t.getId().getPersonId()));
        Map<Long, Set<CareerEntity>> careersByPerson = loadCareersByPerson(personIds);

        List<PersonSummaryDto> dtos = persons.getContent().stream()
                .map(p -> personReadMapper.toSummaryDto(p,
                        translationsByPerson.getOrDefault(p.getId(), List.of()),
                        careersByPerson.getOrDefault(p.getId(), Set.of()), locale))
                .toList();
        return new PageImpl<>(dtos, pageable, persons.getTotalElements());
    }

    @Override
    public PersonDetailsDto findPersonDetails(Long id, String locale) {
        PersonEntity person = personJpaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person", id));

        List<ContentPersonEntity> contentPersons = contentPersonJpaRepository.findByIdPersonId(id);
        Set<CareerEntity> careers = loadCareers(contentPersons);
        List<Long> contentIds = contentPersons.stream().map(cp -> cp.getId().getContentId()).distinct().toList();

        List<MovieSummaryDto> filmography = contentIds.isEmpty() ? List.of()
                : buildFilmography(contentIds, locale);

        List<PersonTranslationEntity> translations = personTranslationJpaRepository.findByIdPersonId(id);
        return personReadMapper.toDetailsDto(person, translations, careers, filmography, locale);
    }

    @Override
    public Page<MovieSummaryDto> findFilmography(Long personId, String locale, int page, int size) {
        personJpaRepository.findById(personId)
                .orElseThrow(() -> new EntityNotFoundException("Person", personId));

        List<ContentPersonEntity> contentPersons = contentPersonJpaRepository.findByIdPersonId(personId);
        List<Long> contentIds = contentPersons.stream().map(cp -> cp.getId().getContentId()).distinct().toList();

        int total = contentIds.size();
        int fromIndex = Math.min(page * size, total);
        int toIndex = Math.min(fromIndex + size, total);
        List<Long> pagedIds = contentIds.subList(fromIndex, toIndex);

        List<MovieSummaryDto> dtos = pagedIds.isEmpty() ? List.of() : buildFilmography(pagedIds, locale);
        return new PageImpl<>(dtos, PageRequest.of(page, size), total);
    }

    private List<MovieSummaryDto> buildFilmography(List<Long> contentIds, String locale) {
        List<ContentEntity> contents = contentJpaRepository.findAllById(contentIds);
        Map<Long, ContentTranslationEntity> translations = contentTranslationJpaRepository
                .findByIdContentIdInAndIdLocale(contentIds, locale).stream()
                .collect(Collectors.toMap(t -> t.getId().getContentId(), Function.identity()));
        Map<Long, MovieDetailsEntity> details = movieDetailsJpaRepository.findByContentIdIn(contentIds).stream()
                .collect(Collectors.toMap(MovieDetailsEntity::getContentId, Function.identity()));
        Map<Long, ContentStatisticsEntity> stats = contentStatisticsJpaRepository.findByContentIdIn(contentIds).stream()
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
            return personReadMapper.toMovieSummary(content,
                    translations.get(content.getId()),
                    details.get(content.getId()),
                    stats.get(content.getId()),
                    genres, locale);
        }).toList();
    }

    private Map<Long, Set<CareerEntity>> loadCareersByPerson(List<Long> personIds) {
        List<ContentPersonEntity> links = contentPersonJpaRepository.findByIdPersonIdIn(personIds);
        List<Long> careerIds = links.stream().map(l -> l.getId().getCareerId()).distinct().toList();
        Map<Long, CareerEntity> careerById = careerJpaRepository.findAllById(careerIds).stream()
                .collect(Collectors.toMap(CareerEntity::getId, Function.identity()));
        return links.stream().collect(Collectors.groupingBy(
                l -> l.getId().getPersonId(),
                Collectors.mapping(l -> careerById.get(l.getId().getCareerId()),
                        Collectors.filtering(java.util.Objects::nonNull, Collectors.toSet()))));
    }

    private Set<CareerEntity> loadCareers(List<ContentPersonEntity> links) {
        List<Long> careerIds = links.stream().map(l -> l.getId().getCareerId()).distinct().toList();
        return new HashSet<>(careerJpaRepository.findAllById(careerIds));
    }
}