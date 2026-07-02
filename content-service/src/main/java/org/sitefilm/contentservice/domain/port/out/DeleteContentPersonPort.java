package org.sitefilm.contentservice.domain.port.out;

public interface DeleteContentPersonPort {

    void deleteById(Long contentId, Long personId, Long careerId);

    void deleteAllByContentId(Long contentId);
}