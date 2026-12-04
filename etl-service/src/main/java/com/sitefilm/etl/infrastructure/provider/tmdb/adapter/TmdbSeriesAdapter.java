package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbSeriesMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.ContentIdDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CountPageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.TmdbSeriesPageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbSeriesValidator;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Slf4j
@Component
public class TmdbSeriesAdapter implements ContentProviderPort {
    private static final LoadContentType LOAD_CONTENT_TYPE = LoadContentType.TMDB_SERIES;
    private final RateLimitedTmdbClient coreTmdbClient;
    private final TmdbSeriesMapper seriesMapper;
    private final TmdbSeriesValidator validator;
    private final ExecutorService executorService;
    private final FailedRecordRecorder recorder;

    public TmdbSeriesAdapter(RateLimitedTmdbClient coreTmdbClient,
                              TmdbSeriesMapper seriesMapper,
                              TmdbSeriesValidator validator,
                              ExecutorService executorService,
                              FailedRecordRecorder recorder) {
        this.coreTmdbClient = coreTmdbClient;
        this.seriesMapper = seriesMapper;
        this.validator = validator;
        this.executorService = executorService;
        this.recorder = recorder;
    }

    @Override
    public ProviderContent fetchDetails(Long externalId) {
        try {
            SeriesDetailsResponse series = coreTmdbClient.loadSeriesDetails(externalId);
            if (series == null) {
                throw new ContentValidationException("series details response is null");
            }
            List<SeasonDetailsResponse> seasons = loadSeasons(externalId, series);
            Map<Long, EpisodeDetailsResponse> episodeDetails = loadEpisodeDetails(externalId, seasons);
            ValidatedSeries validated = validator.validateAndGet(series, seasons, episodeDetails);
            RawContentData raw = seriesMapper.fetchDetails(validated);
            return raw.toProviderContent();
        } catch (RuntimeException e) {
            log.warn("Не удалось загрузить детали сериала id={}: {}", externalId, e.getMessage());
            String payload = "{\"reason\":\"Series details load failed\"}";
            saveRequestFailure(FailedRecord.forRequest(EntityType.CONTENT, externalId, e, payload));
            throw e;
        }
    }

    private List<SeasonDetailsResponse> loadSeasons(Long externalId, SeriesDetailsResponse series) {
        if (series == null || series.getSeasons() == null || series.getSeasons().isEmpty()) {
            return Collections.emptyList();
        }
        List<CompletableFuture<SeasonDetailsResponse>> futures = series.getSeasons().stream()
                .filter(season -> season.getSeasonNumber() != null)
                .map(season -> CompletableFuture.supplyAsync(() -> {
                    try {
                        SeasonDetailsResponse response = coreTmdbClient.loadSeasonDetails(externalId, season.getSeasonNumber());
                        if (response == null) {
                            throw new IllegalStateException("TMDB returned an empty season response");
                        }
                        return response;
                    } catch (RuntimeException e) {
                        log.warn("Не удалось загрузить сезон {} сериала id={}: {}", season.getSeasonNumber(), externalId, e.getMessage());
                        String payload = "{\"seriesExternalId\":" + externalId + ",\"seasonNumber\":" + season.getSeasonNumber() + "}";
                        saveRequestFailure(FailedRecord.forRequest(EntityType.CONTENT_DETAILS, externalId, e, payload));
                        return null;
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
                        String payload = "{\"seriesExternalId\":" + externalId + ",\"seasonNumber\":" + seasonNumber
                                + ",\"episodeNumber\":" + episodeNumber + ",\"episodeExternalId\":" + episode.getExternalId() + "}";
                        Long recordId = episode.getExternalId() != null ? episode.getExternalId() : externalId;
                        saveRequestFailure(FailedRecord.forRequest(EntityType.CONTENT_DETAILS, recordId, e, payload));
                        return null;
                    }
                }, executorService));
            }
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return result;
    }

    private void saveRequestFailure(FailedRecord failedRecord) {
        recorder.record(() -> failedRecord);
    }

    @Override
    public LoadContentType loadContentType() {
        return LOAD_CONTENT_TYPE;
    }

    @Override
    public List<Long> fetchTopRatedIds(int page) {
        TmdbSeriesPageResponse response = coreTmdbClient.loadTopRatedSeriesPage(page);
        if (response == null || response.getResults() == null) {
            return List.of();
        }
        return response.getResults().stream()
                .map(ContentIdDto::id)
                .toList();
    }

    @Override
    public Short countPage() {
        CountPageResponse response = coreTmdbClient.loadTopRatedSeriesCountPage();
        if (response == null || response.total_pages() == null) {
            return 0;
        }
        return response.total_pages();
    }
}
