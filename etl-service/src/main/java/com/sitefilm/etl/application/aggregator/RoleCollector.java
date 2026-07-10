package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.enums.MovieRoleType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RoleCollector {
    private final DictionaryRegistry dictionaryRegistry;

    public RoleCollector(DictionaryRegistry dictionaryRegistry) {
        this.dictionaryRegistry = dictionaryRegistry;
    }

    public Map<Long, List<ProviderRole>> collectRoles(ProviderCredits credits) {
        Map<Long, List<ProviderRole>> rolesByPersonId = new HashMap<>();
        for (ProviderCast cast : credits.cast()) {
            Career career = new Career(null, CareerType.ACTORS, Map.of(DBIso.ISO_EN.getCode(), "Actor"));
            rolesByPersonId
                    .computeIfAbsent(cast.externalId(), k -> new ArrayList<>())
                    .add(new ProviderRole(cast.externalId(),
                            MovieRoleType.CAST,
                            cast.order(),
                            cast.character(),
                            dictionaryRegistry.getCareer(career).getId()
                    ));
        }
        for (ProviderCrew crew : credits.crew()) {
            Career career = new Career(null, CareerType.fromTmdb(crew.department()), Map.of(DBIso.ISO_EN.getCode(), crew.job()));
            rolesByPersonId
                    .computeIfAbsent(crew.externalId(), k -> new ArrayList<>())
                    .add(new ProviderRole(crew.externalId(),
                            MovieRoleType.CREW,
                            null,
                            null,
                            dictionaryRegistry.getCareer(career).getId()
                    ));
        }
        return rolesByPersonId;
    }
}