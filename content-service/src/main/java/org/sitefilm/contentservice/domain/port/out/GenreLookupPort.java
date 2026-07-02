package org.sitefilm.contentservice.domain.port.out;

import java.util.Collection;

public interface GenreLookupPort {

    boolean allGenresExist(Collection<Long> ids);
}