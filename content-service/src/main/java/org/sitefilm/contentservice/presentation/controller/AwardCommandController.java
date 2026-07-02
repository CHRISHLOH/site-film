package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.AwardCommandService;
import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.presentation.dto.request.AwardRequest;
import org.sitefilm.contentservice.presentation.dto.response.AwardResponse;
import org.sitefilm.contentservice.presentation.mapper.AwardRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.AwardResponseMapper;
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
@RequestMapping("/api/v1/awards")
@RequiredArgsConstructor
@Validated
public class AwardCommandController {

    private final AwardCommandService awardCommandService;
    private final AwardRequestMapper requestMapper;
    private final AwardResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<AwardResponse> create(@Valid @RequestBody AwardRequest request) {
        Award created = awardCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public AwardResponse update(@PathVariable Long id,
                                 @Valid @RequestBody AwardRequest request) {
        Award updated = awardCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        awardCommandService.delete(id);
    }
}