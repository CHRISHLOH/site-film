package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.award.AwardNomination;

public interface SaveAwardNominationPort {

    AwardNomination saveNomination(AwardNomination nomination);
}