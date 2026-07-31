package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.enums.ContentType;

import java.util.Map;

public interface ContentDetailsPersistenceService {
    ContentType supports();
    Map<Long, Long> saveDetails(Details details, Long contentId, Long externalId, short contentStatusId);
}