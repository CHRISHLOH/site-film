package com.sitefilm.etl.domain.port.api;

import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderPerson;

import java.util.List;
import java.util.Set;

public interface PersonProviderPort {
    List<ProviderPerson> fetchPersons(ProviderCredits credits, Set<Long> existPersonIds);
}