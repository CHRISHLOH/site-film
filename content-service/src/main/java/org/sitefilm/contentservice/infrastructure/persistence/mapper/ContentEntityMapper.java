package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.content.Content;
import org.sitefilm.contentservice.domain.content.ContentTranslation;
import org.sitefilm.contentservice.domain.content.MovieDetail;
import org.sitefilm.contentservice.domain.content.SeriesDetail;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentCountryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentGenreEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeriesDetailsEntity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ContentEntityMapper {

    public ContentEntity toEntity(Content domain, ContentEntity existing) {
        Instant now = Instant.now();
        ContentEntity entity = existing != null ? existing : new ContentEntity();
        if (existing == null) {
            entity.setCreatedAt(domain.getCreatedAt() != null ? domain.getCreatedAt() : now);
        }
        entity.setOriginalTitle(domain.getOriginalTitle());
        entity.setContentType(domain.getContentType());
        entity.setPosterUrl(domain.getPosterUrl());
        entity.setStatus(domain.getStatus());
        entity.setAgeRating(domain.getAgeRating());
        entity.setExternalId(domain.getExternalId());
        entity.setSource(domain.getSource());
        entity.setUpdatedAt(now);
        return entity;
    }

    public Content toDomain(ContentEntity entity,
                            List<ContentTranslationEntity> translations,
                            MovieDetailsEntity movieDetail,
                            SeriesDetailsEntity seriesDetail,
                            List<ContentGenreEntity> genres,
                            List<ContentCountryEntity> countries) {
        return Content.builder()
                .id(entity.getId())
                .originalTitle(entity.getOriginalTitle())
                .contentType(entity.getContentType())
                .posterUrl(entity.getPosterUrl())
                .status(entity.getStatus())
                .ageRating(entity.getAgeRating())
                .externalId(entity.getExternalId())
                .source(entity.getSource())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .translations(toTranslations(translations))
                .movieDetail(toMovieDetail(movieDetail))
                .seriesDetail(toSeriesDetail(seriesDetail))
                .genreIds(toGenreIds(genres))
                .countryIds(toCountryIds(countries))
                .build();
    }

    public Content toListDomain(ContentEntity entity) {
        return toDomain(entity, List.of(), null, null, List.of(), List.of());
    }

    private Set<ContentTranslation> toTranslations(List<ContentTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> ContentTranslation.builder()
                        .locale(e.getId().getLocale())
                        .title(e.getTitle())
                        .description(e.getDescription())
                        .plotSummary(e.getPlotSummary())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private MovieDetail toMovieDetail(MovieDetailsEntity entity) {
        if (entity == null) return null;
        return MovieDetail.builder()
                .budget(entity.getBudget())
                .boxOffice(entity.getBoxOffice())
                .duration(entity.getDuration())
                .releaseDate(entity.getReleaseDate())
                .build();
    }

    private SeriesDetail toSeriesDetail(SeriesDetailsEntity entity) {
        if (entity == null) return null;
        return SeriesDetail.builder()
                .firstAirDate(entity.getFirstAirDate())
                .totalSeasons(entity.getTotalSeasons() != null ? entity.getTotalSeasons().intValue() : null)
                .totalEpisodes(entity.getTotalEpisodes() != null ? entity.getTotalEpisodes().intValue() : null)
                .averageEpisodeDuration(entity.getAverageEpisodeDuration())
                .endDate(entity.getEndDate())
                .seriesStatus(entity.getSeriesStatus())
                .seriesType(entity.getSeriesType())
                .build();
    }

    private Set<Long> toGenreIds(List<ContentGenreEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> e.getId().getGenreId())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<Long> toCountryIds(List<ContentCountryEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> e.getId().getCountryId())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public ContentTranslationEntity toTranslationEntity(Long contentId, ContentTranslation domain) {
        Instant now = Instant.now();
        return ContentTranslationEntity.builder()
                .id(ContentTranslationEntity.Id.builder()
                        .contentId(contentId)
                        .locale(domain.getLocale())
                        .build())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .plotSummary(domain.getPlotSummary())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public MovieDetailsEntity toMovieDetailsEntity(Long contentId, MovieDetail domain) {
        Instant now = Instant.now();
        return MovieDetailsEntity.builder()
                .contentId(contentId)
                .budget(domain.getBudget())
                .boxOffice(domain.getBoxOffice())
                .duration(domain.getDuration())
                .releaseDate(domain.getReleaseDate())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public SeriesDetailsEntity toSeriesDetailsEntity(Long contentId, SeriesDetail domain) {
        Instant now = Instant.now();
        return SeriesDetailsEntity.builder()
                .contentId(contentId)
                .firstAirDate(domain.getFirstAirDate())
                .totalSeasons(domain.getTotalSeasons() != null ? domain.getTotalSeasons().shortValue() : null)
                .totalEpisodes(domain.getTotalEpisodes() != null ? domain.getTotalEpisodes().shortValue() : null)
                .averageEpisodeDuration(domain.getAverageEpisodeDuration())
                .endDate(domain.getEndDate())
                .seriesStatus(domain.getSeriesStatus())
                .seriesType(domain.getSeriesType())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public ContentGenreEntity toContentGenreEntity(Long contentId, Long genreId) {
        return ContentGenreEntity.builder()
                .id(ContentGenreEntity.Id.builder()
                        .contentId(contentId)
                        .genreId(genreId)
                        .build())
                .displayOrder((short) 0)
                .build();
    }

    public ContentCountryEntity toContentCountryEntity(Long contentId, Long countryId) {
        return ContentCountryEntity.builder()
                .id(ContentCountryEntity.Id.builder()
                        .contentId(contentId)
                        .countryId(countryId)
                        .build())
                .build();
    }
}