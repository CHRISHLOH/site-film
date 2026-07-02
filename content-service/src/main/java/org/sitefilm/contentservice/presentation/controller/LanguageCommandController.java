package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CreateLanguageCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateLanguageCommand;
import org.sitefilm.contentservice.application.service.DictionaryCommandService;
import org.sitefilm.contentservice.domain.dictionary.Language;
import org.sitefilm.contentservice.presentation.dto.request.LanguageRequest;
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
@RequestMapping("/api/v1/languages")
@RequiredArgsConstructor
@Validated
public class LanguageCommandController {

    private final DictionaryCommandService dictionaryCommandService;

    @PostMapping
    public ResponseEntity<DictionaryResponse> create(@Valid @RequestBody LanguageRequest request) {
        Language saved = dictionaryCommandService.createLanguage(
                new CreateLanguageCommand(request.iso6391(), request.translations()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public DictionaryResponse update(@PathVariable Long id,
                                     @Valid @RequestBody LanguageRequest request) {
        Language updated = dictionaryCommandService.updateLanguage(id,
                new UpdateLanguageCommand(request.iso6391(), request.translations()));
        return toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dictionaryCommandService.deleteLanguage(id);
    }

    private DictionaryResponse toResponse(Language language) {
        return new DictionaryResponse(language.id(), language.translations(), language.iso6391(), "language");
    }
}