package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.award.AwardNomination;

import java.util.List;
import java.util.Optional;

public interface LoadAwardNominationPort {

    Optional<AwardNomination> findNominationById(Long id);

    List<AwardNomination> findNominationsByContentId(Long contentId);

    List<AwardNomination> findNominationsByCategoryId(Long categoryId);
}