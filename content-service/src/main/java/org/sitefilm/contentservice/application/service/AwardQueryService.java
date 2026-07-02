package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.domain.port.out.LoadAwardPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AwardQueryService {

    private final LoadAwardPort loadAwardPort;

    public Award getById(Long id) {
        return loadAwardPort.findAwardById(id)
                .orElseThrow(() -> new EntityNotFoundException("Award", id));
    }

    public List<Award> getAll() {
        return loadAwardPort.findAllAwards();
    }
}