package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.PersonCommandService;
import org.sitefilm.contentservice.domain.person.Person;
import org.sitefilm.contentservice.presentation.dto.request.CreatePersonRequest;
import org.sitefilm.contentservice.presentation.dto.request.UpdatePersonRequest;
import org.sitefilm.contentservice.presentation.dto.response.PersonResponse;
import org.sitefilm.contentservice.presentation.mapper.PersonRequestMapper;
import org.sitefilm.contentservice.presentation.mapper.PersonResponseMapper;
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
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
@Validated
public class PersonCommandController {

    private final PersonCommandService personCommandService;
    private final PersonRequestMapper requestMapper;
    private final PersonResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<PersonResponse> create(@Valid @RequestBody CreatePersonRequest request) {
        Person created = personCommandService.create(requestMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public PersonResponse update(@PathVariable Long id,
                                 @Valid @RequestBody UpdatePersonRequest request) {
        Person updated = personCommandService.update(id, requestMapper.toUpdateCommand(request));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        personCommandService.delete(id);
    }
}