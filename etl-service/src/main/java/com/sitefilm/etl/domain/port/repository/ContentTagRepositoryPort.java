package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.ContentTag;

import java.util.List;

public interface ContentTagRepositoryPort {
    void saveContentTags(List<ContentTag> contentTags);
    void saveOneContentTag(ContentTag contentTag);
}
