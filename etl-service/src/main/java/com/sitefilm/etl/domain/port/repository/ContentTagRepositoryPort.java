package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.ContentTag;

import java.util.List;

public interface ContentTagRepositoryPort {

    void saveTags(List<ContentTag> tags, Long contentId);
}
