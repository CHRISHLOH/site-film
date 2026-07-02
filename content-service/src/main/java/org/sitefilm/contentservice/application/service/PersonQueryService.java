package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.person.PersonDetailsDto;
import org.sitefilm.contentservice.application.dto.person.PersonSummaryDto;
import org.sitefilm.contentservice.application.port.out.LoadPersonReadModelPort;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonQueryService {

    private final LoadPersonReadModelPort loadPersonReadModelPort;

    public Page<PersonSummaryDto> getPersons(int page, int size, String search, String locale) {
        return loadPersonReadModelPort.findPersons(page, size, search, locale);
    }

    public PersonDetailsDto getPersonById(Long id, String locale) {
        return loadPersonReadModelPort.findPersonDetails(id, locale);
    }

    public Page<MovieSummaryDto> getFilmography(Long personId, String locale, int page, int size) {
        return loadPersonReadModelPort.findFilmography(personId, locale, page, size);
    }
}