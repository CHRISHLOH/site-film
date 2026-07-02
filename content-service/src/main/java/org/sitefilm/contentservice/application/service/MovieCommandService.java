package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.content.CreateMovieCommand;
import org.sitefilm.contentservice.application.dto.content.UpdateMovieCommand;
import org.sitefilm.contentservice.domain.content.Content;
import org.sitefilm.contentservice.domain.content.ContentTranslation;
import org.sitefilm.contentservice.domain.content.MovieDetail;
import org.sitefilm.contentservice.domain.content.SeriesDetail;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.port.out.CountryLookupPort;
import org.sitefilm.contentservice.domain.port.out.DeleteContentPort;
import org.sitefilm.contentservice.domain.port.out.GenreLookupPort;
import org.sitefilm.contentservice.domain.port.out.LoadContentPort;
import org.sitefilm.contentservice.domain.port.out.SaveContentPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MovieCommandService {

    private final LoadContentPort loadContentPort;
    private final SaveContentPort saveContentPort;
    private final DeleteContentPort deleteContentPort;
    private final GenreLookupPort genreLookupPort;
    private final CountryLookupPort countryLookupPort;

    public Content create(CreateMovieCommand cmd) {
        validateReferences(cmd.genreIds(), cmd.countryIds());
        Content content = buildContent(null, cmd.originalTitle(), cmd.contentType(),
                cmd.posterUrl(), cmd.status(), cmd.ageRating(), cmd.externalId(), cmd.source(),
                cmd.translations(), cmd.movieDetail(), cmd.seriesDetail(), cmd.genreIds(), cmd.countryIds());
        return saveContentPort.save(content);
    }

    public Content update(Long id, UpdateMovieCommand cmd) {
        Content existing = loadContentPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movie", id));

        validateReferences(cmd.genreIds(), cmd.countryIds());

        existing.setOriginalTitle(cmd.originalTitle());
        existing.setContentType(cmd.contentType());
        existing.setPosterUrl(cmd.posterUrl());
        existing.setStatus(cmd.status());
        existing.setAgeRating(cmd.ageRating());
        existing.setExternalId(cmd.externalId());
        existing.setSource(cmd.source());

        existing.replaceTranslations(toTranslations(cmd.translations()));
        existing.setMovieDetail(toMovieDetail(cmd.movieDetail(), cmd.contentType()));
        existing.setSeriesDetail(toSeriesDetail(cmd.seriesDetail(), cmd.contentType()));
        existing.replaceGenreIds(toIdSet(cmd.genreIds()));
        existing.replaceCountryIds(toIdSet(cmd.countryIds()));

        return saveContentPort.save(existing);
    }

    public void delete(Long id) {
        deleteContentPort.deleteById(id);
    }

    private Content buildContent(Long id, String originalTitle, ContentType contentType,
                                 String posterUrl, org.sitefilm.contentservice.domain.enums.ContentStatus status,
                                 String ageRating, Long externalId,
                                 org.sitefilm.contentservice.domain.enums.Source source,
                                 List<CreateMovieCommand.ContentTranslationInput> translations,
                                 CreateMovieCommand.MovieDetailInput movieDetail,
                                 CreateMovieCommand.SeriesDetailInput seriesDetail,
                                 List<Long> genreIds, List<Long> countryIds) {
        return Content.builder()
                .id(id)
                .originalTitle(originalTitle)
                .contentType(contentType)
                .posterUrl(posterUrl)
                .status(status)
                .ageRating(ageRating)
                .externalId(externalId)
                .source(source)
                .translations(toTranslations(translations))
                .movieDetail(toMovieDetail(movieDetail, contentType))
                .seriesDetail(toSeriesDetail(seriesDetail, contentType))
                .genreIds(toIdSet(genreIds))
                .countryIds(toIdSet(countryIds))
                .build();
    }

    private Set<ContentTranslation> toTranslations(List<CreateMovieCommand.ContentTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> ContentTranslation.builder()
                        .locale(i.locale())
                        .title(i.title())
                        .description(i.description())
                        .plotSummary(i.plotSummary())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private MovieDetail toMovieDetail(CreateMovieCommand.MovieDetailInput input, ContentType contentType) {
        if (input == null || contentType != ContentType.MOVIE) return null;
        return MovieDetail.builder()
                .budget(input.budget())
                .boxOffice(input.boxOffice())
                .duration(input.duration())
                .releaseDate(input.releaseDate())
                .build();
    }

    private SeriesDetail toSeriesDetail(CreateMovieCommand.SeriesDetailInput input, ContentType contentType) {
        if (input == null || contentType != ContentType.SERIES) return null;
        return SeriesDetail.builder()
                .firstAirDate(input.firstAirDate())
                .totalSeasons(input.totalSeasons())
                .totalEpisodes(input.totalEpisodes())
                .averageEpisodeDuration(input.averageEpisodeDuration())
                .endDate(input.endDate())
                .seriesStatus(input.seriesStatus())
                .seriesType(input.seriesType())
                .build();
    }

    private Set<Long> toIdSet(List<Long> ids) {
        if (ids == null) return new LinkedHashSet<>();
        return new LinkedHashSet<>(ids);
    }

    private void validateReferences(List<Long> genreIds, List<Long> countryIds) {
        if (genreIds != null && !genreIds.isEmpty() && !genreLookupPort.allGenresExist(genreIds)) {
            throw new IllegalArgumentException("One or more genreIds do not exist");
        }
        if (countryIds != null && !countryIds.isEmpty() && !countryLookupPort.allCountriesExist(countryIds)) {
            throw new IllegalArgumentException("One or more countryIds do not exist");
        }
    }
}