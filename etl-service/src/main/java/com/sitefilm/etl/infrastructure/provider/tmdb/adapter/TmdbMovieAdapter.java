package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieIdDto;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;

import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbMovieMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.MovieDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbMovieValidator;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedMovie;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TmdbMovieAdapter implements ContentProviderPort {
    private static final LoadContentType LOAD_CONTENT_TYPE = LoadContentType.TMDB_MOVIE;
    private final RateLimitedTmdbClient coreTmdbClient;
    private final TmdbMovieMapper movieMapper;
    private final TmdbMovieValidator validator;

    public TmdbMovieAdapter(RateLimitedTmdbClient coreTmdbClient, TmdbMovieMapper movieMapper, TmdbMovieValidator validator) {
        this.coreTmdbClient = coreTmdbClient;
        this.movieMapper = movieMapper;
        this.validator = validator;
    }

    @Override
    public ProviderContent fetchDetails(Long externalId) {
        MovieDetailsResponseDto movie = coreTmdbClient.loadMovieDetails(externalId);
        if (movie == null) {
            throw new ContentValidationException("movie details response is null");
        }
        ValidatedMovie validatedMovie = validator.validateResponseAndGet(movie);
        RawContentData raw = movieMapper.fetchDetails(validatedMovie);
        return toProviderContent(raw);
    }

    private ProviderContent toProviderContent(RawContentData raw) {
        ProviderCredits credits = new ProviderCredits(
                raw.credits().cast().stream()
                        .map(c -> new ProviderCast(c.externalId(), c.character(), c.order()))
                        .toList(),
                raw.credits().crew().stream()
                        .map(c -> new ProviderCrew(c.externalId(), c.department(), c.job()))
                        .toList()
        );
        return new ProviderContent(
                raw.originalTitle(), raw.contentType(), raw.status(),
                raw.externalId(), raw.source(), raw.ageRating(),
                raw.posterUrl(),
                raw.translations(), raw.details(),
                raw.genreExternalIds(), raw.countryIsoCodes(), raw.languageIsoCodes(),
                credits
        );
    }

    @Override
    public LoadContentType loadContentType() {
        return LOAD_CONTENT_TYPE;
    }

    @Override
    public List<Long> fetchTopRatedIds(int page) {
        return coreTmdbClient.loadMovieIds(page)
                .getMovieIds()
                .stream()
                .map(MovieIdDto::id)
                .toList();
    }

    @Override
    public Short countPage() {
        return coreTmdbClient.loadTopRatedMovieCountPage().total_pages();
    }
}