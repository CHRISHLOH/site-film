package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SeasonPersistenceHelper {

    private final SeriesDetailsRepositoryPort repository;

    public SeasonPersistenceHelper(SeriesDetailsRepositoryPort repository) {
        this.repository = repository;
    }

    public Map<Short, Long> saveSeasons(List<Season> validSeasons, Long contentId) {
        repository.insertSeasons(validSeasons, contentId);
        return repository.findSeasonIds(contentId);
    }
}