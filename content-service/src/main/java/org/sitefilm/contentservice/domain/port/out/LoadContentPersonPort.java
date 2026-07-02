package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.relation.ContentPerson;

import java.util.List;
import java.util.Optional;

public interface LoadContentPersonPort {

    Optional<ContentPerson> findById(Long contentId, Long personId, Long careerId);

    List<ContentPerson> findByContentId(Long contentId);

    List<ContentPerson> findByPersonId(Long personId);

    List<ContentPerson> findByContentIdAndCareerId(Long contentId, Long careerId);
}