package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.service.ContentPersonCommandService;
import org.sitefilm.contentservice.domain.relation.ContentPerson;
import org.sitefilm.contentservice.presentation.dto.request.ContentPersonRequest;
import org.sitefilm.contentservice.presentation.dto.request.ContentPersonUpdateRequest;
import org.sitefilm.contentservice.presentation.dto.response.ContentPersonResponse;
import org.sitefilm.contentservice.presentation.mapper.ContentPersonResponseMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content-persons")
@RequiredArgsConstructor
@Validated
public class ContentPersonCommandController {

    private final ContentPersonCommandService contentPersonCommandService;
    private final ContentPersonResponseMapper responseMapper;

    @PostMapping
    public ResponseEntity<ContentPersonResponse> assign(
            @Valid @RequestBody ContentPersonRequest request) {
        ContentPerson saved = contentPersonCommandService.assign(
                new org.sitefilm.contentservice.application.dto.relation.AssignContentPersonCommand(
                        request.contentId(), request.personId(), request.careerId(),
                        request.characterName(), request.displayOrderInContent()));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(saved));
    }

    @PutMapping("/{contentId}/{personId}/{careerId}")
    public ContentPersonResponse update(@PathVariable Long contentId,
                                        @PathVariable Long personId,
                                        @PathVariable Long careerId,
                                        @Valid @RequestBody ContentPersonUpdateRequest request) {
        ContentPerson updated = contentPersonCommandService.update(contentId, personId, careerId,
                new org.sitefilm.contentservice.application.dto.relation.UpdateContentPersonCommand(
                        request.characterName(), request.displayOrderInContent()));
        return responseMapper.toResponse(updated);
    }

    @DeleteMapping("/{contentId}/{personId}/{careerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long contentId,
                       @PathVariable Long personId,
                       @PathVariable Long careerId) {
        contentPersonCommandService.remove(contentId, personId, careerId);
    }

    @DeleteMapping("/by-content/{contentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAllByContent(@PathVariable Long contentId) {
        contentPersonCommandService.removeAllByContent(contentId);
    }

    @GetMapping("/by-content/{contentId}")
    public List<ContentPersonResponse> getByContent(
            @PathVariable Long contentId,
            @RequestParam(required = false) Long careerId) {
        List<ContentPerson> persons = (careerId != null)
                ? contentPersonCommandService.getByContentAndCareer(contentId, careerId)
                : contentPersonCommandService.getByContent(contentId);
        return responseMapper.toResponseList(persons);
    }
}