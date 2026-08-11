package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.domain.model.ref.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
public class RelationshipsAggregator {
    public RelationshipsAggregatedData aggregatedData(Set<ContentGenre> contentGenres,
                                                       Set<Short> contentCountries,
                                                       Set<Short> contentLanguages,
                                                       Set<Person> persons,
                                                       Long id,
                                                       Map<Long, List<ProviderRole>> personContentRoles) {
        List<ContentGenre> contentGenresRes = contentGenres.stream().map(
                cg -> new ContentGenre(id, cg.genreId(), cg.displayOrder())
        ).toList();
        List<ContentCountry> contentCountriesRes = contentCountries.stream().map(
                cc -> new ContentCountry(id, cc)
        ).toList();
        List<ContentLanguage> contentLanguagesRes = contentLanguages.stream().map(
                cl -> new ContentLanguage(id, cl)
        ).toList();

        List<ContentPerson> contentPersonList = new ArrayList<>();
        for (Person person : persons) {
            List<ProviderRole> roles = personContentRoles.get(person.getExternalId());
            if (roles == null || roles.isEmpty()) {
                log.debug("У персоны externalId={} нет ролей для контента id={} — пропускаем",
                        person.getExternalId(), id);
                continue;
            }
            for (ProviderRole role : roles) {
                contentPersonList.add(new ContentPerson(
                        id,
                        person.getId(),
                        role.careerId(),
                        role.character(),
                        role.order()
                ));
            }
        }
        if (contentPersonList.isEmpty()) {
            log.warn("Для контента id={} нет ни одной персоны с ролями (personContentRoles size={}, persons size={})",
                    id, personContentRoles.size(), persons.size());
        }
        return new RelationshipsAggregatedData(contentCountriesRes, contentGenresRes, contentLanguagesRes, contentPersonList);
    }
}