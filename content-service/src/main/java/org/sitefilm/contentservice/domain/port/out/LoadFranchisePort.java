package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.franchise.Franchise;

import java.util.List;
import java.util.Optional;

public interface LoadFranchisePort {

    Optional<Franchise> findById(Long id);

    List<Franchise> findAll();

    List<Franchise> findByParentFranchiseId(Long parentFranchiseId);
}