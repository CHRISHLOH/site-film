package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.CollectionCommandService;
import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.presentation.dto.request.CollectionRequest;
import org.sitefilm.contentservice.presentation.dto.response.CollectionResponse;
import org.sitefilm.contentservice.presentation.mapper.CollectionRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.CollectionResponseMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/collections")
@RequiredArgsConstructor
@Validated
public class CollectionCommandController {

    private final CollectionCommandService collectionCommandService;
    private final CollectionRequestMapper requestMapper;
    private final CollectionResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<CollectionResponse> create(@Valid @RequestBody CollectionRequest request) {
        Collection created = collectionCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public CollectionResponse update(@PathVariable Long id,
                                      @Valid @RequestBody CollectionRequest request) {
        Collection updated = collectionCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        collectionCommandService.delete(id);
    }
}