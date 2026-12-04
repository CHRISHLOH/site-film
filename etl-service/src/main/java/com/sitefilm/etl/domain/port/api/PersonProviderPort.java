package com.sitefilm.etl.domain.port.api;

import com.sitefilm.etl.domain.model.provider.ProviderPerson;

import java.util.Collection;
import java.util.List;

public interface PersonProviderPort {
    List<ProviderPerson> fetchPersons(Collection<Long> idsToFetch);
}
