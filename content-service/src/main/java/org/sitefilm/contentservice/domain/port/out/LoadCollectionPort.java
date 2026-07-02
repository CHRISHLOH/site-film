package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.collection.Collection;

import java.util.List;
import java.util.Optional;

public interface LoadCollectionPort {

    Optional<Collection> findById(Long id);

    List<Collection> findAll();
}