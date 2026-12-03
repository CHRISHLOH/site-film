package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.port.repository.AnimeDetailsRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimeDetailsFallbackService {

    private final AnimeDetailsRepositoryPort repository;

    public AnimeDetailsFallbackService(AnimeDetailsRepositoryPort repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void persistAnimeDetails(AnimeDetails details, Long contentId) {
        repository.saveDetails(details, contentId);
    }
}
