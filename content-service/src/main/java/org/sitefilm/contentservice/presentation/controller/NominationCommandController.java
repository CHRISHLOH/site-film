package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.AwardNominationCommandService;
import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.presentation.dto.request.NominationRequest;
import org.sitefilm.contentservice.presentation.dto.response.NominationResponse;
import org.sitefilm.contentservice.presentation.mapper.NominationRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.NominationResponseMapper;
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
@RequestMapping("/api/v1/nominations")
@RequiredArgsConstructor
@Validated
public class NominationCommandController {

    private final AwardNominationCommandService nominationCommandService;
    private final NominationRequestMapper requestMapper;
    private final NominationResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<NominationResponse> create(@Valid @RequestBody NominationRequest request) {
        AwardNomination created = nominationCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public NominationResponse update(@PathVariable Long id,
                                     @Valid @RequestBody NominationRequest request) {
        AwardNomination updated = nominationCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        nominationCommandService.delete(id);
    }
}