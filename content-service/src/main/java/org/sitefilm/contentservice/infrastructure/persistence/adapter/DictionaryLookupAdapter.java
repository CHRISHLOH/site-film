package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.port.out.CountryLookupPort;
import org.sitefilm.contentservice.domain.port.out.GenreLookupPort;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.GenreJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DictionaryLookupAdapter implements GenreLookupPort, CountryLookupPort {

    private final GenreJpaRepository genreJpaRepository;
    private final CountryJpaRepository countryJpaRepository;

    @Override
    public boolean allGenresExist(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return true;
        long distinct = ids.stream().filter(Objects::nonNull).distinct().count();
        return genreJpaRepository.countByIdIn(ids) == distinct;
    }

    @Override
    public boolean allCountriesExist(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return true;
        long distinct = ids.stream().filter(Objects::nonNull).distinct().count();
        return countryJpaRepository.countByIdIn(ids) == distinct;
    }
}