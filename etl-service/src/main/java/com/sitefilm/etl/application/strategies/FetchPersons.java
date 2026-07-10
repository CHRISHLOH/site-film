package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.aggregator.RoleCollector;
import com.sitefilm.etl.application.mapper.tmdb.PersonMapper;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.api.PersonProviderPort;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.row.PersonIds;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FetchPersons implements LoadStep {
    private final PersonMapper personMapper;
    private final PersonRepositoryPort personRepositoryAdapter;
    private final PersonProviderPort tmdbPersonAdapter;
    private final RoleCollector roleCollector;

    public FetchPersons(PersonMapper personMapper, PersonRepositoryPort repository, PersonProviderPort tmdbPersonAdapter, RoleCollector roleCollector) {
        this.personMapper = personMapper;
        this.personRepositoryAdapter = repository;
        this.tmdbPersonAdapter = tmdbPersonAdapter;
        this.roleCollector = roleCollector;
    }

    @Override
    public ContentLoadContext execute(ContentLoadContext context) {
        CreditsImported credits = context.credits();
        List<Long> allExternalIds = personMapper.concatPersons(credits);

        List<PersonIds> existing = personRepositoryAdapter.getPersonsWithId(allExternalIds);
        Set<Long> existingExternalIds = existing.stream()
                .map(PersonIds::external_id)
                .collect(Collectors.toSet());

        List<RawPersonData> fetched = tmdbPersonAdapter.fetchCast(credits, existingExternalIds);
        List<Person> newPersons = personMapper.aggregateToDomain(fetched);

        Map<Long, List<PersonRole>> pmr = roleCollector.collectRoles(credits);

        return context.withFetchedPersons(pmr, newPersons, existing);
    }
}