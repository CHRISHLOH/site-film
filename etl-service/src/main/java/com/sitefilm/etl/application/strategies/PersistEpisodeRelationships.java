package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.EpisodePersonPersistenceService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PersistEpisodeRelationships implements LoadStep {
    private final EpisodePersonPersistenceService episodePersonService;

    public PersistEpisodeRelationships(EpisodePersonPersistenceService episodePersonService) {
        this.episodePersonService = episodePersonService;
    }

    @Override
    public ContentLoadContext execute(ContentLoadContext context) {
        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles = context.episodeRoles();
        Map<Long, Long> episodeDbIdByRef = context.episodeDbIdByRef();
        Set<Person> savedPersons = context.savedPersons();
        if (episodeRoles == null || episodeRoles.isEmpty() || episodeDbIdByRef == null || savedPersons == null) {
            return context;
        }
        Map<Long, Person> personByExternalId = savedPersons.stream()
                .collect(Collectors.toMap(Person::getExternalId, Function.identity(), (a, b) -> a));
        List<EpisodePerson> rows = new ArrayList<>();
        episodeRoles.forEach((episodeExternalId, personRoles) -> {
            Long dbEpisodeId = episodeDbIdByRef.get(episodeExternalId);
            if (dbEpisodeId == null) return;
            personRoles.forEach((personExternalId, roles) -> {
                Person person = personByExternalId.get(personExternalId);
                if (person == null || person.getId() == null) return;
                for (ProviderRole role : roles) {
                    rows.add(new EpisodePerson(
                            dbEpisodeId,
                            person.getId(),
                            role.careerId(),
                            role.character(),
                            role.order(),
                            role.character() != null
                    ));
                }
            });
        });
        episodePersonService.save(rows);
        return context;
    }
}