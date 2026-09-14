package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.mapper.tmdb.PersonMapper;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.PersonPersistenceService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PersistAnilistPersons implements AnilistLoadStep {

    private final PersonMapper personMapper;
    private final PersonPersistenceService personPersistenceService;

    public PersistAnilistPersons(PersonMapper personMapper,
                                 PersonPersistenceService personPersistenceService) {
        this.personMapper = personMapper;
        this.personPersistenceService = personPersistenceService;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        if (context.bundle().persons() == null || context.bundle().persons().isEmpty()) {
            return context.withSavedPersons(context.savedPersons() != null
                    ? context.savedPersons() : Collections.emptySet());
        }
        List<Person> newPersons = personMapper.aggregateToDomain(context.bundle().persons());
        Set<Person> saved = personPersistenceService.save(newPersons);
        Set<PersonRef> allRefs = new HashSet<>(context.savedPersons() != null
                ? context.savedPersons() : Collections.emptySet());
        saved.stream()
                .map(person -> new PersonRef(person.getId(), person.getExternalId()))
                .forEach(allRefs::add);
        return context.withNewPersons(newPersons).withSavedPersons(allRefs);
    }
}
