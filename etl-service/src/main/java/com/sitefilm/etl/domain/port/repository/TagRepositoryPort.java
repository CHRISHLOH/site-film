package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.tag.Tag;
import com.sitefilm.etl.domain.model.tag.TagIds;

import java.util.List;

public interface TagRepositoryPort {
    void saveTags(List<Tag> tags);
    void saveOneTag(Tag tag);
    List<TagIds> getTagsWithIds(List<Long> externalIds);
}
