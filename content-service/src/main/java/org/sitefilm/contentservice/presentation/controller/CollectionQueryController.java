package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.CollectionQueryService;
import org.sitefilm.contentservice.presentation.dto.response.CollectionResponse;
import org.sitefilm.contentservice.presentation.mapper.CollectionResponseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/collections")
@RequiredArgsConstructor
public class CollectionQueryController {

    private final CollectionQueryService collectionQueryService;
    private final CollectionResponseMapper responseMapper;

    @GetMapping("/{id}")
    public CollectionResponse getById(@PathVariable Long id) {
        return responseMapper.toResponse(collectionQueryService.getById(id));
    }

    @GetMapping
    public List<CollectionResponse> getAll() {
        return collectionQueryService.getAll().stream().map(responseMapper::toResponse).toList();
    }
}