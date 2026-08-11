package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.ContentIdDto;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;

import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbMovieMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CountPageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.MovieDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.TmdbMoviePageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbMovieValidator;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedMovie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TmdbMovieAdapter implements ContentProviderPort {
    private static final LoadContentType LOAD_CONTENT_TYPE = LoadContentType.TMDB_MOVIE;
    private final RateLimitedTmdbClient coreTmdbClient;
    private final TmdbMovieMapper movieMapper;
    private final TmdbMovieValidator validator;
    private final FailedRecordFactory failedRecordFactory;
    private final FailedRecordsRepository failedRecordsRepository;

    public TmdbMovieAdapter(RateLimitedTmdbClient coreTmdbClient, TmdbMovieMapper movieMapper, TmdbMovieValidator validator,
                            FailedRecordFactory failedRecordFactory, FailedRecordsRepository failedRecordsRepository) {
        this.coreTmdbClient = coreTmdbClient;
        this.movieMapper = movieMapper;
        this.validator = validator;
        this.failedRecordFactory = failedRecordFactory;
        this.failedRecordsRepository = failedRecordsRepository;
    }

    @Override
    public ProviderContent fetchDetails(Long externalId) {
        try {
            MovieDetailsResponseDto movie = coreTmdbClient.loadMovieDetails(externalId);
            if (movie == null) {
                throw new ContentValidationException("movie details response is null");
            }
            ValidatedMovie validatedMovie = validator.validateResponseAndGet(movie);
            RawContentData raw = movieMapper.fetchDetails(validatedMovie);
            return raw.toProviderContent();
        } catch (ContentValidationException e) {
            log.warn("Валидация деталей фильма id={} не пройдена: {}", externalId, e.getMessage());
            saveRequestFailure(failedRecordFactory.getLoadMovieDetailsFailedRecord(externalId, e));
            throw e;
        }
    }

    private void saveRequestFailure(FailedRecord failedRecord) {
        try {
            failedRecordsRepository.saveFailedRecord(failedRecord);
        } catch (RuntimeException e) {
            log.error("Не удалось сохранить запись об ошибке запроса TMDB", e);
        }
    }

    @Override
    public LoadContentType loadContentType() {
        return LOAD_CONTENT_TYPE;
    }

    @Override
    public List<Long> fetchTopRatedIds(int page) {
        TmdbMoviePageResponse response = coreTmdbClient.loadMovieIds(page);
        if (response == null || response.getResults() == null) {
            return List.of();
        }
        return response.getResults().stream()
                .map(ContentIdDto::id)
                .toList();
    }

    @Override
    public Short countPage() {
        CountPageResponse response = coreTmdbClient.loadTopRatedMovieCountPage();
        if (response == null || response.total_pages() == null) {
            return 0;
        }
        return response.total_pages();
    }
}