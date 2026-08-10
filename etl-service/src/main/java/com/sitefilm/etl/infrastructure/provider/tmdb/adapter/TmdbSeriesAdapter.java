package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbSeriesMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SetiesIdDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbSeriesValidator;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;

@Slf4j
@Component
public class TmdbSeriesAdapter implements ContentProviderPort {
    private static final LoadContentType LOAD_CONTENT_TYPE = LoadContentType.TMDB_SERIES;
    private final RateLimitedTmdbClient coreTmdbClient;
    private final TmdbSeriesMapper seriesMapper;
    private final TmdbSeriesValidator validator;
    private final ExecutorService executorService;
    private final FailedRecordFactory failedRecordFactory;
    private final FailedRecordsRepository failedRecordsRepository;
    private final Semaphore semaphore = new Semaphore(20);

    public TmdbSeriesAdapter(RateLimitedTmdbClient coreTmdbClient,
                              TmdbSeriesMapper seriesMapper,
                              TmdbSeriesValidator validator,
                              ExecutorService executorService,
                              FailedRecordFactory failedRecordFactory,
                              FailedRecordsRepository failedRecordsRepository) {
        this.coreTmdbClient = coreTmdbClient;
        this.seriesMapper = seriesMapper;
        this.validator = validator;
        this.executorService = executorService;
        this.failedRecordFactory = failedRecordFactory;
        this.failedRecordsRepository = failedRecordsRepository;
    }

    @Override
    public ProviderContent fetchDetails(Long externalId) {
        SeriesDetailsResponse series = coreTmdbClient.loadSeriesDetails(externalId);
        if (series == null) {
            throw new ContentValidationException("series details response is null");
        }
        List<SeasonDetailsResponse> seasons = loadSeasons(externalId, series);
        Map<Long, EpisodeDetailsResponse> episodeDetails = loadEpisodeDetails(externalId, seasons);
        ValidatedSeries validated = validator.validateAndGet(series, seasons, episodeDetails);
        RawContentData raw = seriesMapper.fetchDetails(validated);
        return toProviderContent(raw);
    }

    private List<SeasonDetailsResponse> loadSeasons(Long externalId, SeriesDetailsResponse series) {
        if (series == null || series.getSeasons() == null || series.getSeasons().isEmpty()) {
            return Collections.emptyList();
        }
        List<CompletableFuture<SeasonDetailsResponse>> futures = series.getSeasons().stream()
                .filter(season -> season.getSeasonNumber() != null)
                .map(season -> CompletableFuture.supplyAsync(() -> {
                    try {
                        semaphore.acquire();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }
                    try {
                        SeasonDetailsResponse response = coreTmdbClient.loadSeasonDetails(externalId, season.getSeasonNumber());
                        if (response == null) {
                            throw new IllegalStateException("TMDB returned an empty season response");
                        }
                        return response;
                    } catch (RuntimeException e) {
                        log.warn("Не удалось загрузить сезон {} сериала id={}: {}", season.getSeasonNumber(), externalId, e.getMessage());
                        saveRequestFailure(failedRecordFactory.getLoadSeasonFailedRecord(externalId, season.getSeasonNumber(), e));
                        return null;
                    } finally {
                        semaphore.release();
                    }
                }, executorService))
                .toList();
        return futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .toList();
    }

    private Map<Long, EpisodeDetailsResponse> loadEpisodeDetails(Long externalId, List<SeasonDetailsResponse> seasons) {
        if (seasons == null || seasons.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, EpisodeDetailsResponse> result = new ConcurrentHashMap<>();
        List<CompletableFuture<EpisodeDetailsResponse>> futures = new ArrayList<>();
        for (SeasonDetailsResponse season : seasons) {
            if (season == null || season.getSeasonNumber() == null || season.getEpisodes() == null) {
                continue;
            }
            for (EpisodeDto episode : season.getEpisodes()) {
                if (episode.getExternalId() == null || episode.getEpisodeNumber() == null) {
                    continue;
                }
                final Integer seasonNumber = season.getSeasonNumber();
                final Integer episodeNumber = episode.getEpisodeNumber();
                futures.add(CompletableFuture.supplyAsync(() -> {
                    try {
                        semaphore.acquire();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(e);
                    }
                    try {
                        EpisodeDetailsResponse ep = coreTmdbClient.loadEpisodeDetails(externalId, seasonNumber, episodeNumber);
                        if (ep == null) {
                            throw new IllegalStateException("TMDB returned an empty episode response");
                        }
                        if (ep.getExternalId() == null) {
                            throw new IllegalStateException("TMDB returned an episode without external id");
                        }
                        result.put(ep.getExternalId(), ep);
                        return ep;
                    } catch (RuntimeException e) {
                        log.warn("Не удалось загрузить эпизод S{}E{} сериала id={}: {}", seasonNumber, episodeNumber, externalId, e.getMessage());
                        saveRequestFailure(failedRecordFactory.getLoadEpisodeFailedRecord(
                                externalId, episode.getExternalId(), seasonNumber, episodeNumber, e));
                        return null;
                    } finally {
                        semaphore.release();
                    }
                }, executorService));
            }
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return result;
    }

    private void saveRequestFailure(FailedRecord failedRecord) {
        try {
            failedRecordsRepository.saveFailedRecord(failedRecord);
        } catch (RuntimeException e) {
            log.error("Не удалось сохранить запись об ошибке запроса TMDB", e);
        }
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
                raw.originalTitle(),
                raw.contentType(),
                raw.status(),
                raw.externalId(),
                raw.source(),
                raw.ageRating(),
                raw.posterUrl(),
                raw.translations(),
                raw.details(),
                raw.genreExternalIds(),
                raw.countryIsoCodes(),
                raw.languageIsoCodes(),
                credits
        );
    }

    @Override
    public LoadContentType loadContentType() {
        return LOAD_CONTENT_TYPE;
    }

    @Override
    public List<Long> fetchTopRatedIds(int page) {
        return coreTmdbClient.loadTopRatedSerisPage(page)
                .getSeriesId()
                .stream()
                .map(SetiesIdDto::id)
                .toList();
    }

    @Override
    public Short countPage() {
        return coreTmdbClient.loadTopRatedSeriesCountPage().total_pages();
    }
}
