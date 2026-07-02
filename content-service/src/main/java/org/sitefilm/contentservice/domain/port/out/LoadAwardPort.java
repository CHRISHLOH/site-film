package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.award.Award;

import java.util.List;
import java.util.Optional;

public interface LoadAwardPort {

    Optional<Award> findAwardById(Long id);

    List<Award> findAllAwards();
}