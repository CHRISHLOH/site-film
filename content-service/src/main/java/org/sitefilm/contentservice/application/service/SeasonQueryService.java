package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.port.out.LoadSeasonPort;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeasonQueryService {

    private final LoadSeasonPort loadSeasonPort;

    public Season getSeasonById(Long id) {
        return loadSeasonPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Season", id));
    }

    public List<Season> getSeasonsByContent(Long contentId) {
        return loadSeasonPort.findByContentId(contentId);
    }
}