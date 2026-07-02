package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CreateCareerCommand;
import org.sitefilm.contentservice.application.dto.dictionary.CreateCountryCommand;
import org.sitefilm.contentservice.application.dto.dictionary.CreateGenreCommand;
import org.sitefilm.contentservice.application.dto.dictionary.CreateLanguageCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateCareerCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateCountryCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateGenreCommand;
import org.sitefilm.contentservice.application.dto.dictionary.UpdateLanguageCommand;
import org.sitefilm.contentservice.domain.dictionary.Career;
import org.sitefilm.contentservice.domain.dictionary.Country;
import org.sitefilm.contentservice.domain.dictionary.Genre;
import org.sitefilm.contentservice.domain.dictionary.Language;
import org.sitefilm.contentservice.domain.port.out.DictionaryMutationPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DictionaryCommandService {

    private final DictionaryMutationPort dictionaryMutationPort;

    public Genre createGenre(CreateGenreCommand cmd) {
        return dictionaryMutationPort.saveGenre(
                new Genre(null, cmd.externalId(), cmd.translations()));
    }

    public Genre updateGenre(Long id, UpdateGenreCommand cmd) {
        Genre existing = dictionaryMutationPort.findGenreById(id)
                .orElseThrow(() -> new EntityNotFoundException("Genre", id));
        return dictionaryMutationPort.saveGenre(
                new Genre(existing.id(), cmd.externalId(), cmd.translations()));
    }

    public void deleteGenre(Long id) {
        dictionaryMutationPort.deleteGenreById(id);
    }

    public Country createCountry(CreateCountryCommand cmd) {
        return dictionaryMutationPort.saveCountry(
                new Country(null, cmd.iso31661(), cmd.translations()));
    }

    public Country updateCountry(Long id, UpdateCountryCommand cmd) {
        Country existing = dictionaryMutationPort.findCountryById(id)
                .orElseThrow(() -> new EntityNotFoundException("Country", id));
        return dictionaryMutationPort.saveCountry(
                new Country(existing.id(), cmd.iso31661(), cmd.translations()));
    }

    public void deleteCountry(Long id) {
        dictionaryMutationPort.deleteCountryById(id);
    }

    public Career createCareer(CreateCareerCommand cmd) {
        return dictionaryMutationPort.saveCareer(
                new Career(null, cmd.type(), cmd.translations()));
    }

    public Career updateCareer(Long id, UpdateCareerCommand cmd) {
        Career existing = dictionaryMutationPort.findCareerById(id)
                .orElseThrow(() -> new EntityNotFoundException("Career", id));
        return dictionaryMutationPort.saveCareer(
                new Career(existing.id(), cmd.type(), cmd.translations()));
    }

    public void deleteCareer(Long id) {
        dictionaryMutationPort.deleteCareerById(id);
    }

    public Language createLanguage(CreateLanguageCommand cmd) {
        return dictionaryMutationPort.saveLanguage(
                new Language(null, cmd.iso6391(), cmd.translations()));
    }

    public Language updateLanguage(Long id, UpdateLanguageCommand cmd) {
        Language existing = dictionaryMutationPort.findLanguageById(id)
                .orElseThrow(() -> new EntityNotFoundException("Language", id));
        return dictionaryMutationPort.saveLanguage(
                new Language(existing.id(), cmd.iso6391(), cmd.translations()));
    }

    public void deleteLanguage(Long id) {
        dictionaryMutationPort.deleteLanguageById(id);
    }
}