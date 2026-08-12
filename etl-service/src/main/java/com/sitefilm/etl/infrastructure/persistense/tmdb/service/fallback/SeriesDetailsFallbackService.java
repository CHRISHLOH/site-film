package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class SeriesDetailsFallbackService {

    private final SeriesDetailsRepositoryPort repository;
    private final SeasonPersistenceHelper seasonPersistenceHelper;
    private final EpisodePersistenceHelper episodePersistenceHelper;
    private final SeasonTranslationPersistenceHelper seasonTranslationHelper;
    private final EpisodeTranslationPersistenceHelper episodeTranslationHelper;

    public SeriesDetailsFallbackService(SeriesDetailsRepositoryPort repository,
                                        SeasonPersistenceHelper seasonPersistenceHelper,
                                        EpisodePersistenceHelper episodePersistenceHelper,
                                        SeasonTranslationPersistenceHelper seasonTranslationHelper,
                                        EpisodeTranslationPersistenceHelper episodeTranslationHelper) {
        this.repository = repository;
        this.seasonPersistenceHelper = seasonPersistenceHelper;
        this.episodePersistenceHelper = episodePersistenceHelper;
        this.seasonTranslationHelper = seasonTranslationHelper;
        this.episodeTranslationHelper = episodeTranslationHelper;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void persistSeriesDetails(SeriesDetails seriesDetails, Long contentId) {
        repository.saveSeriesDetails(seriesDetails, contentId);

        List<Season> seasons = seriesDetails.seasons();
        if (seasons == null || seasons.isEmpty()) {
            return;
        }
        List<Season> validSeasons = seasons.stream()
                .filter(s -> s.seasonNumber() != null)
                .toList();
        if (validSeasons.isEmpty()) {
            return;
        }

        Map<Short, Long> seasonIdsByNumber = seasonPersistenceHelper.saveSeasons(validSeasons, contentId);
        episodePersistenceHelper.saveEpisodes(validSeasons, seasonIdsByNumber, contentId);
        seasonTranslationHelper.saveTranslations(validSeasons, seasonIdsByNumber, contentId);

        Map<Long, Long> episodeDbIdsByExternalId = episodePersistenceHelper.findEpisodeIdsByExternalId(contentId);
        episodeTranslationHelper.saveTranslations(validSeasons, episodeDbIdsByExternalId, contentId);
    }
}