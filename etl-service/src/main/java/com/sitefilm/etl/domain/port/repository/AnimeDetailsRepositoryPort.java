package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.content.AnimeDetails;

public interface AnimeDetailsRepositoryPort {

    void saveAnimeDetails(AnimeDetails details, Long contentId);
}
