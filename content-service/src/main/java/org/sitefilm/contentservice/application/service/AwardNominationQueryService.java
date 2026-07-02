package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.domain.port.out.LoadAwardNominationPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AwardNominationQueryService {

    private final LoadAwardNominationPort loadAwardNominationPort;

    public AwardNomination getById(Long id) {
        return loadAwardNominationPort.findNominationById(id)
                .orElseThrow(() -> new EntityNotFoundException("AwardNomination", id));
    }

    public List<AwardNomination> getByContentId(Long contentId) {
        return loadAwardNominationPort.findNominationsByContentId(contentId);
    }

    public List<AwardNomination> getByCategoryId(Long categoryId) {
        return loadAwardNominationPort.findNominationsByCategoryId(categoryId);
    }
}