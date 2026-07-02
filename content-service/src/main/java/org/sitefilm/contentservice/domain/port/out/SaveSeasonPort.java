package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.season.Season;

public interface SaveSeasonPort {

    Season save(Season season);
}