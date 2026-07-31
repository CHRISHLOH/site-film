package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.aggregator.RoleCollector;
import com.sitefilm.etl.application.mapper.tmdb.PersonMapper;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderPerson;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.domain.port.api.PersonProviderPort;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
        ProviderCredits credits = context.credits();
        List<Long> seriesExternalIds = personMapper.concatPersons(credits);

        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles = collectEpisodeRoles(context.content());
        List<Long> episodeExternalIds = roleCollector.episodePersonExternalIds(episodeRoles);

        List<Long> allExternalIds = Stream.concat(seriesExternalIds.stream(), episodeExternalIds.stream())
                .distinct()
                .toList();

        List<PersonIds> existing = personRepositoryAdapter.getPersonsWithId(allExternalIds);
        Set<Long> existingExternalIds = existing.stream()
                .map(PersonIds::external_id)
                .collect(Collectors.toSet());

        ProviderCredits augmentedCredits = augmentCreditsForFetch(credits, episodeExternalIds);
        List<ProviderPerson> fetched = tmdbPersonAdapter.fetchPersons(augmentedCredits, existingExternalIds);
        List<Person> newPersons = personMapper.aggregateToDomain(fetched);

        Map<Long, List<ProviderRole>> seriesPersonRoles = roleCollector.collectRoles(credits);

        return context.withFetchedPersons(seriesPersonRoles, newPersons, existing, episodeRoles);
    }

    private Map<Long, Map<Long, List<ProviderRole>>> collectEpisodeRoles(Content content) {
        if (content == null || !(content.getDetails() instanceof SeriesDetails seriesDetails)) {
            return new HashMap<>();
        }
        return roleCollector.collectEpisodeRoles(seriesDetails);
    }

    private ProviderCredits augmentCreditsForFetch(ProviderCredits base, List<Long> episodeExternalIds) {
        Set<Long> alreadyPresent = Stream.concat(
                        base.cast().stream().map(ProviderCast::externalId),
                        base.crew().stream().map(ProviderCrew::externalId))
                .collect(Collectors.toSet());
        List<ProviderCast> augmentedCast = new ArrayList<>(base.cast());
        for (Long id : episodeExternalIds) {
            if (alreadyPresent.contains(id)) continue;
            augmentedCast.add(new ProviderCast(id, null, null));
        }
        return new ProviderCredits(augmentedCast, base.crew());
    }
}