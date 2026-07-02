package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.award.Award;

public interface SaveAwardPort {

    Award saveAward(Award award);
}