package com.sitefilm.etl.domain.port.api;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.provider.ProviderContent;

import java.util.List;

public interface ContentProviderPort {
    ProviderContent fetchDetails(Long externalId);
    LoadContentType loadContentType();
    List<Long> fetchTopRatedIds(int page);
    Short countPage();
}