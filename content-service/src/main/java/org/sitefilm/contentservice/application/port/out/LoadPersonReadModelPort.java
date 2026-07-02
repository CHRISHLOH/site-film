package org.sitefilm.contentservice.application.port.out;

import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.person.PersonDetailsDto;
import org.sitefilm.contentservice.application.dto.person.PersonSummaryDto;
import org.springframework.data.domain.Page;

public interface LoadPersonReadModelPort {

    Page<PersonSummaryDto> findPersons(int page, int size, String search, String locale);

    PersonDetailsDto findPersonDetails(Long id, String locale);

    Page<MovieSummaryDto> findFilmography(Long personId, String locale, int page, int size);
}