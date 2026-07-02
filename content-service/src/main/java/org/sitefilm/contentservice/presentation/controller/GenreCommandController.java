package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CreateGenreCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateGenreCommand;
import org.sitefilm.contentservice.application.service.DictionaryCommandService;
import org.sitefilm.contentservice.domain.dictionary.Genre;
import org.sitefilm.contentservice.presentation.dto.request.GenreRequest;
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
@RequestMapping("/api/v1/genres")
@RequiredArgsConstructor
@Validated
public class GenreCommandController {

    private final DictionaryCommandService dictionaryCommandService;

    @PostMapping
    public ResponseEntity<DictionaryResponse> create(@Valid @RequestBody GenreRequest request) {
        Genre saved = dictionaryCommandService.createGenre(
                new CreateGenreCommand(request.externalId(), request.translations()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public DictionaryResponse update(@PathVariable Long id,
                                     @Valid @RequestBody GenreRequest request) {
        Genre updated = dictionaryCommandService.updateGenre(id,
                new UpdateGenreCommand(request.externalId(), request.translations()));
        return toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dictionaryCommandService.deleteGenre(id);
    }

    private DictionaryResponse toResponse(Genre genre) {
        return new DictionaryResponse(genre.id(), genre.translations(),
                genre.externalId() != null ? String.valueOf(genre.externalId()) : null, "genre");
    }
}