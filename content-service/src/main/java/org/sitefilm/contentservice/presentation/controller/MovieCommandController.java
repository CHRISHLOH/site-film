package org.sitefilm.contentservice.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.MovieCommandService;
import org.sitefilm.contentservice.domain.content.Content;
import org.sitefilm.contentservice.presentation.dto.request.CreateMovieRequest;
import org.sitefilm.contentservice.presentation.dto.request.UpdateMovieRequest;
import org.sitefilm.contentservice.presentation.dto.response.MovieResponse;
import org.sitefilm.contentservice.presentation.mapper.MovieRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.MovieResponseMapper;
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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Validated
public class MovieCommandController {

    private final MovieCommandService movieCommandService;
    private final MovieRequestMapper requestMapper;
    private final MovieResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody CreateMovieRequest request) {
        Content created = movieCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable Long id,
                                @Valid @RequestBody UpdateMovieRequest request) {
        Content updated = movieCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        movieCommandService.delete(id);
    }
}