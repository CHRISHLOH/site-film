package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.FranchiseQueryService;
import org.sitefilm.contentservice.presentation.dto.response.FranchiseResponse;
import org.sitefilm.contentservice.presentation.mapper.FranchiseResponseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
public class FranchiseQueryController {

    private final FranchiseQueryService franchiseQueryService;
    private final FranchiseResponseMapper responseMapper;

    @GetMapping("/{id}")
    public FranchiseResponse getById(@PathVariable Long id) {
        return responseMapper.toResponse(franchiseQueryService.getById(id));
    }

    @GetMapping
    public List<FranchiseResponse> getAll() {
        return franchiseQueryService.getAll().stream().map(responseMapper::toResponse).toList();
    }

    @GetMapping("/{parentFranchiseId}/children")
    public List<FranchiseResponse> getChildren(@PathVariable Long parentFranchiseId) {
        return franchiseQueryService.getChildren(parentFranchiseId).stream()
                .map(responseMapper::toResponse).toList();
    }
}