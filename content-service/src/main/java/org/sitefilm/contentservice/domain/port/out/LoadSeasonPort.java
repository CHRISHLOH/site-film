package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.season.Season;

import java.util.List;
import java.util.Optional;

public interface LoadSeasonPort {

    Optional<Season> findById(Long id);

    List<Season> findByContentId(Long contentId);
}