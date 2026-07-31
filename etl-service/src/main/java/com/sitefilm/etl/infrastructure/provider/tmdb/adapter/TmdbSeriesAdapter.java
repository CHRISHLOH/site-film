package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbSeriesMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SetiesIdDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbSeriesValidator;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class TmdbSeriesAdapter implements ContentProviderPort {
    private static final LoadContentType LOAD_CONTENT_TYPE = LoadContentType.TMDB_SERIES;
    private final RateLimitedTmdbClient coreTmdbClient;
    private final TmdbSeriesMapper seriesMapper;
    private final TmdbSeriesValidator validator;

    public TmdbSeriesAdapter(RateLimitedTmdbClient coreTmdbClient,
                              TmdbSeriesMapper seriesMapper,
                              TmdbSeriesValidator validator) {
        this.coreTmdbClient = coreTmdbClient;
        this.seriesMapper = seriesMapper;
        this.validator = validator;
    }

    @Override
    public ProviderContent fetchDetails(Long externalId) {
        SeriesDetailsResponse series = coreTmdbClient.loadSeriesDetails(externalId);
        List<SeasonDetailsResponse> seasons = loadSeasons(externalId, series);
        ValidatedSeries validated = validator.validateAndGet(series, seasons);
        RawContentData raw = seriesMapper.fetchDetails(validated);
        return toProviderContent(raw);
    }

    private List<SeasonDetailsResponse> loadSeasons(Long externalId, SeriesDetailsResponse series) {
        if (series == null || series.getSeasons() == null || series.getSeasons().isEmpty()) {
            return Collections.emptyList();
        }
        return series.getSeasons().stream()
                .filter(season -> season.getSeasonNumber() != null)
                .map(season -> coreTmdbClient.loadSeasonDetails(externalId, season.getSeasonNumber()))
                .toList();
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