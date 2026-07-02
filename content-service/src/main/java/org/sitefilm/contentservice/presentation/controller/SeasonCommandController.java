package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.SeasonCommandService;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.presentation.dto.request.SeasonRequest;
import org.sitefilm.contentservice.presentation.dto.response.SeasonResponse;
import org.sitefilm.contentservice.presentation.mapper.SeasonRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.SeasonResponseMapper;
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
@RequestMapping("/api/v1/seasons")
@RequiredArgsConstructor
@Validated
public class SeasonCommandController {

    private final SeasonCommandService seasonCommandService;
    private final SeasonRequestMapper requestMapper;
    private final SeasonResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<SeasonResponse> create(@Valid @RequestBody SeasonRequest request) {
        Season created = seasonCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public SeasonResponse update(@PathVariable Long id,
                                 @Valid @RequestBody SeasonRequest request) {
        Season updated = seasonCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        seasonCommandService.delete(id);
    }
}