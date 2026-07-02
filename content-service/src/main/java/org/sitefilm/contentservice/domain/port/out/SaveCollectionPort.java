package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.collection.Collection;

public interface SaveCollectionPort {

    Collection save(Collection collection);
}