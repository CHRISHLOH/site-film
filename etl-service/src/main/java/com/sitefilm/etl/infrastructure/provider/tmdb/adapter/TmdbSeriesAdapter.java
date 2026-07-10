package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.port.api.ContentProviderPort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TmdbSeriesAdapter implements ContentProviderPort {
    @Override
    public ProviderContent fetchDetails(Long externalId) {
        return null;
    }

    @Override
    public LoadContentType loadContentType() {
        return null;
    }

    @Override
    public List<Long> fetchPopularIds(int page) {
        return List.of();
    }

    @Override
    public Short countPage() {
        return 0;
    }
}