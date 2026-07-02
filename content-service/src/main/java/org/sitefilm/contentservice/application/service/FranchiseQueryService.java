package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.domain.port.out.LoadFranchisePort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FranchiseQueryService {

    private final LoadFranchisePort loadFranchisePort;

    public Franchise getById(Long id) {
        return loadFranchisePort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Franchise", id));
    }

    public List<Franchise> getAll() {
        return loadFranchisePort.findAll();
    }

    public List<Franchise> getChildren(Long parentFranchiseId) {
        return loadFranchisePort.findByParentFranchiseId(parentFranchiseId);
    }
}