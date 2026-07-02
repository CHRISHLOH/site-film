package org.sitefilm.contentservice.domain.port.out;

import java.util.Collection;

public interface CountryLookupPort {

    boolean allCountriesExist(Collection<Long> ids);
}