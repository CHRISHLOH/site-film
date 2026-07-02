package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.franchise.Franchise;

public interface SaveFranchisePort {

    Franchise save(Franchise franchise);
}