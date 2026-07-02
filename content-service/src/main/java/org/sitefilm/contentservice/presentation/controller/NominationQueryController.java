package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.AwardNominationQueryService;
import org.sitefilm.contentservice.presentation.dto.response.NominationResponse;
import org.sitefilm.contentservice.presentation.mapper.NominationResponseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/nominations")
@RequiredArgsConstructor
public class NominationQueryController {

    private final AwardNominationQueryService nominationQueryService;
    private final NominationResponseMapper responseMapper;

    @GetMapping("/{id}")
    public NominationResponse getById(@PathVariable Long id) {
        return responseMapper.toResponse(nominationQueryService.getById(id));
    }

    @GetMapping("/by-content/{contentId}")
    public List<NominationResponse> getByContentId(@PathVariable Long contentId) {
        return nominationQueryService.getByContentId(contentId).stream()
                .map(responseMapper::toResponse).toList();
    }

    @GetMapping("/by-category/{categoryId}")
    public List<NominationResponse> getByCategoryId(@PathVariable Long categoryId) {
        return nominationQueryService.getByCategoryId(categoryId).stream()
                .map(responseMapper::toResponse).toList();
    }
}