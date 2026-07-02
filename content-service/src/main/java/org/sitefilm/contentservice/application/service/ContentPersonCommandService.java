package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.relation.AssignContentPersonCommand;
import org.sitefilm.contentservice.application.dto.relation.UpdateContentPersonCommand;
import org.sitefilm.contentservice.domain.port.out.DeleteContentPersonPort;
import org.sitefilm.contentservice.domain.port.out.LoadContentPersonPort;
import org.sitefilm.contentservice.domain.port.out.SaveContentPersonPort;
import org.sitefilm.contentservice.domain.relation.ContentPerson;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContentPersonCommandService {

    private final LoadContentPersonPort loadContentPersonPort;
    private final SaveContentPersonPort saveContentPersonPort;
    private final DeleteContentPersonPort deleteContentPersonPort;

    public ContentPerson assign(AssignContentPersonCommand cmd) {
        ContentPerson contentPerson = ContentPerson.builder()
                .contentId(cmd.contentId())
                .personId(cmd.personId())
                .careerId(cmd.careerId())
                .characterName(cmd.characterName())
                .displayOrderInContent(cmd.displayOrderInContent())
                .build();
        return saveContentPersonPort.save(contentPerson);
    }

    public ContentPerson update(Long contentId, Long personId, Long careerId,
                                UpdateContentPersonCommand cmd) {
        ContentPerson existing = loadContentPersonPort.findById(contentId, personId, careerId)
                .orElseThrow(() -> new EntityNotFoundException("ContentPerson", contentId));
        existing.setCharacterName(cmd.characterName());
        existing.setDisplayOrderInContent(cmd.displayOrderInContent());
        return saveContentPersonPort.save(existing);
    }

    public void remove(Long contentId, Long personId, Long careerId) {
        deleteContentPersonPort.deleteById(contentId, personId, careerId);
    }

    public void removeAllByContent(Long contentId) {
        deleteContentPersonPort.deleteAllByContentId(contentId);
    }

    public List<ContentPerson> getByContent(Long contentId) {
        return loadContentPersonPort.findByContentId(contentId);
    }

    public List<ContentPerson> getByContentAndCareer(Long contentId, Long careerId) {
        return loadContentPersonPort.findByContentIdAndCareerId(contentId, careerId);
    }
}