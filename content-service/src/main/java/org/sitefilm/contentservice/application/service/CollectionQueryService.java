package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.domain.port.out.LoadCollectionPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CollectionQueryService {

    private final LoadCollectionPort loadCollectionPort;

    public Collection getById(Long id) {
        return loadCollectionPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Collection", id));
    }

    public List<Collection> getAll() {
        return loadCollectionPort.findAll();
    }
}