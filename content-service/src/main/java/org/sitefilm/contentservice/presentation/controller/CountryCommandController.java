package org.sitefilm.contentservice.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CreateCountryCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateCountryCommand;
import org.sitefilm.contentservice.application.service.DictionaryCommandService;
import org.sitefilm.contentservice.domain.dictionary.Country;
import org.sitefilm.contentservice.presentation.dto.request.CountryRequest;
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
@RequestMapping("/api/v1/countries")
@RequiredArgsConstructor
@Validated
public class CountryCommandController {

    private final DictionaryCommandService dictionaryCommandService;

    @PostMapping
    public ResponseEntity<DictionaryResponse> create(@Valid @RequestBody CountryRequest request) {
        Country saved = dictionaryCommandService.createCountry(
                new CreateCountryCommand(request.iso31661(), request.translations()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public DictionaryResponse update(@PathVariable Long id,
                                     @Valid @RequestBody CountryRequest request) {
        Country updated = dictionaryCommandService.updateCountry(id,
                new UpdateCountryCommand(request.iso31661(), request.translations()));
        return toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dictionaryCommandService.deleteCountry(id);
    }

    private DictionaryResponse toResponse(Country country) {
        return new DictionaryResponse(country.id(), country.translations(), country.iso31661(), "country");
    }
}