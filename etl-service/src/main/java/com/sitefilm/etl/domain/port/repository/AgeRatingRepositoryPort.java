package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.Source;

public interface AgeRatingRepositoryPort {
    Short resolveId(Source source, String externalKey);
}
