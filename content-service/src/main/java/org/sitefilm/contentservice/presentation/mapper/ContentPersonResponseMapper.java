package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.relation.ContentPerson;
import org.sitefilm.contentservice.presentation.dto.response.ContentPersonResponse;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContentPersonResponseMapper {

    public ContentPersonResponse toResponse(ContentPerson cp) {
        return new ContentPersonResponse(
                cp.getContentId(),
                cp.getPersonId(),
                cp.getCareerId(),
                cp.getCharacterName(),
                cp.getDisplayOrderInContent(),
                cp.getCreatedAt(),
                cp.getUpdatedAt()
        );
    }

    public List<ContentPersonResponse> toResponseList(List<ContentPerson> persons) {
        if (persons == null) return List.of();
        return persons.stream().map(this::toResponse).collect(Collectors.toList());
    }
}