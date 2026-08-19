package com.sitefilm.etl.domain.model.ref;

public record ContentPerson(
    Long contentId,
    Long personId,
    Short jobId,
    String characterName,
    Short displayOrder,
    Long characterId
) {
    public ContentPerson(Long contentId, Long personId, Short jobId, String characterName, Short displayOrder) {
        this(contentId, personId, jobId, characterName, displayOrder, null);
    }
}
