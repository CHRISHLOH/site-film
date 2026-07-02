package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.AwardQueryService;
import org.sitefilm.contentservice.presentation.dto.response.AwardResponse;
import org.sitefilm.contentservice.presentation.mapper.AwardResponseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/awards")
@RequiredArgsConstructor
public class AwardQueryController {

    private final AwardQueryService awardQueryService;
    private final AwardResponseMapper responseMapper;

    @GetMapping("/{id}")
    public AwardResponse getById(@PathVariable Long id) {
        return responseMapper.toResponse(awardQueryService.getById(id));
    }

    @GetMapping
    public List<AwardResponse> getAll() {
        return awardQueryService.getAll().stream().map(responseMapper::toResponse).toList();
    }
}