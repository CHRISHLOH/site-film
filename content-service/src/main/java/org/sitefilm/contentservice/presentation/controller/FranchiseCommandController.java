package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.FranchiseCommandService;
import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.presentation.dto.request.FranchiseRequest;
import org.sitefilm.contentservice.presentation.dto.response.FranchiseResponse;
import org.sitefilm.contentservice.presentation.mapper.FranchiseRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.FranchiseResponseMapper;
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
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
@Validated
public class FranchiseCommandController {

    private final FranchiseCommandService franchiseCommandService;
    private final FranchiseRequestMapper requestMapper;
    private final FranchiseResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<FranchiseResponse> create(@Valid @RequestBody FranchiseRequest request) {
        Franchise created = franchiseCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public FranchiseResponse update(@PathVariable Long id,
                                    @Valid @RequestBody FranchiseRequest request) {
        Franchise updated = franchiseCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        franchiseCommandService.delete(id);
    }
}