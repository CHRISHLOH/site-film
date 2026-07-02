package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.content.Content;
import org.sitefilm.contentservice.domain.content.ContentTranslation;
import org.sitefilm.contentservice.domain.content.MovieDetail;
import org.sitefilm.contentservice.domain.content.SeriesDetail;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.port.out.DeleteContentPort;
import org.sitefilm.contentservice.domain.port.out.LoadContentPort;
import org.sitefilm.contentservice.domain.port.out.SaveContentPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentCountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentGenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeriesDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.ContentEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentCountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentGenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.ContentTranslationJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.MovieDetailsJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.SeriesDetailsJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional
public class ContentPersistenceAdapter implements LoadContentPort, SaveContentPort, DeleteContentPort {

    private final ContentJpaRepository contentJpaRepository;
    private final ContentTranslationJpaRepository translationJpaRepository;
    private final MovieDetailsJpaRepository movieDetailsJpaRepository;
    private final SeriesDetailsJpaRepository seriesDetailsJpaRepository;
    private final ContentGenreJpaRepository contentGenreJpaRepository;
    private final ContentCountryJpaRepository contentCountryJpaRepository;
    private final ContentEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Content> findById(Long id) {
        return contentJpaRepository.findById(id)
                .map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Content> findMovies(Pageable pageable) {
        return contentJpaRepository.findByContentType(ContentType.MOVIE, pageable)
                .map(this::toListDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Content> findMoviesByGenreOrCountry(Long genreId, Long countryId, Pageable pageable) {
        return contentJpaRepository.findMoviesWithFilters(ContentType.MOVIE, genreId, countryId, pageable)
                .map(this::toListDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Content> searchMovies(String query, Pageable pageable) {
        return contentJpaRepository
                .findByOriginalTitleContainingIgnoreCaseAndContentType(query, ContentType.MOVIE, pageable)
                .map(this::toListDomain);
    }

    @Override
    public Content save(Content content) {
        ContentEntity existing = content.getId() == null
                ? null
                : contentJpaRepository.findById(content.getId()).orElse(null);
        ContentEntity saved = contentJpaRepository.save(mapper.toEntity(content, existing));
        Long contentId = saved.getId();

        saveTranslations(contentId, content.getTranslations());
        saveMovieDetail(contentId, content.getMovieDetail(), content.getContentType());
        saveSeriesDetail(contentId, content.getSeriesDetail(), content.getContentType());
        saveGenres(contentId, content.getGenreIds());
        saveCountries(contentId, content.getCountryIds());

        return loadAggregate(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || !contentJpaRepository.existsById(id)) {
            return;
        }
        translationJpaRepository.deleteByIdContentId(id);
        movieDetailsJpaRepository.deleteByContentId(id);
        seriesDetailsJpaRepository.deleteByContentId(id);
        contentGenreJpaRepository.deleteByIdContentId(id);
        contentCountryJpaRepository.deleteByIdContentId(id);
        contentJpaRepository.deleteById(id);
    }

    private Content loadAggregate(ContentEntity entity) {
        List<ContentTranslationEntity> translations =
                translationJpaRepository.findByIdContentId(entity.getId());
        MovieDetailsEntity movieDetail =
                movieDetailsJpaRepository.findByContentId(entity.getId()).orElse(null);
        SeriesDetailsEntity seriesDetail =
                seriesDetailsJpaRepository.findByContentId(entity.getId()).orElse(null);
        List<ContentGenreEntity> genres =
                contentGenreJpaRepository.findByIdContentId(entity.getId());
        List<ContentCountryEntity> countries =
                contentCountryJpaRepository.findByIdContentId(entity.getId());
        return mapper.toDomain(entity, translations, movieDetail, seriesDetail, genres, countries);
    }

    private Content toListDomain(ContentEntity entity) {
        return mapper.toDomain(entity, List.of(), null, null, List.of(), List.of());
    }

    private void saveTranslations(Long contentId, Set<ContentTranslation> translations) {
        translationJpaRepository.deleteByIdContentId(contentId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<ContentTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toTranslationEntity(contentId, t))
                .toList();
        translationJpaRepository.saveAll(entities);
    }

    private void saveMovieDetail(Long contentId, MovieDetail movieDetail, ContentType contentType) {
        movieDetailsJpaRepository.deleteByContentId(contentId);
        if (movieDetail == null || contentType != ContentType.MOVIE) {
            return;
        }
        movieDetailsJpaRepository.save(mapper.toMovieDetailsEntity(contentId, movieDetail));
    }

    private void saveSeriesDetail(Long contentId, SeriesDetail seriesDetail, ContentType contentType) {
        seriesDetailsJpaRepository.deleteByContentId(contentId);
        if (seriesDetail == null || contentType != ContentType.SERIES) {
            return;
        }
        seriesDetailsJpaRepository.save(mapper.toSeriesDetailsEntity(contentId, seriesDetail));
    }

    private void saveGenres(Long contentId, Set<Long> genreIds) {
        contentGenreJpaRepository.deleteByIdContentId(contentId);
        if (genreIds == null || genreIds.isEmpty()) {
            return;
        }
        List<ContentGenreEntity> entities = genreIds.stream()
                .map(gid -> mapper.toContentGenreEntity(contentId, gid))
                .toList();
        contentGenreJpaRepository.saveAll(entities);
    }

    private void saveCountries(Long contentId, Set<Long> countryIds) {
        contentCountryJpaRepository.deleteByIdContentId(contentId);
        if (countryIds == null || countryIds.isEmpty()) {
            return;
        }
        List<ContentCountryEntity> entities = countryIds.stream()
                .map(cid -> mapper.toContentCountryEntity(contentId, cid))
                .toList();
        contentCountryJpaRepository.saveAll(entities);
    }
}