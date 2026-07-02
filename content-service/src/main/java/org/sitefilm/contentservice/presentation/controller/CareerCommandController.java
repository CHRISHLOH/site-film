package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CreateCareerCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateCareerCommand;
import org.sitefilm.contentservice.application.service.DictionaryCommandService;
import org.sitefilm.contentservice.domain.dictionary.Career;
import org.sitefilm.contentservice.presentation.dto.request.CareerRequest;
import org.sitefilm.contentservice.presentation.dto.response.DictionaryResponse;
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
@RequestMapping("/api/v1/careers")
@RequiredArgsConstructor
@Validated
public class CareerCommandController {

    private final DictionaryCommandService dictionaryCommandService;

    @PostMapping
    public ResponseEntity<DictionaryResponse> create(@Valid @RequestBody CareerRequest request) {
        Career saved = dictionaryCommandService.createCareer(
                new CreateCareerCommand(request.type(), request.translations()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public DictionaryResponse update(@PathVariable Long id,
                                     @Valid @RequestBody CareerRequest request) {
        Career updated = dictionaryCommandService.updateCareer(id,
                new UpdateCareerCommand(request.type(), request.translations()));
        return toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dictionaryCommandService.deleteCareer(id);
    }

    private DictionaryResponse toResponse(Career career) {
        return new DictionaryResponse(career.id(), career.translations(),
                career.type() != null ? String.valueOf(career.type()) : null, "career");
    }
}