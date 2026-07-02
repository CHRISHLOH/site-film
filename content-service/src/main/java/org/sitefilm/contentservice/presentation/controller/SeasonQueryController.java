package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.SeasonQueryService;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.presentation.dto.response.SeasonResponse;
import org.sitefilm.contentservice.presentation.mapper.SeasonResponseMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seasons")
@RequiredArgsConstructor
public class SeasonQueryController {

    private final SeasonQueryService seasonQueryService;
    private final SeasonResponseMapper responseMapper;

    @GetMapping("/{id}")
    public SeasonResponse getSeasonById(@PathVariable Long id) {
        Season season = seasonQueryService.getSeasonById(id);
        return responseMapper.toResponse(season);
    }

    @GetMapping("/by-content/{contentId}")
    public List<SeasonResponse> getSeasonsByContent(@PathVariable Long contentId) {
        List<Season> seasons = seasonQueryService.getSeasonsByContent(contentId);
        return seasons.stream().map(responseMapper::toResponse).toList();
    }
}